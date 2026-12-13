import org.shadowboard.app.*;
public class MatchTest {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] args)throws Exception{
 MatchConfig c=new MatchConfig(3,2,false);eq(Protocol.config(c.wire()).wire(),c.wire());eq(c.swap().hostWhite,true);String invite=Protocol.invite("A".repeat(520),Protocol.token(),c);eq(invite.length(),99);eq(Protocol.parse(invite)[2],c.wire());try{Protocol.parse(invite.replace("/v5/","/"));throw new AssertionError();}catch(java.io.IOException e){}
 MatchClock t=new MatchClock(c);t.start(1000);eq(t.remaining(true,1500),179500L);eq(t.remaining(false,1500),180000L);eq(t.move(false,2000),false);eq(t.move(true,2000),true);eq(t.stored(true),181000L);eq(t.remaining(false,2500),179500L);eq(t.expired(182000),true);eq(t.move(false,182000),false);t.stop(182000);eq(t.remaining(false,200000),0L);
 Chess g=new Chess();for(String m:new String[]{"e2e4","e7e5","g1f3","b8c6","f1b5"})eq(g.play(m),true);eq(g.moveText(),"1. e4 e5 2. Nf3 Nc6 3. Bb5");eq(g.replay(2).moveText(),"1. e4 e5");eq(g.replay(5).hash(),g.hash());
 eq(GameText.parse("[Event \"Test\"]\n\n1. e4 e5 2. Nf3 Nc6 3. Bb5 *").hash(),g.hash());eq(Chess.fromFen(Chess.START).fen(),Chess.START);eq(g.legal().contains(g.bestMove(2)),true);Chess cap=new Chess();cap.play("e2e4");cap.play("d7d5");cap.play("e4d5");eq(cap.captured(),"p");
 Chess k=new Chess("4k3/8/8/8/8/8/8/3BK3 w - - 0 1");eq(k.matingPossible(true),false);eq(k.matingPossible(false),false);
 System.out.println("PASS: match configuration, strict invitations, clock increment, timeout, SAN, replay, basic mating material");
 }
}
