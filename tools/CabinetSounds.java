import javax.sound.sampled.*;
import java.io.*;
import java.util.Random;
import static java.lang.Math.*;

/** 在仓库根目录运行。离线生成干声，32 kHz 单声道 PCM，不使用外部录音。 */
public final class CabinetSounds {
    static final int RATE=32000;
    final double[] v=new double[RATE*2];
    final Random random=new Random(519);
    int length;
    // 脉冲波只保留低阶奇次泛音，衰减尾部逐渐接近正弦。
    CabinetSounds tone(int ms, double freq, double end, int life, double amp, double edge){
        int start=ms*32;
        double phase=0;
        for(int j=0;j<life*32;j++) {
            double f=j/(life*32.0), a=exp(-5*f);
            phase+=2*PI*(end+(freq-end)*a)/RATE;
            v[start+j]+=amp*a*min(1,j/57.0)*min(1,(life*32-j)/120.0)*
                    (sin(phase)+edge*sqrt(a)*(.30*sin(3*phase)+.16*sin(5*phase)+.08*sin(7*phase)));
        }
        length=max(length,start+life*32);
        return this;
    }
    CabinetSounds hit(int ms, int life, double amp, double cutoff){
        int start=ms*32;
        double filter=0,base=0;
        for(int j=0;j<life*32;j++){
            filter+=cutoff*(random.nextDouble()*2-1-filter);
            base+=.034*(filter-base);
            v[start+j]+=(filter-base)*amp*exp(-6.0*j/(life*32))*min(1,j/17.);
        }
        length=max(length,start+life*32);
        return this;
    }
    CabinetSounds notes(int ms,int life,double edge,int... keys){
        int i=0;
        for(int key:keys){
            double hz=440*pow(2,(key-69)/12.);
            tone(i*ms,hz,hz,life,.68,edge);
            tone(i*ms+4,hz*.5,hz*.5,life,.17,0);
            i++;
        }
        return this;
    }
    void save(String name)throws Exception{
        double peak=.01;
        for(int i=0;i<length;i++)peak=max(peak,abs(v[i]));
        byte[] bytes=new byte[length*2];
        for(int i=0;i<length;i++){
            int sample=(int)(22800*tanh(1.4*v[i]/peak)*min(1,(length-i)/128.));
            bytes[i*2]=(byte)sample;bytes[i*2+1]=(byte)(sample>>8);
        }
        String module=name.startsWith("blocks_")?"TVTetris":"TVRift";
        File file=new File("games/"+module+"/game/src/main/res/raw/"+name+".wav");
        file.getParentFile().mkdirs();
        try(AudioInputStream stream=new AudioInputStream(new ByteArrayInputStream(bytes),
                new AudioFormat(RATE,16,1,true,false),length)){
            AudioSystem.write(stream,AudioFileFormat.Type.WAVE,file);
        }
    }
    public static void main(String[] args)throws Exception{
        new CabinetSounds().tone(0,550,433,46,.5,.2).hit(0,24,.35,.5).save("blocks_shift");
        new CabinetSounds().tone(0,530,523,59,.54,.48).tone(25,790,784,76,.39,.35).save("blocks_turn");
        // 锁定时先听见接触面，再听到空腔和短促回弹。
        new CabinetSounds().hit(0,38,.64,.63).tone(0,224,145,126,.92,.25)
                .tone(1,482,385,54,.30,.15).hit(19,44,.53,.34).tone(22,286,241,65,.29,.08).save("blocks_lock");
        new CabinetSounds().notes(64,160,.68,67,72).save("blocks_one");
        new CabinetSounds().notes(64,170,.68,67,72,76).save("blocks_two");
        new CabinetSounds().notes(64,180,.68,67,72,76,79).save("blocks_three");
        new CabinetSounds().notes(66,202,.72,60,64,67,72,76,79,84).save("blocks_four");
        new CabinetSounds().notes(118,250,.36,64,60,55,48).save("blocks_finish");
        new CabinetSounds().notes(85,240,.55,60,64,67,76,72,79).save("blocks_win");
        new CabinetSounds().notes(55,129,.38,60,67,72).save("blocks_start");
        new CabinetSounds().notes(65,145,.38,67,60).save("blocks_pause");

        new CabinetSounds().tone(0,660,494,79,.65,.8).save("tvrift_tick");
        new CabinetSounds().hit(0,51,1,.66).tone(0,443,154,87,.58,.94)
                .tone(3,163,84,87,.52,.22).save("tvrift_shot");
        new CabinetSounds().hit(0,67,.82,.79).tone(0,895,388,86,.52,.79).save("tvrift_impact");
        new CabinetSounds().hit(0,257,1,.45).tone(0,220,44,320,.58,.72)
                .hit(41,256,.91,.22).tone(52,150,43,256,.4,.72).save("tvrift_blast");
        new CabinetSounds().notes(48,142,.9,71,76,83).save("tvrift_pickup");
        new CabinetSounds().tone(0,260,89,204,.6,.9).tone(51,205,66,237,.64,.88)
                .hit(0,245,.68,.3).save("tvrift_hurt");
        new CabinetSounds().notes(113,293,.94,56,51,47,44,39).save("tvrift_lost");
        new CabinetSounds().notes(94,299,.95,59,66,71,74,73,78,83).save("tvrift_win");
        new CabinetSounds().tone(0,253,85,196,.76,.86).hit(0,100,.64,.5)
                .hit(19,240,.7,.32).tone(53,343,62,205,.32,.9).save("tvrift_cannon");
        new CabinetSounds().tone(0,222,622,172,.7,.74).hit(0,63,.37,.37).save("tvrift_leap");
        new CabinetSounds().notes(66,160,.8,54,59,62,66).save("tvrift_start");
        new CabinetSounds().notes(65,155,.69,66,59).save("tvrift_pause");
    }
}
