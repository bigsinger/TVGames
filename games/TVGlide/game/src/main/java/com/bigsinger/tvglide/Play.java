package com.bigsinger.tvglide;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "上推摇杆、按上键或 OK 喷气，松开下沉，向下快速下潜。\n留意水流箭头，在逆流中调整高度。每一段都要收集足够星星。";}
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("乘风水母","潮汐秘境",B,
              new String[]{"珊瑚长廊","潮汐深谷","星海漂流"},
              new String[]{"每段收集三颗星，穿过两段","浮动石门，每段收集四颗星，共三段","一条命，每五颗星升级"});
    }

    float y=320,vy,speed,scroll;
    float[] xx={710,1030,1350},yy={320,240,345};
    boolean flying;int pass,guard,shield,jet;
    int stars,collected,spark;
    boolean[] got=new boolean[3];
    public void restored(){if(got==null){got=new boolean[3];level=1;}}
    int quota(){return 3+mode;}
    int drift(int i){return i==0?0:i==1?1:-1;}
    float stream(){
        for(int i=0;i<3;i++)if(xx[i]>240&&xx[i]<386&&drift(i)!=0)
            return drift(i)*(mode==0?1.25f:1.83f);
        return 0;
    }
    public void init(){keys="上键喷气";confirm="上浮";shield=mode==2?1:3;}
    public void touch(float x,float y,boolean first){if(first)key(y>510?D:A);}
    public void key(int k){if(k==D&&!flying)k=A;if(k==D&&flying){vy=3.6f;fx(0);}if(k==A||k==U){flying=true;vy=-5.4f;jet=12;fx(9);}}
    float center(int i){return yy[i]+(mode==1?34*sinf(t*.024f+i*3):0);}
    float gap(){return mode==0?118:101;}
    static final int STAR_X=32,STAR_Y=41;
    boolean aligned(int i){return abs(y-center(i))<STAR_Y;}
    boolean collectible(int i){
        return !got[i]&&guard==0&&abs(xx[i]-172)<STAR_X&&aligned(i);
    }
    void progress(){
        status="星星 "+stars+" / "+quota();detail="护盾 × "+shield;
    }
    void crash(float cy){
        if(guard>0)return;
        fx(3);
        // 终局保留撞击位置，避免把最后一次受击画成成功穿门。
        if(--shield==0){
            note=(y<25?"撞到上沿":y>605?"触底":"撞到门柱")+"  ·  穿过 "+pass+" 道门";
            end(false);return;
        }
        guard=82;y=cy;vy=0;
    }
    public void step(){
        if(spark>0)spark--;
        if(!flying){progress();return;}
        if(guard>0)guard--;if(jet>0)jet--;
        speed=min(3.75f,2.42f+pass*.065f);scroll+=speed;
        vy=min(7,vy+.246f);y+=vy+stream();
        if(y<25||y>605){crash(315);y=clip(y,25,605);}
        for(int i=0;i<3&&result==0;i++){
            xx[i]-=speed;float delta=abs(y-center(i));
            if(abs(xx[i]-172)<53&&delta>gap()-20)crash(center(i));
            if(result!=0)break;
            if(collectible(i)){
                got[i]=true;spark=23;stars++;collected++;score+=100;fx(4);
                if(stars==quota()){
                    if(mode<2&&level>=mode+2){note="收集 "+collected+" 颗星";progress();end(true);return;}
                    stars=0;level++;shield=min(3,shield+1);msg("星星收齐  ·  第 "+level+" 段");fx(8);
                }
            }
            if(xx[i]<117&&xx[i]+speed>=117){
                pass++;score+=60;if(!got[i])fx(5);
            }
            if(xx[i]<-62){got[i]=false;xx[i]+=960;yy[i]=clip(yy[(i+2)%3]+rand(281)-140,177,448);}
        }
        progress();
    }
    void jelly(P p,int t){
        for(int i=-2;i<=2;i++){
            float v=sinf(i+t*.23f);
            p.line(i*8,4,i*9+5*v,21+6*v,6,i%2==0?M:V);
            p.dot(i*9+5*v,21+6*v,4,W);
        }
        p.oval(0,-6,27,21,0x6773ce);p.oval(0,-10,25,18,B);
        p.oval(-9,-20,6,3,W);p.dot(1,-8,4,INK);p.dot(16,-8,4,INK);p.dot(4,-10,1,W);
        for(int i=-2;i<=2;i++)p.dot(i*11,5,6,M);
    }
    void pillar(P p,float x,float h,boolean top){
        p.push(x,h,1,top?180:0);
        p.rect(-28,0,56,510,0x235068);p.rect(-21,14,10,493,0x39819a);
        for(int i=45;i<500;i+=68)p.ring(4,i,11,4,0x31788a,0x193c53);
        p.tile(-37,0,74,20,mode==0?0x69e6aa:V,7);
        p.pop();
    }
    public void paint(P p){
        p.grad(mode==2?0x482075:0x136f91,0x0d1836);
        for(int i=0;i<6;i++){
            float x=i*180-100;p.poly(0x206887,x,0,x+62,0,x-60,230,x-153,330);
        }
        for(int i=0;i<58;i++){
            float x=(i*83+900-scroll*.19f%900)%900;
            p.ring(x,650-(i*131+t*.55f)%690,3+i%6,2,0x5284a0,0x194566);
        }
        for(int i=0;i<18;i++){
            float x=(i*53+954-scroll*.45f%954)%954-57;
            p.oval(x,646,55,36+i*31%59,0x142c49);
            for(int j=-1;j<=1;j++)p.line(x,635,x+21*j,592-j*i%17,9,i%2==0?0x3c5479:0x34486e);
        }
        for(int i=0;i<3;i++){
            float x=xx[i],y=center(i);if(x>850)continue;
            pillar(p,x,y-gap(),true);pillar(p,x,y+gap(),false);
            if(drift(i)!=0){
                for(int j=0;j<7;j++){
                    float u=x-207+20*j;
                    for(int k=0;k<5;k++){
                        float v=(j*91+k*126+t*drift(i)*3.6f%630+630)%630;
                        int c=drift(i)>0?0x6cb4d8:0x62e4cb;
                        p.line(u,v,u,v-32*drift(i),2,c);
                        p.poly(c,u,v+6*drift(i),u-6,v-4*drift(i),u+6,v-4*drift(i));
                    }
                }
            }
            if(!got[i]&&x>172-STAR_X){
                // 刻度与收星判定共用高度，随潮汐模式实时移动。
                if(x<515){
                    int c=guard>0?SOFT:aligned(i)?M:Y;
                    for(int d=-1;d<=1;d+=2){
                        float v=y+d*STAR_Y;
                        p.line(x-14,v,x+14,v,4,c);
                        p.line(x-14,v,x-14,v-7*d,4,c);
                    }
                }
                p.star(x,y,14+3*sinf(t*.1f),guard>0?SOFT:Y);
            }
        }
        if(spark>0)for(int j=0;j<7;j++)p.star(172+(64-spark*2)*cosf(j*.897f),y+(64-spark*2)*sinf(j*.897f),spark*.35f,Y);
        if(jet>0)for(int i=-1;i<=1;i++)p.dot(172+i*14,y+81-jet*4,jet*.5f,W);
        p.push(172,y+(flying?0:9*sinf(t*.08f)),1,vy*3);jelly(p,t);p.pop();
        if(guard>0){
            p.box(52,42,116,33,INK,12);p.text("保护中",110,55,18,W);
            p.box(62,68,96*guard/82f,4,M,2);
        }
        if(!flying){p.box(217,393,366,53,INK,24);p.text("按 OK 上浮，松开下沉",400,420,23,W);}
    }
    public void cover(P p){
        p.grad(0x158bad,0x161f51);for(int i=0;i<21;i++)p.ring(50+i*113%650,35+i*53%420,6+i,3,B,0x205680);
        p.at(349,240,5.8f);jelly(p,5);p.pop();p.star(555,127,46,Y);
    }
}
