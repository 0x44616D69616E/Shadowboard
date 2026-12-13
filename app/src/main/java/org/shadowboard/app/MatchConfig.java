package org.shadowboard.app;

public final class MatchConfig {
    public final int minutes,increment;
    public final boolean hostWhite;
    public MatchConfig(int minutes,int increment,boolean hostWhite){if(minutes<0||minutes>180||increment<0||increment>60||minutes==0&&increment!=0)throw new IllegalArgumentException("Time control");this.minutes=minutes;this.increment=increment;this.hostWhite=hostWhite;}
    public boolean timed(){return minutes>0;}
    public String label(){return timed()?minutes+"+"+increment:"Untimed";}
    public String wire(){return minutes+" "+increment+" "+(hostWhite?"W":"B");}
    public MatchConfig swap(){return new MatchConfig(minutes,increment,!hostWhite);}
}
