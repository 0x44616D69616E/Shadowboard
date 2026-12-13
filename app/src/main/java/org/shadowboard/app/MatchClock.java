package org.shadowboard.app;

public final class MatchClock {
    private final MatchConfig config;
    private long white,black,anchor;
    private boolean active,turn=true;
    public MatchClock(MatchConfig config){this.config=config;white=black=config.minutes*60000L;}
    public void start(long now){active=config.timed();anchor=now;}
    public long remaining(boolean side,long now){long value=stored(side);return Math.max(0,value-(active&&side==turn?Math.max(0,now-anchor):0));}
    public boolean expired(long now){return active&&remaining(turn,now)==0;}
    public boolean move(boolean side,long now){if(turn!=side)return false;if(config.timed()&&(!active||expired(now)))return false;long value=config.timed()?remaining(side,now)+config.increment*1000L:0;advance(side,value,now);return true;}
    public long stored(boolean side){return side?white:black;}
    public boolean peerMove(boolean side,long value,long now){long inc=config.increment*1000L;if(turn!=side)return false;if(config.timed()){if(!active||value<=inc||value>stored(side)+inc)return false;}else if(value!=0)return false;advance(side,value,now);return true;}
    private void advance(boolean side,long value,long now){if(side)white=value;else black=value;turn=!side;anchor=now;}
    public boolean peerFlag(boolean side){if(!active||turn!=side)return false;if(side)white=0;else black=0;active=false;return true;}
    public void stop(long now){white=remaining(true,now);black=remaining(false,now);active=false;}
}
