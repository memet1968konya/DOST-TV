package tv.dost.media;
import android.content.Context;
import com.google.android.exoplayer2.*;

public final class Engine {
 public static boolean subtitles(android.app.Activity host,Player player){
  return player instanceof Bridge && ((Bridge)player).subtitleMenu(host);
 }
 public static Player create(Context c,ExoPlayer.Builder fallback){
  if(android.os.Build.VERSION.SDK_INT>=23) {
   try { return new Bridge(c); }
   catch(LinkageError|RuntimeException e){android.util.Log.e("DOST","Media3 initialization failed",e);}
  }
  return fallback.build();
 }
 public static void audio(Player p,com.google.android.exoplayer2.audio.AudioAttributes a,boolean focus){
  if(p instanceof ExoPlayer)((ExoPlayer)p).setAudioAttributes(a,focus);
  else ((Bridge)p).audio(a,focus);
 }
 public static void analytics(Player p,com.google.android.exoplayer2.analytics.AnalyticsListener l){
  if(p instanceof ExoPlayer)((ExoPlayer)p).addAnalyticsListener(l);
 }
}
