package com.bigsinger.tvrace;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "自动巡航，左右压弯。上键加速，松开回到巡航。下或 OK 制动。\n环道中左切内圈，右切外圈。避开红车，追上金星车。\n海岸和沙漠的白点显示当前位置，彩点标记前方车流。";}
    @Override public int instrument(){return MOTOR;}
    private static final long serialVersionUID=1;
    public Play(){
        super("极速公路","公路车队",O,
              new String[]{"海岸摩托","星标环道","沙漠拉力"},
              new String[]{"自动巡航，八十秒内抵达渡轮","俯瞰三车道，接应六辆星标车","穿越两千米沙海，挑战无碰撞"});
    }

    float pos,speed,meters,bank;int lane,brake,boost,inv,life=3,meet,seen;
    float[] road={130,237,344,451,558};int[] tracks={0,-1,1,0,-1};boolean[] gold=new boolean[5],used=new boolean[5];
    int running,drift,kick,streak;
    static final String CONTROL="左右转向 · 上加速";
    public String visibleState(){return "kmh="+(int)(speed*142)+" meters="+(int)meters+" lane="+lane;}
    public float engine(){return speed;}
    transient int touchDirection=0;
    public void restored(){resetInput();keys=CONTROL;}
    public void resetInput(){touchDirection=0;}
    public void releaseTouch(){touchDirection=0;}
    public void init(){confirm="制动";keys=CONTROL;gold[1]=true;}
    public void key(int k){
        if(k==A||k==D){brake=26;kick=boost=0;fx(5);return;}
        brake=0;
        if(k==U){kick=27;fx(1);}
        if(k==L||k==R){
            float before=mode==1?lane:pos;
            if(mode==1)lane=max(-1,min(1,lane+DX[k]));
            else pos=clip(pos+DX[k]*.22f,-1.34f,1.34f);
            if(before!=(mode==1?lane:pos)){
                bank=DX[k]*17;drift=20;fx(0);
            }
        }
    }
    public void touch(float u,float v,boolean first){
        int k=u<298?L:u>502?R:v<460?U:D;
        if(first||touchDirection!=k+1)key(k);
        touchDirection=k+1;
    }
    static final float TAIL=-8f;
    int approaching(){
        int nearest=-1;
        for(int i=0;i<road.length;i++){
            if(used[i]||road[i]<=TAIL)continue;
            if(mode!=1&&road[i]+meters>(mode==0?3100:2000))continue;
            if(nearest<0||road[i]<road[nearest])nearest=i;
        }
        return nearest;
    }
    String cue(int i){
        int lane=tracks[i];
        String where=mode==1?(lane<0?"内圈":lane>0?"外圈":"中圈")
                :(lane<0?"左道":lane>0?"右道":"中道");
        if(road[i]<=0)return where+(gold[i]?"星标并行":"并行  勿切入");
        return where+(gold[i]?"星标":"来车")+"  "+(int)ceil(road[i])+" 米";
    }
    float curve(){return mode==1?0:sinf(meters*.009f)*.7f+sinf(meters*.021f)*.3f;}
    public void step(){
        int input=held>=0?held:touchDirection-1;
        boolean stop=input==D||input==A||brake>0;
        if(brake>0)brake--;
        if(inv>0)inv--;
        if(boost>0)boost--;
        if(drift>0)drift--;
        if(kick>0)kick--;
        float cruise=mode==1?.56f:.76f;
        float target=stop?0:boost>0?1.23f:input==U||kick>0?(mode==1?.94f:1.08f):cruise;
        speed+=clip(target-speed,stop?-.063f:-.013f,.024f);
        if(speed>0)running++;
        float last=pos;
        if(mode==1)pos+=clip(lane-pos,-.106f,.106f);
        else{
            float dir=input==L?-1:input==R?1:0;
            pos=clip(pos+dir*.041f-curve()*.005f*speed,-1.34f,1.34f);
            if(abs(pos)>1.22f)speed*=.977f;
        }
        bank=clip(bank*.84f+(pos-last)*92,-25,25);
        status="车况 "+life+" / 3";detail=mode==1?"接应 "+meet+" / 6":mode==0?"余 "+clock(4800-running):"超越 "+seen;
        if(speed==0)return;
        meters+=speed;
        // 碰撞会改变下一帧速度，本帧所有车辆先按同一段里程靠近。
        float relative=speed*(mode==1?.82f:1);
        for(int i=0;i<road.length;i++)road[i]-=relative;
        for(int i=0;i<road.length;i++){
            if(road[i]<10&&!used[i]&&road[i]>TAIL&&abs(pos-tracks[i])<(mode==1?.64f:.49f)){
                used[i]=true;
                if(gold[i]){score+=320;meet++;boost=66;fx(4);msg("接应成功  +320");}
                else if(inv==0){
                    inv=95;speed=.27f;brake=18;boost=kick=streak=0;fx(3);
                    if(--life==0){note="行驶 "+(int)meters+" 米";end(false);return;}
                }
            }
            if(!used[i]&&road[i]<=TAIL&&!gold[i]){
                used[i]=true;
                if(abs(pos-tracks[i])<.88f&&inv==0){
                    int award=75*min(4,++streak);score+=award;fx(2);msg("擦身超车 ×"+min(4,streak)+"  +"+award);
                }else{fx(9);streak=0;}
            }
            if(road[i]<-36){
                road[i]+=600;tracks[i]=rand(3)-1;used[i]=false;gold[i]=++seen%3==0;
                score+=50;level=1+seen/8;
            }
        }
        if(mode==0&&meters>=3100||mode==1&&meet>=6||mode==2&&meters>=2000){score+=life*200;note="完成赛程";end(true);}
        else if(mode==0&&running>=4800){note="未赶上渡轮";end(false);}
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
    // 距离按一圈 600 米映射到椭圆，玩家与所有车辆共享同一个里程坐标。
    void marker(P p,float d,float lane,int col,boolean player,boolean star){
        float theta=d*6.2831853f/600;
        float rx=282+lane*49,ry=191+lane*49;
        float x=400+rx*sinf(theta),y=320-ry*cosf(theta);
        float angle=(float)toDegrees(atan2(ry*sinf(theta),rx*cosf(theta)));
        p.push(x,y,1,angle);
        if(player){
            p.box(-32,-21,64,42,W,14);p.poly(M,32,-10,45,0,32,10);
            p.line(-35,0,-52,0,5,B);
        }
        p.box(-28,-16,57,34,INK,10);p.box(-25,-15,52,29,col,9);
        p.box(-13,-12,30,23,0x16273f,5);p.box(-10,-11,16,21,col,4);
        p.line(24,-9,24,-6,4,W);p.line(24,6,24,9,4,W);
        p.pop();
        if(star){p.dot(x,y,16,INK);p.star(x,y,15,Y);}
        if(player)p.text("你",x,y,15,INK);
    }
    void stadium(P p){
        p.grad(0x0a1537,0x331a48);
        for(int i=0;i<80;i++)p.dot(i*139%800,i*79%640,2,0x466089);
        for(int j=4;j>=0;j--){
            float rx=282+(j-2)*38,ry=191+(j-2)*38;
            p.oval(400,320,rx+4,ry+4,j==4?M:j==0?V:0x293551);
            p.oval(400,320,rx,ry,j==0?0x10233c:0x293551);
        }
        for(int j=0;j<100;j++){
            float a=j*.06283185f,b=a+.028f;
            for(int k=-1;k<=1;k+=2){
                float rx=282+k*25,ry=191+k*25;
                p.line(400+rx*sinf(a),320-ry*cosf(a),400+rx*sinf(b),320-ry*cosf(b),2,SOFT);
            }
        }
        for(int i=0;i<18;i++)for(int j=0;j<2;j++)p.rect(391+j*9,54+i*8,9,8,(i+j)%2==0?W:INK);
        for(int i=0;i<5;i++)if(!used[i])marker(p,meters+road[i],tracks[i],gold[i]?Y:F,false,gold[i]);
        if(speed==0||inv%10<7)marker(p,meters,pos,M,true,false);
        int i=approaching();
        if(i>=0)p.text(cue(i),400,224,21,gold[i]?Y:W);
        p.text("接应星标车    "+meet+" / 6",400,262,28,Y);
        p.text((int)meters+"  米    ·    第 "+(1+(int)meters/600)+" 圈",400,313,23,W);
        p.text((int)(speed*142)+" km/h   ·   "+drive(),400,362,21,M);
        p.text("左切内圈   ·   右切外圈   ·   避开红车",400,390,16,SOFT);
    }
    String drive(){return speed==0||brake>0?"制动":boost>0?"星标冲刺":kick>0||speed>.83f?"加速":"巡航";}
    public void paint(P p){
        if(mode==1){stadium(p);return;}
        p.grad(mode==0?0x439ed7:0xc37045,0xffcf93);
        p.dot(576,124,66,W);
        for(int i=-2;i<16;i++){
            float x=i*70-(meters*.06f%70),h=55+(i+3)*73%100;
            p.poly(mode==0?0x396e86:0x974530,x-80,209,x+38,209-h*.7f,x+134,209);
        }
        p.rect(-900,208,2500,432,mode==0?0x329a86:0xfbba61);
        if(mode==0){
            p.rect(-900,208,2500,90,0x379ab0);
            for(int i=0;i<54;i++){
                float u=(i*131-meters*.08f%1080+1080)%1080-140;
                p.box(u,209+i*47%87,10+i%10,3,0x89e5db,1);
            }
        }else{
            for(int i=0;i<20;i++)p.oval((i*119-meters*.1f%1080+1080)%1080-140,244+i*39%80,91,19,0xd99952);
        }
        for(int i=0;i<54;i++){
            float q=i/54f,z=q+1/54f,y=208+q*432,u=mid(q),v=mid(z),w=width(q),s=width(z);
            p.poly(0x41485b,u-w,y,u+w,y,v+s,y+9,v-s,y+9);
            for(int d=-1;d<=1;d+=2){
                p.line(u+d*w,y,v+d*s,y+8,4+q*14,((int)(350*(1-q)/(1+q*4)+meters)/11)%2==0?W:F);
                if(((int)(350*(1-q)/(1+q*4)+meters)/18)%2==0)p.line(u+d*w/3,y,v+d*s/3,y+8,1+q*7,W);
            }
        }
        int nearest=approaching();
        for(int i=0;i<5;i++){
            if(road[i]>260||road[i]<-17||used[i])continue;
            float q=65/(road[i]+80),x=mid(q)+tracks[i]*width(q)*.64f,y=208+432*q;
            p.at(x,y,.16f+q*.88f);car(p,gold[i]?Y:i%2==0?B:V);if(gold[i])p.star(0,-116,22,Y);p.pop();
        }
        if(nearest>=0&&road[nearest]<=260){
            int x=400+tracks[nearest]*91;
            p.box(286,129,228,38,INK,12);
            p.text(cue(nearest),400,148,20,gold[nearest]?Y:W);
            if(gold[nearest])p.star(x,100,25,Y);else p.poly(F,x-18,89,x+18,89,x,114);
        }
        if(speed==0||inv%10<7){
            p.at(mid(.81f)+pos*239,568,1);
            if(speed>.87f)for(int j=0;j<12;j++){
                int side=(j&1)==0?1:-1;
                float x=side*(90+j*26),y=-164+(t*11+j*73)%190;
                p.line(x,y,x*1.17f,y+30,2,boost>0?Y:M);
            }
            if(drift>0)for(int i=0;i<7;i++){
                float d=(20-drift+i*4)%20;
                p.oval(-bank*d*.29f-9+i*3,d*1.7f,3+d*.36f,2+d*.2f,i%2==0?SOFT:W);
            }
            bike(p,bank);p.pop();
        }
        int distance=mode==0?3100:2000;
        p.box(88,24,624,34,INK,14);
        p.box(108,37,584,7,0x425678,4);
        p.box(108,37,584*min(1,meters/distance),7,M,4);
        for(int i=0;i<5;i++)if(!used[i]&&road[i]>0&&road[i]+meters<distance)
            p.dot(108+584*(meters+road[i])/distance,40,5,gold[i]?Y:F);
        p.dot(108+584*min(1,meters/distance),40,9,W);
        p.box(115,581,570,47,INK,18);
        p.text((int)(speed*142)+" km/h       "+(int)meters+(" / "+distance)+" m       "+drive(),400,604,22,W);
    }
    public void cover(P p){
        p.grad(0x273359,0xffab60);p.dot(480,151,99,Y);p.poly(0x242638,240,211,480,211,777,488,-77,488);
        p.line(325,221,170,484,13,W);p.at(467,332,1.54f);car(p,B);p.at(-114,52,1.34f);bike(p,-10);p.pop();p.pop();
    }
}
