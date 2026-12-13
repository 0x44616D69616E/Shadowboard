import org.shadowboard.app.*;
import java.io.IOException;

public final class PeerClockTest {
    private static void eq(Object actual,Object expected){if(!actual.equals(expected))throw new AssertionError(actual+" != "+expected);}
    private static void reject(Chess g,MatchClock c,String frame,long now)throws Exception{String hash=g.hash();long w=c.stored(true),b=c.stored(false);try{Protocol.receiveTimed(g,c,frame,now);throw new AssertionError("Frame accepted");}catch(IOException expected){}eq(g.hash(),hash);eq(c.stored(true),w);eq(c.stored(false),b);}
    private static String move(Chess g,MatchClock c,String m,long now){boolean side=g.whiteTurn();String base=Protocol.move(g,m);eq(c.move(side,now),true);eq(g.play(m),true);return base+" "+c.stored(side);}
    public static void main(String[] args)throws Exception{
        for(boolean hostWhite:new boolean[]{true,false}){
            MatchConfig cfg=new MatchConfig(1,2,hostWhite);
            MatchClock white=new MatchClock(cfg),black=new MatchClock(cfg);Chess w=new Chess(),b=new Chess();
            white.start(1000);black.start(90000);
            String first=move(w,white,"e2e4",4000);eq(white.stored(true),59000L);
            eq(white.expired(70000),true);
            reject(b,black,first.substring(0,first.lastIndexOf(' '))+" 62001",160000);
            reject(b,black,first.substring(0,first.lastIndexOf(' '))+" 2000",160000);
            Protocol.receiveTimed(b,black,first,160000);eq(black.remaining(false,160000),60000L);eq(black.stored(true),59000L);eq(w.hash(),b.hash());
            reject(b,black,first,160100);
            String second=move(b,black,"e7e5",164000);eq(black.stored(false),58000L);
            Protocol.receiveTimed(w,white,second,75000);eq(white.remaining(true,75000),59000L);eq(white.stored(false),58000L);eq(w.hash(),b.hash());
            eq(white.expired(134000),true);eq(white.move(true,134000),false);eq(black.peerFlag(false),false);eq(black.peerFlag(true),true);eq(black.remaining(true,180000),0L);eq(black.stored(false),58000L);
        }
        MatchConfig untimed=new MatchConfig(0,0,true);MatchClock x=new MatchClock(untimed),y=new MatchClock(untimed);Chess a=new Chess(),b=new Chess();x.start(0);y.start(7000);String frame=move(a,x,"e2e4",1000);reject(b,y,frame.substring(0,frame.length()-1)+"1",9000);Protocol.receiveTimed(b,y,frame,9000);Protocol.receiveTimed(a,x,move(b,y,"e7e5",10000),11000);eq(a.hash(),b.hash());eq(x.expired(100000),false);eq(y.peerFlag(true),false);
        String invite=Protocol.invite("A".repeat(520),Protocol.token(),untimed);try{Protocol.parse(invite.replace("/v5/","/v3/"));throw new AssertionError("Old invitation accepted");}catch(IOException expected){}
        System.out.println("PASS: independent clocks, transport delay, increments, peer flag, invalid snapshots, duplicate moves, untimed play, strict invitation version");
    }
}
