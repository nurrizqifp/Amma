"""Run from project root. Requires Pillow. ADB required only for --capture."""
from pathlib import Path
import argparse, subprocess, io, hashlib, html, re, zipfile
from PIL import Image, ImageDraw, ImageOps
parser=argparse.ArgumentParser()
parser.add_argument('--capture',metavar='CATEGORY/NAME')
args=parser.parse_args()
root=Path('docs/screenshots-current')
root.mkdir(parents=True,exist_ok=True)
if args.capture:
    if not re.fullmatch(r'[a-z0-9_-]+/[a-z0-9_-]+', args.capture):
        parser.error('Use category/name with lowercase ASCII characters')
    focused=subprocess.check_output(['adb','shell','dumpsys','window','windows'],text=True,errors='replace')
    if not any('mCurrentFocus' in line and 'id.amma.negeriawan' in line for line in focused.splitlines()):
        raise SystemExit('Open Amma on the test device first.')
    raw=subprocess.check_output(['adb','exec-out','screencap','-p'])
    Image.open(io.BytesIO(raw)).verify()
    dest=root/(args.capture+'.png')
    dest.parent.mkdir(exist_ok=True)
    dest.write_bytes(raw)
files=sorted(root.glob('*/*.png'))
seen=set()
groups={}
for p in files:
    digest=hashlib.sha256(p.read_bytes()).digest()
    if digest in seen: continue
    seen.add(digest)
    groups.setdefault(p.parent.name,[]).append(p)
if not groups: raise SystemExit('Belum ada screenshot. Gunakan --capture kategori/nama.')
page=['<meta charset="utf-8"><title>Amma QA</title><style>body{background:#f5f8fc;color:#203b60;font:18px system-ui;margin:4%}select{padding:12px}figure{display:inline-grid;width:230px;margin:10px}img{width:100%}figcaption{overflow-wrap:anywhere}</style><h1>Amma · Galeri QA</h1><select onchange="document.querySelectorAll(\'section\').forEach(s=>s.hidden=this.value&&this.value!=s.id)"><option value="">Semua</option>']
page+=['<option>'+html.escape(g)+'</option>' for g in groups]+['</select>']
export=[root/'index.html']
for group,paths in groups.items():
    g=html.escape(group)
    page.append(f'<section id="{g}"><h2>{g}</h2>')
    for i,p in enumerate(paths):
        if i%12==0:
            sheet=Image.new('RGB',(1080,3*560),'white')
            draw=ImageDraw.Draw(sheet)
        x=i%4*270;y=i%12//4*560
        with Image.open(p) as image:
            thumb=ImageOps.contain(image,(256,510))
            sheet.paste(thumb,(x+7,y))
        draw.text((x+8,y+516),p.stem[:34],fill='#203B60')
        if i%12==11 or i==len(paths)-1:
            target=root/f'{group}-{i//12+1}.jpg'
            sheet.save(target,quality=93)
            export.append(target)
        q=html.escape(p.relative_to(root).as_posix())
        page.append(f'<figure><a href="{q}"><img loading="lazy" src="{q}"></a><figcaption>{html.escape(p.stem)}</figcaption></figure>')
        export.append(p)
    page.append('</section>')
export[0].write_text(''.join(page),encoding='utf8')
with zipfile.ZipFile('Amma-Screenshots.zip','w',zipfile.ZIP_DEFLATED) as z:
    for p in export:z.write(p,p.relative_to(root))
print(len(seen),'unique screenshots')
