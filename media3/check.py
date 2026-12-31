from pathlib import Path
import re,urllib.request,xml.etree.ElementTree as ET
def number(x):return tuple(map(int,x.split('.')))
current=Path(__file__).with_name('version').read_text().strip()
url='https://dl.google.com/dl/android/maven2/androidx/media3/media3-exoplayer/maven-metadata.xml'
data=ET.fromstring(urllib.request.urlopen(url,timeout=30).read())
latest=max((v.text for v in data.findall('./versioning/versions/version') if re.fullmatch(r'\d+\.\d+\.\d+',v.text)),key=number)
print('version='+latest)
print('new='+str(number(latest)>number(current)).lower())
