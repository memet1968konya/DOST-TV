from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
import json,urllib.parse as u
class Handler(BaseHTTPRequestHandler):
 def do_GET(self):
  p=u.urlparse(self.path)
  a=u.parse_qs(p.query).get("action",[""])[0]
  if p.path.endswith('.srt'):
   data=open('sample.srt','rb').read().replace(b'DOST TEST TR',b'EXTERNAL TR')
   typ='application/x-subrip'
  elif p.path.endswith('.mkv'):
   data=open('sample.mkv','rb').read()
   typ='video/x-matroska'
  elif p.path.endswith(('.ts','.mp4')):
   data=open('test.ts','rb').read()
   typ='video/mp2t'
  elif 'get.php' in p.path:
   data=('#EXTM3U\n'+''.join(f'#EXTINF:-1 group-title="Demo",Test{i}\nhttp://127.0.0.1:8888/live/demo/demo/{i}.ts\n' for i in [1,2])).encode()
   typ='audio/x-mpegurl'
  else:
   v={'user_info':dict(username='demo',password='demo',auth=1,status='Active',exp_date='2100000000',allowed_output_formats=['ts','m3u8'],is_trial='0',active_cons='0',max_connections='3',created_at='1700000000'),'server_info':dict(url='127.0.0.1',port='8888',server_protocol='http',timezone='UTC',timestamp_now=1800000000,time_now='2027-01-15 00:00:00')}
   if a:v=[]
   if a=='get_series_info':v={'info':{'name':'Test1','cover':'','series_id':'1'},'seasons':[{'season_number':1,'name':'Season 1','episode_count':1}],'episodes':{'1':[dict(id='1',episode_num=1,title='TestEpisode',season=1,container_extension='ts',info={},direct_source='')]}}
   if a=='get_live_categories':v=[dict(category_id='1',category_name='Demo',parent_id=0)]
   if a=='get_live_streams':v=[dict(name='Test'+str(i),num=i,stream_id=i,stream_type='live',stream_icon='',category_id='1',epg_channel_id='',added='1700000000',tv_archive=0,tv_archive_duration=0,custom_sid='',direct_source='') for i in (1,2)]
   data=json.dumps(v).encode();typ='application/json'
  self.send_response(200);self.send_header('Content-type',typ);self.send_header('Content-Length',str(len(data)));self.end_headers();self.wfile.write(data)
ThreadingHTTPServer(('127.0.0.1',8888),Handler).serve_forever()
