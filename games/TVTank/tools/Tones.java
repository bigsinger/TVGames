import java.io.*;
import java.util.Random;
import javax.sound.sampled.*;

public class Tones {
    static void tone(String file,int ms,double noise,int... pitches) throws Exception {
        Random rnd=new Random(9);
        int frames=ms*22050/1000;
        byte[] data=new byte[frames*2];
        double phase=0, hiss=0;
        for(int i=0;i<frames;i++) {
            double t=(double)i/frames;
            double f=pitches[(int)(t*pitches.length)];
            phase+=f*(noise>0?1-.72*t:1)/22050;
            hiss=.65*hiss+.35*(rnd.nextDouble()*2-1);
            double wave=Math.sin(phase*Math.PI*2)*.6+(phase%1<.4?.4:-.4);
            int v=(int)(13000*(wave*(1-noise)+2*noise*hiss)*(1-t)*Math.min(i/50.,1));
            data[2*i]=(byte)v;data[2*i+1]=(byte)(v>>8);
        }
        try(AudioInputStream in=new AudioInputStream(new ByteArrayInputStream(data),
                new AudioFormat(22050,16,1,true,false),frames)) {
            AudioSystem.write(in,AudioFileFormat.Type.WAVE,new File("game/src/main/res/raw/tank_"+file+".wav"));
        }
    }
    public static void main(String[] args) throws Exception {
        tone("select",85,0,660,990);
        tone("shoot",125,.35,320,190,140);
        tone("impact",80,.8,230);
        tone("explode",400,.76,112,89,70);
        tone("pickup",370,0,523,659,784,1047);
        tone("clear",821,0,523,659,784,1047,784,1047,1318,1568);
        tone("defeat",790,0,392,370,330,293,262,196,147);
    }
}
