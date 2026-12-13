import org.shadowboard.app.*;
import java.net.*;
import java.util.concurrent.*;
public class SamTest {
 public static void main(String[] args)throws Exception{
  try(ServerSocket server=new ServerSocket(0,5,InetAddress.getByName("127.0.0.1")); Sam sam=new Sam(server.getLocalPort())){
   ExecutorService worker=Executors.newSingleThreadExecutor();
   Future<?> task=worker.submit(()->{try(Socket control=server.accept()){
    String dest="A".repeat(520),priv="B".repeat(888);
    expect(Sam.read(control),"HELLO VERSION");Sam.send(control,"HELLO REPLY RESULT=OK VERSION=3.1");expect(Sam.read(control),"DEST GENERATE");Sam.send(control,"DEST REPLY PUB="+dest+" PRIV="+priv);expect(Sam.read(control),"SESSION CREATE STYLE=STREAM");Sam.send(control,"SESSION STATUS RESULT=OK");
    try(Socket incoming=server.accept()) {expect(Sam.read(incoming),"HELLO VERSION");Sam.send(incoming,"HELLO REPLY RESULT=OK VERSION=3.1");expect(Sam.read(incoming),"STREAM ACCEPT");Sam.send(incoming,"STREAM STATUS RESULT=OK");Sam.send(incoming,dest);Sam.send(incoming,"JOIN 5 token");if(!Sam.read(incoming).equals("START 5"))throw new AssertionError();}
    try(Socket outgoing=server.accept()){expect(Sam.read(outgoing),"HELLO VERSION");Sam.send(outgoing,"HELLO REPLY RESULT=OK VERSION=3.1");String command=Sam.read(outgoing);expect(command,"STREAM CONNECT");if(!command.contains("DESTINATION="+Protocol.base32(Protocol.destinationHash(dest))+".b32.i2p"))throw new AssertionError();Sam.send(outgoing,"STREAM STATUS RESULT=OK");if(!Sam.read(outgoing).equals("JOIN 5 token"))throw new AssertionError();Sam.send(outgoing,"START 5");}
   }catch(Exception e){throw new RuntimeException(e);}});
   try{String dest=sam.start();try(Socket in=sam.accept()){if(!Sam.read(in).equals("JOIN 5 token"))throw new AssertionError();Sam.send(in,"START 5");}try(Socket out=sam.connect(Protocol.parse(Protocol.invite(dest,Protocol.token(),new MatchConfig(0,0,true)))[0])){Sam.send(out,"JOIN 5 token");if(!Sam.read(out).equals("START 5"))throw new AssertionError();}task.get(5,TimeUnit.SECONDS);}finally{worker.shutdownNow();}
  }System.out.println("PASS: mock SAM 3.1 destination generation, session create, accept and connect framing");
 }
 static void expect(String s,String prefix){if(!s.startsWith(prefix))throw new AssertionError("Unexpected SAM command: "+s);}
}
