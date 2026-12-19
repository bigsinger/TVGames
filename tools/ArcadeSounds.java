import java.io.*;
import javax.sound.sampled.*;
import static java.lang.Math.*;

public class ArcadeSounds {
    static final int RATE=22050;
    static void tone(String name,double duration,double sweep,double noise,int... notes)throws Exception{
        int n=(int)(duration*RATE);
        byte[] data=new byte[n*2];
        double phase=0,filtered=0;
        java.util.Random source=new java.util.Random(9);
        for(int i=0;i<n;i++){
            double t=(double)i/n,u=t*notes.length;
            int j=(int)u;
            double f=notes[j]*pow(2,sweep*(u-j));
            phase+=2*PI*f/RATE;
            filtered=filtered*.78+source.nextDouble()-.5;
            double wave=sin(phase)+.19*sin(2*phase)+.08*sin(phase*3)+filtered*noise;
            double env=min(1,(u-j)*36)*pow(1-(u-j),1.5);
            int v=(int)(min(1,max(-1,env*wave*.48))*26000);
            data[i*2]=(byte)v;data[i*2+1]=(byte)(v>>8);
        }
        File file=new File("arcade/src/main/res/raw/arc_"+name+".wav");file.getParentFile().mkdirs();
        try(AudioInputStream in=new AudioInputStream(new ByteArrayInputStream(data),new AudioFormat(RATE,16,1,true,false),n)){
            AudioSystem.write(in,AudioFileFormat.Type.WAVE,file);
        }
    }
    public static void main(String[] args)throws Exception{
        tone("tap",.053,-.4,.31,518);tone("wood",.11,-1.2,.53,187);
        tone("stone",.105,-.46,.39,524,334);
        tone("flick",.099,.9,.065,596);tone("glass",.117,-.19,.04,1028);
        tone("crystal",.154,.01,0,784,1175);tone("bell",.285,0,0,1047,1319,1568);
        tone("drop",.068,1.31,.04,360);tone("cast",.23,-1.5,.72,572,349);
        tone("splash",.43,-.84,1.21,213,161,103);tone("ripple",.13,1,.07,420,622);
        tone("bloop",.16,1.7,.05,196);
        tone("pulse",.093,-2.6,.65,667);tone("metal",.103,-1.6,.86,630);
        tone("boom",.42,-2.15,2.02,118,86);tone("thud",.074,-.6,1.46,172);
        tone("string",.138,-.05,.12,311);tone("harp",.267,0,0,659,988,1319);
        tone("pizz",.09,-.14,.03,554);tone("skip",.15,.41,0,349,523);
        tone("click",.072,-.3,0,795);tone("shot",.104,-2.4,.18,1120);
        tone("hit",.09,-1,.85,302);tone("crash",.38,-2.3,2.3,144);
        tone("gem",.25,.1,0,880,1320,1760);tone("pop",.145,.85,0,420);
        tone("lost",.72,-.14,.1,440,349,294,196);
        tone("win",1.04,.02,0,523,659,784,1047,784,1319,1568);
        tone("chord",.42,.01,0,523,659,784,988);tone("jump",.18,1.66,0,247);
    }
}
