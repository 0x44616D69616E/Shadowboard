package org.shadowboard.app;

import java.io.IOException;

public final class PreparedSession implements AutoCloseable {
    public interface PortSource { int port() throws Exception; }
    public static final class Session {
        public final Sam sam;
        public final String destination;
        private Session(Sam sam,String destination){this.sam=sam;this.destination=destination;}
    }
    private volatile ConnectionState phase;
    private final Thread worker;
    private Sam sam;
    private Session session;
    private boolean closed,claimed;
    public PreparedSession(PortSource source,boolean external){
        phase=external?ConnectionState.SAM_CONNECTING:ConnectionState.ROUTER_STARTING;
        worker=new Thread(()->prepare(source),"session-preparation");worker.start();
    }
    private void prepare(PortSource source){
        Sam candidate=null;
        try{
            int port=source.port();
            synchronized(this){if(closed)return;sam=candidate=new Sam(port);phase=ConnectionState.WARMING;}
            String destination=candidate.start();
            synchronized(this){if(closed)return;session=new Session(candidate,destination);phase=ConnectionState.PREPARED;notifyAll();}
            candidate.awaitEnd();
        }catch(Exception ignored){}
        finally{
            synchronized(this){if(!closed)phase=ConnectionState.PREPARE_FAILED;notifyAll();}
            if(candidate!=null)candidate.close();
        }
    }
    public ConnectionState phase(){return phase;}
    public boolean usable(){ConnectionState current=phase;return current==ConnectionState.ROUTER_STARTING||current==ConnectionState.SAM_CONNECTING||current==ConnectionState.WARMING||current==ConnectionState.PREPARED;}
    public synchronized Session take() throws IOException,InterruptedException {
        if(claimed)throw new IOException("Session already claimed");claimed=true;
        while(!closed&&phase!=ConnectionState.PREPARE_FAILED&&session==null)wait();
        if(closed||phase==ConnectionState.PREPARE_FAILED||session==null)throw new IOException("Session unavailable");
        return session;
    }
    @Override public void close(){
        Sam previous;
        synchronized(this){if(closed)return;closed=true;phase=ConnectionState.OFFLINE;previous=sam;notifyAll();}
        worker.interrupt();if(previous!=null)previous.close();
    }
}
