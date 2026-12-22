package com.bigsinger.tvfrog;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "方向键跳一格，OK 向前跳。绿箭头表示适合起跳。\n橙色双箭头表示时机将过，横杠表示先别向前。\n在水面必须踩住浮台，靠近岸边时注意漂移。";}
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("青蛙过河","荷塘渡口",G,
              new String[]{"荷塘归家","莲池寻花","雪岭快线"},
              new String[]{"穿过公路和河道到达北岸","踩浮叶横渡莲池，点亮三朵花","躲列车、跳浮冰，120 秒过河三次"});
    }

    static final int JUMP_TICKS=8,WARNING_TICKS=18;
    static final int HIDDEN=0,WAIT=1,OPEN=2,CLOSING=3;
    int hop; // 方向值加一，旧档缺少方向时为零。
    float x=400;int row=8,hearts=4,jump,cool,reached;boolean[] flower=new boolean[3];
    int y(int r){return 48+68*r;}
    boolean water(int r){return r>0&&r<8&&r!=4&&(mode==1||r<4);}
    float speed(int r){return (mode==1?.79f:mode==2&&r>4?1.32f:1)* (r%2==0?1:-1)*(.67f+(r*5%4)*.24f+min(2,level-1)*.13f+(mode==2?.28f:0));}
    float offset(int r){return offsetAt(r,t);}
    float offsetAt(int r,int frame){return (r*131+frame*speed(r))%360;}
    float distanceAt(float u,int r,int frame){
        float d=u-offsetAt(r,frame);
        return abs(d-360*round(d/360));
    }
    boolean safe(float u,int r){return safeAt(u,r,t);}
    boolean safeAt(float u,int r,int frame){
        if(r==4||r==8||r==0)return true;
        float d=distanceAt(u,r,frame);
        return water(r)?d<=103:d>=(mode==2?91:64);
    }
    public void init(){keys="四向跳跃";confirm="向前跳";}
    void back(){x=400;row=8;cool=32;jump=hop=0;}
    void miss(){
        msg(mode==1?"看准浮叶，等待绿箭头":mode==2?"避开列车，看准浮冰":row>4?"留意来车  ·  等待绿箭头":"看准木筏再跳");back();fx(3);if(--hearts==0){status="爱心 × 0";note="未能过河";end(false);}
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
        row=r;x=u;jump=JUMP_TICKS;fx(9);
        if(!safe(x,row))miss();else hop=k+1;
    }
    public void step(){
        if(cool>0)cool--;if(jump>0&&--jump==0)hop=0;
        if(water(row))x+=speed(row);
        if(x<16||x>784||!safe(x,row))miss();
        status="爱心 × "+hearts;detail=mode==2?"余 "+clock(7200-t):"到达 "+reached+" 次";
        if(mode==2&&t>=7200){note="雪岭超时";end(false);}
    }
    public void touch(float u,float v,boolean first){
        if(!first)return;u-=x;v-=y(row);key(abs(u)>abs(v)?u<0?L:R:v>24?D:U);
    }
    boolean landing(int r){
        return jump==0&&cool==0&&landingAt(x,r,0);
    }
    boolean landingAt(float u,int r,int delay){
        if(u<20||u>780)return false;
        if(r==0){
            int slot=round((u-160)/240);
            return mode!=1||slot>=0&&slot<3&&!flower[slot]&&abs(u-160-slot*240)<=64;
        }
        if(r==4)return true;
        if(water(r)){
            float after=u+speed(r)*JUMP_TICKS;
            return distanceAt(u,r,t+delay)<97&&after>=20&&after<=780;
        }
        return safeAt(u,r,t+delay)&&safeAt(u-speed(r)*12,r,t+delay);
    }
    int signal(){
        if(result!=0||row==0||jump>0||cool>0)return HIDDEN;
        if(!landing(row-1))return WAIT;
        // 逐帧预测等待期间的漂移，避免浮台边沿一次乘法与连续位移的舍入差异。
        float u=x,drift=water(row)?speed(row):0;
        for(int i=1;i<=WARNING_TICKS;i++){
            u+=drift;
            if((mode==2&&t+i>=7200)||!safeAt(u,row,t+i)||!landingAt(u,row-1,i))return CLOSING;
        }
        return OPEN;
    }
    @Override public String visibleState(){
        int light=signal();
        return "row="+row+" x="+x+" green="+(light==OPEN)+" signal="+
                (light==OPEN?"green":light==CLOSING?"closing":light==WAIT?"wait":"off")+
                " cool="+cool+" jump="+jump+" hearts="+hearts;
    }
    // 逻辑坐标已在目的格，绘制时只扣除尚未走完的格距，漂移只计算一次。
    float distanceLeft(){
        float f=jump/(float)JUMP_TICKS;
        return 68*f*f*(3-2*f);
    }
    float arc(){
        if(hop==0)return sinf(jump*.39f);
        float f=jump/(float)JUMP_TICKS;return 4*f*(1-f);
    }
    float spriteX(){return hop==0?x:x-DX[hop-1]*distanceLeft();}
    float spriteY(){
        if(hop==0)return y(row)-8*arc();
        int dy=DY[hop-1];
        return y(row)-dy*distanceLeft()-(dy==0?8:4)*arc();
    }
    void cue(P p){
        int light=signal();if(light==HIDDEN)return;
        float v=y(row-1);
        int c=light==OPEN?M:light==CLOSING?O:Y;
        p.ring(x,v,17,3,c,INK);
        if(light==OPEN)p.poly(c,x-9,v+5,x,v-7,x+9,v+5);
        else if(light==CLOSING){
            for(int i=-1;i<=1;i+=2){
                float tip=v+4*i-4;
                p.line(x-7,tip+5,x,tip,3,c);p.line(x,tip,x+7,tip+5,3,c);
            }
        }else p.line(x-7,v,x+7,v,4,c);
        if(row==4||row==8){
            float u=x+(x<400?94:-94);
            p.box(u-48,y(row)-16,96,32,INK,13);
            p.text(light==OPEN?"可以跳":light==CLOSING?"时机将过":"等一等",u,y(row),19,c);
        }
    }
    void frog(P p){
        for(int d=-1;d<=1;d+=2){
            p.oval(d*19,11,9,10,0x35a95a);p.dot(d*12,-12,12,G);p.dot(d*12,-13,8,W);p.dot(d*12,-14,5,INK);
        }
        p.oval(0,4,22,16,G);p.oval(0,10,15,9,0xffefa6);p.line(-6,3,6,3,3,0x405336);
    }
    void raft(P p,float x,float y){
        if(mode==1){
            for(int j=-1;j<=1;j++){
                float u=x+71*j;
                p.oval(u,y+4,42,25,0x104751);p.oval(u,y,42,24,0x57b765);
                p.oval(u,y-4,35,17,0x85d569);
                for(int k=-1;k<2;k++)p.line(u,y,u-25,y+k*13,2,0x439d5b);
                p.poly(0x164c65,u,y,u+44,y-7,u+44,y+8);
            }
            p.dot(x-8,y-8,5,W);return;
        }
        if(mode==2){
            p.tile(x-111,y-23,222,43,0x9ddffa,15);
            p.poly(W,x-98,y-13,x-30,y-18,x+5,y+9,x+91,y+1,x+86,y+13,x-97,y+11);return;
        }
        p.tile(x-111,y-23,222,43,0x9e5831,13);
        for(int i=0;i<3;i++)p.box(x-104,y-19+i*13,208,10,0xd59053,5);
        p.rect(x-76,y-22,11,45,0x653f35);p.rect(x+65,y-22,11,45,0x653f35);
    }
    public void paint(P p){
        p.grad(mode==2?0x9fbfde:0x186857,mode==2?0x89b5d4:0x1e7743);
        p.rect(0,82,800,204,0x136080);p.rect(0,354,800,204,mode==1?0x164c65:mode==2?0xd3eafa:0x2b3446);
        for(int i=0;i<50;i++)p.oval((i*117+t*.5f)%820,91+i*57%185,12,2,0x2786a4);
        for(int i=0;i<3;i++){
            int x=160+240*i;p.oval(x,46,58,26,0x358d45);
            p.star(x,43,25,flower[i]?Y:0xffb7d5);if(flower[i])p.dot(x,43,9,W);
        }
        for(int r=1;r<8;r++){
            if(r==4)continue;
            if(mode==2&&r>4){
                for(int j=0;j<32;j++)p.rect(25*j,y(r)-22,11,44,0x856659);
                for(int j=-1;j<=1;j+=2)p.rect(0,y(r)+j*14,800,5,0x4d6274);
            }
            if(mode==0&&r>5)for(int i=0;i<15;i++)p.rect(57*i,y(r)-35,32,3,SOFT);
            for(int i=-1;i<=4;i++){
                float u=offset(r)+360*i;if(u<-120||u>920)continue;
                if(water(r))raft(p,u,y(r));
                else if(mode==2){
                    p.push(u,y(r),1,r%2==0?0:180);
                    p.tile(-76,-23,155,42,0xb33746,10);p.box(-69,-19,132,32,W,6);
                    for(int j=-2;j<=2;j++)p.box(23*j-12,-14,16,23,0x263853,4);
                    p.dot(73,7,5,Y);p.dot(73,-11,5,Y);p.pop();
                }
                else{
                    p.push(u,y(r),1,r%2==0?0:180);p.box(-32,-30,65,60,INK,9);
                    p.tile(-52,-23,104,42,r==5?O:r==6?B:F,9);
                    p.box(-31,-19,58,37,INK,6);p.box(-21,-20,33,39,W,7);
                    p.dot(44,10,5,Y);p.dot(44,-12,5,Y);p.pop();
                }
            }
        }
        if(mode==2)for(int j=0;j<53;j++)p.dot((j*141+t*.31f)%805,(j*63+t*.74f)%650,1+j%3,W);
        cue(p);
        if(water(row)&&jump==0){
            int d=speed(row)>0?1:-1;
            float edge=d>0?780-x:x-20;
            int c=edge<abs(speed(row))*36?Y:W;
            // 在青蛙身后标记漂移方向，临近岸边提前变黄。
            p.push(x-40*d,y(row),1,d>0?0:180);
            p.line(-11,0,6,0,5,INK);p.poly(INK,14,0,-1,-11,-1,11);
            p.line(-10,0,6,0,3,c);p.poly(c,11,0,1,-7,1,7);
            p.pop();
        }
        if(cool>0)p.ring(x,y(row),30+cool*.2f,3,Y,0x24724a);
        p.at(spriteX(),spriteY(),1+(hop==0?.24f:.15f)*arc());frog(p);p.pop();
    }
    public void cover(P p){
        p.grad(0x188096,0x122f65);p.at(360,327,2);raft(p,0,0);p.pop();
        p.at(356,229,5.2f);frog(p);p.pop();p.star(538,126,33,Y);
    }
}
