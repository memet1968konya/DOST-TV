package tv.dost.local;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;
import javax.net.ssl.HttpsURLConnection;
public final class Pair {
 static final String BASE="https://dost-tv-liste.robustmole2050.chatgpt.site/tv/";
 static final Map<Activity,Pair> active=new WeakHashMap<>();
 final Activity a;
 volatile boolean stopped;
 final LinearLayout box;
 final TextView code,info;
 final Button manage;
 final Handler h=new Handler(Looper.getMainLooper());
 Pair(Activity a){
  this.a=a;
  box=new LinearLayout(a);box.setOrientation(1);box.setGravity(Gravity.CENTER);
  box.setBackgroundColor(Color.rgb(13,27,45));
  int w=a.getResources().getDisplayMetrics().widthPixels;
  int p=w/90;box.setPadding(p,p,p,p);
  label("DOST TV",.017f,0xff51e2c7);
  label("\nListe eşleştirme kodu",.013f,Color.WHITE);
  code=label("…",.022f,0xffffdd82);
  info=label("Bağlanıyor…",.012f,0xffbfd2df);
  label("\nKodu yalnızca listeyi gönderecek kişiye verin.",.0115f,0xffbfd2df);
  manage=new Button(a);manage.setText("Yerel listeler");manage.setTextSize(0,w*.0115f);
  manage.setVisibility(Lists.names().isEmpty()?View.GONE:View.VISIBLE);
  manage.setOnClickListener(v->{
    Map<String,String> m=Lists.names();String[] keys=m.keySet().toArray(new String[0]),labels=m.values().toArray(new String[0]);
    new AlertDialog.Builder(a).setTitle("Kaldırılacak listeyi seçin").setItems(labels,(d,i)->
      new AlertDialog.Builder(a).setMessage(labels[i]+" bu TV’den kaldırılsın mı?")
        .setNegativeButton("İptal",null).setPositiveButton("Kaldır",(x,y)->change(null,null,keys[i])).show())
      .setNegativeButton("Geri",null).show();
  });
  box.addView(manage);
  a.addContentView(box,new FrameLayout.LayoutParams((int)(w*.30),-1,Gravity.RIGHT));
 }
 TextView label(String t,float r,int color){
  TextView v=new TextView(a); v.setGravity(Gravity.CENTER);v.setTextColor(color);v.setText(t);v.setTextSize(0,a.getResources().getDisplayMetrics().widthPixels*r);box.addView(v);return v;
 }
 public static void start(Activity a){
  if(active.containsKey(a))return;
  Lists.init(a);
  for(String id:new String[]{"notiTitle","notiContent"}){
   View message=a.findViewById(a.getResources().getIdentifier(id,"id",a.getPackageName()));
   if(message!=null){message.setAlpha(0f);message.setVisibility(View.GONE);}
  }
  Pair x=new Pair(a);active.put(a,x);Dost.updates(a);x.run();
 }
 public static void stop(Activity a){
  Pair x=active.remove(a);if(x==null)return;x.stopped=true;x.h.removeCallbacksAndMessages(null);
  if(x.box.getParent() instanceof ViewGroup)((ViewGroup)x.box.getParent()).removeView(x.box);
 }
 static JSONObject send(String route,JSONObject d)throws Exception{
  HttpsURLConnection c=(HttpsURLConnection)new URL(BASE+route).openConnection();
  try{
   c.setConnectTimeout(9000);c.setReadTimeout(12000);c.setInstanceFollowRedirects(false);
   c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
   c.setRequestProperty("User-Agent","DOST-TV/4.2 (Android TV)");
   try(OutputStream o=c.getOutputStream()){o.write(d.toString().getBytes("UTF-8"));}
   if(c.getResponseCode()!=200)throw new IOException();
   try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
    String line=r.readLine();return new JSONObject(line);
   }
  }finally{c.disconnect();}
 }
 void post(Runnable action){h.post(()->{if(!stopped&&!a.isFinishing()&&!a.isDestroyed())action.run();});}
 void run(){
  new Thread(()->{
   try{
    JSONObject session=send("new",new JSONObject());
    String id=session.getString("code");
    post(()->{code.setText(id.substring(0,5)+" "+id.substring(5));info.setText("10 dakika geçerli");});
    long end=SystemClock.elapsedRealtime()+590000;
    while(!stopped&&SystemClock.elapsedRealtime()<end){
     Thread.sleep(7000);if(stopped)return;
     JSONObject res=send("check",session);
     if(res.optBoolean("waiting"))continue;
     String name=res.getString("name"),url=res.getString("url");
     URL link=new URL(url);
     if(!"http".equals(link.getProtocol())&&!"https".equals(link.getProtocol()))throw new IOException();
     post(()->{
      code.setText("✓"); info.setText("Onay bekleniyor");
      new AlertDialog.Builder(a).setTitle("Liste eklensin mi?").setMessage(name+"\n"+link.getHost()+("http".equals(link.getProtocol())?"\nHTTP bağlantısı şifrelenmez.":""))
       .setPositiveButton("Ekle",(d,i)->change(name,url,null)).setNegativeButton("Reddet",(d,i)->info.setText("Liste reddedildi"))
       .setCancelable(false).show();
     });
     try{send("close",session);}catch(Exception ignored){}
     return;
    }
    post(()->{code.setText("…");run();});
   }catch(Exception e){post(()->{code.setText("—");info.setText("Bağlantı kurulamadı.\nTekrar deneniyor…");h.postDelayed(()->{if(!stopped)run();},20000);});}
  }).start();
 }
 Object field(String f)throws Exception{return a.getClass().getField(f).get(a);}
 @SuppressWarnings("unchecked")
 void change(String name,String url,String remove){
  try{
   Object model=field("appInfoModel"),prefs=field("preferenceHelper"),adapter=field("portalAdapter");
   if(model==null)model=prefs.getClass().getMethod("getSharedPreferenceAppInfo").invoke(prefs);
   if(remove==null&&!Lists.remember(null,name,url))throw new IOException();
   List<Object> list=remove==null?Lists.merge(model):Lists.forget(remove,model);
   prefs.getClass().getMethod("setSharedPreferenceAppInfo",model.getClass()).invoke(prefs,model);
   a.getClass().getField("urlModelList").set(a,list);
   adapter.getClass().getMethod("setData",List.class).invoke(adapter,list);
   manage.setVisibility(Lists.names().isEmpty()?View.GONE:View.VISIBLE);
   if(remove==null)info.setText("Liste eklendi");
   Toast.makeText(a,remove==null?"Liste eklendi":"Liste kaldırıldı",Toast.LENGTH_LONG).show();
  }catch(Exception e){info.setText("Kaydedilemedi. Liste ekranını yeniden açın.");}
 }
}
