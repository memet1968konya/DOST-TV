package tv.dost.media;
import android.app.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import com.google.android.exoplayer2.Player;
import org.videolan.libvlc.*;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

final class Cinema extends android.app.Dialog implements SurfaceHolder.Callback {
 final Activity host;
 final Uri url;
 final boolean useVlc;
 final SurfaceView screen;
 final Object core;
 final Class<?> api;
 LibVLC lib;
 MediaPlayer vlc;
 IjkMediaPlayer ijk;
 boolean ready,closed,resume;
 long start,last;
 Cinema(Activity a,Player p,Uri u,boolean v)throws Exception{
  super(a,android.R.style.Theme_Black_NoTitleBar_Fullscreen);
  host=a;url=u;useVlc=v;
  core=Engine.field(p,"core");api=Class.forName("androidx.media3.common.Player");
  resume=(Boolean)api.getMethod("getPlayWhenReady").invoke(core);
  if((Boolean)api.getMethod("isCurrentMediaItemSeekable").invoke(core))
   start=(Long)api.getMethod("getCurrentPosition").invoke(core);
  screen=new SurfaceView(a);
  screen.getHolder().addCallback(this);
  setContentView(screen);
  screen.setOnClickListener(vw->toggle());
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 }
 public void surfaceCreated(SurfaceHolder h){
  if(closed)return;
  try{
   api.getMethod("pause").invoke(core);
   if(useVlc){
    lib=new LibVLC(host.getApplicationContext(),new java.util.ArrayList<>(java.util.Arrays.asList("--network-caching=1200","--no-video-title-show")));
    vlc=new MediaPlayer(lib);
    vlc.getVLCVout().setVideoView(screen);
    vlc.getVLCVout().attachViews();
    vlc.setEventListener(ev->{
     if(closed)return;
     if(ev.type==MediaPlayer.Event.Playing&&!ready){ready=true;if(start>0&&vlc.isSeekable())vlc.setTime(start);}
     if(ev.type==MediaPlayer.Event.EncounteredError)fail();
     if(ev.type==MediaPlayer.Event.EndReached){resume=false;dismiss();}
    });
    Media m=new Media(lib,url);
    m.setHWDecoderEnabled(true,false);
    vlc.setMedia(m);m.release();vlc.play();
   }else{
    ijk=new IjkMediaPlayer();
    ijk.setDisplay(h);
    ijk.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER,"framedrop",1);
    ijk.setOnPreparedListener(mp->{if(!closed){ready=true;if(start>0&&mp.getDuration()>0)mp.seekTo(start);mp.start();}});
    ijk.setOnErrorListener((mp,w,e)->{fail();return true;});
    ijk.setOnCompletionListener(mp->{resume=false;dismiss();});
    ijk.setDataSource(url.toString());ijk.prepareAsync();
   }
   Engine.note(host,(useVlc?"VLC":"IJK")+" · OK  ⏯     ◀ 5 sn ▶     Geri · Media3");
  }catch(Exception|LinkageError e){fail();}
 }
 void fail(){if(!closed){Engine.note(host,"Bu yayın açılamadı. Media3'e dönülüyor.");dismiss();}}
 public void surfaceChanged(SurfaceHolder h,int f,int w,int height){if(vlc!=null)vlc.getVLCVout().setWindowSize(w,height);}
 public void surfaceDestroyed(SurfaceHolder h){if(!closed)dismiss();}
 void toggle(){
  if(!ready||closed)return;
  if(useVlc){if(vlc.isPlaying())vlc.pause();else vlc.play();}
  else if(ijk.isPlaying())ijk.pause();else ijk.start();
 }
 long position(){return useVlc?vlc.getTime():ijk.getCurrentPosition();}
 public boolean onKeyDown(int k,KeyEvent e){
  if(k==23||k==66||k==85){if(e.getRepeatCount()==0)toggle();return true;}
  if(k==21||k==22||k==89||k==90){
   if(ready&&!closed&&(e.getRepeatCount()==0||e.getEventTime()-last>=500)){
    last=e.getEventTime();
    long t=Math.max(0,position()+((k==21||k==89)?-5000:5000));
    if(useVlc){if(vlc.isSeekable())vlc.setTime(t);}else if(ijk.getDuration()>0)ijk.seekTo(t);
   }return true;
  }
  return super.onKeyDown(k,e);
 }
 protected void onStop(){
  closed=true;
  long pos=-1;
  try{if(ready)pos=position();}catch(Exception ignored){}
  if(vlc!=null){vlc.setEventListener(null);vlc.getVLCVout().detachViews();vlc.release();vlc=null;}
  if(lib!=null){lib.release();lib=null;}
  if(ijk!=null){ijk.release();ijk=null;}
  if(!host.isFinishing()&&!host.isDestroyed())try{
   if(pos>=0&&(Boolean)api.getMethod("isCurrentMediaItemSeekable").invoke(core))api.getMethod("seekTo",long.class).invoke(core,pos);
   if(resume)api.getMethod("play").invoke(core);
  }catch(Exception ignored){}
  super.onStop();
 }
}
