#!/usr/bin/env python3
"""Curated NusaX parallel corpus subset; original text retained."""
import csv, json, sys
from pathlib import Path
indices={1,10,13,24,31,44,51,54,65,73,109,115,142,146,168,201,203,205,234,241,255,264,280,301,310,332,333,360,363,372}
codes={"english":"en","javanese":"jv","sundanese":"su","buginese":"bug","balinese":"ban","acehnese":"ace","minangkabau":"min","toba_batak":"bbc","banjarese":"bjn","madurese":"mad","ngaju":"nij"}
rows=list(csv.DictReader(open(sys.argv[1],encoding="utf-8",newline="")))
out={code:[] for code in codes.values()}
for i,r in enumerate(rows):
    if i not in indices: continue
    for col,code in codes.items():
        if r.get(col) and r.get("indonesian"):
            out[code].append({"id":f"nusax-test-{i}-{code}","term":r[col].strip(),"meaning":r["indonesian"].strip(),"source":"nusax","row":i})
Path("public/data/nusax.json").write_text(json.dumps(out,ensure_ascii=False,separators=(",",":")),encoding="utf-8")
print({k:len(v) for k,v in out.items()})
