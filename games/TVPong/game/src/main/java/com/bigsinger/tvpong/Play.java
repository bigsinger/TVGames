package com.bigsinger.tvpong;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public boolean localPair(){return mode==3;}
    @Override public String seatLabel(int n){return n==1?"左侧 · 红拍":"右侧 · 蓝拍";}
    @Override public String visibleState(){
        return "leftBat="+(int)left+" rightBat="+(int)right+" serving="+(server()+1)+
                " rally="+hits+" moving="+moving+" red="+a+" blue="+b;
    }
    @Override public String guide(){
        if(localPair())return "两支手柄依次按 A 加入，红拍在左，蓝拍在右。\n上下移拍，左右调角，轮到自己时按 A / OK 发球。\n每两球交换发球，先得七分获胜。";
        return "上下移动左边的球拍，按 OK 发球。\n用拍面上下两端改变回球角度，调动对手后打向另一边。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("极光乒乓","灯光球馆",M,
              new String[]{"练习对打","冠军挑战","接力表演","双人对打"},
              new String[]{"先得五分获胜","击败快速对手，先得七分","两边合作连续回球二十次","本地双人 · 每两球换发，先得七分"});
    }

    float left=320,right=320,x=78,y=320,vx,vy,slope=.28f,target=320;
    float[] tx=new float[11],ty=new float[11];int a,b,hits,serve,flash;boolean moving;
    int incoming,missAt;
    boolean late;
    void readShot(){
        if(mode==2){late=false;return;}
        if(missAt==0)missAt=mode==0?2:4;
        late=++incoming>=missAt;
        if(late){incoming=0;missAt=(mode==0?2:4)+rand(3);}
    }
    public void init(){keys="上下移拍";confirm="发球";if(localPair())pairHud();}
    int server(){return localPair()?serve/2%2:0;}
    void pairHud(){
        status="红 "+a+" : "+b+" 蓝";
        detail=moving?"连续 "+hits+" 拍":(server()+1)+"P 发球";
        confirm=moving?"对打中":"发球";
    }
    @Override public void secondKey(int k){if(localPair())pairKey(1,k);}
    private void pairKey(int side,int k){
        if(result!=0)return;
        if(k==U||k==D){
            if(side==0)left=clip(left+DY[k]*28,106,560);
            else right=clip(right+DY[k]*28,106,560);
        }
        if(moving||side!=server())return;
        if(k==L||k==R){slope=DX[k]*.54f;fx(0);}
        if(k==A){
            x=side==0?78:722;y=side==0?left:right;
            vx=side==0?5.6f:-5.6f;vy=5.6f*slope;moving=true;
            fx(2);Arrays.fill(tx,0);pairHud();
        }
    }
    @Override public void secondTouch(float u,float v,boolean first){
        right=clip(v,106,560);if(first&&u<610&&!moving)secondKey(A);
    }
    public void key(int k){
        if(localPair()){pairKey(0,k);return;}
        if(k==L||k==R){slope=DX[k]*.54f;fx(0);}
        if(k==U||k==D)left=clip(left+DY[k]*28,106,560);
        if(k==A&&!moving){
            x=78;y=left;vx=mode==1?6.8f:5.4f;vy=vx*slope;moving=true;fx(2);readShot();Arrays.fill(tx,0);
        }
    }
    public void touch(float u,float v,boolean first){
        left=clip(v,106,560);if(first&&u>190&&!moving)key(A);
    }
    void strike(float center,int dir){
        hits++;float h=clip((y-center)/70,-1,1);
        float speed=min(10.2f,5.5f+hits*.28f+(mode==1?1.2f:0));
        int spin=dir>0?held:localPair()?secondHeld:-1;
        vy=speed*clip(.8f*h+(spin==U||spin==D?DY[spin]*.15f:0),-.84f,.84f);
        vx=dir*max(4f,(float)sqrt(speed*speed-vy*vy));x=dir>0?76:724;
        score+=10;flash=10;fx(dir>0?5:2);if(dir>0&&!localPair())readShot();
        if(mode==2&&hits>=20){note="默契无间";end(true);}
    }
    void point(boolean mine){
        if(localPair()){
            if(mine)a++;else b++;
            moving=false;score+=100;fx(4);serve++;hits=0;slope=-slope;
            pairHud();
            String side=mine?"1P 红方":"2P 蓝方";
            if(max(a,b)>=7){note=side+"胜出  "+a+" 比 "+b;end(true);}
            else msg(side+"得分");
            return;
        }
        if(mine){a++;score+=100;fx(4);}else{b++;fx(3);}
        if(mode!=2&&max(a,b)>=(mode==1?7:5)){note=a+" 比 "+b;end(mine);return;}
        msg(mode==2?"再试一轮":mine?"漂亮得分":"对手得分");
        moving=false;hits=0;slope=-slope;serve++;
    }
    public void step(){
        status=mode==2?"回球 "+hits+" / 20":a+"   :   "+b;detail="连续 "+hits+" 拍";
        if(held==U||held==D)left=clip(left+DY[held]*8,106,560);
        if(flash>0)flash--;
        confirm=moving?"对打中":"发球";
        if(localPair()){
            if(secondHeld==U||secondHeld==D)right=clip(right+DY[secondHeld]*8,106,560);
            pairHud();
        }
        if(!moving){x=server()==0?78:722;y=server()==0?left:right;return;}
        for(int i=10;i>0;i--){tx[i]=tx[i-1];ty[i]=ty[i-1];}tx[0]=x;ty[0]=y;
        if(!localPair())computer();
        x+=vx;y+=vy;
        if(y<60||y>606){vy=-vy;y=clip(y,60,606);fx(0);}
        if(vx<0&&x<=75&&x>61&&abs(y-left)<73)strike(left,1);
        if(vx>0&&x>=725&&x<739&&abs(y-right)<73)strike(right,-1);
        if(x<0||x>800)point(x>800);
    }
    private void computer(){
        if(t%(mode==0?15:mode==1?8:4)==0){
            if(vx<0)target=320;
            else if(late&&x>330)target=y+(y>330?-130:130);
            else target=y+(mode==2?0:rand(51)-25);
        }
        float d=mode==0?3.1f:mode==1?4.25f:9;
        right=clip(right+clip(target-right,-d,d),106,560);
    }
    // 按与碰撞相同的固定帧步进，贴边时丢弃越界距离。只预报第一次进入拍面的位置。
    float arrivalY(){
        float u=x,v=y,s=vy;
        for(int i=0;i<80&&u>75;i++){
            u+=vx;v+=s;
            if(v<60||v>606){s=-s;v=clip(v,60,606);}
        }
        return v;
    }
    float serveY(int dot){
        float v=y+dot*18*slope;
        return v<60?120-v:v>606?1212-v:v;
    }
    void bat(P p,float x,float y,int c){
        int d=x>400?-1:1;
        p.oval(x+5,y+9,31,64,0x0d394e);
        p.line(x,y+28*d,x-15*d,y+77*d,20,0x683d26);
        p.line(x,y+28*d,x-15*d,y+77*d,14,0xdeaa66);
        p.line(x-9*d,y+55*d,x-14*d,y+73*d,7,0x6e3823);
        p.oval(x,y,31,60,0xf6d799);p.oval(x,y-2,29,57,0x171e2f);
        p.oval(x,y-3,26,54,c);p.oval(x-9,y-19,7,21,mix(c,W,.16f));
    }
    public void paint(P p){
        p.grad(0x61372b,0xab6a43);
        for(int i=-6;i<17;i++){
            p.rect(i*64,0,61,640,i%2==0?0xaa7253:0xbb8055);
            for(int j=0;j<5;j++)p.line(i*64+2,(i*97+180*j)%700,i*64+60,(i*97+180*j)%700,2,0x905a3a);
        }
        p.box(17,49,766,589,0x292537,10);p.box(18,36,764,590,W,9);
        p.box(25,43,750,576,mode==1?0x106153:0x10658c,5);
        p.rect(25,331,750,4,0xd1f0e8);
        p.rect(392,38,22,588,0x132f48);
        for(int i=0;i<97;i++)p.rect(392,42+6*i,20,2,0x63859e);
        p.rect(393,36,5,590,W);p.box(385,24,32,17,INK,3);p.box(385,622,32,17,INK,3);
        p.box(308,10,184,54,INK,8);
        p.text(mode==2?"接力  "+hits:a+"   :   "+b,400,36,30,W);
        bat(p,49,left,0xd62c3d);bat(p,751,right,localPair()?0x1474ce:0x292735);
        if(localPair()){
            p.box(37,14,124,40,INK,9);p.text("1P   红",99,34,22,F);
            p.box(639,14,124,40,INK,9);p.text("2P   蓝",701,34,22,B);
        }
        if(moving){
            if(vx<0&&x<390&&x>75&&mode!=1&&!localPair()){
                float meet=arrivalY();
                p.line(12,meet-27,12,meet+27,6,abs(meet-left)<73?M:Y);
            }
            float lift=abs(sinf((x-75)*.009666f));
            p.oval(x+8,y+7+lift*12,13,7,0x0c4056);
            for(int i=5;i>0;i--)if(tx[i]!=0)p.dot(tx[i],ty[i],7-i,0x83bec8);
        }else{
            for(int i=1;i<9;i++)p.dot(x+i*18*(server()==0?1:-1),serveY(i),4,Y);
            p.box(262,429,276,52,INK,16);p.text(localPair()?(server()+1)+"P  按 A / OK 发球":"左右调角  ·  OK 发球",400,455,22,W);
        }
        p.bead(x,y,14,0xffedbe);if(flash>0)p.star(x,y,flash*2,W);
    }
    public void cover(P p){
        p.grad(0x172940,0x1d1b53);
        p.push(360,240,1.25f,-22);bat(p,-148,-28,M);bat(p,148,28,V);
        for(int i=0;i<7;i++)p.dot(-108+i*21,33-i*6,7+i*2,shade(Y,.2f+i*.1f));p.bead(42,-11,32,Y);p.pop();
    }
}
