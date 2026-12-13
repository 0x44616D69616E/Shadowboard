import org.shadowboard.app.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class PreparedSessionTest {
    private static final String DEST="A".repeat(520);
    public static void main(String[] args)throws Exception{
        reuse();cancel();failure();loss();
        System.out.println("PASS: prepared session readiness, single claim, delayed preparation, cancellation, failure and control socket loss");
    }
    private static void check(boolean value){if(!value)throw new AssertionError();}
    private static void until(PreparedSession p,ConnectionState wanted)throws Exception{
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(p.phase()!=wanted&&System.nanoTime()<end)Thread.sleep(5);
        check(p.phase()==wanted);
    }
    private static void hello(Socket s)throws Exception{check(Sam.read(s).startsWith("HELLO VERSION"));Sam.send(s,"HELLO REPLY RESULT=OK VERSION=3.1");}
    private static void create(Socket s)throws Exception{
        hello(s);check(Sam.read(s).startsWith("DEST GENERATE"));Sam.send(s,"DEST REPLY PUB="+DEST+" PRIV="+"B".repeat(888));
        String cmd=Sam.read(s);check(cmd.startsWith("SESSION CREATE STYLE=STREAM")&&cmd.contains("inbound.quantity=2")&&cmd.contains("outbound.quantity=2"));
    }
    private static ServerSocket server()throws IOException{return new ServerSocket(0,5,InetAddress.getByName("127.0.0.1"));}
    private static void reuse()throws Exception{
        ExecutorService e=Executors.newCachedThreadPool();CountDownLatch pending=new CountDownLatch(1),release=new CountDownLatch(1);
        try(ServerSocket ss=server();PreparedSession p=new PreparedSession(ss::getLocalPort,false)){
            Future<?> mock=e.submit(()->{try(Socket control=ss.accept()){
                create(control);pending.countDown();check(release.await(5,TimeUnit.SECONDS));Sam.send(control,"SESSION STATUS RESULT=OK");
                try(Socket incoming=ss.accept()){hello(incoming);check(Sam.read(incoming).startsWith("STREAM ACCEPT"));Sam.send(incoming,"STREAM STATUS RESULT=OK");Sam.send(incoming,DEST);Sam.send(incoming,"JOIN 5 token");}
                check(control.getInputStream().read()==-1);
            }catch(Exception ex){throw new RuntimeException(ex);}});
            check(pending.await(5,TimeUnit.SECONDS));check(p.phase()==ConnectionState.WARMING);
            Future<PreparedSession.Session> claimed=e.submit(p::take);Thread.sleep(30);check(!claimed.isDone());release.countDown();
            PreparedSession.Session session=claimed.get(5,TimeUnit.SECONDS);check(session.destination.equals(DEST));until(p,ConnectionState.PREPARED);
            try{p.take();throw new AssertionError();}catch(IOException expected){}
            try(Socket s=session.sam.accept()){check(Sam.read(s).equals("JOIN 5 token"));}
            p.close();mock.get(5,TimeUnit.SECONDS);check(p.phase()==ConnectionState.OFFLINE);
        }finally{release.countDown();e.shutdownNow();}
    }
    private static void cancel()throws Exception{
        ExecutorService e=Executors.newCachedThreadPool();CountDownLatch pending=new CountDownLatch(1);
        try(ServerSocket ss=server();PreparedSession p=new PreparedSession(ss::getLocalPort,false)){
            Future<?> mock=e.submit(()->{try(Socket control=ss.accept()){create(control);pending.countDown();check(control.getInputStream().read()==-1);}catch(Exception ex){throw new RuntimeException(ex);}});
            check(pending.await(5,TimeUnit.SECONDS));Future<?> claim=e.submit(()->{try{p.take();throw new AssertionError();}catch(IOException expected){}catch(InterruptedException ex){throw new RuntimeException(ex);}});
            p.close();claim.get(5,TimeUnit.SECONDS);mock.get(5,TimeUnit.SECONDS);check(!p.usable());
        }finally{e.shutdownNow();}
    }
    private static void failure()throws Exception{
        try(PreparedSession p=new PreparedSession(()->{throw new IOException();},false)){
            until(p,ConnectionState.PREPARE_FAILED);check(!p.usable());try{p.take();throw new AssertionError();}catch(IOException expected){}
        }
    }
    private static void loss()throws Exception{
        ExecutorService e=Executors.newSingleThreadExecutor();CountDownLatch release=new CountDownLatch(1);
        try(ServerSocket ss=server();PreparedSession p=new PreparedSession(ss::getLocalPort,false)){
            Future<?> mock=e.submit(()->{try(Socket control=ss.accept()){create(control);Sam.send(control,"SESSION STATUS RESULT=OK");check(release.await(5,TimeUnit.SECONDS));}catch(Exception ex){throw new RuntimeException(ex);}});
            until(p,ConnectionState.PREPARED);release.countDown();mock.get(5,TimeUnit.SECONDS);until(p,ConnectionState.PREPARE_FAILED);check(!p.usable());
        }finally{release.countDown();e.shutdownNow();}
    }
}
