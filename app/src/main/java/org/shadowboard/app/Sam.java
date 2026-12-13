package org.shadowboard.app;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Sam implements Closeable {
    private final int port; private final String id="sb"+UUID.randomUUID().toString().replace("-","");
    private final CopyOnWriteArrayList<Socket> sockets=new CopyOnWriteArrayList<>();
    private volatile boolean closed; private Socket control;
    public Sam(int port){this.port=port;}
    private Socket open() throws IOException {return open(Long.MAX_VALUE);}
    private Socket open(long deadline) throws IOException {if(closed)throw new IOException("Closed");Socket s=new Socket();sockets.add(s);try{if(closed)throw new IOException("Closed");s.connect(new InetSocketAddress("127.0.0.1",port),Math.min(5000,left(deadline)));s.setSoTimeout(Math.min(15000,left(deadline)));send(s,"HELLO VERSION MIN=3.1 MAX=3.1");ok(read(s,deadline),"HELLO REPLY");return s;}catch(IOException e){s.close();sockets.remove(s);throw e;}}
    public String start() throws IOException {control=open();send(control,"DEST GENERATE SIGNATURE_TYPE=7");String reply=read(control);if(!reply.startsWith("DEST REPLY "))throw new IOException("Destination generation failed");String pub=field(reply,"PUB"),priv=field(reply,"PRIV");if(!destination(pub)||!destination(priv))throw new IOException("Bad destination reply");control.setSoTimeout(240000);send(control,"SESSION CREATE STYLE=STREAM ID="+id+" DESTINATION="+priv+" i2cp.leaseSetEncType=4 inbound.quantity=2 outbound.quantity=2");ok(read(control),"SESSION STATUS");control.setSoTimeout(0);return pub;}
    public Socket accept() throws IOException {Socket s=open();send(s,"STREAM ACCEPT ID="+id+" SILENT=false");ok(read(s),"STREAM STATUS");s.setSoTimeout(0);String peer=read(s);if(!destination(peer.split(" ")[0]))throw new IOException("Invalid incoming destination");s.setSoTimeout(30000);return s;}
    public static long deadline(int ms){return System.nanoTime()+ms*1000000L;}
    private static int left(long deadline)throws IOException{if(deadline==Long.MAX_VALUE)return Integer.MAX_VALUE;long ms=(deadline-System.nanoTime())/1000000L;if(ms<=0)throw new SocketTimeoutException("Connection deadline exceeded");return (int)Math.min(Integer.MAX_VALUE,ms);}
    private static void address(String dest)throws IOException{if(dest==null||!dest.matches("[a-z2-7]{52}\\.b32\\.i2p"))throw new IOException("Invalid destination");}
    public boolean lookup(String dest,int timeout)throws IOException{address(dest);long end=deadline(timeout);Socket s=open(end);try{send(s,"NAMING LOOKUP NAME="+dest);String reply=read(s,end);if(!reply.startsWith("NAMING REPLY ")||!field(reply,"RESULT").equals("OK"))return false;String value=field(reply,"VALUE");return destination(value)&&dest.equals(Protocol.base32(Protocol.destinationHash(value))+".b32.i2p");}finally{discard(s);}}
    public Socket connect(String dest)throws IOException{return connect(dest,120000);}
    public Socket connect(String dest,int timeout)throws IOException{address(dest);long end=deadline(timeout);Socket s=open(end);try{send(s,"STREAM CONNECT ID="+id+" DESTINATION="+dest+" SILENT=false");ok(read(s,end),"STREAM STATUS");s.setSoTimeout(30000);return s;}catch(IOException e){discard(s);throw e;}}
    public static boolean destination(String v){return v!=null&&v.length()>=516&&v.length()<=4096&&v.matches("[A-Za-z0-9~_-][A-Za-z0-9~_=-]*");}
    private static String field(String l,String k){for(String x:l.split(" "))if(x.startsWith(k+"="))return x.substring(k.length()+1);return "";}
    private static void ok(String l,String prefix)throws IOException{if(!l.startsWith(prefix+" ")||!field(l,"RESULT").equals("OK"))throw new IOException(prefix+" failed: "+field(l,"RESULT"));}
    public static void send(Socket s,String line)throws IOException{if(line.length()>8192||line.indexOf('\n')>=0||line.indexOf('\r')>=0)throw new IOException("Invalid frame");synchronized(s){s.getOutputStream().write((line+"\n").getBytes(StandardCharsets.US_ASCII));s.getOutputStream().flush();}}
    public static String read(Socket s)throws IOException{return read(s,Long.MAX_VALUE);}
    public static String read(Socket s,long deadline)throws IOException{InputStream in=s.getInputStream();ByteArrayOutputStream b=new ByteArrayOutputStream();while(b.size()<8192){if(deadline!=Long.MAX_VALUE)s.setSoTimeout(left(deadline));int x=in.read();if(x<0)throw new EOFException("Connection closed");if(x==10)return new String(b.toByteArray(),StandardCharsets.US_ASCII);if(x==13||x<32||x>126)throw new IOException("Invalid frame byte");b.write(x);}throw new IOException("Frame too large");}
    public void awaitEnd() throws IOException {InputStream in=control.getInputStream();while(in.read()!=-1){} }
    public void discard(Socket s){sockets.remove(s);try{s.close();}catch(IOException ignored){}}
    public void close(){closed=true;for(Socket s:sockets)try{s.close();}catch(IOException ignored){}sockets.clear();}
}
