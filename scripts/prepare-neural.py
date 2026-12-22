"""Create reusable MP3 assets from licensed Piper voice models.

This process runs offline after fetching the model. No private user input is sent
to a service. Model licenses are checked before synthesis.
"""
import hashlib, json, pathlib, re, subprocess, sys, tempfile, urllib.request, wave
from urllib.parse import quote
from piper import PiperVoice
from imageio_ffmpeg import get_ffmpeg_exe
FFMPEG=get_ffmpeg_exe()

base='https://huggingface.co/rhasspy/piper-voices/resolve/main/'
source='https://huggingface.co/rhasspy/piper-voices/blob/main/'
# Prefer the classical Arabic (ClArTTS, CC BY 4.0) model. Match dialect where defined.
models={
 'ar':['ar_JO-clartts-medium'],
 'de':['de_DE-thorsten-medium'],
 'fr':['fr_FR-siwis-medium'],
 'es':['es_ES-sharvard-medium'],
 'en':['en_US-ljspeech-medium','en_US-amy-medium','en_US-ryan-medium','en_US-lessac-medium'],
 'pt':['pt_BR-faber-medium','pt_BR-edresson-medium'],
 'it':['it_IT-riccardo-x_low','it_IT-paola-medium'],
 'nl':['nl_NL-mls_5809-low','nl_NL-mls-medium'],
 'tr':['tr_TR-dfki-medium','tr_TR-fahrettin-medium'],
 'zh':['zh_CN-huayan-medium'],
 'ja':['ja_JP-kokoro-medium'],
 'ko':['ko_KR-kss-medium']
}
root=pathlib.Path('public')
audio=root/'audio'/'neural'
audio.mkdir(parents=True,exist_ok=True)
catalog=json.loads(subprocess.check_output(['node','scripts/prepare-neural.mjs']))
manifest={}
def fetch(url):
 req=urllib.request.Request(url,headers={'User-Agent':'DarfinLingo/4.1 audio build (public course)'})
 with urllib.request.urlopen(req,timeout=120) as r:return r.read()
def model_path(name):
 locale,person,quality=name.split('-',2)
 return f'{locale.split("_")[0]}/{locale}/{person}/{quality}/'
def license_of(card,name):
 text=card.lower()
 # Exclude unknown or noncommercial datasets. ClArTTS is independently
 # documented as CC BY 4.0 in its corpus card.
 if name=='ar_JO-clartts-medium' and ('clartts' in text or 'clar tts' in text):
  if not re.search(r'non.commercial|cc.by.nc|cc.by.nd',text):
   return 'CC BY 4.0','https://creativecommons.org/licenses/by/4.0/'
 for line in text.splitlines():
  if 'license' not in line or re.search(r'non.commercial|cc.by.nc|cc.by.nd|unknown|no license',line):continue
  if 'public domain' in line:return 'Public domain','https://creativecommons.org/publicdomain/mark/1.0/'
  if 'cc0' in line:return 'CC0','https://creativecommons.org/publicdomain/zero/1.0/'
  m=re.search(r'cc[ -]by(?:[ -](sa))?[ -]*([34]\.0)',line)
  if not m:m=re.search(r'creativecommons\.org/licenses/by(-sa)?/([34]\.0)',line)
  if m:
   a='by-sa' if m[1] else 'by';v=m[2]
   return 'CC '+a.upper()+' '+v,f'https://creativecommons.org/licenses/{a}/{v}/'
  if 'apache' in line:return 'Apache 2.0','https://www.apache.org/licenses/LICENSE-2.0'
 return None
for lang in sys.argv[1:] or models:
 for name in models[lang]:
  path=model_path(name)
  try:
   card=fetch(base+path+'MODEL_CARD').decode()
   lic=license_of(card,name)
   if not lic:print('Skipped unclear/restricted license',name,card[:250],flush=True);continue
   print('Model',name,lic,flush=True)
   with tempfile.TemporaryDirectory() as tmp:
    tmp=pathlib.Path(tmp)
    model=tmp/(name+'.onnx')
    model.write_bytes(fetch(base+path+name+'.onnx'))
    config=pathlib.Path(str(model)+'.json');config.write_bytes(fetch(base+path+name+'.onnx.json'))
    voice=PiperVoice.load(str(model))
    for c in catalog[lang]:
     id=c['id']; target=audio/(id+'.mp3')
     if not re.fullmatch(r'[a-zA-Z0-9_-]+',id):raise ValueError(id)
     wav=tmp/'clip.wav'
     with wave.open(str(wav),'wb') as w:voice.synthesize_wav(c['term'],w)
     subprocess.run([FFMPEG,'-y','-v','error','-i',str(wav),'-codec:a','libmp3lame','-b:a','48k',str(target)],check=True)
     if target.stat().st_size<500:raise RuntimeError('Empty audio '+id)
     manifest[id]={'lang':lang,'term':c['term'],'file':'audio/neural/'+target.name,'model':name,'license':lic[0],'licenseUrl':lic[1],'sourcePage':source+path+'MODEL_CARD','kind':'generated'}
    print(lang,'generated',len(catalog[lang]),flush=True)
   break
  except Exception as err:
   print('Model unavailable',name,str(err)[:250],flush=True)
   for id in [k for k,v in manifest.items() if v['lang']==lang]:
    manifest.pop(id);(audio/(id+'.mp3')).unlink(missing_ok=True)
   for c in catalog[lang]:(audio/(c['id']+'.mp3')).unlink(missing_ok=True)
 else:
  print('No licensed usable model for',lang,flush=True)
if not manifest:raise SystemExit('No usable models')
(root/'data'/'audio-neural.json').write_text(json.dumps(manifest,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
print('Total neural assets',len(manifest),flush=True)
