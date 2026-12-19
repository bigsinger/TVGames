import java.io.*;
import java.util.Random;
import javax.sound.sampled.*;
import static java.lang.Math.*;

/** 离线合成。叠加共振分音、短促撞击与早期反射，导出电视和手机都能解码的 PCM。 */
public final class ArcadeSounds {
    static final int RATE=32000;
    static final double TAU=2*PI;
    static final double[] WOOD={1,.75,1.52,.34,2.54,.17,3.92,.08};
    static final double[] GLASS={1,.76,2.01,.25,2.72,.18,4.16,.086,5.45,.042};
    static final double[] STRING={1,.77,2,.34,3.01,.19,4.01,.09,5.02,.06};
    static final double[] AIR={1,.91,2.002,.12,3,.03};
    static final double[] METAL={1,.65,1.48,.18,2.13,.22,3.64,.15,5.32,.11};
    final Random random=new Random(218);
    final double[][] sample;
    final int n;
    ArcadeSounds(double duration){
        n=(int)(duration*RATE);sample=new double[2][n];
    }
    ArcadeSounds note(double at,double hz,double bend,double decay,double amp,double pan,double[] partials){
        for(int j=0;j<partials.length;j+=2){
            double ratio=partials[j],gain=partials[j+1]*amp;
            double life=decay/(1+.24*(ratio-1));
            double phase=0;
            for(int i=(int)(RATE*at),k=0;i<n&&k<life*RATE*7;i++,k++){
                double t=k/(double)RATE;
                phase+=TAU*ratio*hz*(1+bend*exp(-t*32))/RATE;
                double env=(1-exp(-t*520))*exp(-t/life);
                double s=gain*env*sin(phase);
                sample[0][i]+=s*(1-pan);sample[1][i]+=s*(1+pan);
            }
        }
        return this;
    }
    ArcadeSounds noise(double at,double decay,double amp,double lp){
        double low=0,bass=0;
        for(int i=(int)(at*RATE),k=0;i<n;i++,k++){
            double t=k/(double)RATE;
            low+=(random.nextDouble()*2-1-low)*lp;
            bass+=(low-bass)*.018;
            double s=(low-bass)*amp*exp(-t/decay)*min(1,t*1200);
            sample[0][i]+=s;sample[1][i]+=s;
        }
        return this;
    }
    void write(String name)throws IOException{write(name,false);}
    void write(String name,boolean loop)throws IOException{
        double peak=0;
        for(int i=0;i<n;i++)for(int c=0;c<2;c++){
            int d=c==0?983:1351;
            double dry=sample[c][i];
            double wet=(i>d?sample[1-c][i-d]*.12:0)+(i>2533?sample[c][i-2533]*.064:0);
            double v=loop?dry:(dry+wet)*min(1,(n-i-1)/650.);
            sample[c][i]=v;peak=max(peak,abs(v));
        }
        byte[] pcm=new byte[n*4];
        for(int i=0;i<n;i++)for(int c=0;c<2;c++){
            int z=(int)(25800*tanh(1.55*sample[c][i]/max(.001,peak)));
            pcm[i*4+c*2]=(byte)z;pcm[i*4+c*2+1]=(byte)(z>>8);
        }
        File file=new File("arcade/src/main/res/raw/arc_"+name+".wav");
        try(AudioInputStream in=new AudioInputStream(new ByteArrayInputStream(pcm),new AudioFormat(RATE,16,2,true,false),n)){
            AudioSystem.write(in,AudioFileFormat.Type.WAVE,file);
        }
    }
    static void tap(String id,double[] shape,double hz,double bend,double life,double noise)throws IOException{
        new ArcadeSounds(.066+life*5).note(0,hz,bend,life,.8,0,shape)
            .note(.006,hz*.502,.06,life*.68,.29,.11,AIR).noise(0,.015,noise,.49).write(id);
    }
    static void tune(String name,double[] shape,double step,double life,int... notes)throws IOException{
        ArcadeSounds a=new ArcadeSounds(notes.length*step+life*4);
        for(int i=0;i<notes.length;i++){
            double at=i*step,hz=440*pow(2,notes[i]/12.);
            a.note(at,hz,.006,life,1,.13*sin(2*i),shape).note(at+.011,hz*.501,.005,life*1.24,.32,-.08,STRING);
            if(i==notes.length-1)a.note(at,hz*.749,0,life,.32,.09,AIR);
        }
        a.write(name);
    }
    // 用整周期排气脉冲做首尾连续的声床，行驶时随车速变调。
    static void road()throws IOException{
        ArcadeSounds motor=new ArcadeSounds(1);
        for(int i=0;i<RATE;i++){
            double t=i*TAU/RATE,phase=46*t+.24*sin(3*t)+.10*sin(13*t);
            double hum=0;
            for(int j=1;j<=14;j++)hum+=sin(j*phase+.13*j*j)/(1+.15*j*j);
            double rasp=sin(139*t+.5*sin(6*t))+.5*sin(277*t+sin(4*t));
            // 每两次点火间有轻微强弱差，提升小扬声器能还原的中频。
            double pulse=pow(.5+.5*cos(phase),4)*(.77+.23*cos(phase*.5));
            double firing=pulse*(sin(6*phase)+.52*sin(9*phase)+.32*sin(13*phase));
            for(int c=0;c<2;c++)motor.sample[c][i]=hum*(.51+.1*sin(23*t))+.46*firing+.17*rasp+.04*sin((347+c*2)*t);
        }
        motor.write("cruise",true);
        ArcadeSounds skid=new ArcadeSounds(.46);
        double phase=0,low=0,hi=0;
        for(int i=0;i<skid.n;i++){
            double t=i/(double)RATE,u=i/(double)skid.n;
            phase+=(620+310*sin(PI*1.25*u)+30*sin(t*121)+15*sin(t*277))*TAU/RATE;
            low+=.48*(skid.random.nextDouble()*2-1-low);hi+=.12*(low-hi);
            double hiss=(low-hi)*.88+.34*sin(phase)+.125*sin(phase*1.51);
            double env=min(1,u*11)*pow(1-u,1.1)*(.81+.19*cos(t*96));
            for(int c=0;c<2;c++)skid.sample[c][i]=env*hiss;
        }
        skid.write("skid");
        new ArcadeSounds(.78).note(0,82,1.86,.106,1,0,WOOD).noise(0,.12,1.8,.32)
            .note(.046,167,.45,.076,.63,.22,METAL).noise(.115,.057,.7,.26)
            .note(.18,107,.35,.064,.5,-.27,WOOD).write("fender");
    }
    static void accents()throws IOException{
        tap("cursor",AIR,488,.12,.018,.095);
        tap("felt",WOOD,348,.13,.024,.33);
        tap("mallet",WOOD,533,.19,.046,.66);
        tap("rubber",WOOD,237,.94,.033,.77);
        tap("pluck",STRING,391,.044,.065,.13);
        tap("pearl",AIR,671,-.48,.072,.13);
        new ArcadeSounds(.36).noise(0,.015,.57,.42).note(0,221,.16,.049,.75,0,WOOD)
                .note(.009,577,.26,.027,.44,.13,METAL).noise(.014,.023,.26,.18).write("knock");
        new ArcadeSounds(.38).noise(.011,.065,.53,.11).note(.013,139,.25,.047,.38,-.15,WOOD)
                .noise(.081,.037,.36,.18).note(.11,193,.49,.032,.42,.12,WOOD).write("slide");
        new ArcadeSounds(.39).note(0,173,.67,.057,.83,0,WOOD).noise(0,.042,.4,.12)
                .note(.059,147,.16,.06,.68,.12,AIR).write("miss");
        ArcadeSounds stream=new ArcadeSounds(.48).noise(0,.23,.33,.071);
        for(int i=0;i<9;i++)stream.note(i*.037,384+i*38+82*sin(i*4),-.52,.034,.46,.21*cos(i),AIR);
        stream.write("pour");
        new ArcadeSounds(.37).noise(0,.043,.52,.39).note(.02,622,.09,.064,.56,-.08,GLASS)
                .note(.056,933,.07,.058,.4,.08,AIR).write("spark");
        tune("catch",WOOD,.048,.083,-5,2,7);
        tune("wave",AIR,.059,.083,0,4,7);
        tune("collect",STRING,.058,.101,-2,5,10);
        tune("chain",STRING,.064,.115,-5,2,7,11,14);
        tune("start",AIR,.052,.07,-9,-2,3);
        tune("rest",AIR,.061,.073,3,-2);
        tune("clear",WOOD,.121,.21,-9,-2,3,7,10,15);
        tune("returning",AIR,.18,.23,0,-2,-5,-9);
    }
    public static void main(String[] args)throws Exception{
        road();accents();
        // 引擎点火、升档、贴身超车与短刹车。
        for(int gear=0;gear<2;gear++){
            ArcadeSounds engine=new ArcadeSounds(.74);
            for(int k=0;k<12;k++){
                double x=k/12.,at=.75*x-.23*x*x,hz=70+gear*32+57*x;
                engine.note(at,hz,-.18,.042,(1-x*x)*.4,0,STRING).noise(at,.022,.32,.13);
            }
            engine.write(gear==0?"engine":"rev");
        }
        ArcadeSounds pass=new ArcadeSounds(.56);
        pass.noise(0,.23,.41,.075).note(.045,206,.24,.096,.3,-.38,AIR)
                .note(.12,134,.28,.094,.36,.39,AIR);
        ArcadeSounds brake=new ArcadeSounds(.43);
        brake.noise(0,.123,.35,.15).note(.016,290,.42,.045,.12,.07,AIR)
                .note(.065,116,.73,.064,.25,-.04,WOOD);
        for(ArcadeSounds clip:new ArcadeSounds[]{pass,brake}){
            for(int i=0;i<clip.n;i++){
                double envelope=min(1,i/(double)(clip==pass?2700:1100));
                for(int c=0;c<2;c++)clip.sample[c][i]*=envelope;
            }
        }
        pass.write("pass");brake.write("brake");
        tap("click",AIR,626,.14,.032,.045);tap("tap",WOOD,430,.09,.025,.24);
        tap("wood",WOOD,197,.47,.051,.46);tap("stone",WOOD,644,.17,.044,.53);
        tap("flick",GLASS,502,-.48,.051,.12);tap("glass",GLASS,781,.042,.062,.11);
        tune("crystal",GLASS,.048,.102,3,10);tune("bell",GLASS,.072,.135,3,10,15);
        tap("drop",AIR,1046,-.65,.056,.04);tap("bloop",AIR,675,-.76,.089,.045);
        new ArcadeSounds(.5).noise(0,.101,.73,.16).note(.13,601,-.7,.071,.54,.13,AIR).write("cast");
        ArcadeSounds splash=new ArcadeSounds(.74).noise(0,.18,.75,.17);
        for(int i=0;i<14;i++)splash.note(i*.027,340+i*359%740,-.5,.048,.17,i%2==0?.3:-.3,AIR);
        splash.write("splash");
        tune("ripple",AIR,.038,.071,3,8);tap("pulse",AIR,173,3.2,.044,.35);
        tap("metal",METAL,297,.48,.052,.5);tap("thud",WOOD,143,.49,.031,.75);
        new ArcadeSounds(.74).note(0,78,1.62,.113,1,0,METAL).noise(.002,.16,2.45,.16)
            .noise(.047,.075,1.5,.55).note(.07,113,.45,.107,.48,.15,WOOD).write("boom");
        tap("string",STRING,311,.02,.081,.065);tune("harp",STRING,.067,.124,0,7,12);
        tap("pizz",STRING,554,.048,.044,.083);tap("skip",STRING,522,-.55,.081,.018);
        // 拉弦、断梁、玻璃碎片、碎星分裂。将高频碎片分散在尾音的不同位置。
        new ArcadeSounds(.48).note(0,116,3.5,.086,1,-.12,STRING)
                .note(.012,147,2.4,.075,.63,.12,STRING).noise(0,.046,.47,.42).write("launch");
        new ArcadeSounds(.52).noise(0,.034,1.21,.53).note(.003,142,.48,.086,.71,.05,WOOD)
                .noise(.065,.036,.74,.65).note(.112,233,.21,.051,.48,-.1,WOOD)
                .note(.18,81,.95,.052,.4,.1,WOOD).write("timber");
        ArcadeSounds shard=new ArcadeSounds(.59).noise(0,.04,1.1,.74);
        for(int i=0;i<9;i++)shard.note(.008+i*.025,850+i*317%1083,.035,.047,.38-i*.022,(i%3-1)*.23,GLASS);
        shard.write("shard");
        new ArcadeSounds(.42).noise(0,.062,.57,.22).note(0,241,-.61,.073,.62,0,STRING)
                .note(.029,362,-.6,.063,.4,-.2,STRING).note(.044,482,-.6,.06,.32,.2,STRING).write("split");
        new ArcadeSounds(.51).noise(0,.037,1,.19).note(.064,559,.16,.091,.42,.06,METAL)
                .note(.058,194,.64,.046,.51,0,WOOD).noise(.058,.025,.34,.63).write("blade");
        tap("shot",AIR,178,3.4,.057,.26);tap("hit",WOOD,297,.53,.042,.52);
        new ArcadeSounds(.47).noise(0,.108,1.4,.29).note(0,134,.57,.077,1,0,WOOD).write("crash");
        tune("gem",GLASS,.061,.13,0,7,12);tap("pop",AIR,745,-.63,.047,.05);
        tune("lost",STRING,.212,.26,-2,-5,-7,-12);tune("win",STRING,.126,.265,-9,-5,-2,3,7,10,15);
        tune("chord",GLASS,.079,.166,-5,2,7,14);tap("jump",AIR,504,-.57,.084,.03);
    }
}
