from pathlib import Path
import sys
source = Path(sys.argv[1]) / 'smali_classes4/tv/dost/local/Dost.smali'
code = source.read_text()
assert code.count('latest/download/update.json') == 1
source.write_text(code.replace('latest/download/update.json', 'download/media3/update.json'))
