package com.bigsinger.tvfrog;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("青蛙过河","荷塘渡口",G,
              new String[]{"荷塘归家","三莲争渡","急流探险"},
              new String[]{"穿过公路和河道到达北岸","分别点亮北岸的三朵莲花","九十秒内完成三次过河"});
    }

    float x=400;int row=8,hearts=4,jump,cool,reached;boolean[] flower=new boolean[3];
    int y(int r){return 48+68*r;}
    float speed(int r){return (r%2==0?1:-1)*(.67f+(r*5%4)*.24f+min(2,level-1)*.13f+(mode==2?.28f:0));}
    float offset(int r){return (r*131+t*speed(r))%360;}
    float distance(float u,int r){return abs(u-offset(r)-360*round((u-offset(r))/360));}
    boolean safe(float u,int r){return r==4||r==8||r==0||(r<4?distance(u,r)<=103:distance(u,r)>=64);}
    public void init(){keys="四向跳跃";confirm="向前跳";}
    void back(){x=400;row=8;cool=32;jump=0;}
    void miss(){
        msg(row>4?"留意来车  ·  等待绿箭头":"看准木筏再跳");back();fx(3);if(--hearts==0){status="爱心 × 0";note="未能过河";end(false);}
    }
    public void key(int k){
        if(cool>0||jump>0)return;
        if(k==A)k=U;
        int r=row+DY[k];float u=x+68*DX[k];if(r>8||u<20||u>780)return;
        if(r==0){
            int slot=round((u-160)/240);
            if(mode==1&&(slot<0||slot>=3||abs(u-160-slot*240)>64||flower[slot])){
                msg("向空莲花跳跃");return;
            }
            if(mode==1)flower[slot]=true;
            reached++;score+=500;fx(8);
            if(mode==0||reached>=3){row=0;detail="到达 "+reached+" 次";note="平安抵达";end(true);return;}
            level++;back();return;
        }
        row=r;x=u;jump=8;fx(9);
        if(!safe(x,row))miss();
    }
    public void step(){
        if(cool>0)cool--;if(jump>0)jump--;
        if(row>0&&row<4)x+=speed(row);
        if(x<16||x>784||!safe(x,row))miss();
        status="爱心 × "+hearts;detail=mode==2?"余 "+clock(5400-t):"到达 "+reached+" 次";
        if(mode==2&&t>=5400){note="急流超时";end(false);}
    }
    public void touch(float u,float v,boolean first){
        if(!first)return;u-=x;v-=y(row);key(abs(u)>abs(v)?u<0?L:R:v>24?D:U);
    }
    boolean landing(int r){
        if(r==0){
            int slot=round((x-160)/240);
            return mode!=1||slot>=0&&slot<3&&!flower[slot]&&abs(x-160-slot*240)<=64;
        }
        if(r<4)return distance(x,r)<97;
        if(r==4)return true;
        float next=x-speed(r)*12;
        return safe(x,r)&&safe(next,r);
    }
    void frog(P p){
        for(int d=-1;d<=1;d+=2){
            p.oval(d*19,11,9,10,0x35a95a);p.dot(d*12,-12,12,G);p.dot(d*12,-13,8,W);p.dot(d*12,-14,5,INK);
        }
        p.oval(0,4,22,16,G);p.oval(0,10,15,9,0xffefa6);p.line(-6,3,6,3,3,0x405336);
    }
    void raft(P p,float x,float y){
        p.tile(x-111,y-23,222,43,0x9e5831,13);
        for(int i=0;i<3;i++)p.box(x-104,y-19+i*13,208,10,0xd59053,5);
        p.rect(x-76,y-22,11,45,0x653f35);p.rect(x+65,y-22,11,45,0x653f35);
    }
    public void paint(P p){
        p.grad(0x186857,0x1e7743);
        p.rect(0,82,800,204,0x136080);p.rect(0,354,800,204,0x2b3446);
        for(int i=0;i<50;i++)p.oval((i*117+t*.5f)%820,91+i*57%185,12,2,0x2786a4);
        for(int i=0;i<3;i++){
            int x=160+240*i;p.oval(x,46,58,26,0x358d45);
            p.star(x,43,25,flower[i]?Y:0xffb7d5);if(flower[i])p.dot(x,43,9,W);
        }
        for(int r=1;r<8;r++){
            if(r==4)continue;
            if(r>5)for(int i=0;i<15;i++)p.rect(57*i,y(r)-35,32,3,SOFT);
            for(int i=-1;i<=4;i++){
                float u=offset(r)+360*i;if(u<-120||u>920)continue;
                if(r<4)raft(p,u,y(r));
                else{
                    p.push(u,y(r),1,r%2==0?0:180);p.box(-32,-30,65,60,INK,9);
                    p.tile(-52,-23,104,42,r==5?O:r==6?B:F,9);
                    p.box(-31,-19,58,37,INK,6);p.box(-21,-20,33,39,W,7);
                    p.dot(44,10,5,Y);p.dot(44,-12,5,Y);p.pop();
                }
            }
        }
        if(row>0&&cool==0){
            float v=y(row-1);
            boolean ok=landing(row-1);
            p.ring(x,v,16,3,ok?M:Y,INK);
            if(ok)p.poly(M,x-9,v+5,x,v-7,x+9,v+5);
            else p.line(x-7,v,x+7,v,4,Y);
        }
        if(cool>0)p.ring(x,y(row),30+cool%8,3,Y,0x24724a);
        p.at(x,y(row)-8*sinf(jump*.39f),1+.24f*sinf(jump*.39f));frog(p);p.pop();
    }
    public void cover(P p){
        p.grad(0x188096,0x122f65);p.at(360,327,2);raft(p,0,0);p.pop();
        p.at(356,229,5.2f);frog(p);p.pop();p.star(538,126,33,Y);
    }
}
