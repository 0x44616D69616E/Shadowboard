import org.shadowboard.app.ConnectionState;
import static org.shadowboard.app.ConnectionState.*;

public class ConnectionTest {
    public static void main(String[] args){
        check(visible(false,false,false,OFFLINE,false,false,false,false),OFFLINE,0);
        check(visible(false,false,false,OFFLINE,false,false,true,true),SAM_READY,1);
        check(visible(false,false,false,OFFLINE,false,false,false,true),ROUTER_STARTING,1);
        check(visible(false,false,false,OFFLINE,true,false,true,true),EXTERNAL,1);
        for(ConnectionState phase:new ConnectionState[]{ROUTER_STARTING,SAM_CONNECTING,ROUTES,PEER_CONNECTING,AUTHENTICATING}){
            check(visible(true,false,false,phase,false,false,true,true),phase,1);if(!phase.loading)throw new AssertionError(phase);
        }
        check(visible(true,false,false,WAITING,false,false,true,true),WAITING,1);
        check(visible(true,true,false,CONNECTED,false,false,true,true),CONNECTED,2);
        check(visible(true,true,false,CONNECTED,false,true,false,false),ROUTER_ERROR,0);
        check(visible(true,false,true,FAILED,false,false,true,true),FAILED,0);
        check(visible(true,true,true,CONNECTED,false,false,true,true),CONNECTED,2);
        for(ConnectionState phase:new ConnectionState[]{WAITING,CONNECTED,FAILED,ENDED,SAM_READY,OFFLINE,EXTERNAL,ROUTER_ERROR})if(phase.loading)throw new AssertionError(phase);
        check(visible(true,false,true,ENDED,false,false,false,false),ENDED,0);
        if(canDisconnect(false,false,false,false)||!canDisconnect(false,false,false,true)||!canDisconnect(true,false,false,false)||!canDisconnect(true,true,true,false)||canDisconnect(true,false,true,false))throw new AssertionError("Disconnect availability");
        if(!toggleLabel(false,false,false,false,false).equals("Connect I2P")||!toggleLabel(false,false,false,true,false).equals("Disconnect I2P")||!toggleLabel(true,false,false,false,true).equals("Disconnect I2P")||!toggleLabel(false,false,false,false,true).equals("External I2P")||!toggleLabel(true,false,true,false,false).equals("Connect I2P"))throw new AssertionError("Network toggle label");
        check(visible(true,false,true,ENDED,false,false,false,true),ROUTER_STARTING,1);
        check(visible(true,false,true,ENDED,false,false,true,true),SAM_READY,1);
        check(idlePreparation(SAM_READY,WARMING,false),WARMING,1);
        check(idlePreparation(SAM_READY,PREPARED,false),PREPARED,2);
        check(idlePreparation(SAM_READY,PREPARE_FAILED,false),PREPARE_FAILED,0);
        check(idlePreparation(SAM_READY,PREPARED,true),ROUTER_ERROR,0);
        check(idlePreparation(SAM_READY,null,false),SAM_READY,1);
        for(ConnectionState phase:new ConnectionState[]{ROUTER_STARTING,SAM_CONNECTING,WARMING}){
            if(overlayPhase(true,false,false,false,phase,OFFLINE)!=phase||overlayPhase(false,false,false,false,phase,OFFLINE)!=null)throw new AssertionError("Manual overlay");
        }
        for(ConnectionState phase:new ConnectionState[]{PREPARED,PREPARE_FAILED,ROUTER_ERROR,OFFLINE,SAM_READY})if(overlayPhase(true,false,false,false,phase,OFFLINE)!=null)throw new AssertionError("Manual overlay terminal state");
        if(overlayPhase(true,true,false,true,WARMING,ENDED)!=WARMING||overlayPhase(false,true,false,false,WARMING,WARMING)!=WARMING||overlayPhase(false,true,false,false,WAITING,WAITING)!=null||overlayPhase(false,true,false,false,ROUTER_ERROR,WARMING)!=null||overlayPhase(false,true,true,false,CONNECTED,AUTHENTICATING)!=null)throw new AssertionError("Match overlay state");
        System.out.println("PASS: connection status, overlay stages and terminal states");
    }
    static void check(ConnectionState actual,ConnectionState expected,int color){if(actual!=expected||actual.color!=color)throw new AssertionError(actual+" != "+expected);}
}
