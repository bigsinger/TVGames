package com.bigsinger.tvpong;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("极光乒乓","灯光球馆",M,
              new String[]{"练习对打","冠军挑战","接力表演"},
              new String[]{"先得五分获胜","击败快速对手，先得七分","两边合作连续回球二十次"});
    }

    float left=320,right=320,x=78,y=320,vx,vy,slope=.28f,target=320;
    float[] tx=new float[11],ty=new float[11];int a,b,hits,serve,flash;boolean moving;
    public void init(){keys="上下移拍";confirm="发球";}
    public void key(int k){
        if(k==L||k==R)slope=DX[k]*.54f;
        if(k==U||k==D)left=clip(left+DY[k]*28,106,560);
        if(k==A&&!moving){
            x=78;y=left;vx=mode==1?6.8f:5.4f;vy=vx*slope;moving=true;fx(1);
        }
    }
    public void touch(float u,float v,boolean first){
        left=clip(v,106,560);if(first&&u>190&&!moving)key(A);
    }
    void strike(float center,int dir){
        hits++;float h=clip((y-center)/70,-1,1);
        float speed=min(10.2f,5.5f+hits*.28f+(mode==1?1.2f:0));
        vy=speed*clip(.8f*h+(dir>0&&(held==U||held==D)?DY[held]*.15f:0),-.84f,.84f);
        vx=dir*max(4f,(float)sqrt(speed*speed-vy*vy));x=dir>0?76:724;
        score+=10;flash=10;fx(dir>0?5:1);
        if(mode==2&&hits>=20){note="默契无间";end(true);}
    }
    void point(boolean mine){
        if(mine){a++;score+=100;fx(4);}else{b++;fx(3);}
        if(mode!=2&&max(a,b)>=(mode==1?7:5)){note=a+" 比 "+b;end(mine);return;}
        msg(mode==2?"再试一轮":mine?"漂亮得分":"对手得分");
        moving=false;hits=0;slope=-slope;serve++;
    }
    public void step(){
        status=mode==2?"回球 "+hits+" / 20":a+"   :   "+b;detail="连续 "+hits+" 拍";
        if(held==U||held==D)left=clip(left+DY[held]*8,106,560);
        if(flash>0)flash--;
        if(!moving){x=78;y=left;return;}
        for(int i=10;i>0;i--){tx[i]=tx[i-1];ty[i]=ty[i-1];}tx[0]=x;ty[0]=y;
        if(t%(mode==0?13:5)==0)target=vx<0?320:y+(mode==2?0:rand(51)-25);
        float d=mode==0?3.3f:mode==1?4.8f:9;
        right=clip(right+clip(target-right,-d,d),106,560);
        x+=vx;y+=vy;
        if(y<60||y>606){vy=-vy;y=clip(y,60,606);fx(0);}
        if(vx<0&&x<=75&&x>61&&abs(y-left)<73)strike(left,1);
        if(vx>0&&x>=725&&x<739&&abs(y-right)<73)strike(right,-1);
        if(x<0||x>800)point(x>800);
    }
    void bat(P p,float x,float y,int c){
        p.box(x-18,y-74,36,148,shade(c,.32f),18);p.tile(x-12,y-66,24,128,c,9);
    }
    public void paint(P p){
        p.grad(0x13283b,0x111330);p.ring(400,333,135,4,0x234660,0x162339);
        for(int i=0;i<22;i++)p.rect(398,56+26*i,4,12,0x3a5766);
        p.rect(20,41,760,5,M);p.rect(20,619,760,5,V);
        p.text(mode==2?"连续   "+hits:a+"     "+b,400,143,74,0x395479);
        bat(p,49,left,M);bat(p,751,right,V);
        if(moving){
            for(int i=10;i>=0;i--)if(tx[i]!=0)p.dot(tx[i],ty[i],12-i,mix(M,INK,i*.084f));
        }else{
            for(int i=1;i<9;i++)p.dot(x+i*18,y+i*18*slope,4,Y);
            p.box(262,429,276,52,INK,16);p.text("左右调角  ·  OK 发球",400,455,22,W);
        }
        p.bead(x,y,14,Y);if(flash>0)p.star(x,y,flash*2,W);
    }
    public void cover(P p){
        p.grad(0x172940,0x1d1b53);
        p.push(360,240,1.25f,-22);bat(p,-148,-28,M);bat(p,148,28,V);
        for(int i=0;i<7;i++)p.dot(-108+i*21,33-i*6,7+i*2,shade(Y,.2f+i*.1f));p.bead(42,-11,32,Y);p.pop();
    }
}
