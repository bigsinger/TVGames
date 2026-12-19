package com.bigsinger.tvrift;

import com.bigsinger.arcade.P;
import static com.bigsinger.arcade.Game.*;
import static com.bigsinger.arcade.P.*;
import static com.bigsinger.tvrift.Play.*;
import static com.bigsinger.tvrift.RiftArt.*;
import static java.lang.Math.*;

/** 以鞋底为原点。腿部关键帧、上身重心、枪管瞄准和后坐分别采样。 */
final class Squad {
    private static final int K=0x141423, TAN=0xe4965d, BROWN=0x8f493b, SKIN=0xffd095;
    private static final int GREEN=0x478378, LIT=0x96d997, RUST=0x9b382c, STEEL=0x506277;
    private static final String INK_MAP="#gtWGyaofredbhs";
    private static final int[] COLOR={K,0x288285,MINT,W,0x8396a2,Y,0xc55621,0xf38420,
            0x763933,RED,0x31233a,BROWN,0x30628b,0xffddaa,TAN};
    // 黄铜飞行盔、护目镜和耳机
    private static final String[] HEAD={
        "    #######",
        "  ##oWyyyyf##",
        " #ofyWWyfffof#",
        " #afyyyyfffof#",
        "#aoffffooooao##",
        "#raa#######aaoy#",
        "#r##bgtWttg#####",
        "#aG#btttg#tWttg#",
        "##G##ggg##gttg##",
        " #b#r###dhh###h#",
        " #aashhd#hhshdhs#",
        "  #ashhhhhhssss#",
        "  #rrshhh####h#",
        "  #e#rssshhhh#",
        "   ##rree####"
    };
    private static void pixels(P p,String[] rows,float u,float v,float size){
        for(int j=0;j<rows.length;j++){
            String s=rows[j];
            for(int i=0;i<s.length();){
                char c=s.charAt(i);int b=i++;
                while(i<s.length()&&s.charAt(i)==c)i++;
                if(c!=' ')p.rect(u+b*size,v+j*size,(i-b)*size+.12f,size+.12f,COLOR[INK_MAP.indexOf(c)]);
            }
        }
    }
    // 鞋尖、脚高、膝盖、膝高。由触地、支撑、蹬离到折膝收腿。
    static final int[][] STEP={{17,3,12,14},{9,3,11,15},{-3,3,4,15},{-14,5,-3,14},
            {-20,10,-7,17},{-14,16,1,17},{1,13,14,22},{15,8,17,20}};
    private static void leg(P p,int frame,boolean back,float hip,boolean crouch,int air,boolean skid){
        int side=back?-1:1;
        int[] s=STEP[(max(0,frame)+(back?4:0))%8];
        float x=s[0],y=-s[1],k=s[2],h=-s[3];
        if(frame<0||skid){x=side*(skid?19:11);k=x*.67f+5;y=-4;h=-15;}
        if(air!=0){x=side*(air<0?13:17)-3;y=back?-13:-7;k=back?-3:17;h=back?-14:air<0?-29:-22;}
        if(crouch){x=side*16;y=-4;k=side*11+4;h=-8;}
        p.line(-5,hip,k,h,14,K);p.line(k,h,x,y,12,K);
        p.line(-5,hip,k,h,9,back?0x224855:GREEN);p.line(k,h,x,y,7,back?PLATE:STEEL);
        p.rect(k-5,h-4,11,9,K);p.rect(k-3,h-3,8,6,back?BROWN:O);p.rect(k-3,h-3,6,2,Y);
        p.rect(x-6,y-5,13,9,K);p.rect(x-6,y-2,18,6,K);
        p.rect(x-4,y-5,8,4,back?RUST:TAN);p.rect(x+3,y-2,6,3,back?PLATE:ICE);
    }
    static void hero(P p,Play g,float x,float y,float size){
        boolean cover=g==null;
        int face=cover?1:g.face,t=cover?23:g.t,gun=cover?SALVO:g.gun;
        boolean crouch=!cover&&g.duck, skidding=!cover&&g.brake>4;
        int air=cover||g.ground?0:g.vy<0?-1:1;
        int frame=cover?0:g.moving&&g.wait==0?(int)(g.run*1.45f)%8:-1;
        float tilt=cover?0:g.flinch>5?-6:skidding?-5:g.turn>4?4:0;
        float recoil=cover?3:g.flash*.8f;
        float h=crouch?-17:air!=0?-40:-40+(frame<0?sinf(t*.087f):abs(sinf(frame*.7854f))*3)+(cover?0:g.land*.74f);
        p.at(x,y,size);if(face<0)p.fold(0,-1);
        leg(p,frame,true,h+15,crouch,air,skidding);leg(p,frame,false,h+15,crouch,air,skidding);
        p.at(tilt,h,1);
        float flap=sinf(t*.31f)*4+(air>0?-9:air<0?6:0);
        p.poly(0x781d39,-8,-6,-25,-8,-39,flap-7,-51,flap-12,-43,flap+1,-24,2,-10,4);
        p.poly(RED,-12,-6,-28,-6,-37,flap-6,-48,flap-9,-39,flap-2,-26,-2,-16,1);
        p.rect(-24,-6,15,21,K);p.rect(-22,-4,8,15,GREEN);p.rect(-22,-4,7,3,LIT);
        p.rect(-16,-5,25,23,K);p.rect(-12,-4,19,16,GREEN);p.rect(-10,-3,14,7,LIT);
        p.rect(-15,11,25,7,K);
        for(int j=0;j<3;j++){p.rect(j*7-13,11,5,6,BROWN);p.rect(j*7-13,11,5,3,AMBER);}
        p.push(crouch?9:2,crouch?-3:-7,1,crouch?10:tilt);
        pixels(p,HEAD,-16,crouch?-19:-27,crouch?1.58f:1.95f);
        p.pop();
        p.rect(-15,-7,22,5,0xb83238);p.rect(-12,-7,16,3,RED);
        boolean slash=!cover&&g.slash>0;
        p.push(3-recoil,gun==SALVO?5:1,1,slash?-63+g.slash*9:cover?-5:(float)toDegrees(atan(g.aim)));
        if(slash){
            p.line(0,0,21,0,10,BROWN);p.line(19,0,55,0,6,W);p.rect(19,-9,5,18,Y);
            p.poly(MINT,31,-38,58,-14,64,8,43,40,54,5,49,-13);
        }else gun(p,gun,recoil,t);
        p.pop();
        p.rect(-17,-5,13,14,K);p.rect(-15,-4,10,9,O);p.rect(-14,-4,9,4,Y);
        p.line(-9,6,1-recoil,7,7,BROWN);p.line(-10,4,1-recoil,6,4,SKIN);
        p.rect(-1-recoil,2,8,9,K);p.rect(-1-recoil,3,6,5,GREEN);
        p.pop();if(face<0)p.pop();p.pop();
    }
    private static void gun(P p,int kind,float recoil,int t){
        int color=kind==LANCE?MINT:kind==SALVO?RED:kind==SCATTER?O:kind==CELL?B:Y;
        p.rect(-8,-6,34,13,K);p.rect(11,-4,29,8,K);p.rect(1,-3,20,5,STEEL);
        if(kind==SALVO){
            p.rect(-6,-9,38,18,K);p.rect(-4,-7,34,14,0x6e7649);
            p.rect(-5,-6,34,3,0xd4cd85);p.rect(-2,0,14,4,0x495932);p.rect(19,-9,6,15,RED);p.rect(29,-11,7,19,K);
        }else if(kind==LANCE){
            for(int j=0;j<4;j++)p.rect(12+j*5,-7,3,12,j==t/3%4?W:MINT);
            p.rect(29,-7,7,4,ICE);p.rect(29,4,7,4,ICE);
        }else{
            if(kind==SCATTER){p.rect(22,-7,17,5,K);p.rect(26,-6,12,2,ICE);}
            p.rect(3,-8,8,4,K);p.rect(3,-7,6,2,color);
            p.rect(-4,-4,27,3,ICE);p.rect(8,5,7,8,K);p.rect(9,6,5,6,STEEL);
            p.rect(6,-1,6,3,color);p.rect(29,-5,6,11,STEEL);
            if(kind==CELL)for(int i=0;i<4;i++)p.rect(14+i*3,-6,2,7,K);
        }
        p.rect(15,3,8,7,K);p.rect(16,4,6,5,TAN);
        if(recoil>0)flash(p,38,0,recoil*.16f+.45f,kind==LANCE?MINT:O);
    }
    static void flash(P p,float x,float y,float scale,int c){
        p.at(x,y,scale);
        p.poly(c,0,0,17,-15,14,-6,39,-9,26,0,45,4,15,7,21,16,2,5);
        p.poly(Y,-1,0,14,-8,14,-3,32,0,11,6,13,9);
        p.poly(W,0,-3,19,0,2,4);p.pop();
    }
    static void vehicle(P p,int type,Play g,float x,float y,float scale){
        boolean parked=g==null,folded=!parked&&g.duck;
        float spin=parked||!g.moving||folded?0:g.run;
        float recoil=parked?0:g.flash;
        int coat=type==TANK?0x749055:0x34738a, light=type==TANK?0xd3da78:0x75efed;
        p.at(x,y,scale);
        if(!parked&&g.face<0)p.fold(0,-1);
        float h=folded?-19:parked?-44:-45+abs(sinf(spin))*3+g.land*.8f;
        if(type==TANK){
            p.tile(-50,-27,96,23,K,10);
            for(int j=0;j<5;j++)wheel(p,-38+j*18,-14,spin+j*.6f);
            for(int j=0;j<12;j++){
                float u=-47+j*7+spin*12%7;
                p.rect(u,-4,5,3,STEEL);p.rect(u,-28,5,3,STEEL);
            }
        }else{
            for(int j=-1;j<=1;j+=2){
                float u=22*j+11*sinf(spin)*j,v=-7-max(0,j*sinf(spin))*12;
                p.line(j*13,h+8,u-12,h/2,19,K);p.line(u-12,h/2,u,v,16,K);
                p.line(j*13,h+8,u-12,h/2,11,coat);p.line(u-12,h/2,u,v,7,STEEL);
                p.ring(u-12,h/2,9,4,K,light);p.rect(u-12,v-5,31,12,K);p.rect(u-8,v-4,20,5,O);
            }
        }
        p.at(0,h,1);
        if(!folded){
            p.line(-30,2,-38,-35,3,K);p.rect(-42,-36,8,4,RED);
            p.rect(-34,-10,46,19,K);p.rect(-30,-8,42,11,coat);p.rect(-30,-8,39,3,light);
            if(!parked){pixels(p,HEAD,-22,-34,1.74f);p.rect(-25,-13,38,7,K);p.rect(-23,-12,32,3,light);}
        }
        p.poly(K,-53,1,-35,-7,18,-13,44,-2,50,14,26,24,-46,21);
        p.poly(coat,-47,4,-32,-4,18,-9,40,1,42,12,24,18,-40,17);
        p.rect(-44,3,26,10,K);for(int i=0;i<4;i++)p.rect(-42+i*6,5,4,6,STEEL);
        p.rect(-13,5,12,5,light);p.rect(-9,1,4,13,light);
        p.rect(10,7,19,4,Y);p.rect(31,6,9,6,RED);
        p.push(9-recoil,-4,1,parked?0:(float)toDegrees(atan(g.aim)));
        p.rect(-2,-9,51,16,K);p.rect(0,-7,40,10,STEEL);p.rect(12,-6,27,3,ICE);
        p.rect(39,-10,11,18,K);p.rect(40,-8,7,12,coat);p.rect(33,-8,4,14,Y);
        if(type==STRIDER){p.rect(13,5,38,8,K);p.rect(19,6,29,3,B);}
        p.ring(0,0,14,3,K,coat);p.ring(0,0,8,3,light,PLATE);
        if(recoil>0)flash(p,48,0,recoil*.19f+.34f,type==TANK?O:B);
        p.pop();p.pop();
        if(!parked&&g.face<0)p.pop();
        p.pop();
    }
    static void wheel(P p,float x,float y,float angle){
        p.ring(x,y,9,2,PLATE,STEEL);p.dot(x,y,4,K);
        p.rect(x+cosf(angle)*6-1,y+sinf(angle)*6-1,3,3,ICE);
    }
    static void captive(P p,Prop a,int t){
        float f=a.age;
        if(f>=92)return;
        float arm=a.taken?-10:7*sinf(t*.12f);
        p.at(a.x-max(0,f-26)*1.65f,a.floor-max(0,f-26)*3.6f,1);
        if(f>=20){
            p.line(0,-36,0,-80,3,MINT);
            p.tile(-21,-83,42,9,STEEL,4);
            p.rect(-33,-86,66,3,B);p.rect(-18,-78,6,6,Y);p.rect(12,-78,6,6,Y);
        }
        float leg=f<26?0:sinf(f*.34f)*4;
        p.line(-4,-17,-7+leg,-3,8,K);p.line(4,-17,9-leg,-3,8,K);
        p.rect(-13,-35,25,27,K);p.rect(-10,-32,19,20,0x4884bc);
        p.rect(-7,-25,14,4,W);p.rect(-2,-30,4,14,W);
        for(int j=-1;j<=1;j+=2){
            p.line(j*9,-29,j*17,-24+arm,8,K);p.line(j*17,-24+arm,j*18,-35+arm,6,SKIN);
        }
        p.rect(-12,-54,24,21,K);p.rect(-9,-49,17,13,SKIN);
        p.rect(-12,-55,23,9,W);p.rect(-15,-49,30,4,ICE);p.rect(-3,-55,6,9,RED);
        p.rect(-7,-45,4,4,K);p.rect(3,-45,4,4,K);p.rect(-3,-39,6,2,RUST);
        p.pop();
    }
    static void prop(P p,Prop a,int t){
        if(a.kind==HANGAR){
            if(a.taken)return;
            vehicle(p,a.reward,null,a.x,a.floor,1);
            p.box(a.x-48,a.floor-121,96,30,K,5);p.text("登车",a.x,a.floor-106,19,MINT);
            return;
        }
        if(a.kind==PRISON)captive(p,a,t);
        p.at(a.x,a.floor,1);
        int rim=a.flash>0?W:ICE;
        if(a.hp==0){
            for(int j=0;j<6;j++)p.rect(-30+j*10,-3-j%3*2,8,4+j%3*2,a.kind==CASE?BROWN:STEEL);
        }else if(a.kind==PRISON){
            for(int i=-2;i<=2;i++){
                p.rect(i*14-3,-66,6,66,K);p.rect(i*14-2,-65,2,63,rim);
            }
            p.tile(-35,-74,70,12,STEEL,3);p.rect(-34,-7,68,7,STEEL);
            p.rect(-13,-40,26,17,K);p.rect(-9,-39,18,12,AMBER);p.rect(-3,-37,6,8,RUST);
        }else if(a.kind==CASE){
            p.rect(-29,-55,58,55,K);p.rect(-26,-52,52,49,BROWN);
            for(int i=-1;i<=1;i++)p.rect(-24,-50+(i+1)*15,49,12,TAN);
            p.line(-22,-48,22,-7,9,RUST);p.line(-21,-8,21,-48,8,Y);
            p.rect(-25,-54,50,4,rim);p.rect(-15,-40,31,28,K);
            p.text(a.reward==LANCE?"L":"H",0,-27,21,a.reward==LANCE?MINT:O);
        }else if(a.kind==DRUM){
            p.rect(-20,-53,40,53,K);p.rect(-17,-52,34,50,RUST);p.rect(-13,-51,22,49,RED);
            for(int i=0;i<3;i++){p.rect(-21,-54+i*24,42,6,K);p.rect(-19,-54+i*24,37,2,rim);}
            p.poly(Y,-11,-14,0,-37,11,-14);p.rect(-2,-28,4,7,K);p.rect(-2,-19,4,3,K);
        }else{
            p.rect(-36,-84,72,84,K);p.rect(-33,-81,66,78,STEEL);
            for(int i=0;i<4;i++){
                p.rect(-30,-76+i*18,60,16,PLATE);p.rect(-30,-76+i*18,60,3,rim);
                p.rect(-25,-72+i*18,5,6,K);p.rect(21,-72+i*18,5,6,K);
            }
            for(int j=0;j<4;j++)p.poly(Y,-33+j*15,-84,-25+j*15,-84,-17+j*15,-74,-25+j*15,-74);
        }
        if(a.hp>0&&a.hp<=(a.kind==WALL?6:2)){
            p.poly(K,-22,-48,-3,-31,-7,-23,14,-9,-1,-24,3,-33);
            if(a.hp<=3)p.poly(K,25,-49,7,-28,-3,-31,11,-37);
        }
        if(a.kind==PRISON&&!a.taken){
            float y=-99+sinf(t*.09f)*3;
            p.box(-32,y-15,64,29,K,4);p.text(a.hp>0?"求救":"救援",0,y,18,a.hp>0?Y:MINT);
        }
        p.pop();
    }
}
