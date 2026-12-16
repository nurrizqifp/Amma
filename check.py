from pathlib import Path
import json,subprocess as sp,concurrent.futures as cf
d=Path('app/src/main/assets')
data=json.loads((d/'book.json').read_text())
assert [s['id'] for s in data]==list(range(114,77,-1))
quests=Path('app/src/main/java/id/amma/data/local/WorldCatalogDataSource.kt').read_text().split('"""')[1].strip().splitlines()
assert len(quests)==37
paths=[]
for s,q in zip(data,quests):
 assert 0<int(q.split('|')[-1])<=len(s['verses'])==s['total_verses']
 for n,a in enumerate(s['verses'],1):
  assert n==a['id'] and a['text'] and a['translation']
  paths.append(d/'audio'/f"{s['id']:03}{n:03}.m4a")
assert len(paths)==564 and set(paths)==set((d/'audio').glob('*.m4a'))
def check(f):
 data=sp.check_output(['ffmpeg','-v','error','-xerror','-i',str(f),'-f','s16le','-'])
 assert len(data)>10000 and any(data),f
 return len(data)/44100
with cf.ThreadPoolExecutor(4) as pool:print('564 decoded',sum(pool.map(check,paths)),'s')
