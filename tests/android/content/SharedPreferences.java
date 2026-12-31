package android.content;
import java.util.*;
public class SharedPreferences {
 public Map<String,String> m=new HashMap<>();
 public boolean contains(String k){return m.containsKey(k);}
 public String getString(String k,String d){return m.getOrDefault(k,d);}
 public SharedPreferences edit(){return this;}
 public SharedPreferences remove(String k){m.remove(k);return this;}
 public SharedPreferences putString(String k,String v){m.put(k,v);return this;}
 public boolean commit(){return true;}
}
