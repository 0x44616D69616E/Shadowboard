package org.shadowboard.app;

public enum ConnectionState {
    OFFLINE(0,false,"OFFLINE",""),
    ROUTER_ERROR(0,false,"ROUTER ERROR",""),
    ROUTER_STARTING(1,true,"STARTING I2P","Starting the private network…"),
    SAM_CONNECTING(1,true,"CONNECTING TO ROUTER","Connecting to the local I2P router…"),
    ROUTES(1,true,"CREATING SESSION","Creating a private I2P session…"),
    WARMING(1,true,"BUILDING TUNNELS","Preparing a private I2P session…"),
    PREPARED(2,false,"READY / SESSION PREPARED",""),
    PREPARE_FAILED(0,false,"SESSION PREPARATION FAILED",""),
    WAITING(1,false,"WAITING FOR OPPONENT",""),
    LOOKUP(1,true,"CHECKING INVITATION","Looking up the private destination…"),
    RETRY(1,false,"HOST NOT REACHED",""),
    PEER_CONNECTING(1,true,"CONNECTING TO OPPONENT","Resolving and connecting to your opponent…"),
    AUTHENTICATING(1,true,"AUTHENTICATING","Authenticating the private invitation…"),
    CONNECTED(2,false,"PEER CONNECTED",""),
    FAILED(0,false,"CONNECTION FAILED",""),
    ENDED(0,false,"SESSION ENDED",""),
    SAM_READY(1,false,"ROUTER READY / NO PEER",""),
    EXTERNAL(1,false,"EXTERNAL ROUTER / UNVERIFIED","");

    public final int color;
    public final boolean loading;
    public final String label,message;
    ConnectionState(int color,boolean loading,String label,String message){this.color=color;this.loading=loading;this.label=label;this.message=message;}
    public static ConnectionState idlePreparation(ConnectionState fallback,ConnectionState preparation,boolean routerError){
        if(routerError)return ROUTER_ERROR;
        return preparation==null||preparation==OFFLINE?fallback:preparation;
    }
    public static ConnectionState overlayPhase(boolean manual,boolean remote,boolean ready,boolean finished,ConnectionState visible,ConnectionState matchStage){
        if(manual)return visible.loading?visible:null;
        if(remote&&!ready&&!finished&&visible.loading&&matchStage.loading)return matchStage;
        return null;
    }
    public static boolean canDisconnect(boolean remote,boolean ready,boolean finished,boolean embeddedActive){return remote&&(!finished||ready)||embeddedActive;}
    public static String toggleLabel(boolean remote,boolean ready,boolean finished,boolean embeddedActive,boolean external){return canDisconnect(remote,ready,finished,embeddedActive)?"Disconnect I2P":external?"External I2P":"Connect I2P";}
    public static ConnectionState visible(boolean remote,boolean ready,boolean finished,ConnectionState phase,boolean external,boolean routerError,boolean samReady,boolean starting){
        if(remote&&!(finished&&!ready&&phase==ENDED&&!external&&starting)){if(!external&&routerError)return ROUTER_ERROR;if(ready)return CONNECTED;if(finished)return phase==FAILED?FAILED:ENDED;return phase;}
        if(external)return EXTERNAL;if(routerError)return ROUTER_ERROR;if(samReady)return SAM_READY;if(starting)return ROUTER_STARTING;return OFFLINE;
    }
}
