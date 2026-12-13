import org.shadowboard.app.*;
public class Test {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 static void go(Chess c,String... m){for(String x:m)eq(c.play(x),true);}
 public static void main(String[] a)throws Exception{
 Chess c=new Chess();eq(c.perft(1),20L);eq(c.perft(2),400L);eq(c.perft(3),8902L);eq(c.perft(4),197281L);
 Chess k=new Chess("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");eq(k.perft(1),48L);eq(k.perft(2),2039L);eq(k.perft(3),97862L);
 go(c,"f2f3","e7e5","g2g4","d8h4");eq(c.terminal(),"Black wins — checkmate");
 c=new Chess();go(c,"e2e4","a7a6","e4e5","d7d5","e5d6");eq(c.at(Chess.square("d5")),'.');eq(c.at(Chess.square("d6")),'P');
 c=new Chess("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");go(c,"a7a8q");eq(c.at(56),'Q');
 c=new Chess("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");go(c,"e1g1","e8c8");eq(c.at(5),'R');eq(c.at(59),'r');
 c=new Chess();for(int i=0;i<2;i++)go(c,"g1f3","g8f6","f3g1","f6g8");eq(c.claimable(),true);for(int i=0;i<2;i++)go(c,"g1f3","g8f6","f3g1","f6g8");eq(c.terminal(),"Draw — fivefold repetition");
 Chess x=new Chess(),y=new Chess();String frame=Protocol.move(x,"e2e4");go(x,"e2e4");Protocol.receive(y,frame);eq(x.hash(),y.hash());try{Protocol.receive(y,frame);throw new AssertionError("replay accepted");}catch(java.io.IOException expected){}
 String token=Protocol.token(), dest="A".repeat(520), link=Protocol.invite(dest,token,new MatchConfig(10,5,false));eq(link.length(),99);eq(Protocol.parse(link)[1],token);eq(Protocol.parse(link)[0],Protocol.base32(Protocol.destinationHash(dest))+".b32.i2p");eq(Protocol.base32(new byte[]{102,111,111}),"mzxw6");for(String bad:new String[]{"shadowboard:1:"+dest+":"+token,"other:1:"+dest+":"+token,link+"a",link.substring(0,98),link.replace("invite/","other/"),link.replace("invite/","invite/+"),""}){try{Protocol.parse(bad);throw new AssertionError("invalid invitation accepted");}catch(java.io.IOException expected){}}eq(Protocol.authenticate("JOIN 5 "+token,token),true);eq(Protocol.authenticate("JOIN 1 "+token,token),false);eq(Protocol.authenticate("JOIN 5 wrong",token),false);
 System.out.println("PASS: starting perft 1–4, Kiwipete perft 1–3, mate, en passant, promotion, castling, repetition, state hashes, replay rejection, invitations");
 }
}
