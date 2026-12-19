# Jalankan dari root pada emulator khusus uji, saat panduan awal aktif. Periksa hasil secara manual.
import subprocess as sp,time,re,xml.etree.ElementTree as ET
from pathlib import Path
def adb(*args):return sp.check_output(['adb',*map(str,args)],timeout=45)
def snap(name):
 time.sleep(2)
 p=Path('docs/screenshots-current')/(name+'.png')
 p.parent.mkdir(exist_ok=True,parents=True)
 p.write_bytes(adb('exec-out','screencap','-p'))
 print(name,flush=True)
def dump():
 adb('shell','uiautomator','dump','/sdcard/amma.xml')
 return ET.fromstring(adb('exec-out','cat','/sdcard/amma.xml'))
def tap(text,ui=None):
 if ui is None:ui=dump()
 for e in ui.iter():
  if text in [e.get('text'),e.get('content-desc')]:
   x,y,a,b=map(int,re.findall('[0-9]+',e.get('bounds')))
   adb('shell','input','tap',(x+a)//2,(y+b)//2)
   return True
 print('missing',text,flush=True)
 return False
def back():
 adb('shell','input','keyevent','4');time.sleep(2)
if __name__=='__main__':
 for i in range(7):
  ui=dump()
  if not any(e.get('text') in ('Lanjut','Selesai') for e in ui.iter()):break
  snap('panduan/0'+str(i+1))
  if not (tap('Lanjut',ui) or tap('Selesai',ui)):break
  time.sleep(2)
 snap('jelajah/peta')
 if tap('Progres dan lencana'):
  snap('progres/ringkasan')
  adb('shell','input','swipe',265,850,265,350,430)
  snap('progres/pengaturan')
  back()
 if tap('Pulauku'):
  snap('jelajah/pulauku');back()
 if tap('Negeri Awan'):
  snap('jelajah/atlas');back()
 if tap('Mulai'):
  snap('surah/detail')
  for label in ['Baca','Rumpang','Ingat Lagi','Kuis']:
   if tap(label):
    snap('surah/'+label.lower().replace(' ','-'));back()
  back()
 if tap('Mushaf'):snap('mushaf/daftar')
