package com.bigsinger.tvrift;

import com.bigsinger.arcade.P;
import static com.bigsinger.arcade.Game.*;
import static com.bigsinger.arcade.P.*;
import static com.bigsinger.tvrift.Play.*;
import static com.bigsinger.tvrift.RiftArt.*;

import static java.lang.Math.*;

/** 粒子按事件序号和年龄求轨迹，读档时不需要重建随机数序列。 */
final class BattleFX {
    static void draw(P p,Spark s){
        int k=s.style,t=s.age;
        if(k==FLASH){flare(p,s.x,s.y,t,s.color,.51f);return;}
        if(k==FIRE){explosion(p,s.x,s.y,t,1);return;}
        p.at(s.x,s.y,1);
        if(k==SALUTE){
            p.text("+400",0,-13-t,21,MINT);
            for(int i=0;i<5;i++)p.star(i*16-32,9-t+(i%2)*12,7-t*.15f,Y);
        }else if(k==DUST){
            for(int i=0;i<6;i++){
                float radius=7-t*.38f;
                p.oval((i%2==0?-1:1)*(t*2+i*4),-t*(i%3+1)*.27f,radius*1.6f,radius,0x506277);
            }
        }else{
            for(int i=0;i<12;i++){
                float dx=sinf(i*11)*3.2f,dy=-3-(i%5)*1.41f;
                float u=t*dx,v=dy*t+.22f*t*t;
                if(v>32)continue;
                p.push(u,v,1,t*(i%2==0?-14:16)+i*25);
                p.rect(-7,-3,14,8,DARK);p.rect(-6,-3,12,5,k==SPLINTER?0xbd683a:PLATE);
                p.rect(-6,-3,10,2,k==SPLINTER?AMBER:ICE);p.pop();
            }
        }
        p.pop();
    }
    static void explosion(P p,float x,float y,int t,float scale){
        p.at(x,y,scale);
        final float f=t/42f;
        if(t<7){
            for(int j=0;j<8;j++){
                p.push(0,0,1,45*j+11);
                p.poly(j%2==0?Y:O,-9,-14,0,-88+t*6,12,-12);p.pop();
            }
        }
        for(int j=0;j<7;j++){
            int n=t-j%4*2;
            if(n<0)continue;
            float a=j*2.4f,r=(float)sin(n*.074f)*(j%3+1)*12;
            float u=cosf(a)*r,v=sinf(a)*r-n*1.39f;
            float d=max(0,min(1,n*.15f)*(1-f*f)*(23+j%3*4));
            int c=n<11?0xac3421:n<19?0x713139:0x342b40;
            p.dot(u,v,d,DARK);p.dot(u-2,v-3,d*.86f,c);
            p.oval(u-5,v-d*.6f,d*.51f,d*.31f,mix(c,ICE,.32f));
            if(n<20){
                p.dot(u,v+3,d*.87f,0xe6421a);
                p.dot(u-2,v,d*.72f,n<14?AMBER:O);
                p.dot(u-1,v+4,d*.51f,n<12?W:Y);
            }
        }
        if(t<11){p.dot(0,0,35-t*2,Y);p.dot(0,-3,31-t*2,W);}
        for(int i=0;i<14;i++){
            float dx=cosf(i*2.399f)*(2+i%3*1.7f),dy=-3+sinf(i*2.399f)*(i%4+4);
            float u=t*dx,v=t*dy+.18f*t*t;
            if(v>45)continue;
            float size=(1-f)*(4+i%3);
            p.line(u-dx*3,v-(dy+.36f*t)*3,u,v,size,0xd84d26);
            p.rect(u,v,size,size,t<15?W:Y);
        }
        p.pop();
    }
    static void round(P p,Bolt b){
        if(b.kind==GRENADE){
            float x=b.x+(72-b.age)*b.vx;
            p.rect(x-67,FLOOR-5,134,5,RED);
            for(int j=0;j<5;j++)p.rect(x-60+j*28,FLOOR-11,16,6,b.age%12<6?Y:RED);
            p.ring(b.x,b.y,13,3,Y,DARK);p.rect(b.x-5,b.y-6,11,12,RED);p.dot(b.x+3,b.y-9,4,Y);
            return;
        }
        if(b.hostile()){
            int c=b.kind==PLASMA?RED:O;
            p.ring(b.x,b.y,b.kind==PLASMA?10:14,3,DARK,c);p.dot(b.x,b.y,5,W);return;
        }
        float angle=(float)toDegrees(atan2(b.vy,b.vx));
        p.push(b.x,b.y,1,angle);
        if(b.kind==BEAM){
            float n=min(112,b.age*19);
            p.rect(-n,-6,n,12,0x0f758c);p.rect(-n,-3,n,6,MINT);p.rect(-n,-1,n,2,W);
            p.dot(1,0,6,W);
        }else if(b.kind==SHELL||b.kind==MISSILE||b.kind==TRACKER){
            boolean big=b.kind==SHELL;
            for(int i=0;i<4;i++)p.dot(-20-i*8,sinf(i+b.age)*4,7-i,0x506277);
            p.poly(O,-10,-6,-27,0,-13,5,-42,0);p.poly(Y,-10,-5,-31,0,-10,5);
            p.rect(-13,-6,21,12,DARK);p.rect(-11,-4,20,8,ICE);p.rect(-8,-3,11,3,W);
            p.poly(big?AMBER:RED,3,-6,14,0,3,6);p.rect(-12,-8,5,16,big?Y:RED);
        }else{
            int c=b.kind==TWIN?B:b.kind==PELLET?O:Y;
            p.rect(-16,-3,18,6,c);p.rect(-10,-1,13,3,W);p.dot(2,0,3,W);
        }
        p.pop();
    }
    static void boss(P p,Play g){
        float u=g.coreX(),v=g.coreY();
        int time=g.t,charge=g.clock;
        float drop=g.clearing==0?0:(136-g.clearing)*.96f;
        if(g.clearing==0||g.clearing>70){
            p.oval(u,FLOOR-4,135,10,DARK);
            p.push(u,v+drop,1,-drop*.32f);
            mech(p,0,0,1.27f,g.level,time,g.blink>0,charge<41||g.furious);
            if(g.furious){
                for(int i=0;i<4;i++){
                    float d=(time+i*10)%40;
                    p.dot(65-8*sinf(d*.19f),-56-2*d,16-d*.31f,0x462133);
                    p.rect(63,-57-2*d,5,6,O);
                }
                for(int j=0;j<3;j++){
                    p.push(-12,0,1,time*2+j*120);
                    p.poly(RED,-10,-43,0,-68,11,-43);p.pop();
                }
            }
            if(g.plating>0){
                int c=g.hitPlate>0?W:0x647689;
                p.poly(DARK,-96,-67,-28,-49,-18,32,-82,63,-104,-6);
                p.poly(c,-89,-57,-38,-42,-26,27,-76,52,-96,-6);
                p.poly(ICE,-86,-54,-39,-41,-38,-31,-90,-42);
                for(int j=0;j<4;j++)p.rect(-78,-28+j*17,36,8,DARK);
                for(int j=0;j<g.plating;j+=4)p.rect(-77,-28+(j/4)*9,5,6,Y);
                p.rect(-80,17,38,7,Y);
            }
            if(g.turret>0){
                p.at(-68,-105,1);
                p.rect(-30,-16,86,56,DARK);p.rect(-22,-10,73,33,PLATE);
                for(int j=0;j<3;j++){
                    p.rect(-62,-20+j*18,68,17,DARK);p.rect(-60,-18+j*18,63,9,0x506277);
                    p.rect(-55,-18+j*18,39,3,ICE);p.rect(-61,-13+j*18,5,9,g.attack==BARRAGE?RED:O);
                }
                p.ring(0,0,28,5,DARK,0x506277);p.ring(0,0,18,4,Y,DARK);
                p.dot(0,0,8+3*sinf(time*.17f),RED);
                p.rect(-33,-41,66,8,DARK);p.rect(-31,-39,62f*g.turret/(6+g.level),4,Y);p.pop();
            }else{
                p.rect(-84,-117,28,16,DARK);p.rect(-82,-114,18,4,O);
            }
            p.pop();
        }
        if(g.support>0){
            float f=(74-g.support)/74f,x=g.arena()-90+f*1030;
            p.at(x,188-sinf(f*3)*45,1);
            p.poly(PLATE,-72,-24,-23,-4,37,-8,64,4,-66,11);
            p.poly(MINT,-60,-18,-36,-3,-7,1,-62,3);p.poly(ICE,-15,0,-54,-38,-28,-34,24,0);
            p.rect(-96,3,45,4,Y);p.pop();
            if(f>.49f)p.line(u-520*(1-f),v-425*(1-f),u-520*(1-f)-31,v-425*(1-f)-25,9,Y);
        }
        blast(p,g);
    }
}
