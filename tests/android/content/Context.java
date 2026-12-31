package android.content;
public class Context {
 public static final int MODE_PRIVATE=0;
 public SharedPreferences db=new SharedPreferences();
 public SharedPreferences getSharedPreferences(String k,int x){return db;}
}
