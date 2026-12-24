package id.darfin.lingo.studio;
import java.nio.*;
import java.util.*;
final class Pcm {
 static final int RATE=16000, MAX_SECONDS=12, COUNTDOWN=3;
 static short[] trim(short[] samples){
  int size=320,n=(samples.length+size-1)/size;
  if(samples.length<3520)throw new IllegalArgumentException("Rekaman terlalu singkat.");
  double[] rms=new double[n]; double peak=0;
  for(int j=0;j<n;j++){double sum=0;int a=j*size,b=Math.min(samples.length,a+size);for(int i=a;i<b;i++){double v=samples[i]/32768.0;sum+=v*v;}rms[j]=Math.sqrt(sum/(b-a));peak=Math.max(peak,rms[j]);}
  double threshold=Math.max(.0012,Math.min(.008,peak*.07));int a=0,b=n-1;while(a<n&&rms[a]<threshold)a++;if(a==n)throw new IllegalArgumentException("Suara belum terdeteksi. Coba lagi.");while(b>a&&rms[b]<threshold)b--;
  return Arrays.copyOfRange(samples,Math.max(0,a*size-2880),Math.min(samples.length,(b+1)*size+2880));
 }
 static byte[] wav(short[] samples){
  ByteBuffer b=ByteBuffer.allocate(44+samples.length*2).order(ByteOrder.LITTLE_ENDIAN);
  b.put(new byte[]{82,73,70,70}).putInt(36+samples.length*2).put(new byte[]{87,65,86,69,102,109,116,32}).putInt(16).putShort((short)1).putShort((short)1).putInt(RATE).putInt(RATE*2).putShort((short)2).putShort((short)16).put(new byte[]{100,97,116,97}).putInt(samples.length*2);for(short s:samples)b.putShort(s);return b.array();
 }
}
