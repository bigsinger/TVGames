package com.bigsinger.tvcannon;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("山岭炮战","赤岩前线",F,
              new String[]{"峡谷决斗","季风山脊","双人轮射"},
              new String[]{"先击毁对岸炮台","在变化的风场中命中对手","同屏轮流操作红蓝炮台"});
    }

    int[] ground=new int[800],armor={5,5},angle={45,45},force={65,65};
    int turn,wind,delay,boom;
    float x,y,v,w;
    boolean flying;
    int base(int i){return i==0?92:708;}
    int height(int i){return ground[base(i)]-25;}
    public void init(){
        repeat=true;keys="左右角度 · 上下力度";confirm="开炮";
        for(int i=0;i<800;i++)ground[i]=(int)(467+27*sinf(i*.018f)-max(0,170-abs(i-370)));
        wind=mode==0?0:rand(9)-4;hud();
    }
    void hud(){
        status=(turn==0?"蓝方":"红方")+"  "+angle[turn]+"°";
        detail="力度  "+force[turn]+"%";
    }
    float ux(int a,int f){return (turn==0?1:-1)*f*.19f*cosf(a*.0174533f);}
    float uy(int a,int f){return -f*.19f*sinf(a*.0174533f);}
    boolean human(){return mode==2||turn==0;}
    public void key(int k){
        if(!human()||flying||delay>0||boom>0)return;
        if(k==A)fire();
        else{angle[turn]=max(8,min(80,angle[turn]+DX[k]));force[turn]=max(25,min(100,force[turn]-DY[k]*2));hud();}
    }
    public void touch(float u,float r,boolean first){
        if(!human()||flying)return;
        float dx=abs(u-base(turn)),dy=height(turn)-r;
        angle[turn]=(int)clip((float)toDegrees(atan2(dy,dx)),8,80);
        force[turn]=(int)clip((float)hypot(dx,dy)/5,25,100);hud();
    }
    void fire(){
        int a=angle[turn],f=force[turn];v=ux(a,f);w=uy(a,f);
        x=base(turn)+v*2;y=height(turn)+w*2;flying=true;fx(3);
    }
    float aim(P p,int a,int f){
        float dx=ux(a,f),dy=uy(a,f),u=base(turn)+dx*2,h=height(turn)+dy*2;
        for(int i=1;i<180;i++){
            dx+=wind*.012f;dy+=.32f;u+=dx;h+=dy;
            if(u<0||u>=800)break;
            if(p!=null&&i%3==0&&h>0)p.dot(u,h,3,W);
            if(h>ground[(int)u])break;
        }
        return abs(u-base(1-turn));
    }
    void bot(){
        float best=9999;
        for(int a=24;a<=65;a+=2)for(int f=58;f<100;f++){
            float miss=aim(null,a,f);
            if(miss<best){best=miss;angle[1]=a;force[1]=f;}
        }
        force[1]+=rand(9)-4;hud();fire();
    }
    void hit(){
        flying=false;boom=32;fx(3);
        for(int i=0;i<2;i++){
            float d=dist(x,y,base(i),height(i));
            int dmg=d<32?2:d<72?1:0;
            armor[i]=max(0,armor[i]-dmg);
            if(i==1)score+=100*dmg;
        }
        for(int i=max(0,(int)x-44);i<min(800,(int)x+44);i++){
            int d=44*44-(i-(int)x)*(i-(int)x);
            if(d>=0)ground[i]=min(590,max(ground[i],(int)(y+sqrt(d))));
        }
    }
    public void step(){
        if(boom>0&&--boom==0){
            if(armor[0]*armor[1]==0){note=armor[0]==0?"红方胜利":"蓝方胜利";end(mode==2||armor[1]==0);return;}
            turn=1-turn;wind=mode==0?0:rand(9)-4;delay=human()?0:52;hud();
        }
        if(delay>0&&--delay==0)bot();
        if(!flying)return;
        v+=wind*.012f;w+=.32f;x+=v;y+=w;
        if(x<0||x>=800||y>=ground[(int)x]||dist(x,y,base(1-turn),height(1-turn))<24)hit();
    }
    void gun(P p,float x,float y,int side,float scale){
        p.at(x,y,scale);
        int c=side==0?B:F;
        p.push(0,0,1,side==0?-angle[side]:angle[side]-180);
        p.rect(0,-9,51,18,INK);p.rect(0,-7,46,8,c);p.rect(41,-13,9,26,INK);p.pop();
        p.dot(0,0,22,c);p.tile(-34,8,68,14,INK,4);
        p.dot(0,0,11,INK);p.star(0,0,8,Y);p.pop();
    }
    void sky(P p){
        p.grad(0x7e4060,0xffbb77);p.dot(447,145,91,Y);
        for(int i=0;i<11;i++){int a=99*i-100;p.poly(0x673c55,a-180,560,a,230+i*151%144,a+126,560);}
    }
    public void paint(P p){
        sky(p);
        for(int i=0;i<800;i+=4){
            p.rect(i,ground[i],4,640-ground[i],0x4a2737);p.rect(i,ground[i],4,32,0x974b3d);p.rect(i,ground[i],4,8,O);
        }
        for(int i=0;i<2;i++){
            gun(p,base(i),height(i),i,1);
            for(int j=0;j<5;j++)p.box(30+i*610+j*27,31,23,16,j<armor[i]?(i==0?B:F):INK,4);
        }
        p.box(296,19,208,48,INK,16);p.text(wind==0?"静风":(wind<0?"← 风力 ":"风力 → ")+abs(wind),400,43,21,Y);
        if(flying)p.bead(x,y,10,Y);
        else if(boom>0)p.star(x,y,boom*2,O);
        else if(human())aim(p,angle[turn],force[turn]);
        else p.text("对手瞄准中",400,101,21,W);
    }
    public void cover(P p){
        sky(p);p.rect(0,401,720,80,0x61364b);
        gun(p,205,313,0,3.7f);gun(p,563,352,1,1.9f);p.star(463,87,55,Y);
    }
}
