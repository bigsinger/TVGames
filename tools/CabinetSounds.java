import javax.sound.sampled.*;
import java.io.*;
import java.util.Random;
import static java.lang.Math.*;

/** 在仓库根目录运行。离线生成干声，32 kHz 单声道 PCM，不使用外部录音。 */
public final class CabinetSounds {
    static final int RATE=32000;
    final double[] v;
    CabinetSounds(){this(2);}
    CabinetSounds(int seconds){v=new double[RATE*seconds];}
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
        if(args.length>0&&args[0].equals("TVRift")){combat();return;}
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

        combat();
    }
    // 每拍四格，八小节为一轮。长度限制在单个 SoundPool 采样容量内。
    static void score(boolean boss)throws Exception{
        CabinetSounds song=new CabinetSounds(15);
        int beat=boss?375:420,bar=beat*4;
        int[] roots=boss?new int[]{38,38,34,33,38,41,36,33}:new int[]{40,40,36,38,40,43,36,35};
        int[][] lead=boss?new int[][]{
            {62,0,65,62,0,69,68,65},{62,0,0,57,62,65,0,0},
            {58,65,0,62,65,0,70,69},{64,0,61,0,57,0,61,64},
            {74,0,72,69,65,0,69,0},{65,0,67,69,72,69,0,65},
            {60,67,0,64,67,72,70,67},{69,0,64,61,57,61,64,67}
        }:new int[][]{
            {64,0,0,67,71,0,69,67},{64,0,59,62,64,0,0,0},
            {60,64,67,0,72,0,71,67},{69,0,66,62,69,0,0,62},
            {64,0,67,69,71,0,74,71},{67,0,62,67,71,0,69,67},
            {64,0,67,72,76,0,74,72},{71,0,66,63,59,0,62,63}
        };
        for(int b=0;b<8;b++){
            int root=roots[b];
            for(int i=0;i<16;i++){
                int at=b*bar+i*beat/4;
                if(i%8==0||i==6||boss&&i==11){
                    song.tone(at,166,50,193,.9,.7).hit(at,29,.51,.55);
                }
                if(i%8==4||(b%4==3&&i>=13)){
                    song.hit(at,147,.98,.7).tone(at,237,145,132,.40,.43)
                        .hit(at+14,122,.5,.36);
                }
                if(i%2==0||boss)song.hit(at,44,i%4==2?.34:.16,.99);
                if(i%2==0){
                    int k=i/2;
                    int bass=root+(k==3||k==7?7:k==2||k==5?12:0);
                    double base=440*pow(2,(bass-69)/12.);
                    song.tone(at,base,base,beat,.58,.86).tone(at,base*2,base*2,beat/2,.23,.95);
                    if(i==0||i==6||i==10){
                        double power=440*pow(2,(root-57)/12.);
                        song.tone(at,power,power,beat,.27,1).tone(at,power*1.5,power*1.5,beat,.19,1);
                    }
                    int key=lead[b][k];if(key==0)continue;
                    int life=k<7&&lead[b][k+1]==0?beat*2:beat;
                    double f=440*pow(2,(key-69)/12.);
                    song.tone(at,f,f,life,.38,.96).tone(at+5,f*.501,f*.50,life,.29,.6)
                        .tone(at+9,f*1.003,f*1.003,life,.13,.7);
                }
            }
        }
        int loop=8*bar*32;
        for(int j=loop;j<song.length;j++)song.v[j-loop]+=song.v[j];
        song.length=loop;song.save(boss?"tvrift_siege":"tvrift_march");
    }
    static void combat()throws Exception{
        // 短促火药头音、低频枪机、错开的金属尾音。
        new CabinetSounds().hit(0,93,1.24,.77).tone(0,286,97,119,.57,.45)
                .hit(11,112,.95,.29).hit(45,47,.57,.67).tone(48,1110,830,35,.10,.1).save("tvrift_shot");
        new CabinetSounds().hit(0,51,1,.92).tone(0,196,91,77,.57,.51)
                .hit(32,44,.5,.61).save("tvrift_burst");
        new CabinetSounds().hit(0,94,1.4,.74).tone(1,269,66,216,.65,.88)
                .hit(26,193,1.6,.47).hit(126,62,.46,.78).hit(156,68,.61,.44).save("tvrift_spread");
        new CabinetSounds().hit(0,151,1.24,.68).tone(0,335,106,179,.7,.22)
                .hit(27,322,1.78,.19).hit(62,282,.9,.35).tone(22,153,77,212,.3,.83).save("tvrift_rocket");
        new CabinetSounds().tone(0,1235,167,162,.58,.49).tone(8,745,118,198,.39,.61)
                .tone(16,299,66,132,.36,.68).hit(0,63,.92,.54).save("tvrift_laser");
        new CabinetSounds().tone(0,184,49,429,.86,.61).hit(0,171,1.7,.67)
                .hit(37,417,2.5,.31).tone(60,142,39,431,.7,.23)
                .hit(97,323,.98,.25).hit(158,372,.77,.34).save("tvrift_shell");
        new CabinetSounds().hit(0,173,1.7,.61).tone(3,174,49,362,.56,.68)
                .hit(31,401,2.4,.27).tone(73,119,40,374,.43,.32)
                .hit(126,234,1.1,.3).hit(197,224,.65,.16).save("tvrift_blast");
        new CabinetSounds().hit(0,47,.9,.92).tone(1,1531,740,71,.23,.4)
                .tone(7,627,257,84,.28,.87).save("tvrift_impact");
        new CabinetSounds().hit(0,96,1,.7).tone(0,365,118,121,.41,.67)
                .hit(43,108,.98,.81).tone(47,1846,1123,118,.12,.35)
                .hit(84,64,.8,.44).hit(130,121,.55,.7).save("tvrift_break");
        new CabinetSounds().notes(58,186,.86,62,66,69,74,78).hit(0,87,.4,.3).save("tvrift_rescue");
        new CabinetSounds().tone(0,202,73,199,.67,.79).hit(0,149,.95,.49)
                .hit(104,78,.72,.72).tone(108,245,110,166,.49,.75)
                .tone(180,97,245,366,.53,.94).tone(187,52,124,371,.39,.72).save("tvrift_board");
        new CabinetSounds().hit(0,176,.92,.24).hit(25,126,.9,.43)
                .tone(14,466,119,128,.16,.43).save("tvrift_slide");
        new CabinetSounds().tone(0,152,70,125,.64,.12).hit(1,78,.84,.33)
                .hit(24,109,.65,.48).save("tvrift_land");
        new CabinetSounds().tone(0,285,534,341,.55,.92).tone(3,427,800,338,.31,.77)
                .tone(183,286,535,352,.56,.86).tone(186,429,800,362,.25,.64).save("tvrift_siren");
        new CabinetSounds().tone(0,660,494,79,.65,.8).save("tvrift_tick");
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
        score(false);score(true);
    }
}
