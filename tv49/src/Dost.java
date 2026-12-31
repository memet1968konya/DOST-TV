package tv.dost.local;
import android.app.*;
import android.content.*;
import android.widget.*;
import android.view.*;
import android.net.Uri;
import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;

public final class Dost {
    static final String[] HOSTS={"http://filinta.eu:8080","http://tr-2027.uk:8080","http://tr-2023.com:8080","http://dostiptv.com:8080"};
    public static void attach(final EditText name, final EditText url, final EditText user, final EditText password) {
        final String[] labels=new String[HOSTS.length];
        for(int i=0;i<HOSTS.length;i++) labels[i]=(i+1)+"   "+Uri.parse(HOSTS[i]).getHost();
        name.setEnabled(true); name.setKeyListener(null); name.setCursorVisible(false);
        name.setFocusable(true); name.setFocusableInTouchMode(false); name.setClickable(true);
        final AtomicBoolean chosen=new AtomicBoolean(); name.setHint("Sunucu aranıyor…"); name.setText(""); url.setText("");
        name.setSaveEnabled(false); url.setSaveEnabled(false);
        user.setNextFocusUpId(name.getId()); password.setNextFocusUpId(name.getId());
        name.setNextFocusDownId(user.getId()); name.setNextFocusRightId(user.getId());
        name.setOnClickListener(v -> { new AlertDialog.Builder(v.getContext())
            .setTitle("DOST TV  ·  Sunucu seç")
            .setItems(labels,(d,i)->{
                chosen.set(true); if(!HOSTS[i].equals(url.getText().toString())) {user.setText(""); password.setText("");}
                name.setText(labels[i]); url.setText(HOSTS[i]); user.requestFocus();
            }).setNegativeButton(android.R.string.cancel,null).show(); });
        name.setOnKeyListener((v,k,e)->{
            if(k!=KeyEvent.KEYCODE_DPAD_CENTER && k!=KeyEvent.KEYCODE_ENTER) return false;
            if(e.getAction()==KeyEvent.ACTION_UP) v.performClick();
            return true;
        });
        name.post(()->name.requestFocus());
        final java.util.concurrent.atomic.AtomicInteger pending=new java.util.concurrent.atomic.AtomicInteger(HOSTS.length);
        for(int i=0;i<HOSTS.length;i++){
            final int id=i;
            new Thread(()->{
                try(java.net.Socket socket=new java.net.Socket()){
                    Uri endpoint=Uri.parse(HOSTS[id]);
                    socket.connect(new java.net.InetSocketAddress(endpoint.getHost(),endpoint.getPort()),2400);
                    name.post(()->{
                        if(!name.isAttachedToWindow() || !chosen.compareAndSet(false,true))return;
                        name.setText(labels[id]); url.setText(HOSTS[id]);
                        if(name.hasFocus()) user.requestFocus();
                    });
                }catch(Exception ignored){}
                finally{
                    if(pending.decrementAndGet()==0) name.post(()->{
                        if(!chosen.get())name.setHint("Sunucu seç  ·  OK");
                    });
                }
            }).start();
        }
    }
    public static JSONObject local(String name,String url){
        try {
            for(String host:HOSTS) if(url.startsWith(host+"/get.php?"))
                return new JSONObject().put("name",name).put("url",url).put("id",String.valueOf(System.currentTimeMillis()/1000));
        } catch(Exception ignored){}
        return null;
    }
    static final AtomicBoolean checked=new AtomicBoolean();
    static final String repo="https://github.com/memet1968konya/DOST-TV/releases/";
    public static void updates(final Activity a) {
        if(!checked.compareAndSet(false,true)) return;
        new Thread(()->{
            try {
                HttpsURLConnection c=(HttpsURLConnection)new URL(repo+"download/tvnext/update.json").openConnection();
                c.setConnectTimeout(6000); c.setReadTimeout(6000);
                StringBuilder b=new StringBuilder();
                try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
                    int ch; while((ch=r.read())!=-1){ if(b.length()>4096)return; b.append((char)ch); }
                } finally { c.disconnect(); }
                JSONObject j=new JSONObject(b.toString());
                int next=j.getInt("app_version_code");
                String ver=j.getString("app_version");
                if(next<=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionCode || !ver.matches("[0-9.]{1,20}"))return;
                String link=repo+"download/v"+ver+"-"+next+"/DOST-TV.apk";
                if(!link.equals(j.getString("apk_link")))return;
                a.runOnUiThread(()->{
                    if(a.isFinishing()||a.isDestroyed())return;
                    new AlertDialog.Builder(a).setTitle("DOST TV "+ver).setMessage("Yeni sürüm hazır. Güncelleme indirilsin mi?")
                    .setPositiveButton("İndir",(d,i)->{
                        download(a,link,j.optString("sha256"));
                    }).setNegativeButton("Daha sonra",null).show();
                });
            }catch(Exception ignored){}
        }).start();
    }
    static void download(Activity a,String link,String hash){
        Toast.makeText(a,"Güncelleme indiriliyor…",Toast.LENGTH_LONG).show();
        new Thread(()->{
            try {
                File dir=a.getExternalFilesDir(null);
                if(dir==null) throw new IOException();
                File file=new File(dir,"DOST-TV.apk");
                HttpsURLConnection c=(HttpsURLConnection)new URL(link).openConnection();
                c.setConnectTimeout(12000);
                c.setReadTimeout(30000);
                java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
                try(InputStream in=c.getInputStream(); OutputStream out=new FileOutputStream(file)){
                    byte[] data=new byte[65536];
                    int total=0,n;
                    while((n=in.read(data))!=-1){
                        if((total+=n)>160000000) throw new IOException();
                        md.update(data,0,n);
                        out.write(data,0,n);
                    }
                }finally{c.disconnect();}
                if(!String.format("%064x",new java.math.BigInteger(1,md.digest())).equalsIgnoreCase(hash)) throw new IOException();
                Uri uri=new Uri.Builder().scheme("content").authority(a.getPackageName()+".provider")
                   .appendPath("external_files").appendPath("Android").appendPath("data")
                   .appendPath(a.getPackageName()).appendPath("files").appendPath(file.getName()).build();
                a.runOnUiThread(()->{
                    if(a.isFinishing()||a.isDestroyed())return;
                    try{
                        a.startActivity(new Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    }catch(Exception e){Toast.makeText(a,"TV paket yükleyicisi açılamadı.",Toast.LENGTH_LONG).show();}
                });
            }catch(Exception e){a.runOnUiThread(()->Toast.makeText(a,"Güncelleme indirilemedi veya doğrulanamadı.",Toast.LENGTH_LONG).show());}
        }).start();
    }
}
