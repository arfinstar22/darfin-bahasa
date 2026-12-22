package id.darfin.lingo;

import org.json.*;
import java.util.Locale;
import java.util.regex.*;

/** The same strict public-release contract used by the website. */
final class ReleaseInfo {
    static final String REPO="arfinstar22/darfin-bahasa";
    static final String API="https://api.github.com/repos/"+REPO+"/releases/latest";
    static final long MAX_BYTES=100L*1024*1024;
    final String version, url, sha256;
    final long code, size;
    private ReleaseInfo(String v,long c,String u,long s,String h){version=v;code=c;url=u;size=s;sha256=h;}
    static ReleaseInfo parse(JSONObject json) throws JSONException {
        if(json.optBoolean("draft")||json.optBoolean("prerelease"))throw new JSONException("Rilis belum publik");
        String tag=json.optString("tag_name");
        Matcher m=Pattern.compile("^v(\\d{1,2})\\.(\\d{1,2})\\.(\\d{1,2})(?:-b(\\d{1,8}))?$").matcher(tag);
        if(!m.matches())throw new JSONException("Versi rilis tidak valid");
        long code=m.group(4)==null?10000L*Long.parseLong(m.group(1))+1000L*Long.parseLong(m.group(2))+100L*Long.parseLong(m.group(3)):100000L+Long.parseLong(m.group(4));
        String version=tag.substring(1),base="https://github.com/"+REPO+"/releases/download/"+tag+"/";
        JSONArray assets=json.getJSONArray("assets");
        for(int i=0;i<assets.length();i++){
            JSONObject asset=assets.getJSONObject(i);String name=asset.optString("name"),url=asset.optString("browser_download_url"),digest=asset.optString("digest");
            long size=asset.optLong("size",-1);
            if((name.equals("DarfinLingo.apk")||name.equals("DarfinLingo-"+version+".apk"))&&asset.optString("state").equals("uploaded")&&url.equals(base+name)&&size>0&&size<=MAX_BYTES&&digest.matches("(?i)sha256:[a-f0-9]{64}")&&code>0)
                return new ReleaseInfo(version,code,url,size,digest.substring(7).toLowerCase(Locale.ROOT));
        }
        throw new JSONException("APK resmi belum tersedia");
    }
}
