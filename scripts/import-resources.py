#!/usr/bin/env python3
"""Create review-only candidate JSON from downloaded open resources.
No automatic publication. Keep Tatoeba authors/IDs and Kaikki source entry.
"""
import argparse, csv, json, gzip
from collections import defaultdict
from pathlib import Path
CODES={'eng':'en','jpn':'ja','kor':'ko','cmn':'zh','ara':'ar','deu':'de','fra':'fr','spa':'es','jav':'jv','sun':'su','bug':'bug','ban':'ban','ace':'ace','min':'min','bbc':'bbc','bjn':'bjn','mad':'mad','nij':'nij'}
p=argparse.ArgumentParser()
p.add_argument('--sentences',help='Extracted Tatoeba sentences_detailed.csv (TSV)')
p.add_argument('--links',help='Extracted links.csv (TSV)')
p.add_argument('--kaikki',help='Indonesian Wiktionary raw JSONL or JSONL.gz')
p.add_argument('--limit',type=int,default=100,help='Max candidates per language per source')
p.add_argument('--out',default='review-candidates.json')
a=p.parse_args()
if (a.sentences is None)!=(a.links is None): p.error('Supply both --sentences and --links')
if not a.sentences and not a.kaikki:p.error('Supply at least one source')
if not 1<=a.limit<=10000:p.error('limit must be between 1 and 10000')
out=defaultdict(list)
counts=defaultdict(int)
if a.sentences:
    sentences={}
    with open(a.sentences,encoding='utf-8',newline='') as f:
        for row in csv.reader(f,delimiter='\t'):
            if len(row)>=4 and row[1] in {*CODES,'ind'} and row[3] and row[3]!='\\N' and len(row[2])<=250:
                sentences[row[0]]=row[:4]
    seen=set()
    with open(a.links,encoding='utf-8',newline='') as f:
        for row in csv.reader(f,delimiter='\t'):
            if len(row)<2:continue
            x,y=(sentences.get(i) for i in row[:2])
            if not x or not y:continue
            if x[1]=='ind':x,y=y,x
            if y[1]!='ind' or x[1] not in CODES:continue
            code=CODES[x[1]]
            if (x[0],y[0]) in seen or counts[('tatoeba',code)]>=a.limit:continue
            seen.add((x[0],y[0])); counts[('tatoeba',code)]+=1
            out[code].append({'id':f'tatoeba-{x[0]}-{y[0]}','term':x[2],'meaning':y[2],'source':'tatoeba','authors':[x[3],y[3]],'urls':[f'https://tatoeba.org/en/sentences/show/{x[0]}',f'https://tatoeba.org/en/sentences/show/{y[0]}'],'license':'CC BY 2.0 FR (verify sentence-specific license before publishing)','status':'review'})
if a.kaikki:
    opener=gzip.open if a.kaikki.endswith('.gz') else open
    with opener(a.kaikki,'rt',encoding='utf-8') as f:
        for line in f:
            try:e=json.loads(line)
            except json.JSONDecodeError:continue
            code=e.get('lang_code')
            code=CODES.get(code,code)
            if code not in CODES.values() or not e.get('word') or counts[('kaikki',code)]>=a.limit:continue
            glosses=[g for s in e.get('senses',[]) for g in s.get('glosses',[]) if isinstance(g,str)]
            if not glosses:continue
            counts[('kaikki',code)]+=1
            out[code].append({'id':f'kaikki-{code}-{counts[("kaikki",code)]}','term':e['word'],'meaning':glosses[0],'source':'kaikki-idwiktionary','source_page':e.get('word'),'source_url':'https://kaikki.org/idwiktionary/rawdata.html','license':'Wiktionary licensing; verify attribution and applicable license before publishing','status':'review'})
Path(a.out).write_text(json.dumps(out,ensure_ascii=False,indent=2),encoding='utf-8')
print({k:len(v) for k,v in out.items()})
