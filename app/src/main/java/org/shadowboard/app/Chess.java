package org.shadowboard.app;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public final class Chess {
    public static final String START="rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private String initial=START; private char[] b; private boolean white; private int rights, ep, half, full;
    private final StringBuilder captured=new StringBuilder();
    private final ArrayList<String> history=new ArrayList<>(), notation=new ArrayList<>(), positions=new ArrayList<>();
    public Chess(){ this(START); }
    public Chess(String fen){
        initial=fen; String[] f=fen.split(" "); b=new char[64]; Arrays.fill(b,'.'); int y=7;
        for(String rank:f[0].split("/")){int x=0; for(char p:rank.toCharArray()){if(p>='1'&&p<='8')x+=p-'0';else b[y*8+x++]=p;} if(x!=8)throw new IllegalArgumentException("FEN"); y--;}
        white=f[1].equals("w"); rights=(f[2].contains("K")?1:0)|(f[2].contains("Q")?2:0)|(f[2].contains("k")?4:0)|(f[2].contains("q")?8:0); ep=f[3].equals("-")?-1:square(f[3]); half=Integer.parseInt(f[4]);full=Integer.parseInt(f[5]);positions.add(positionKey());
    }
    private Chess(Chess c){b=c.b.clone();white=c.white;rights=c.rights;ep=c.ep;half=c.half;full=c.full;}
    public char at(int s){return b[s];} public boolean whiteTurn(){return white;} public int ply(){return history.size();} public List<String> moves(){return Collections.unmodifiableList(history);}
    public static int square(String s){if(s.length()!=2||s.charAt(0)<'a'||s.charAt(0)>'h'||s.charAt(1)<'1'||s.charAt(1)>'8')throw new IllegalArgumentException("square");return s.charAt(0)-'a'+8*(s.charAt(1)-'1');}
    public static String name(int s){return ""+(char)('a'+s%8)+(char)('1'+s/8);}
    private static boolean same(char p,boolean w){return p!='.'&&Character.isUpperCase(p)==w;}
    private static int[][] KN={{1,2},{2,1},{2,-1},{1,-2},{-1,-2},{-2,-1},{-2,1},{-1,2}}, DI={{1,1},{1,-1},{-1,1},{-1,-1}}, OR={{1,0},{-1,0},{0,1},{0,-1}}, ALL={{1,1},{1,-1},{-1,1},{-1,-1},{1,0},{-1,0},{0,1},{0,-1}};
    private static boolean inside(int x,int y){return x>=0&&x<8&&y>=0&&y<8;}
    private boolean attacked(int target,boolean by){int tx=target%8,ty=target/8;for(int s=0;s<64;s++){char p=b[s];if(!same(p,by))continue;int x=s%8,y=s/8,dx=tx-x,dy=ty-y;switch(Character.toLowerCase(p)){
        case 'p':if(Math.abs(dx)==1&&dy==(by?1:-1))return true;break;
        case 'n':if(Math.abs(dx)*Math.abs(dy)==2)return true;break;
        case 'k':if(Math.max(Math.abs(dx),Math.abs(dy))==1)return true;break;
        default:char z=Character.toLowerCase(p);boolean diag=Math.abs(dx)==Math.abs(dy)&&dx!=0, straight=(dx==0)!=(dy==0);if(!(diag&&(z=='b'||z=='q')||straight&&(z=='r'||z=='q')))break;int sx=Integer.signum(dx),sy=Integer.signum(dy);int a=x+sx,d=y+sy;while(a!=tx||d!=ty){if(b[d*8+a]!='.')break;a+=sx;d+=sy;}if(a==tx&&d==ty)return true;
    }}return false;}
    public boolean check(boolean w){char k=w?'K':'k';for(int i=0;i<64;i++)if(b[i]==k)return attacked(i,!w);throw new IllegalStateException("Missing king");}
    private void add(List<String> list,int from,int to){if(same(b[to],white)||Character.toLowerCase(b[to])=='k')return;String m=name(from)+name(to);if(Character.toLowerCase(b[from])=='p'&&(to/8==0||to/8==7)){for(char p:new char[]{'q','r','b','n'})list.add(m+p);}else list.add(m);}
    private List<String> pseudo(){List<String> out=new ArrayList<>();for(int s=0;s<64;s++){char p=b[s];if(!same(p,white))continue;int x=s%8,y=s/8;char z=Character.toLowerCase(p);
        if(z=='p'){int dy=white?1:-1,ny=y+dy;if(inside(x,ny)&&b[ny*8+x]=='.'){add(out,s,ny*8+x);if(y==(white?1:6)&&b[(y+2*dy)*8+x]=='.')add(out,s,(y+2*dy)*8+x);}for(int dx:new int[]{-1,1})if(inside(x+dx,ny)){int t=ny*8+x+dx;if(same(b[t],!white)||(t==ep&&b[t]=='.'&&b[y*8+x+dx]==(white?'p':'P')))add(out,s,t);}continue;}
        int[][] ds=z=='n'?KN:z=='b'?DI:z=='r'?OR:ALL;for(int[] d:ds){int a=x+d[0],v=y+d[1];while(inside(a,v)){int t=v*8+a;if(same(b[t],white))break;add(out,s,t);if(b[t]!='.'||z=='k'||z=='n')break;a+=d[0];v+=d[1];}}
        if(z=='k'&&s==(white?4:60)&&!check(white)){int k=white?1:4,q=white?2:8;char r=white?'R':'r';if((rights&k)!=0&&b[s+3]==r&&b[s+1]=='.'&&b[s+2]=='.'&&!attacked(s+1,!white)&&!attacked(s+2,!white))add(out,s,s+2);if((rights&q)!=0&&b[s-4]==r&&b[s-1]=='.'&&b[s-2]=='.'&&b[s-3]=='.'&&!attacked(s-1,!white)&&!attacked(s-2,!white))add(out,s,s-2);}
    }return out;}
    public List<String> legal(){List<String> out=new ArrayList<>();for(String m:pseudo()){Chess c=new Chess(this);c.apply(m);if(!c.check(white))out.add(m);}return out;}
    private static int rookRight(int s){switch(s){case 0:return 2;case 7:return 1;case 56:return 8;case 63:return 4;default:return 0;}}
    private void apply(String m){int a=square(m.substring(0,2)),t=square(m.substring(2,4));char p=b[a],cap=b[t],z=Character.toLowerCase(p);if(z=='p'&&t==ep&&cap=='.'&&a%8!=t%8)b[t+(white?-8:8)]='.';b[a]='.';b[t]=m.length()==5?(white?Character.toUpperCase(m.charAt(4)):m.charAt(4)):p;
        if(z=='k'){rights&=white?~3:~12;if(Math.abs(t-a)==2){int r=t>a?a+3:a-4, dest=t>a?a+1:a-1;b[dest]=b[r];b[r]='.';}}if(z=='r')rights&=~rookRight(a);if(Character.toLowerCase(cap)=='r')rights&=~rookRight(t);
        ep=z=='p'&&Math.abs(t-a)==16?(a+t)/2:-1;half=z=='p'||cap!='.'?0:half+1;if(!white)full++;white=!white;
    }
    public boolean play(String m){if(terminal()!=null||!legal().contains(m))return false;notation.add(san(m));int from=square(m.substring(0,2)),to=square(m.substring(2,4));char victim=b[to];if(victim=='.'&&Character.toLowerCase(b[from])=='p'&&from%8!=to%8)victim=white?'p':'P';if(victim!='.')captured.append(victim);apply(m);history.add(m);positions.add(positionKey());return true;}
    public String captured(){return captured.toString();}
    public List<String> notation(){return Collections.unmodifiableList(notation);}
    public String initial(){return initial;}
    public String san(String m){int a=square(m.substring(0,2)),t=square(m.substring(2,4));char p=Character.toUpperCase(b[a]);boolean capture=b[t]!='.'||p=='P'&&a%8!=t%8;String out="";if(p=='K'&&Math.abs(t-a)==2)out=t>a?"O-O":"O-O-O";else{if(p!='P'){out=""+p;boolean other=false,file=false,rank=false;for(String x:legal()){int f=square(x.substring(0,2));if(f!=a&&x.substring(2,4).equals(m.substring(2,4))&&b[f]==b[a]){other=true;file|=f%8==a%8;rank|=f/8==a/8;}}if(other)out+=!file?name(a).substring(0,1):!rank?name(a).substring(1):name(a);}else if(capture)out=name(a).substring(0,1);out+=(capture?"x":"")+name(t);if(m.length()==5)out+="="+Character.toUpperCase(m.charAt(4));}Chess n=new Chess(this);n.apply(m);return out+(n.check(n.white)?n.legal().isEmpty()?"#":"+":"");}
    public String moveText(){StringBuilder out=new StringBuilder();boolean w=initial.split(" ")[1].equals("w");int n=Integer.parseInt(initial.split(" ")[5]);for(int i=0;i<notation.size();i++){if(i>0)out.append(' ');if(w)out.append(n).append(". ");else if(i==0)out.append(n).append("... ");out.append(notation.get(i));if(!w)n++;w=!w;}return out.toString();}
    public Chess replay(int count){Chess c=new Chess(initial);for(int i=0;i<count;i++)if(!c.play(history.get(i)))throw new IllegalStateException();return c;}
    public boolean matingPossible(boolean side){int own=0,other=0,knights=0,bishops=0,color=-1;boolean same=true,onlyB=true;for(int i=0;i<64;i++){char p=b[i],l=Character.toLowerCase(p);if(p=='.'||l=='k')continue;if(Character.isUpperCase(p)==side){own++;if(l=='p'||l=='r'||l=='q')return true;if(l=='n')knights++;if(l=='b')bishops++;}else other++;if(l!='b')onlyB=false;else{int c=(i%8+i/8)%2;if(color!=-1&&color!=c)same=false;color=c;}}if(own==0||onlyB&&same)return false;if(own==1&&other==0)return false;return true;}
    public String fen(){StringBuilder s=new StringBuilder();for(int y=7;y>=0;y--){int n=0;for(int x=0;x<8;x++){char p=b[y*8+x];if(p=='.')n++;else{if(n>0)s.append(n);n=0;s.append(p);}}if(n>0)s.append(n);if(y>0)s.append('/');}s.append(white?" w ":" b ");String r=((rights&1)!=0?"K":"")+((rights&2)!=0?"Q":"")+((rights&4)!=0?"k":"")+((rights&8)!=0?"q":"");return s.append(r.isEmpty()?"-":r).append(' ').append(ep<0?"-":name(ep)).append(' ').append(half).append(' ').append(full).toString();}
    private String positionKey(){String[] f=fen().split(" ");boolean valid=false;if(ep>=0)for(String m:legal())if(square(m.substring(2,4))==ep&&Character.toLowerCase(b[square(m.substring(0,2))])=='p'&&b[ep]=='.'){valid=true;break;}return f[0]+" "+f[1]+" "+f[2]+" "+(valid?f[3]:"-");}
    private int repetitions(){return Collections.frequency(positions,positionKey());}
    public boolean claimable(){return half>=100||repetitions()>=3;}
    public String terminal(){if(legal().isEmpty())return check(white)?(white?"Black wins — checkmate":"White wins — checkmate"):"Draw — stalemate";int count=0, bishopColor=-1;boolean onlyB=true, sameColor=true;char last='.';for(int i=0;i<64;i++){char p=Character.toLowerCase(b[i]);if(p=='.'||p=='k')continue;count++;last=p;if(p!='b')onlyB=false;else{int color=(i%8+i/8)%2;if(bishopColor!=-1&&bishopColor!=color)sameColor=false;bishopColor=color;}}if(count==0||(count==1&&(last=='b'||last=='n'))||(onlyB&&sameColor))return "Draw — insufficient material";if(half>=150)return "Draw — 75-move rule";if(repetitions()>=5)return "Draw — fivefold repetition";return null;}
    public String hash(){try{byte[] v=MessageDigest.getInstance("SHA-256").digest((fen()+"\n"+String.join(" ",history)).getBytes(StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();for(byte x:v)s.append(String.format(Locale.ROOT,"%02x",x&255));return s.toString();}catch(Exception e){throw new IllegalStateException(e);}}
    public static Chess fromFen(String fen){if(fen==null||fen.length()>128)throw new IllegalArgumentException("FEN");String[] f=fen.trim().split(" ",-1);if(f.length!=6||!f[0].matches("[prnbqkPRNBQK1-8/]+")||f[0].split("/",-1).length!=8||!f[1].matches("[wb]")||!f[2].matches("-|K?Q?k?q?")||f[2].isEmpty()||!f[3].matches("-|[a-h][36]")||!f[4].matches("[0-9]{1,5}")||!f[5].matches("[1-9][0-9]{0,4}"))throw new IllegalArgumentException("FEN");Chess c=new Chess(String.join(" ",f));int wk=0,bk=0;for(int j=0;j<64;j++){char p=c.at(j);if(p=='K')wk++;if(p=='k')bk++;if((p=='P'||p=='p')&&(j<8||j>=56))throw new IllegalArgumentException("Pawn rank");}if(wk!=1||bk!=1||c.check(!c.white))throw new IllegalArgumentException("King position");if((c.rights&1)!=0&&(c.b[4]!='K'||c.b[7]!='R')||(c.rights&2)!=0&&(c.b[4]!='K'||c.b[0]!='R')||(c.rights&4)!=0&&(c.b[60]!='k'||c.b[63]!='r')||(c.rights&8)!=0&&(c.b[60]!='k'||c.b[56]!='r'))throw new IllegalArgumentException("Castling rights");if(c.ep>=0&&(c.ep/8!=(c.white?5:2)||c.b[c.ep]!='.'||c.b[c.ep+(c.white?-8:8)]!=(c.white?'p':'P')))throw new IllegalArgumentException("En passant");return c;}
    public int evaluation(){int score=0;for(int i=0;i<64;i++){char p=b[i];int index="pnbrq".indexOf(Character.toLowerCase(p));if(index>=0)score+=(Character.isUpperCase(p)?1:-1)*new int[]{100,320,330,500,900}[index];}return score;}
    public String bestMove(int depth){depth=Math.max(1,Math.min(3,depth));String best=null;int value=-1000000;for(String m:legal()){Chess c=new Chess(this);c.apply(m);int x=-search(c,depth-1,-1000000,-value);if(x>value){value=x;best=m;}}return best;}
    private static int search(Chess c,int depth,int alpha,int beta){List<String> moves=c.legal();if(moves.isEmpty())return c.check(c.white)?-100000-depth:0;if(depth==0)return (c.white?1:-1)*c.evaluation();for(String m:moves){Chess n=new Chess(c);n.apply(m);int x=-search(n,depth-1,-beta,-alpha);if(x>=beta)return x;alpha=Math.max(alpha,x);}return alpha;}
    public long perft(int depth){if(depth==0)return 1;long n=0;for(String m:legal()){Chess c=new Chess(this);c.apply(m);n+=c.perft(depth-1);}return n;}
}
