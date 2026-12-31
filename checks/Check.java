package tv.test;
import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;
import android.view.*;
public class Check extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 Object player;
 Class<?> api;
 private Class<?> cls(String s)throws Exception{return getTargetContext().getClassLoader().loadClass(s);}
 private void test(){
  try{
   Context c=getTargetContext();
   for(String n:new String[]{"LiveActivity","LiveChannelActivity","MoviePlayerActivity","SeriesPlayerActivity","SeasonActivity"}){
    try{Class<?> k=cls("com.flextv.livestore.activities."+n);k.getDeclaredMethods();k.getConstructor().newInstance();Log.i("PROBE",n+" loaded");}
    catch(Throwable t){Log.e("PROBE","Activity "+n,t);}
   }
   String e="com.google.android.exoplayer2.";
   api=cls(e+"Player");
   Class<?> builder=cls(e+"ExoPlayer$Builder");
   Object b=builder.getConstructor(Context.class).newInstance(c);
   player=cls("tv.dost.media.Engine").getMethod("create",Context.class,builder).invoke(null,c,b);
   Log.i("PROBE","engine "+player.getClass());
   Class<?> view=cls(e+"ui.StyledPlayerView");
   Object ui=view.getConstructor(Context.class).newInstance(c);
   Class<?> tp=cls(e+"trackselection.TrackSelectionParameters");
   api.getMethod("setTrackSelectionParameters",tp).invoke(player,tp.getField("DEFAULT_WITHOUT_CONTEXT").get(null));
   api.getMethod("setPlayWhenReady",boolean.class).invoke(player,true);
   view.getMethod("setPlayer",api).invoke(ui,player);
   Class<?> m=cls(e+"MediaItem");
   Object item=m.getMethod("fromUri",String.class).invoke(null,"http://127.0.0.1:8888/live/demo/demo/1.ts");
   api.getMethod("setMediaItem",m).invoke(player,item);
   api.getMethod("prepare").invoke(player);
   api.getMethod("play").invoke(player);
   Log.i("PROBE","prepared");
  }catch(Throwable t){Log.e("PROBE","init",t);}
 }
 public void onStart(){
  runOnMainSync(this::test);
  SystemClock.sleep(9000);
  runOnMainSync(()->{
   try{for(String m:new String[]{"getPlaybackState","getCurrentPosition","getPlayerError"})Log.i("PROBE",m+" "+api.getMethod(m).invoke(player));api.getMethod("release").invoke(player);}
   catch(Throwable t){Log.e("PROBE","position",t);}
  });
  finish(0,new Bundle());
 }
}
