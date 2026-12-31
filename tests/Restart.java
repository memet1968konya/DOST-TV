import com.flextv.livestore.models.AppInfoModel;
import tv.dost.local.Lists;
import android.content.Context;
public class Restart {
 static void restart(Context c)throws Exception {
  java.lang.reflect.Field db=Lists.class.getDeclaredField("db");
  db.setAccessible(true);db.set(null,null);Lists.init(c);
 }
 public static void main(String[] args)throws Exception{
  Context c=new Context(); Lists.init(c);
  AppInfoModel old=new AppInfoModel();
  AppInfoModel.UrlModel x=new AppInfoModel.UrlModel();
  x.setName("old");x.setId("1700000000");x.setUrl("https://example.org/a");old.getResult().add(x);
  Lists.migrate(old);
  assert Lists.names().size()==1;
  assert Lists.remember(null,"second","https://example.org/b");
  assert Lists.remember(null,"third","https://example.org/c");
  assert Lists.remember(null,"rename","https://example.org/b");
  restart(c);
  AppInfoModel fresh=new AppInfoModel();Lists.restore(fresh);Lists.restore(fresh);
  assert fresh.getResult().size()==3;
  assert fresh.getResult().get(1).getName().equals("rename");
  assert !fresh.getResult().get(1).getId().equals(fresh.getResult().get(2).getId());
  Lists.forget("1700000000",fresh);
  restart(c);Lists.migrate(old);
  AppInfoModel remote=new AppInfoModel();Lists.restore(remote);assert remote.getResult().size()==2;
  remote.getResult().add(x);Lists.restore(remote);assert remote.getResult().size()==3;
  assert Lists.names().size()==2;
  System.out.println("PASS: migration, restart, empty response, duplicate, same-second saves, delete, remote merge");
 }
}
