package org.shadowboard.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.view.WindowManager;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.Collections;

@SuppressWarnings("deprecation")
public final class ScanActivity extends Activity implements SurfaceHolder.Callback {
    private Camera camera;
    private SurfaceView surface;
    private TextView message;
    private boolean visible, surfaceReady, completed;
    private long lastScan;
    private final MultiFormatReader reader=new MultiFormatReader();
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff050805);root.setPadding(16,16,16,16);root.setOnApplyWindowInsetsListener((v,i)->{if(android.os.Build.VERSION.SDK_INT>=35){android.graphics.Insets x=i.getInsets(android.view.WindowInsets.Type.systemBars());v.setPadding(16+x.left,16+x.top,16+x.right,16+x.bottom);}return i;});message=new TextView(this);message.setTextColor(0xffc5ffcc);message.setTextSize(18);message.setText("Point the camera at a Shadowboard invitation QR code.");root.addView(message);surface=new SurfaceView(this);surface.getHolder().addCallback(this);root.addView(surface,new LinearLayout.LayoutParams(-1,0,1));Button cancel=new Button(this);cancel.setText("Cancel");cancel.setAllCaps(false);cancel.setOnClickListener(v->finish());root.addView(cancel);setContentView(root);reader.setHints(Collections.singletonMap(DecodeHintType.POSSIBLE_FORMATS,Collections.singletonList(BarcodeFormat.QR_CODE)));if(checkSelfPermission(android.Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.CAMERA},1);}
    @Override protected void onResume(){super.onResume();visible=true;open();}
    @Override protected void onPause(){visible=false;release();super.onPause();}
    @Override public void onRequestPermissionsResult(int request,String[] names,int[] results){super.onRequestPermissionsResult(request,names,results);if(request==1){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)open();else message.setText("Camera permission denied. Use Paste invitation instead.");}}
    @Override public void surfaceCreated(SurfaceHolder h){surfaceReady=true;open();}
    @Override public void surfaceChanged(SurfaceHolder h,int f,int w,int y){surfaceReady=true;open();}
    @Override public void surfaceDestroyed(SurfaceHolder h){surfaceReady=false;release();}
    private void open(){if(!visible||!surfaceReady||completed||camera!=null||checkSelfPermission(android.Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)return;try{camera=Camera.open();Camera.Parameters p=camera.getParameters();p.setPreviewFormat(android.graphics.ImageFormat.NV21);if(p.getSupportedFocusModes()!=null&&p.getSupportedFocusModes().contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE))p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);camera.setParameters(p);camera.setDisplayOrientation(90);camera.setPreviewDisplay(surface.getHolder());camera.setPreviewCallback(this::scan);camera.startPreview();}catch(Exception e){release();message.setText("Camera unavailable. Use Paste invitation instead.");}}
    private void scan(byte[] data,Camera source){if(completed||data==null||android.os.SystemClock.elapsedRealtime()-lastScan<250)return;lastScan=android.os.SystemClock.elapsedRealtime();try{Camera.Size size=source.getParameters().getPreviewSize();int w=size.width,h=size.height;if(data.length<w*h)return;PlanarYUVLuminanceSource lum=new PlanarYUVLuminanceSource(data,w,h,0,0,w,h,false);String value=reader.decodeWithState(new BinaryBitmap(new HybridBinarizer(lum))).getText();try{Protocol.parse(value);}catch(java.io.IOException e){message.setText(e.getMessage()==null?"Not a valid Shadowboard invitation.":e.getMessage());return;}completed=true;setResult(RESULT_OK,new Intent().putExtra("invite",value));finish();}catch(ReaderException ignored){}catch(RuntimeException ignored){}finally{reader.reset();}}
    private void release(){Camera c=camera;camera=null;if(c!=null){try{c.setPreviewCallback(null);c.stopPreview();}catch(RuntimeException ignored){}try{c.release();}catch(RuntimeException ignored){}}}
}
