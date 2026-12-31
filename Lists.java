package tv.dost.local;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;

public final class Lists {
 private static SharedPreferences db;
 private static final String TYPE="com.flextv.livestore.models.AppInfoModel$UrlModel";
 private static final String ORDER="order";
 private static String value(Object row,String key) throws Exception {
   Object v=row.getClass().getMethod("get"+key).invoke(row);
   return v==null?"":v.toString();
 }
 private static Object build(String id,String name,String url) throws Exception {
   Class<?> c=Class.forName(TYPE);
   Object o=c.getConstructor().newInstance();
   c.getMethod("setId",String.class).invoke(o,id);
   c.getMethod("setName",String.class).invoke(o,name);
   c.getMethod("setUrl",String.class).invoke(o,url);
   return o;
 }
 public static synchronized void init(Context c){
   if(db==null&&c!=null)db=c.getSharedPreferences("DOST_LOCAL_V1",Context.MODE_PRIVATE);
 }
 public static synchronized Map<String,String> names(){
   Map<String,String> out=new LinkedHashMap<>();
   if(db!=null)for(String key:ids())if(!key.isEmpty())out.put(key,db.getString("name"+key,"DOST TV"));
   return out;
 }
 public static synchronized List<Object> forget(String k,Object model)throws Exception{
   String url=db.getString("url"+k,"");
   if(url.isEmpty())throw new IllegalStateException();
   List<Object> list=new ArrayList<>();
   for(Object row:(List<?>)model.getClass().getMethod("getResult").invoke(model))
      if(row!=null&&!url.equals(value(row,"Url")))list.add(row);
   StringBuilder b=new StringBuilder();
   for(String id:ids())if(!id.isEmpty()&&!id.equals(k)){if(b.length()>0)b.append(",");b.append(id);}
   if(!db.edit().remove("url"+k).remove("name"+k).putString(ORDER,b.toString()).putString("migrated","yes").commit())throw new IllegalStateException();
   model.getClass().getMethod("setResult",List.class).invoke(model,list);
   return list;
 }
 private static String[] ids(){return db.getString(ORDER,"").split(",");}
 public static synchronized boolean remember(String id,String name,String url){
   if(db==null||url==null||!(url.startsWith("http://")||url.startsWith("https://")))return false;
   String order=db.getString(ORDER,"");
   for(String k:ids())if(!k.isEmpty()&&url.equals(db.getString("url"+k,"")))
      return db.edit().putString("name"+k,name).commit();
   if(id==null||!id.matches("[0-9]{1,10}"))id=String.valueOf(System.currentTimeMillis()/1000);
   while(db.contains("url"+id))id=String.valueOf(Long.parseLong(id)+1);
   return db.edit().putString("name"+id,name).putString("url"+id,url)
       .putString(ORDER,order.isEmpty()?id:order+","+id).commit();
 }
 public static synchronized void migrate(Object model){
   if(db==null||model==null||db.contains("migrated"))return;
   try{
    List<?> rows=(List<?>)model.getClass().getMethod("getResult").invoke(model);
    for(Object row:rows){
     if(row==null)continue;
     String id=value(row,"Id");
     if(id.matches("1[6-9][0-9]{8}|20[0-9]{8}")&&Long.parseLong(id)<=System.currentTimeMillis()/1000+86400)
       remember(id,value(row,"Name"),value(row,"Url"));
    }
    db.edit().putString("migrated","yes").commit();
   }catch(Exception ignored){}
 }
 public static synchronized void restore(Object model){
   if(db==null||model==null||!db.contains(ORDER))return;
   try{merge(model);}catch(Exception ignored){}
 }
 public static synchronized List<Object> merge(Object model)throws Exception{
   List<?> rows=(List<?>)model.getClass().getMethod("getResult").invoke(model);
   List<Object> all=new ArrayList<>();
   Map<String,Integer> seen=new HashMap<>();
   for(Object row:rows){
     if(row==null)continue;
     String url=value(row,"Url");
     if(!url.isEmpty()&&seen.containsKey(url))continue;
     seen.put(url,all.size()); all.add(row);
   }
   for(String k:ids()){
     if(k.isEmpty())continue;
     String url=db.getString("url"+k,""),name=db.getString("name"+k,"DOST TV");
     if(url.isEmpty())continue;
     if(!seen.containsKey(url)){
       seen.put(url,all.size());all.add(build(k,name,url));
     }else{
       Object row=all.get(seen.get(url));
       if(k.equals(value(row,"Id")))row.getClass().getMethod("setName",String.class).invoke(row,name);
     }
   }
   model.getClass().getMethod("setResult",List.class).invoke(model,all);
   return all;
 }
}
