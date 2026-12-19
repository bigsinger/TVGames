package com.bigsinger.tvrun;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("风行信使","飞跃山海",M,
              new String[]{"雨林投递","云岛探险","日落屋脊","星夜长跑"},
              new String[]{"自动奔跑，跳过三段断桥","收齐三枚印章抵达驿站","跳过路障，下滑穿过横杆","收集信封，挑战无限里程"});
    }

    float x=100,y=500,vx,vy,home=100,shot=-1;
    int hp=3,slide,grace=6,buffer,inv,air,letters,stamps,run;
    boolean[] taken=new boolean[256],gone=new boolean[48],seals=new boolean[3];
    int span(){return mode==3?4000:3240+level*180;}
    float pace(){return min(5.2f,4.05f+level*.21f);}
    public void init(){keys=mode==1?"左右跑 · 上跳":"上跳 · 下滑铲";confirm="跳跃";hud();}
    void hud(){
        status="体力 "+hp+" / 3";
        detail=mode==1?"印章 "+stamps+" / 3":(run+(int)(x/10))+" 米 · 信件 "+letters;
    }
    int base(int i){
        // 无尽模式中只变化每段的局部偏移，避免高关卡把所有障碍移出终点。
        return 315+i*615+(mode==3?1+(level-1)%12:level)*12;
    }
    int hazard(int i){return mode==2&&i%2==0?2:(i+level)%3==1?0:1;}
    boolean gap(float u){
        for(int i=0;i<6;i++)if(hazard(i)==0&&u>base(i)&&u<base(i)+75)return true;
        return false;
    }
    public void key(int k){
        if(k==A||k==U)buffer=9;
        if(k==D&&grace>0)slide=52;
        if(mode==1&&(k==L||k==R)){vx=4.8f*DX[k];air=16;}
    }
    void hurt(boolean pit){
        if(inv==0||pit){hp--;fx(3);inv=90;if(hp==0){note="信件暂存驿站";end(false);return;}}
        if(pit){x=home;y=500;vx=vy=0;grace=6;}
    }
    int bug(int i){return base(i)+321;}
    float platform(int i,int j){return bug(i*2)+j*151-110;}
    void reset(){
        x=home=100;y=500;vx=vy=0;stamps=0;shot=-1;
        Arrays.fill(taken,false);Arrays.fill(gone,false);Arrays.fill(seals,false);
    }
    void land(float lastY,float top,float a,float width){
        if(x>=a&&x<a+width&&vy>=0&&lastY<=top&&y>=top){vy=0;y=top;grace=7;}
    }
    public void step(){
        if(inv>0)inv--;
        if(slide>0)slide--;
        if(mode!=1)vx=held==L?0:pace();
        else if(held==L||held==R){vx=4.8f*DX[held];air=16;}
        else if(--air<=0&&grace>0)vx*=.68f;
        if(buffer>0&&grace>0){vy=-13.8f;grace=buffer=slide=0;fx(9);}
        if(buffer>0)buffer--;if(grace>0)grace--;
        float old=y;
        x=clip(x+vx,31,span()+6);vy+=.61f;y+=vy;
        if(!gap(x)){
            land(old,500,0,span()+32);
            if(y==500&&!gap(x+130)&&!gap(x-30)&&x>home+205)home=x;
        }
        if(mode==1)for(int i=0;i<3;i++){
            for(int j=0;j<2;j++)land(old,411-j*95,platform(i,j),146);
            if(!seals[i]&&dist(x,y-36,platform(i,1)+73,276)<53){
                seals[i]=true;score+=250;stamps++;fx(4);
            }
        }
        if(y>685){hurt(true);return;}
        if(shot>=0){shot+=12;if(shot>x+600)shot=-1;}
        for(int i=0;i<6;i++){
            float d=base(i)-x;
            if(hazard(i)==1&&abs(d)<26&&y>461&&inv==0)hurt(false);
            if(hazard(i)==2&&abs(d)<49&&y>411&&slide==0&&inv==0)hurt(false);
            if(mode==0&&!gone[i]){
                if(shot<0&&bug(i)>x&&bug(i)-x<245&&y>472){shot=x+15;fx(1);}
                if(shot>=0&&abs(shot-bug(i))<16){gone[i]=true;shot=-1;score+=80;fx(5);}
                else if(abs(x-bug(i))<32&&y>470)hurt(false);
            }
        }
        for(int i=0;i<36;i++)if(!taken[i]&&dist(x,y-36,200+90*i,mailY(i))<47){
            taken[i]=true;letters++;score+=25;fx(4);
        }
        if(result!=0)return;
        if(x>=span()){
            if(mode==1&&stamps<3){if(notice==0)msg("还有印章在蓝色浮台上");return;}
            score+=500;run+=span()/10;
            if(mode!=3&&level==3){note="山海来信已送达";end(true);}
            else{level++;reset();fx(8);msg("下一站   ·   第 "+level+" 段");}
        }
        hud();
    }
    int mailY(int i){return i%6==2||i%6==3?345:455;}
    void fox(P p,float a,float b,float scale,int frame){
        p.at(a,b,scale);
        float d=9*sinf(frame*.24f);
        p.poly(0xcf5528,-2,-31,-43,-18,-66,-46,-36,-41);
        p.poly(W,-66,-46,-39,-43,-48,-27);
        p.line(-9,-21,-10-d,-3,11,INK);p.line(9,-21,10+d,-3,11,INK);
        p.box(-19,-47,36,36,0x368ac1,11);p.box(-23,-45,16,27,Y,5);
        p.poly(O,-17,-51,-18,-84,0,-73,17,-86,23,-57,32,-52,10,-38,-12,-40);
        p.poly(W,0,-55,28,-55,10,-40,0,-42);p.dot(13,-62,4,INK);p.dot(29,-54,4,INK);
        p.poly(F,6,-44,-13,-37,-56,-60,-28,-56);p.pop();
    }
    void sky(P p,float offset){
        p.grad(mode==3?0x151441:mode==2?0xc35465:0x278abb,mode==3?0x514b93:0xffd995);
        p.dot(611,131,72,mode==3?W:0xffebae);
        for(int i=0;i<9;i++){
            float u=i*143-(offset*.17f)%143-90;
            p.poly(0x597598,u-200,510,u,170+i*49%177,u+200,510);
            p.oval(u,112+i*47%100,67,13,mode==3?0x514d93:0xffefcf);
        }
        for(int i=0;i<15;i++){
            float u=i*82-(offset*.45f)%82-100;
            if(mode>=2){
                p.rect(u,285+i%4*46,82,300,0x343555);
                for(int j=0;j<6;j++)p.rect(u+20,296+i%4*46+j*30,15,10,0x966881);
            }else{
                p.oval(u,500,100,155-i%4*28,0x196660);p.dot(u+16,464,70,0x308066);
            }
        }
    }
    void mail(P p,float x,float y){
        p.tile(x-16,y-10,32,20,Y,3);p.poly(W,x-15,y-8,x+15,y-8,x,y+2);
    }
    public void paint(P p){
        float camera=clip(x-222,0,span()-650);
        sky(p,camera);p.at(-camera,0,1);
        for(int i=(int)camera/24;i<camera/24+35;i++)if(!gap(i*24+12)){
            p.rect(i*24,500,25,140,0x593e48);p.rect(i*24,500,25,13,mode==2?O:G);
            p.rect(i*24+1,522,22,20,0x815349);
        }
        for(int i=0;i<6;i++){
            int u=base(i);
            if(hazard(i)==1){p.tile(u-19,452,38,44,0xa93541,6);p.rect(u-17,468,34,10,W);}
            if(hazard(i)==2){
                p.tile(u-37,393,74,60,0x42304f,8);p.text("↓",u,421,41,Y);
            }
            if(mode==0&&!gone[i]){
                p.oval(bug(i),482,21,17,F);p.dot(bug(i)-12,477,8,W);p.dot(bug(i)-15,477,4,INK);
            }
        }
        if(mode==1)for(int i=0;i<3;i++){
            for(int j=0;j<2;j++)p.tile(platform(i,j),411-j*95,146,18,B,8);
            if(!seals[i]){p.dot(platform(i,1)+73,276,25,INK);p.star(platform(i,1)+73,276,21,Y);}
        }
        for(int i=0;i<36;i++)if(!taken[i])mail(p,200+i*90,mailY(i)+4*sinf(i+t*.1f));
        if(shot>=0)p.bead(shot,470,9,O);
        if(inv%8<5)fox(p,x,y,slide>0?.46f:.88f,t);
        p.rect(span()-8,296,9,204,W);p.poly(F,span(),296,span()+94,337,span(),371);
        p.pop();p.box(20,24,760,8,INK,4);p.box(20,24,x/span()*760,8,Y,4);
        if(mode!=1)for(int i=0;i<6;i++){
            float ahead=base(i)-x;
            int kind=hazard(i);
            if(ahead>(kind==2?49:kind==1?26:0)&&ahead<236){
                p.box(279,69,240,46,INK,20);
                boolean ready=ahead<(kind==2?160:kind==1?135:102);
                String cue=ready?(kind==2?"↓  滑铲":"OK   跳跃"):
                        kind==2?"前方横杆":kind==1?"前方路障":"前方断桥";
                p.text(cue,399,92,23,ready?Y:SOFT);
            }
        }
    }
    public void cover(P p){
        sky(p,70);p.tile(0,418,428,73,G,12);fox(p,325,363,3.8f,6);
        p.at(536,189,3.6f);mail(p,0,0);p.pop();p.star(603,98,23,Y);
    }
}
