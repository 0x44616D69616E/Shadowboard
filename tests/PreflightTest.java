import org.shadowboard.app.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
public class PreflightTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    private static void hello(Socket socket)throws IOException{check(Sam.read(socket).startsWith("HELLO VERSION"));Sam.send(socket,"HELLO REPLY RESULT=OK VERSION=3.1");}
    public static void main(String[] args)throws Exception{
        String dest="A".repeat(520),token=Protocol.token(),address=Protocol.base32(Protocol.destinationHash(dest))+".b32.i2p";
        MatchConfig config=new MatchConfig(10,5,true);String link=Protocol.invite(dest,token,config,1000);
        check(Protocol.parse(link,999)[3].equals("1000"));check(Protocol.parse(Protocol.invite(dest,token,config,0),Long.MAX_VALUE)[3].equals("0"));
        try{Protocol.parse(link,1000);throw new AssertionError();}catch(IOException expected){check(expected.getMessage().equals("Invitation expired."));}
        try{Protocol.parse(link.replace("/v5/","/v4/"),999);throw new AssertionError();}catch(IOException expected){}
        try(ServerSocket server=new ServerSocket(0,5,InetAddress.getByName("127.0.0.1"));Sam sam=new Sam(server.getLocalPort())){
            ExecutorService executor=Executors.newSingleThreadExecutor();Future<?> task=executor.submit(()->{try{
                try(Socket s=server.accept()){hello(s);check(Sam.read(s).equals("NAMING LOOKUP NAME="+address));Sam.send(s,"NAMING REPLY RESULT=OK NAME="+address+" VALUE="+dest);}
                try(Socket s=server.accept()){hello(s);Sam.read(s);Sam.send(s,"NAMING REPLY RESULT=KEY_NOT_FOUND NAME="+address);}
                try(Socket s=server.accept()){hello(s);Sam.read(s);Thread.sleep(350);}
                try(Socket s=server.accept()){hello(s);check(Sam.read(s).startsWith("STREAM CONNECT"));Thread.sleep(350);}
                try(Socket s=server.accept()){hello(s);check(Sam.read(s).startsWith("STREAM CONNECT"));Sam.send(s,"STREAM STATUS RESULT=OK");check(Sam.read(s).equals("JOIN 5 "+token));Sam.send(s,"SETTINGS 5 "+config.wire());}
            }catch(Exception e){throw new RuntimeException(e);}});
            try{check(sam.lookup(address,1000));check(!sam.lookup(address,1000));long before=System.nanoTime();try{sam.lookup(address,150);throw new AssertionError();}catch(SocketTimeoutException expected){}check(System.nanoTime()-before<500000000L);Thread.sleep(250);try{sam.connect(address,150);throw new AssertionError();}catch(SocketTimeoutException expected){}Thread.sleep(250);try(Socket s=sam.connect(address,1000)){Sam.send(s,"JOIN 5 "+token);check(Sam.read(s,Sam.deadline(1000)).equals("SETTINGS 5 "+config.wire()));}task.get(3,TimeUnit.SECONDS);}finally{executor.shutdownNow();}
        }
        check(ConnectionState.LOOKUP.loading&&!ConnectionState.RETRY.loading);System.out.println("PASS: expiration boundaries, legacy rejection, naming lookup, bounded timeouts, retry stream and handshake");
    }
}
