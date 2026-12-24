package id.darfin.lingo.studio;
import java.nio.*;
final class PcmTest{
 public static void main(String[] args){
  short[] samples=new short[16000*5];for(int i=32000;i<38400;i++)samples[i]=5000;for(int i=41600;i<48000;i++)samples[i]=2000;
  short[] trimmed=Pcm.trim(samples);if(trimmed.length<21000||trimmed.length>22500)throw new AssertionError("Trim length "+trimmed.length);
  if(trimmed[0]!=0||trimmed[trimmed.length-1]!=0)throw new AssertionError("Padding");
  byte[] wav=Pcm.wav(trimmed);if(wav.length!=44+trimmed.length*2||ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN).getInt(24)!=16000)throw new AssertionError("WAV");
  try{Pcm.trim(new short[16000]);throw new AssertionError("Silence accepted");}catch(IllegalArgumentException expected){}
  System.out.println("PCM trim, padding, silence rejection and WAV: PASS");
 }
}
