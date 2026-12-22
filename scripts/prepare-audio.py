#!/usr/bin/env python3
"""Optional offline audio pack generator. Requires libflite.so.1,
libflite_cmu_us_slt.so.1, ffmpeg and Python 3. NO native-language claim.
Maps research transcriptions to nearest CMU phone inventory, preserving
source spelling in the dictionary; unsupported/ambiguous forms are skipped.
Generated synthetic speech is a learning aid, not authentic pronunciation.
"""
import ctypes, glob, json, re, subprocess, tempfile, unicodedata, wave
from collections import defaultdict
from pathlib import Path
D=Path('public/data')
OUT=Path('public/audio'); OUT.mkdir(exist_ok=True)
F=ctypes.CDLL('libflite.so.1',mode=ctypes.RTLD_GLOBAL)
V=ctypes.CDLL('libflite_cmu_us_slt.so.1'); F.flite_init()
V.register_cmu_us_slt.argtypes=[ctypes.c_char_p]; V.register_cmu_us_slt.restype=ctypes.c_void_p
voice=V.register_cmu_us_slt(None)
assert voice
F.flite_phones_to_speech.argtypes=[ctypes.c_char_p,ctypes.c_void_p,ctypes.c_char_p]
F.flite_phones_to_speech.restype=ctypes.c_float
# IPA-to-CMU approximation. English-model formants, not a regional accent.
P={'a':'aa','ɐ':'ah','ɑ':'aa','æ':'ae','ɒ':'aa','e':'eh','ɛ':'eh','ə':'ax','ɘ':'ax','ɜ':'er','ɤ':'ah','i':'iy','ɪ':'ih','ɨ':'ih','ɯ':'uw','u':'uw','ʊ':'uh','o':'ow','ɔ':'ao','ø':'eh','œ':'eh','ɚ':'er','y':'y','j':'y','ɟ':'jh','ʝ':'y','w':'w','ʷ':'w','ʸ':'y','p':'p','b':'b','ɓ':'b','t':'t','d':'d','ɗ':'d','ʈ':'t','ɖ':'d','k':'k','g':'g','ɡ':'g','ɠ':'g','q':'k','ʔ':'pau','\'':'pau','’':'pau','‘':'pau','h':'hh','ɦ':'hh','f':'f','ɸ':'f','v':'v','β':'v','s':'s','z':'z','ʃ':'sh','ʒ':'zh','ʂ':'sh','ɕ':'sh','ʑ':'zh','x':'hh','χ':'hh','ɣ':'g','ʁ':'r','r':'r','ɾ':'r','ʀ':'r','ɹ':'r','l':'l','ɭ':'l','ʎ':'l y','m':'m','n':'n','ŋ':'ng','ɲ':'n y','ɳ':'n','ñ':'n y','c':'ch','č':'ch','ɬ':'l','đ':'d','ç':'sh','ǰ':'jh','š':'sh','ž':'zh','ɽ':'r','ʰ':'hh',' ':'pau'}
G={'ng':'ng','ny':'n y','kh':'hh','sy':'sh','sh':'sh','ch':'ch','dh':'d','th':'t','dj':'jh','tj':'ch'}
def phones(c):
    raw=c.get('roman') if c['source']=='asjp' else c['term']
    if not raw or len(raw)>100 or re.search(r'[\[\]{}()/;,~=?<>0-9]',raw): return None
    # ASJP roman is tokenised. Preserve real segment boundaries, no pauses between them.
    word=raw.replace(' ','') if c['source']=='asjp' else raw
    word=''.join(ch for ch in unicodedata.normalize('NFD',word.lower()) if not unicodedata.combining(ch))
    word=word.strip()
    if not word or word.startswith('-') or word.endswith('-'):return None
    out=[]; i=0
    while i<len(word):
        ch=word[i]
        if ch in 'ˈˌːˑ.·-':i+=1;continue
        pair=word[i:i+2]
        if c['source']!='asjp' and pair in G:out.extend(G[pair].split());i+=2;continue
        if ch not in P: return None
        out.extend(P[ch].split());i+=1
    # Avoid unpronounceable isolated consonants, nonlexical items and excessively long forms.
    if not any(x in ('aa','ae','ah','ao','ax','eh','er','ih','iy','ow','uh','uw') for x in out) or len(out)>42:return None
    return ' '.join(out)
all_data={}
for p in sorted(D.glob('lexicon-*.json')):
    if p.name!='lexicon-sources.json':all_data.update(json.loads(p.read_text()))
manifest={}
for language, entries in all_data.items():
    pack=OUT/f'sim-{language}.mp3'
    with tempfile.TemporaryDirectory() as tmp:
        tmp=Path(tmp); pcm=bytearray(); clips={}; cache={}
        sr=16000; pad=int(.13*sr); gap=b'\0\0'*pad
        for c in entries:
            ph=phones(c)
            if not ph:continue
            if ph in cache:clips[c['id']]=cache[ph];continue
            duration=F.flite_phones_to_speech(ph.encode(),voice,str(tmp/'word.wav').encode())
            if duration<=0 or duration>4:continue
            with wave.open(str(tmp/'word.wav'),'rb') as w:
                if w.getframerate()!=sr or w.getsampwidth()!=2 or w.getnchannels()!=1:raise RuntimeError('Unexpected channel/rate')
                raw=w.readframes(w.getnframes()); n=len(raw)//2
            if n<sr*.08:continue
            offset=len(pcm)//2/sr
            pcm.extend(gap);pcm.extend(raw);pcm.extend(gap)
            span=round((n+pad*2)/sr,4)
            cache[ph]=[round(offset,4),span];clips[c['id']]=cache[ph]
        if not clips:continue
        wav=tmp/'pack.wav'
        with wave.open(str(wav),'wb') as w:
            w.setnchannels(1);w.setsampwidth(2);w.setframerate(sr);w.writeframes(pcm)
        subprocess.run(['ffmpeg','-y','-loglevel','error','-i',str(wav),'-c:a','libmp3lame','-b:a','24k','-ar','16000','-ac','1',str(pack)],check=True)
        manifest[language]={'file':pack.name,'clips':clips,'duration':round(len(pcm)/2/sr,4),'type':'synthetic-phonetic','engine':'CMU Flite slt'}
        print(language,len(clips),pack.stat().st_size,flush=True)
(D/'audio-sim.json').write_text(json.dumps(manifest,ensure_ascii=False,separators=(',',':'))+'\n')
print('Total',sum(len(v['clips']) for v in manifest.values()),'clips',sum(p.stat().st_size for p in OUT.glob('sim-*.mp3')),'bytes')
