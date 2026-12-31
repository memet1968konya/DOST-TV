package tv.dost.media;
import android.content.Context;
import android.view.*;
import com.google.android.exoplayer2.*;
import com.google.android.exoplayer2.video.VideoSize;
import com.google.android.exoplayer2.text.*;
import com.google.android.exoplayer2.trackselection.*;
import com.google.common.util.concurrent.*;
import java.util.*;

final class Bridge extends SimpleBasePlayer {
 private final androidx.media3.exoplayer.ExoPlayer core;
 private MediaItem item;
 private boolean first,closed;
 private Object output;
 private Tracks tracks=Tracks.EMPTY;
 private TrackSelectionParameters params=TrackSelectionParameters.DEFAULT_WITHOUT_CONTEXT;
 private CueGroup cues=CueGroup.EMPTY_TIME_ZERO;
 private PlaybackException error;
 private final Map<com.google.android.exoplayer2.source.TrackGroup,androidx.media3.common.TrackGroup> groups=new HashMap<>();
 Bridge(Context c){
  super(android.os.Looper.getMainLooper());
  core=new androidx.media3.exoplayer.ExoPlayer.Builder(c,new androidx.media3.exoplayer.DefaultRenderersFactory(c).setEnableDecoderFallback(true)).build();
  core.addListener(new androidx.media3.common.Player.Listener(){
   public void onRenderedFirstFrame(){ first=true; }
   public void onPlayerError(androidx.media3.common.PlaybackException e){error=new PlaybackException(e.getMessage(),e,e.errorCode);}
   public void onTracksChanged(androidx.media3.common.Tracks t){mapTracks(t);}
   public void onCues(androidx.media3.common.text.CueGroup g){
    List<Cue> list=new ArrayList<>();
    for(androidx.media3.common.text.Cue cue:g.cues){
     Cue.Builder b=new Cue.Builder();
     if(cue.text!=null)b.setText(cue.text);
     else if(cue.bitmap!=null)b.setBitmap(cue.bitmap);
     else continue;
     list.add(b.setLine(cue.line,cue.lineType).setLineAnchor(cue.lineAnchor).setPosition(cue.position).setPositionAnchor(cue.positionAnchor).setSize(cue.size).build());
    }
    cues=new CueGroup(list,g.presentationTimeUs);
   }
   public void onEvents(androidx.media3.common.Player p,androidx.media3.common.Player.Events events){
    if(!closed){invalidateState();first=false;}
   }
  });
 }
 void audio(com.google.android.exoplayer2.audio.AudioAttributes a,boolean focus){
  core.setAudioAttributes(new androidx.media3.common.AudioAttributes.Builder().setUsage(a.usage).setContentType(a.contentType).setFlags(a.flags).build(),focus);
 }
 private void mapTracks(androidx.media3.common.Tracks t){
  groups.clear();
  List<Tracks.Group> result=new ArrayList<>();
  for(androidx.media3.common.Tracks.Group g:t.getGroups()){
   Format[] formats=new Format[g.length]; int[] support=new int[g.length]; boolean[] selected=new boolean[g.length];
   for(int i=0;i<g.length;i++){
    androidx.media3.common.Format f=g.getTrackFormat(i);
    formats[i]=new Format.Builder().setId(f.id).setSampleMimeType(f.sampleMimeType).setLanguage(f.language).setLabel(f.label).setWidth(f.width).setHeight(f.height).setChannelCount(f.channelCount).setAverageBitrate(f.averageBitrate).setSelectionFlags(f.selectionFlags).setRoleFlags(f.roleFlags).build();
    support[i]=g.getTrackSupport(i);selected[i]=g.isTrackSelected(i);
   }
   com.google.android.exoplayer2.source.TrackGroup old=new com.google.android.exoplayer2.source.TrackGroup(g.getMediaTrackGroup().id,formats);
   groups.put(old,g.getMediaTrackGroup());
   result.add(new Tracks.Group(old,g.isAdaptiveSupported(),support,selected));
  }
  tracks=new Tracks(result);
 }
 protected State getState(){
  Commands.Builder commands=new Commands.Builder().addAll(COMMAND_PLAY_PAUSE,COMMAND_PREPARE,COMMAND_STOP,COMMAND_SET_MEDIA_ITEM,COMMAND_GET_CURRENT_MEDIA_ITEM,COMMAND_GET_TIMELINE,COMMAND_GET_TRACKS,COMMAND_SET_TRACK_SELECTION_PARAMETERS,COMMAND_SET_VIDEO_SURFACE,COMMAND_GET_TEXT,COMMAND_SET_VOLUME,COMMAND_GET_VOLUME,COMMAND_SET_SPEED_AND_PITCH,COMMAND_SEEK_TO_DEFAULT_POSITION);
  if(core.isCurrentMediaItemSeekable())commands.addAll(COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM,COMMAND_SEEK_BACK,COMMAND_SEEK_FORWARD);
  androidx.media3.common.VideoSize v=core.getVideoSize();
  State.Builder s=new State.Builder().setAvailableCommands(commands.build()).setPlayWhenReady(core.getPlayWhenReady(),PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST)
   .setPlaybackState(core.getPlaybackState()).setNewlyRenderedFirstFrame(first).setVolume(core.getVolume()).setTrackSelectionParameters(params)
   .setCurrentCues(cues).setVideoSize(new VideoSize(v.width,v.height,0,v.pixelWidthHeightRatio))
   .setPlaybackParameters(new PlaybackParameters(core.getPlaybackParameters().speed,core.getPlaybackParameters().pitch));
  if(core.getPlaybackState()==STATE_IDLE)s.setPlayerError(error);
  if(item!=null){
   long duration=core.getDuration();
   MediaItemData data=new MediaItemData.Builder(item).setMediaItem(item).setTracks(tracks)
    .setIsSeekable(core.isCurrentMediaItemSeekable()).setIsDynamic(core.isCurrentMediaItemDynamic())
    .setDurationUs(duration==C.TIME_UNSET?duration:duration*1000).build();
   s.setPlaylist(Collections.singletonList(data)).setCurrentMediaItemIndex(0).setContentPositionMs(core::getCurrentPosition)
    .setContentBufferedPositionMs(core::getBufferedPosition).setTotalBufferedDurationMs(core::getTotalBufferedDuration);
  }
  return s.build();
 }
 private ListenableFuture<?> done(){return Futures.immediateVoidFuture();}
 protected ListenableFuture<?> handleSetMediaItems(List<MediaItem> list,int index,long pos){
  error=null; item=list.get(0);
  MediaItem.LocalConfiguration config=item.localConfiguration;
  androidx.media3.common.MediaItem.Builder b=new androidx.media3.common.MediaItem.Builder().setUri(config.uri).setMimeType(config.mimeType);
  core.setMediaItem(b.build(),pos);return done();
 }
 protected ListenableFuture<?> handleSetTrackSelectionParameters(TrackSelectionParameters p){
  params=p;
  androidx.media3.common.TrackSelectionParameters.Builder b=core.getTrackSelectionParameters().buildUpon().clearOverrides()
    .setPreferredAudioLanguages(p.preferredAudioLanguages.toArray(new String[0])).setPreferredTextLanguages(p.preferredTextLanguages.toArray(new String[0]))
    .setMaxVideoSize(p.maxVideoWidth,p.maxVideoHeight).setMaxVideoBitrate(p.maxVideoBitrate);
  for(int type:new int[]{1,2,3})b.setTrackTypeDisabled(type,p.disabledTrackTypes.contains(type));
  for(TrackSelectionOverride o:p.overrides.values()){
   androidx.media3.common.TrackGroup g=groups.get(o.mediaTrackGroup);
   if(g!=null)b.addOverride(new androidx.media3.common.TrackSelectionOverride(g,o.trackIndices));
  }
  core.setTrackSelectionParameters(b.build());return done();
 }
 protected ListenableFuture<?> handleSetVideoOutput(Object o){
  output=o;
  if(o instanceof SurfaceView)core.setVideoSurfaceView((SurfaceView)o);
  else if(o instanceof TextureView)core.setVideoTextureView((TextureView)o);
  else if(o instanceof SurfaceHolder)core.setVideoSurfaceHolder((SurfaceHolder)o);
  else core.setVideoSurface((Surface)o);
  return done();
 }
 protected ListenableFuture<?> handleClearVideoOutput(Object o){if(o==null||o==output){core.clearVideoSurface();output=null;}return done();}
 protected ListenableFuture<?> handleSetPlayWhenReady(boolean p){core.setPlayWhenReady(p);return done();}
 protected ListenableFuture<?> handleSetPlaybackParameters(PlaybackParameters p){core.setPlaybackParameters(new androidx.media3.common.PlaybackParameters(p.speed,p.pitch));return done();}
 protected ListenableFuture<?> handleSetVolume(float v){core.setVolume(v);return done();}
 protected ListenableFuture<?> handleSeek(int i,long pos,int cmd){core.seekTo(pos);return done();}
 protected ListenableFuture<?> handlePrepare(){error=null;core.prepare();return done();}
 protected ListenableFuture<?> handleStop(){core.stop();return done();}
 protected ListenableFuture<?> handleRelease(){closed=true;core.release();return done();}
}
