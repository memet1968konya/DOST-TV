package tv.dost.media;
import android.app.Activity;
import android.view.*;
import android.webkit.*;
import android.content.Intent;
import at.dizi.rehber.Ana;

public final class Menu {
 private final Activity host;
 private final WebView web;
 private final String[] targets={"live","movie","series","","change","account","reload","setting","","","exit"};
 private Menu(Activity a){
  host=a;
  web=new WebView(a);
  web.setBackgroundColor(0xff101216);
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true);
  s.setAllowContentAccess(false);
  s.setAllowFileAccess(false);
  s.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,String url){return true;}
   public void onPageFinished(WebView w,String u){
    w.requestFocus();
    w.evaluateJavascript("document.querySelector('#kartlar button') ? (document.querySelector('#kartlar button').focus(),true):false",v->{if(!"true".equals(v))remove();});
   }
  });
  web.addJavascriptInterface(this,"Echo");
  a.addContentView(web,new ViewGroup.LayoutParams(-1,-1));
  web.setFocusableInTouchMode(true);
  web.loadUrl("file:///android_asset/home.html");
 }
 void remove(){
  if(web.getParent() instanceof ViewGroup)((ViewGroup)web.getParent()).removeView(web);
  web.destroy();
 }
 public static void attach(Activity a){
  try{new Menu(a);}catch(RuntimeException e){android.util.Log.e("DOST","Menu",e);}
 }
 public static void remember(Activity a){
  String key=a.getClass().getSimpleName();
  String field=key.startsWith("Live")?"channel_name":key.startsWith("Movie")?"movie_name":"series_name";
  try{
   Object value=a.getClass().getField(field).get(a);
   if(!(value instanceof String)||((String)value).trim().isEmpty())return;
   String name=(String)value;
   android.content.SharedPreferences prefs=a.getSharedPreferences("dost_menu",0);
   org.json.JSONArray list=new org.json.JSONArray(prefs.getString("history","[]")), next=new org.json.JSONArray();
   next.put(name);
   for(int i=0;i<list.length()&&next.length()<30;i++)if(!name.equals(list.optString(i)))next.put(list.optString(i));
   prefs.edit().putString("history",next.toString()).apply();
  }catch(Exception ignored){}
 }
 org.json.JSONArray history(){
  try{return new org.json.JSONArray(host.getSharedPreferences("dost_menu",0).getString("history","[]"));}
  catch(Exception e){return new org.json.JSONArray();}
 }
 @JavascriptInterface public String last(){return history().optString(0,"");}
 void action(String name){
  try{View v=(View)host.getClass().getField("ly_"+name).get(host);((View.OnClickListener)host).onClick(v);}
  catch(Exception e){android.util.Log.e("DOST","Menu action",e);remove();}
 }
 public static void applySearch(Activity a){
  String query=a.getIntent().getStringExtra("dost_search");
  if(query==null)return;
  try{
   android.widget.EditText text=(android.widget.EditText)a.getClass().getField("et_search").get(a);
   text.post(()->{text.setText(query);text.setSelection(query.length());});
  }catch(Exception e){android.util.Log.w("DOST","Search",e);}
 }
 void search(String query){
  host.startActivity(new Intent().setClassName(host,"com.flextv.livestore.activities.SearchActivity").putExtra("dost_search",query));
 }
 interface Choice{void accept(int index);}
 void choices(String title,String[] names,Choice click){
  new android.app.AlertDialog.Builder(host).setTitle(title).setItems(names,(d,i)->click.accept(i)).show();
 }
 void saved(boolean fav){
  java.util.LinkedHashSet<String> names=new java.util.LinkedHashSet<>();
  String web=fav?"Web Dizi favorileri":"Web Dizi geçmişi";
  if(fav){
   try{
    Object p=host.getClass().getField("preferenceHelper").get(host);
    for(String method:new String[]{"LiveFavChannels","VodFavNames","SeriesFavNames"}){
     Object list=p.getClass().getMethod("getSharedPreference"+method).invoke(p);
     if(list instanceof java.util.List)for(Object x:(java.util.List<?>)list)if(x instanceof String)names.add((String)x);
    }
   }catch(Exception ignored){}
  }else{
   org.json.JSONArray list=history();for(int i=0;i<list.length();i++)names.add(list.optString(i));
  }
  names.add(web);String[] items=names.toArray(new String[0]);
  choices(fav?"Favoriler":"Son izlenenler",items,i->{if(items[i].equals(web))host.startActivity(new Intent(host,Ana.class).putExtra(fav?"fav":"son",true));else search(items[i]);});
 }
 @JavascriptInterface public void go(int id,String q){
  host.runOnUiThread(()->{
   if(host.isFinishing()||host.isDestroyed())return;
   switch(id){
    case 0:case 1:case 2:action(targets[id]);break;
    case 3:case 6:host.startActivity(new Intent(host,Ana.class).putExtra("yeni",id==6));break;
    case 4:case 5:saved(id==4);break;
    case 7:choices("DOST TV",new String[]{"Ayarlar","Listeler","Hesabım","Yenile","Çıkış"},i->action(new String[]{"setting","change","account","reload","exit"}[i]));break;
    case 8:if(!last().isEmpty())search(last());else saved(false);break;
    case 9:search(q);break;
    case 10:try{host.startActivity(new Intent("android.settings.VPN_SETTINGS"));}catch(Exception e){android.widget.Toast.makeText(host,"VPN ayarları bu cihazda kullanılamıyor",1).show();}break;
   }
  });
 }
}
