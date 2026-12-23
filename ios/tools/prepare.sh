#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
node android/tools/catalog.mjs ios/Generated/lessons.json
node --input-type=module <<'JS'
import fs from "node:fs";
const assets="ios/Generated/Assets.xcassets";
fs.mkdirSync(assets,{recursive:true});
const write=(path,data)=>fs.writeFileSync(path,JSON.stringify(data,null,2));
write(assets+"/Contents.json",{info:{author:"xcode",version:1}});
for(const mood of ["wowo","wowo_happy","wowo_sad","wowo_think","wowo_listen","wowo_combo","wowo_finish"]){
 const folder=assets+"/"+mood+".imageset";fs.mkdirSync(folder,{recursive:true});
 fs.copyFileSync("android/src/main/res/drawable-nodpi/"+mood+".png",folder+"/art.png");
 write(folder+"/Contents.json",{images:[{filename:"art.png",idiom:"universal"}],info:{author:"xcode",version:1}});
}
const icon=assets+"/AppIcon.appiconset";fs.mkdirSync(icon,{recursive:true});
write(icon+"/Contents.json",{images:[{filename:"AppIcon.png",idiom:"universal",platform:"ios",size:"1024x1024"}],info:{author:"xcode",version:1}});
JS
# Remove alpha from the app icon and generate the required 1024px asset.
if command -v sips >/dev/null 2>&1; then
  sips -s format jpeg -s formatOptions best -z 1024 1024 public/icon-512.png --out "${TMPDIR:-/tmp}/darfin-icon.jpg" >/dev/null
  sips -s format png "${TMPDIR:-/tmp}/darfin-icon.jpg" --out ios/Generated/Assets.xcassets/AppIcon.appiconset/AppIcon.png >/dev/null
  rm -f "${TMPDIR:-/tmp}/darfin-icon.jpg"
else
  python3 - <<'PYICON'
from PIL import Image
img=Image.open("public/icon-512.png").convert("RGBA").resize((1024,1024),Image.Resampling.LANCZOS)
bg=Image.new("RGBA",img.size,"#164c3e")
bg.alpha_composite(img)
bg.convert("RGB").save("ios/Generated/Assets.xcassets/AppIcon.appiconset/AppIcon.png")
PYICON
fi
