package tv.dost.media;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import java.lang.reflect.*;
import com.google.android.exoplayer2.*;

public final class Engine {
 public static void audio(Player p,com.google.android.exoplayer2.audio.AudioAttributes a,boolean f){Enginf.audio(p,a,f);}
 public static void analytics(Player p,com.google.android.exoplayer2.analytics.AnalyticsListener l){Enginf.analytics(p,l);}
 private static final WeakHashMap<Activity,java.lang.ref.WeakReference<Player>> active=new WeakHashMap<>();
 public static Player create(Context c,ExoPlayer.Builder b){
  Player p=Enginf.create(c,b);
  if(c instanceof Activity){
   Activity a=(Activity)c;
   if(!active.containsKey(a)){
    Window w=a.getWindow(); Window.Callback orig=w.getCallback();
    if(orig!=null)w.setCallback((Window.Callback)java.lang.reflect.Proxy.newProxyInstance(Engine.class.getClassLoader(),new Class[]{Window.Callback.class},(o,m,args)->{
     if(m.getName().equals("dispatchKeyEvent")){
      KeyEvent k=(KeyEvent)args[0];
      if(k.getKeyCode()==KeyEvent.KEYCODE_MENU || k.getKeyCode()==KeyEvent.KEYCODE_CAPTIONS){
       java.lang.ref.WeakReference<Player> ref=active.get(a); Player now=ref==null?null:ref.get();
       if(now!=null){
        if(k.getAction()==0&&k.getRepeatCount()==0)subtitles(a,now);
        return true;
       }
      }
     }
     try{return m.invoke(orig,args);}catch(InvocationTargetException e){throw e.getCause();}
    }));
   }
   active.put(a,new java.lang.ref.WeakReference<>(p));
  }
  return p;
 }
 static void note(Activity a,String msg){Toast.makeText(a,msg,Toast.LENGTH_LONG).show();}
 static Object field(Object o,String n)throws Exception{
  Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);
 }
 static Object media(Object core)throws Exception{
  return Class.forName("androidx.media3.common.Player").getMethod("getCurrentMediaItem").invoke(core);
 }
 static Uri source(Player p)throws Exception{
  try {
   Object current=media(field(p,"core"));
   if(current!=null)return (Uri)field(field(current,"localConfiguration"),"uri");
  } catch(Exception ignored){}
  Object item;
  try{item=field(p,"item");}catch(NoSuchFieldException e){item=Player.class.getMethod("getCurrentMediaItem").invoke(p);}
  return (Uri)field(field(item,"localConfiguration"),"uri");
 }
 public static boolean subtitles(Activity a,Player p){
  if(a.isFinishing()||a.isDestroyed()||p==null)return false;
  new AlertDialog.Builder(a).setTitle("Oynatıcı ve altyazı").setItems(new String[]{"Gömülü altyazılar","Altyazı indir · SRT / VTT","VLC · Dahili","IJK · Dahili","Harici oynatıcı seç"},(dialog,i)->{
   try{
    if(i==0){if(!Enginf.subtitles(a,p))note(a,"Gömülü altyazı bulunamadı.");return;}
    if(i==1){prompt(a,p);return;}
    Uri u=source(p);
    if(i==2||i==3){new Cinema(a,p,u,i==2).show();return;}
    if(i==4){
     if(!"https".equals(u.getScheme())&&!"http".equals(u.getScheme()))throw new IOException();
     new AlertDialog.Builder(a).setMessage("Yayın adresi, içerebileceği hesap bilgileriyle birlikte seçtiğiniz uygulamaya iletilecek. Yalnızca güvendiğiniz bir oynatıcı seçin.")
       .setPositiveButton("Oynatıcı seç",(d,j)->{
        try{
         Intent it=new Intent(Intent.ACTION_VIEW).setDataAndType(u,"video/*");
         if(it.resolveActivity(a.getPackageManager())==null){note(a,"Uyumlu video oynatıcı bulunamadı.");return;}
         a.startActivity(Intent.createChooser(it,"Video oynatıcı"));
        }catch(Exception e){note(a,"Oynatıcı açılamadı.");}
       }).setNegativeButton("İptal",null).show();
     return;
    }
   }catch(Exception|LinkageError e){note(a,"Oynatıcı için yayın adresi alınamadı.");}
  }).show();return true;
 }
 static void prompt(Activity a,Player p){
    EditText input=new EditText(a);input.setSingleLine();input.setHint("https://…/film.tr.srt");
    input.setInputType(17);
    new AlertDialog.Builder(a).setTitle("Altyazı bağlantısı").setView(input)
     .setPositiveButton("İndir ve göster",(d,j)->fetch(a,p,input.getText().toString().trim()))
     .setNegativeButton("İptal",null).show();
 }
 static void fetch(Activity a,Player p,String link){
  final Object token;
  try{token=media(field(p,"core"));if(token==null){note(a,"Yayın henüz hazır değil.");return;}}
  catch(Exception e){note(a,"Altyazı indirmek için Media3 oynatıcısını kullanın.");return;}
  note(a,"Altyazı indiriliyor…");
  new Thread(()->{
   try{
    URL url=new URL(link);
    if(!url.getProtocol().equals("https"))throw new IOException();
    HttpURLConnection c=(HttpURLConnection)url.openConnection();
    c.setConnectTimeout(8000);c.setReadTimeout(12000);
    ByteArrayOutputStream data=new ByteArrayOutputStream();
    try(InputStream in=c.getInputStream()){
     byte[] buf=new byte[8192];int n;
     while((n=in.read(buf))!=-1){if(data.size()+n>4000000)throw new IOException();data.write(buf,0,n);}
    }finally{c.disconnect();}
    String s=data.toString("UTF-8").replace("\ufeff","").trim();
    if(!s.contains("-->")||s.startsWith("<"))throw new IOException();
    boolean vtt=s.startsWith("WEBVTT");
    File file=File.createTempFile("sub-",vtt?".vtt":".srt",a.getCacheDir());
    try(FileOutputStream out=new FileOutputStream(file)){out.write(s.getBytes("UTF-8"));}
    a.runOnUiThread(()->{
     if(a.isFinishing()||a.isDestroyed())return;
     try{
      if(token!=media(field(p,"core")))throw new IOException();
      apply(p,Uri.fromFile(file),vtt?"text/vtt":"application/x-subrip");
      note(a,"Altyazı eklendi.");
     }catch(Exception e){note(a,"Altyazı eklenemedi. Media3 ile tekrar deneyin.");}
    });
   }catch(Exception e){a.runOnUiThread(()->note(a,"HTTPS adresini ve SRT/VTT biçimini kontrol edin."));}
  }).start();
 }
 static void apply(Player p,Uri uri,String mime)throws Exception{
  Object core=field(p,"core");
  Class<?> player=Class.forName("androidx.media3.common.Player");
  Class<?> item=Class.forName("androidx.media3.common.MediaItem");
  Object current=player.getMethod("getCurrentMediaItem").invoke(core);
  Object builder=item.getMethod("buildUpon").invoke(current);
  Class<?> sub=Class.forName("androidx.media3.common.MediaItem$SubtitleConfiguration$Builder");
  Object b=sub.getConstructor(Uri.class).newInstance(uri);
  sub.getMethod("setMimeType",String.class).invoke(b,mime);
  sub.getMethod("setSelectionFlags",int.class).invoke(b,1);
  sub.getMethod("setLabel",String.class).invoke(b,"DOST · İndirilen");
  builder.getClass().getMethod("setSubtitleConfigurations",List.class).invoke(builder,Collections.singletonList(sub.getMethod("build").invoke(b)));
  Object next=builder.getClass().getMethod("build").invoke(builder);
  Object pos=player.getMethod("getCurrentPosition").invoke(core);
  player.getMethod("setMediaItem",item,long.class).invoke(core,next,pos);
  player.getMethod("prepare").invoke(core);
 }
}

