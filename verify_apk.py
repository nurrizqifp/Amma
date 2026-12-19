"""Jalankan python verify_apk.py PATH_APK dari folder proyek."""
import hashlib, json, sys, zipfile
from pathlib import Path
base=Path('app/src/main')
with zipfile.ZipFile(sys.argv[1]) as apk:
    assert apk.testzip() is None
    book=json.loads(apk.read('assets/book.json'))
    assert len(book)==37
    expected={f"assets/audio/{s['id']:03}{v['id']:03}.m4a" for s in book for v in s['verses']}
    assert len(expected)==564
    assert expected=={x for x in apk.namelist() if x.endswith('.m4a')}
    for name in sorted(expected):
        assert apk.getinfo(name).compress_type==zipfile.ZIP_STORED
        assert apk.read(name)==(base/name).read_bytes()
    assert apk.read('assets/book.json')==(base/'assets/book.json').read_bytes()
    assert 'android.permission.INTERNET'.encode('utf-16le') not in apk.read('AndroidManifest.xml')
    assert b'android.permission.INTERNET' not in apk.read('AndroidManifest.xml')
    assert 'classes.dex' in apk.namelist()
    for lang in ('en','zh','ar'):
        name=f'assets/meaning_{lang}.json'
        data=json.loads(apk.read(name))
        assert len(data)==37
        for s,m in zip(book,data):
            assert s['id']==m['id'] and len(m['verses'])==s['total_verses']
            assert all(v.strip() for v in m['verses'])
        assert apk.read(name)==(base/name).read_bytes()
    name='assets/ui_languages.json'
    dictionary=json.loads(apk.read(name))
    assert all(len(variants)==3 and all(variants) for variants in dictionary.values())
    assert apk.read(name)==(base/name).read_bytes()
    print('4 bahasa lokal, 37 surah dan 564 ayat per bahasa; kamus UI',len(dictionary),'entri.')
    print('37 surah, 564 audio identik tanpa kompresi ZIP. Izin INTERNET tidak ada.')
print('SHA256',hashlib.sha256(Path(sys.argv[1]).read_bytes()).hexdigest())
