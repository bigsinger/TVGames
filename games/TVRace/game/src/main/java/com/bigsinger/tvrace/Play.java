package com.bigsinger.tvrace;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("疾速公路","公路车队",O,
              new String[]{"海岸摩托","霓虹追逐","沙漠拉力"},
              new String[]{"自动给油，限时八十秒到终点","驾驶跑车，追上六辆金色车","摩托穿越沙海，挑战最远距离"});
    }

    float pos,speed,meters,bank;int lane,brake,boost,inv,steer,life=3,meet,seen;
    float[] road={130,237,344,451,558};int[] tracks={0,-1,1,0,-1};boolean[] gold=new boolean[5],used=new boolean[5];
    public void init(){confirm="制动";keys=mode==1?"换道 / 加减速":"左右转向";gold[1]=true;}
    public void key(int k){
        if(k==A||k==D){brake=58;boost=0;fx(0);}
        if(k==U&&mode==1){boost=105;brake=0;fx(9);}
        if(k==L||k==R){
            if(mode==1){lane=max(-1,min(1,lane+DX[k]));fx(0);}
            else steer=DX[k]*10;
        }
    }
    public void touch(float u,float v,boolean first){
        if(!first&&mode==1)return;
        if(u<298||u>502)key(u<298?L:R);else if(first)key(v<235?U:A);
    }
    float curve(){return mode==1?0:sinf(meters*.009f)*.7f+sinf(meters*.021f)*.3f;}
    public void step(){
        if(inv>0)inv--;if(brake>0)brake--;if(boost>0)boost--;
        float target=brake>0?.32f:boost>0?1.3f:min(1.06f,.76f+meters*.00017f);
        speed+=(target-speed)*.045f;
        float last=pos;
        if(mode==1)pos+=clip(lane-pos,-.106f,.106f);
        else{
            float dir=held==L?-1:held==R?1:signum(steer);
            steer-=signum(steer);
            pos=clip(pos+dir*.039f-curve()*.009f*speed,-1.34f,1.34f);
            if(abs(pos)>1.22f)speed*=.977f;
        }
        bank=bank*.78f+(pos-last)*130;meters+=speed;
        for(int i=0;i<5;i++){
            road[i]-=speed;
            if(road[i]<10&&!used[i]&&road[i]>-8&&abs(pos-tracks[i])<(mode==1?.64f:.49f)){
                used[i]=true;
                if(gold[i]){score+=320;meet++;fx(4);msg("接应成功  +320");}
                else if(inv==0){
                    inv=85;speed=.22f;brake=26;boost=0;fx(3);
                    if(--life==0){note="行驶 "+(int)meters+" 米";end(false);return;}
                }
            }
            if(road[i]<-36){
                road[i]+=535;tracks[i]=rand(3)-1;used[i]=false;gold[i]=++seen%3==0;
                score+=50;level=1+seen/8;
            }
        }
        if(mode==0&&meters>=3100||mode==1&&meet>=6){score+=life*200;note="完成赛程";end(true);}
        else if(mode==0&&t>=4800){note="未赶上渡轮";end(false);}
        status="车况 "+life+" / 3";detail=mode==1?"接应 "+meet+" / 6":mode==0?"余 "+clock(4800-t):"超越 "+seen;
    }
    float mid(float q){return 400+curve()*215*(1-q)*(1-q);}
    float width(float q){return 54+394*q;}
    void car(P p,int c){
        p.oval(0,3,79,16,INK);p.box(-63,-28,25,38,INK,6);p.box(38,-28,25,38,INK,6);
        p.poly(c,-68,-25,-48,-82,48,-82,68,-25);
        p.poly(0x15203b,-52,-39,-39,-74,39,-74,52,-39);
        p.tile(-70,-44,140,39,c,10);p.box(-22,-25,44,15,W,3);
        for(int d=-1;d<=1;d+=2)p.box(d*50-14,-34,28,14,0xf53349,5);
    }
    void bike(P p,float tilt){
        p.oval(0,6,47,12,INK);p.push(0,0,1,tilt);
        p.box(-15,-48,30,55,INK,12);p.rect(-6,-36,12,39,0x364254);
        p.line(-44,-94,44,-94,9,INK);
        for(int i=-1;i<=1;i+=2){
            p.line(i*12,-104,i*39,-84,15,W);p.line(i*23,-69,i*28,-34,15,INK);
            p.line(i*29,-44,i*29,-22,11,SOFT);
        }
        p.tile(-31,-106,62,45,O,14);p.bead(0,-121,29,W);p.box(-23,-131,46,15,0x124669,7);
        p.tile(-26,-65,52,31,F,8);p.box(-15,-59,30,9,Y,3);p.pop();
    }
    public void paint(P p){
        boolean night=mode==1;
        p.grad(night?0x141539:mode==0?0x439ed7:0xc37045,night?0xc34c97:0xffcf93);
        p.dot(576,124,66,night?0xf073ab:W);
        for(int i=-2;i<16;i++){
            float x=i*70-(meters*.06f%70),h=55+(i+3)*73%100;
            if(night){p.rect(x,210-h,67,h,0x261d46);for(int j=0;j<4;j++)p.rect(x+9,214-h+12*j,32,4,V);}
            else p.poly(mode==0?0x396e86:0x974530,x-80,209,x+38,209-h*.7f,x+134,209);
        }
        p.rect(0,208,800,432,night?0x181631:mode==0?0x329a86:0xfbba61);
        for(int i=0;i<54;i++){
            float q=i/54f,z=q+1/54f,y=208+q*432,u=mid(q),v=mid(z),w=width(q),s=width(z);
            p.poly(night?0x282347:0x41485b,u-w,y,u+w,y,v+s,y+9,v-s,y+9);
            for(int d=-1;d<=1;d+=2){
                p.line(u+d*w,y,v+d*s,y+8,4+q*14,((int)(350*(1-q)/(1+q*4)+meters)/11)%2==0?W:night?V:F);
                if(((int)(350*(1-q)/(1+q*4)+meters)/18)%2==0)p.line(u+d*w/3,y,v+d*s/3,y+8,1+q*7,W);
            }
        }
        int nearest=-1;
        for(int i=0;i<5;i++){
            if(road[i]>260||road[i]<-17||used[i])continue;
            float q=65/(road[i]+80),x=mid(q)+tracks[i]*width(q)*.64f,y=208+432*q;
            p.at(x,y,.16f+q*.88f);car(p,gold[i]?Y:i%2==0?B:V);if(gold[i])p.star(0,-116,22,Y);p.pop();
            if(road[i]>0&&(nearest<0||road[i]<road[nearest]))nearest=i;
        }
        if(nearest>=0){
            int x=400+tracks[nearest]*91;
            if(gold[nearest])p.star(x,100,25,Y);else p.poly(F,x-18,89,x+18,89,x,114);
        }
        if(inv%10<7){
            p.at(mid(.81f)+pos*239,568,1);
            if(mode==1)car(p,M);else bike(p,bank);p.pop();
        }
        p.box(115,581,570,47,INK,18);
        p.text((int)(speed*142)+" km/h       "+(int)meters+(mode==0?" / 3100":"")+" m       "+(brake>0?"制动":boost>0?"加速":"巡航"),400,604,22,W);
    }
    public void cover(P p){
        p.grad(0x273359,0xffab60);p.dot(480,151,99,Y);p.poly(0x242638,240,211,480,211,777,488,-77,488);
        p.line(325,221,170,484,13,W);p.at(467,332,1.54f);car(p,B);p.at(-114,52,1.34f);bike(p,-10);p.pop();p.pop();
    }
}
