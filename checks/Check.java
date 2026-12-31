package tv.test;
import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;
import android.view.*;
public class Check extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);scene=b.getString("scene");external="External".equals(scene);if(external)scene="SeriesPlayerActivity";start();}
 Object player;
 String scene;
 boolean external;
 void set(Object o,String name,String value)throws Exception{o.getClass().getMethod("set"+name,String.class).invoke(o,value);}
 void seed(){
  try{
   Context c=getTargetContext(); String base="com.flextv.livestore.";
   Object pref=cls(base+"helper.PreferenceHelper").getConstructor(Context.class).newInstance(c);
   set(pref,"SharedPreferenceServerUrl","http://127.0.0.1:8888/");
   set(pref,"SharedPreferenceUsername","demo");set(pref,"SharedPreferencePassword","demo");
   Class<?> infoType=cls(base+"models.AppInfoModel");
   Object info=infoType.getConstructor().newInstance();
   for(java.lang.reflect.Field field:infoType.getDeclaredFields()){
    if(java.lang.reflect.Modifier.isStatic(field.getModifiers())||field.getType()!=String.class)continue;
    field.setAccessible(true);field.set(info,"1");
   }
   pref.getClass().getMethod("setSharedPreferenceAppInfo",infoType).invoke(pref,info);
   set(pref,"SharedPreferenceDeviceType","TV");
   if(scene.equals("SeriesPlayerActivity")){
    pref.getClass().getMethod("setSharedPreferenceISM3U",boolean.class).invoke(pref,false);
    Object ep=cls(base+"models.EpisodeModel").getConstructor().newInstance();
    set(ep,"Id","1");set(ep,"Title","Episode");set(ep,"Series_name","Test1");set(ep,"Episode_num","1");set(ep,"Container_extension","mkv");set(ep,"Stream_icon","");
    ep.getClass().getMethod("setSeason",int.class).invoke(ep,1);
    pref.getClass().getMethod("setSharedPreferenceEpisodeModels",java.util.List.class).invoke(pref,java.util.Collections.singletonList(ep));
   }
   Object category=cls(base+"models.CategoryModel").getConstructor(String.class,String.class).newInstance("1","Demo");
   pref.getClass().getMethod("setSharedPreferenceLiveCategory",java.util.List.class).invoke(pref,java.util.Collections.singletonList(category));
   Class<?> controller=cls(base+"helper.RealmController");
   Object db=controller.getField("realm").get(controller.getMethod("with").invoke(null));
   db.getClass().getMethod("beginTransaction").invoke(db);
   db.getClass().getMethod("deleteAll").invoke(db);
   for(String n:new String[]{"EPGChannel","MovieModel","SeriesModel"}){
    Object m=cls(base+"models."+n).getConstructor().newInstance();
    set(m,"Name","Test1");set(m,"Category_id","1");set(m,"Category_name","Demo");set(m,"Stream_icon","");
    if(n.equals("SeriesModel"))set(m,"Series_id","1");
    else{set(m,"Stream_id","1");set(m,"Url","http://127.0.0.1:8888/live/demo/demo/1.ts");set(m,"Added","1700000000");
     if(n.equals("MovieModel")){set(m,"Url","http://127.0.0.1:8888/movie/demo/demo/1.mkv");set(m,"Extension","mkv");set(m,"Stream_type","movie");}
     else{set(m,"Num","1");set(m,"Stream_type","live");set(m,"Id","1");set(m,"Tv_archive","0");set(m,"Tv_archive_duration","0");}
    }
    db.getClass().getMethod("insert",cls("io.realm.RealmModel")).invoke(db,m);
   }
   db.getClass().getMethod("commitTransaction").invoke(db);
   Log.i("PROBE","seeded "+scene);
  }catch(Throwable t){Log.e("PROBE","seed failed",t);}
 }
 volatile Activity active;
 public void callActivityOnResume(Activity a){super.callActivityOnResume(a);active=a;Log.i("PROBE","resume "+a);}
 void sceneTest(){
  runOnMainSync(this::seed);
  try{
   Intent intent=new Intent().setClassName(getTargetContext(),"com.flextv.livestore.activities."+scene).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   intent.putExtra("name","Test1").putExtra("series_name","Test1").putExtra("series_id","1").putExtra("stream_id","1").putExtra("image_url","").putExtra("tmdb_id","").putExtra("description","");
   intent.putExtra("position",0);
   Activity a=startActivitySync(intent);
   Log.i("PROBE","opened "+a);
   if(scene.equals("HomeActivity")){
    SystemClock.sleep(3500);
    runOnMainSync(()->Log.i("PROBE","focus "+a.getCurrentFocus()));
    sendKeyDownUpSync(KeyEvent.KEYCODE_DPAD_CENTER);
   }
   if(scene.equals("MoviePlayerActivity")||scene.equals("SeriesPlayerActivity")){
    if(external){
     SystemClock.sleep(1200);
     runOnMainSync(()->{
      try{
       String prefix="com.google.android.exoplayer2.";
       Object p=a.getClass().getField("player").get(a);
       Class<?> api=cls(prefix+"Player"),mb=cls(prefix+"MediaItem$Builder"),sb=cls(prefix+"MediaItem$SubtitleConfiguration$Builder");
       Object sub=sb.getConstructor(android.net.Uri.class).newInstance(android.net.Uri.parse("http://127.0.0.1:8888/caption.srt"));
       sb.getMethod("setMimeType",String.class).invoke(sub,"application/x-subrip");
       sb.getMethod("setLanguage",String.class).invoke(sub,"tr");
       Object media=mb.getConstructor().newInstance();
       mb.getMethod("setUri",String.class).invoke(media,"http://127.0.0.1:8888/test.ts");
       mb.getMethod("setSubtitleConfigurations",java.util.List.class).invoke(media,java.util.Collections.singletonList(sb.getMethod("build").invoke(sub)));
       api.getMethod("setMediaItem",cls(prefix+"MediaItem")).invoke(p,mb.getMethod("build").invoke(media));
       api.getMethod("prepare").invoke(p);api.getMethod("play").invoke(p);
      }catch(Exception e){Log.e("PROBE","sidecar error",e);}
     });
    }
    SystemClock.sleep(4000);
    for(boolean on:new boolean[]{true,false}){
     runOnMainSync(()->{
      try{java.lang.reflect.Method method=a.getClass().getDeclaredMethod("getSubtitleTrackFromVideo");
       method.setAccessible(true);method.invoke(a);}
      catch(Exception e){Log.e("PROBE","menu",e);}
     });
     SystemClock.sleep(700);
     sendKeyDownUpSync(on?KeyEvent.KEYCODE_DPAD_DOWN:KeyEvent.KEYCODE_DPAD_UP);
     sendKeyDownUpSync(KeyEvent.KEYCODE_DPAD_CENTER);
     SystemClock.sleep(2100);
     runOnMainSync(()->{
      try{Object p=a.getClass().getField("player").get(a);
       Object g=cls("com.google.android.exoplayer2.Player").getMethod("getCurrentCues").invoke(p);
       java.util.List<?> cues=(java.util.List<?>)g.getClass().getField("cues").get(g);
       Log.i("PROBE","cue count "+cues.size());
       if(on&&!cues.isEmpty())Log.i("PROBE","CUE ON "+cues.get(0).getClass().getField("text").get(cues.get(0)));
       if(!on&&cues.isEmpty())Log.i("PROBE","CUE OFF OK");
      }catch(Exception e){Log.e("PROBE","cues",e);}
     });
    }
   }
   for(int i=0;i<2;i++){
    SystemClock.sleep(4500);
    runOnMainSync(()->{
     try{Object p=active.getClass().getField("player").get(active);Class<?> api=cls("com.google.android.exoplayer2.Player");
      Log.i("PROBE","player "+p+" position "+api.getMethod("getCurrentPosition").invoke(p)+" state "+api.getMethod("getPlaybackState").invoke(p));}
     catch(Throwable t){Log.i("PROBE","screen="+a.getClass()+" focus="+a.hasWindowFocus()+" "+t);}
    });
   }
  }catch(Throwable t){Log.e("PROBE","scene failure",t);}
  finish(0,new Bundle());
 }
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
  if(scene!=null){sceneTest();return;}
  runOnMainSync(this::test);
  SystemClock.sleep(9000);
  runOnMainSync(()->{
   try{for(String m:new String[]{"getPlaybackState","getCurrentPosition","getPlayerError"})Log.i("PROBE",m+" "+api.getMethod(m).invoke(player));api.getMethod("release").invoke(player);}
   catch(Throwable t){Log.e("PROBE","position",t);}
  });
  finish(0,new Bundle());
 }
}
