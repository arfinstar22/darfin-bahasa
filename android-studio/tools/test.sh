#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
javac -encoding UTF-8 -d "$dir" android-studio/src/main/java/id/darfin/lingo/studio/Pcm.java android-studio/tools/PcmTest.java
java -cp "$dir" id.darfin.lingo.studio.PcmTest
node android-studio/tools/catalog.mjs "$dir/catalog"
node --input-type=module - "$dir/catalog" <<'JS'
import fs from 'node:fs';import assert from 'node:assert/strict';
const catalog=JSON.parse(fs.readFileSync(process.argv[2]+'/catalog.json'));
const template=JSON.parse(fs.readFileSync(process.argv[2]+'/template.json'));
assert.equal(catalog.length,31);assert.equal(catalog.reduce((n,l)=>n+l.items.length,0),10611);
assert.equal(Object.values(template).flatMap(s=>s.split('|')).length,270);
console.log('Catalog 31 languages, 10611 entries, 270 prompts: PASS');
JS
