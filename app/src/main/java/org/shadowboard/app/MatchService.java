package org.shadowboard.app;
import android.app.*;
import android.content.*;
import android.os.*;

/** User-started foreground ownership of the current match transport. */
public final class MatchService extends Service {
    private static final String CHANNEL="shadowboard_match", STOP="org.shadowboard.app.STOP_MATCH";
    private static PreparedSession transport;private static long ticket;private long owned;
    static synchronized void launch(Context c,PreparedSession session){if(transport!=null&&transport!=session)transport.close();transport=session;long id=++ticket;try{c.startForegroundService(new Intent(c,MatchService.class).putExtra("ticket",id));}catch(RuntimeException e){transport=null;session.close();throw e;}}
    static synchronized void release(PreparedSession session){if(session!=null&&transport==session){transport.close();transport=null;}}
    static synchronized boolean owns(PreparedSession session){return session!=null&&session==transport;}
    private static synchronized long activeTicket(){return ticket;}
    private static synchronized boolean hasTransport(){return transport!=null;}
    private static synchronized void closeOwned(long id){if(id==ticket&&transport!=null){transport.close();transport=null;}}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null&&STOP.equals(i.getAction())){closeOwned(i.getLongExtra("ticket",-1));return START_NOT_STICKY;}
        owned=i==null?-1:i.getLongExtra("ticket",-1);
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Private chess match",NotificationManager.IMPORTANCE_LOW));startForeground(203,notification());
        handler.removeCallbacks(poll);handler.post(poll);return START_NOT_STICKY;
    }
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable poll=new Runnable(){public void run(){if(owned!=activeTicket()||!hasTransport()){stopSelf();return;}handler.postDelayed(this,500);}};
    private Notification notification(){int f=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;PendingIntent open=PendingIntent.getActivity(this,203,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),f);PendingIntent stop=PendingIntent.getService(this,203,new Intent(this,MatchService.class).setAction(STOP).putExtra("ticket",owned),f);return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_upload).setContentTitle("Shadowboard · private match").setContentText("Invitation or match connection active").setVisibility(Notification.VISIBILITY_SECRET).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Disconnect",stop).build()).build();}
    @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);closeOwned(owned);stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
