package com.bigsinger.tvrift;

import com.bigsinger.arcade.P;
import static com.bigsinger.arcade.Game.*;
import static com.bigsinger.arcade.P.*;
import static com.bigsinger.tvrift.Play.*;
import static java.lang.Math.*;

/** 原创装甲、机械兽和横向卷轴场景。大厅插画与战场共用造型和调色板。 */
final class RiftArt {
    static final int DARK=0x08132a, EDGE=0x112041, PLATE=0x354c6b, ICE=0xb7d8e9;
    static final int MINT=0x54ffcc, AMBER=0xffbd39, RED=0xff4b59, PINK=0xff8b82;
    // 天顶、地平线、远山、近景、轨道灯、天体
    static final int[][] SKY={
        {0x2e2963,0xff9660,0xa65065,0x392950,0xffbb58,0xffdf89},
        {0x113d7d,0x95f5ec,0x4488ac,0x184566,0x75f6ff,0xfeffd6},
        {0x3e538f,0xe9cdff,0x778acf,0x304873,0x8ccafa,0xe4fdff},
        {0x131337,0x8b48a0,0x502e75,0x211e4a,0xee79fc,0xff6ac3},
        {0x2d1129,0xff642d,0x9b303a,0x411534,0xff9450,0xffcd59},
        {0x065263,0xc4ee91,0x429685,0x134752,0x70ffa9,0xfff7b1},
        {0x161a3e,0x487ba1,0x344262,0x151d39,0x60caff,0xc6f1fc},
        {0x0c102c,0x66357e,0x432660,0x211836,0xb183ff,0xf955b0}
    };
    static void sky(P p,int zone,float scroll,int t){
        int[] c=SKY[zone];
        p.grad(c[0],c[1]);
        for(int j=0;j<52;j++){
            float x=(j*181+9300-scroll*.042f)%930-30,y=16+(j*47)%266;
            p.rect(x,y,j%11==0?3:2,2,mix(c[0],W,.48f+.22f*sinf(.038f*t+j)));
        }
        float sun=615-92*sinf(scroll*.00076f);
        if(zone==7||zone==3){
            for(int n=0;n<4;n++)p.ring(sun,189,112-n*16,3,c[5],shade(c[2],.5f));
            p.dot(sun,189,56,c[0]);
            p.poly(c[5],sun-10,29,sun+12,174,sun-6,168,sun+10,321,sun-24,146,sun-5,156);
        }else{
            for(int i=4;i>=1;i--)p.dot(sun,195,78+i*12,mix(c[0],c[5],.52f-i*.067f));
            p.dot(sun,195,82,c[5]);
            for(int j=0;j<5;j++)p.rect(sun-88,201+14*j,176,2+j*1.6f,mix(c[2],c[1],.55f));
        }
        if(zone==4){
            for(int i=0;i<14;i++){
                float x=i*69-scroll*.12f%69;
                p.poly(c[3],x-45,0,x,84+(i*69)%141,x+64,0);
                p.poly(c[2],x,61,x,80+(i*69)%141,x+15,80);
            }
        }else if(zone==6&&t%190<31){
            int u=130+t/190*327%500;
            p.poly(0xb8e9fc,u,0,u-79,146,u-39,139,u-101,285,u+3,110,u-42,115);
        }
        for(int j=0;j<9;j++){
            float x=(j*273+10500-scroll*.10f-t*.12f)%1050-150,y=85+j*73%188;
            int mist=mix(c[2],c[5],.37f);
            p.rect(x,y,69+j*9,4,mist);p.rect(x+26,y-5,63,6,mist);
            p.rect(x+126,y,46,2,mist);
        }
        for(int layer=0;layer<2;layer++){
            int pitch=layer==0?156:114,col=c[2+layer];
            float at=scroll*(layer==0?.18f:.34f);
            for(int j=-1;j<11;j++){
                int i=j+50+(int)(at/pitch),n=(i*53+zone*17)%124;
                float x=j*pitch-at%pitch,y=259+layer*119+n;
                if(zone==3||zone==6){
                    p.rect(x,y,pitch-5,550-y,col);p.rect(x+15,y-18,60,19,col);
                    p.rect(x+24,y-61,4,63,col);p.dot(x+26,y-60,3,c[5]);
                    for(int a=0;a<3;a++)for(int b=0;b<5;b++)
                        if((a+b+i)%3>0)p.rect(x+12+29*a,y+10+b*24,16,6,mix(col,c[4],.36f));
                }else{
                    p.poly(col,x-136,532,x-27,y+28,x+7,y,x+40,y+29,x+193,532);
                    p.poly(mix(col,c[0],.33f),x+7,y,x+13,y+59,x+45,y+79,x+17,y+81,x+106,539,x+180,539);
                    if(zone==2)p.poly(0xbcdbef,x-43,y+52,x+7,y,x+54,y+49,x+17,y+35,x+9,y+43,x-9,y+31);
                    if((zone==1||zone==5)&&layer==0){
                        p.rect(x-70,y+1,149,18,c[3]);p.rect(x-64,y-4,136,8,c[4]);
                        p.rect(x-44,y-61,8,59,c[3]);p.dot(x-40,y-54,23,col);
                        p.rect(x+35,y+18,8,167,mix(c[5],c[2],.44f));
                    }
                }
            }
        }
        if(zone==1||zone==3||zone==5||zone==7)landmarks(p,zone,scroll,t);
        else for(int i=-1;i<5;i++){
            float x=i*290-scroll*.53f%290,top=271+((int)(scroll*.53f/290)+i+4)*61%125;
            int dark=shade(c[3],.74f);
            p.rect(x,top,18,530-top,dark);p.rect(x+33,top,12,530-top,dark);
            p.rect(x-15,top-4,74,15,dark);p.rect(x+4,top,8,6,c[4]);
            for(int j=0;j<4;j++)p.line(x,top+50*j,x+36,top+43+50*j,6,dark);
            if(zone==2){
                p.poly(c[2],x-13,top,x+14,top-61,x+42,top,x+7,top+34);
                p.poly(c[5],x-13,top,x+14,top-61,x+7,top+34);
            }else{
                p.rect(x+10,top-48,4,48,dark);p.rect(x+8,top-48,9,5,RED);
                p.line(x+43,top,x+145,top+37,3,dark);
            }
        }
        if(zone==3||zone==2||zone==4||zone==6)for(int i=0;i<47;i++){
            float x=(59*i+710)%799,y=(i*193+(zone==2?t*.6f:zone==4?-t*1.3f:t*7))%550;
            if(y<0)y+=550;
            if(zone==2||zone==4)p.rect(x,y,3,4,c[5]);
            else p.line(x,y,x-5,y+16,1,mix(c[5],c[3],.54f));
        }
        p.rect(-900,483,2700,157,DARK);
        for(int i=0;i<13;i++)p.rect(0,542+i*8,800,8,mix(DARK,c[4],.14f+i*.056f));
    }

    private static void landmarks(P p,int zone,float scroll,int t){
        int[] c=SKY[zone];
        int dark=shade(c[3],.77f);
        for(int i=-1;i<=3;i++){
            float x=131+367*i-scroll*.48f%367;
            if(zone==1){
                p.poly(dark,x-16,490,x-5,251,x+6,251,x+17,490);
                p.rect(x-9,371,6,118,c[2]);
                for(int j=0;j<3;j++){
                    p.push(x,252,1,t*.75f+j*120);
                    p.poly(dark,-5,0,-11,-47,4,-114,7,-54,4,0);
                    p.poly(ICE,-7,-59,4,-114,2,-56);
                    p.pop();
                }
                p.ring(x,252,14,6,dark,c[4]);
            }else if(zone==3){
                p.rect(x,225,23,261,dark);p.rect(x-45,224,215,11,dark);
                p.rect(x-39,233,38,22,dark);p.rect(x+6,160,8,71,dark);
                p.line(x+9,163,x+156,227,4,dark);p.line(x-32,227,x+9,163,4,dark);
                p.rect(x+7,157,6,6,PINK);
                p.rect(x+100,231,3,72,dark);p.rect(x+135,231,3,72,dark);
                p.rect(x+75,301,92,44,dark);
                for(int j=0;j<6;j++)p.rect(x+83+14*j,305,8,36,c[3]);
                p.rect(x+80,306,9,5,c[4]);
            }else if(zone==5){
                p.line(x,486,x-20,274,15,dark);
                p.line(x-15,321,x+48,251,11,dark);
                for(int j=0;j<6;j++){
                    float u=x-65+j*27,y=265-24*sinf(j*.62f);
                    p.dot(u,y,32+j%3*10,dark);p.dot(u-3,y-12,31,c[3]);
                    p.rect(u-4,y,4,62+j*27,dark);
                    p.dot(u-3,y+62+j*27,4,c[4]);
                }
            }else{
                p.poly(dark,x-49,489,x-21,330,x-10,188,x+16,240,x+40,489);
                p.rect(x-6,238,4,187,c[4]);
                for(int j=0;j<5;j++){
                    p.push(x+55+j*51,176+j%3*54+sinf(t*.02f+j*3)*22,1,j*35+t*.2f);
                    p.rect(-9,-9,19,19,dark);p.rect(-5,-5,5,5,c[4]);p.pop();
                }
            }
        }
    }

    static void deck(P p,float x,float w,float floor,int lamp){
        p.rect(x,floor,w,160,0x0e172b);
        p.rect(x,floor,w,15,PLATE);p.rect(x,floor,w,5,ICE);
        p.rect(x,floor+16,w,17,EDGE);
        for(int i=0;i<w-11;i+=25)p.rect(x+i+5,floor+21,11,4,lamp);
        for(int i=0;i<w-37;i+=50){
            p.rect(x+i+3,floor+45,39,68,0x1b2c42);
            p.rect(x+i+7,floor+50,31,54,DARK);
            for(int j=0;j<4;j++)p.rect(x+i+10,floor+55+j*11,23,5,0x324457);
        }
        p.rect(x,floor+118,w,7,PLATE);
    }
    static void floor(P p,Play g){
        int lamp=SKY[g.level-1][4];
        for(int i=max(0,g.tile(g.camera)-1);i<=g.tile(g.camera+820);i++){
            int x=g.center(i),a=i*TILE;char c=g.site(i);
            if(c=='_'){
                int span=(TILE-g.gap())/2;
                deck(p,a,span,FLOOR,RED);deck(p,a+TILE-span,span,FLOOR,RED);
                for(int d:new int[]{-1,1}){
                    float edge=x+d*g.gap()/2f;
                    p.rect(edge-5,FLOOR,10,121,RED);
                    p.rect(edge+(d<0?-49:0),FLOOR-6,49,9,Y);
                    p.poly(Y,edge+d*29,FLOOR-33,edge+d*29-10,FLOOR-19,edge+d*29+10,FLOOR-19);
                }
            }else deck(p,a,TILE,FLOOR,lamp);
            if(c=='B'||c=='-'){
                int top=g.platform(x);
                p.rect(x-80,top-3,160,23,DARK);
                p.rect(x-78,top,156,4,lamp);
                p.rect(x-76,top+7,152,9,PLATE);
                for(int j=-1;j<2;j++)p.rect(x+j*55-10,top+9,20,4,lamp);
            }else if(c=='^'){
                for(int j=-1;j<=1;j++){
                    int u=x+22*j;
                    p.poly(RED,u-12,FLOOR,u,FLOOR-39,u+12,FLOOR);
                    p.poly(Y,u-9,FLOOR,u,FLOOR-30,u+1,FLOOR);
                }
            }else if(c=='='){
                p.rect(x-7,FLOOR-82,14,82,DARK);
                p.tile(x-18,FLOOR-91,36,19,0xd54664,3);
                p.rect(x-18,FLOOR-73,36,70,0x903158);
                for(int j=0;j<7;j++)p.rect(x-15,FLOOR-70+j*10,30,6,(j+g.t/4)%3==0?W:RED);
            }else if(c=='C'){
                p.rect(x-4,FLOOR-159,8,159,PLATE);p.rect(x-2,FLOOR-159,3,159,ICE);
                p.poly(g.checkpoint>=x?MINT:Y,x+3,FLOOR-151,x+74,FLOOR-139,x+3,FLOOR-112);
                p.dot(x,FLOOR-160,7,W);
            }
        }
    }
    // 靴底为原点，跑步摆臂、折膝和枪栓后坐分开绘制。
    static void ranger(P p,float x,float y,float scale,int face,float stride,boolean air,boolean crouch,boolean fire,int gun){
        p.at(x,y,scale);
        if(face<0)p.fold(0,-1);
        float s=crouch?0:air?.77f:sinf(stride);
        float h=crouch?-14:air?-42:-40+abs(s)*2;
        for(int j=0;j<2;j++){
            float d=j*2-1,leg=s*d,foot=leg*14+d*5;
            float fy=crouch?-3:air?(d<0?-13:-5):-3-max(0,leg)*7;
            float knee=leg*7+6+d*5,ky=crouch?-8:air?-22-d*6:-15+min(leg,0)*2;
            p.line(-5,h+12,knee,ky,13,DARK);p.line(knee,ky,foot,fy,11,DARK);
            p.line(-5,h+12,knee,ky,8,j==0?0x375774:0x3ca6a7);
            p.line(knee,ky,foot,fy,6,j==0?0x213555:0x59768c);
            p.rect(foot-5,fy-4,16,7,DARK);p.rect(foot-2,fy-4,9,3,j==0?PLATE:ICE);
            p.rect(knee-3,ky-4,8,6,AMBER);
        }
        float tail=sinf(stride+.8f)*3;
        p.poly(RED,-9,h-6,-29,h-9,-46,h-1+tail,-31,h-1,-15,h+2);
        p.poly(0xff8955,-9,h-6,-22,h-8,-36,h-5+tail,-23,h-4);
        p.rect(-19,h-8,30,28,DARK);p.rect(-22,h-5,9,17,PLATE);p.rect(-21,h-5,6,4,MINT);
        p.rect(-9,h-5,17,20,0x148d91);p.rect(-8,h-4,15,8,MINT);
        p.rect(-16,h+14,26,5,DARK);p.rect(1,h+14,7,4,AMBER);
        p.rect(-10,h-19,26,18,DARK);p.rect(-7,h-24,19,9,DARK);
        p.rect(-8,h-18,22,7,AMBER);p.rect(-5,h-22,15,7,0xffde74);
        p.rect(-6,h-19,7,7,O);p.rect(-12,h-13,7,9,O);p.rect(-10,h-12,5,6,Y);
        p.rect(1,h-13,16,5,MINT);p.rect(5,h-13,10,2,W);
        p.rect(6,h-6,7,3,0x92c3be);
        p.rect(-3,h+2,18,10,DARK);p.rect(-1,h+4,16,4,0x4b7a90);
        int gunLight=gun==SCATTER?O:gun==CELL?B:MINT;
        float u=fire?2:5;
        p.rect(u,h-6,29,14,DARK);p.rect(u+20,h-3,15,7,DARK);
        p.rect(u+25,h-5,6,11,PLATE);p.rect(u+2,h-4,21,5,ICE);p.rect(u+2,h+2,16,3,PLATE);
        p.rect(u+6,h-9,8,4,DARK);p.rect(u+8,h-9,6,2,gunLight);p.rect(u+16,h-3,6,3,gunLight);
        p.rect(u+12,h+7,7,5,DARK);p.rect(u+17,h+5,6,6,O);
        p.rect(-15,h-4,13,13,DARK);p.rect(-13,h-4,10,10,O);p.rect(-12,h-4,9,5,Y);
        if(fire){
            p.poly(Y,35,h,42,h-10,42,h-5,55,h,41,h+6,39,h+10);
            p.dot(40,h,5,W);
        }
        if(face<0)p.pop();
        p.pop();
    }
    static void bot(P p,Bot b,float player){
        int flash=b.flash>0?W:RED;
        p.at(b.x,b.y,1);
        if(player>b.x)p.fold(0,-1);
        if(b.kind==GLIDER){
            for(int d=-1;d<=1;d+=2){
                p.line(d*10,-2,d*26,-18,7,DARK);
                p.rect(d*27-13,-20,26,8,PLATE);
                p.rect(d*27-17,-23,34,3,PINK);
                p.rect(d*27-5,-11,10,6,AMBER);
            }
        }else if(b.kind==WALKER){
            for(int i=-1;i<=1;i+=2){
                float x=i*10*sinf(b.age*.23f);
                p.line(i*6,6,x+6,22,11,DARK);p.rect(x,20,16,7,PLATE);p.rect(x,21,13,3,ICE);
            }
        }else{
            p.tile(-24,4,48,b.kind==GUN?20:28,DARK,5);
            p.rect(-21,9,42,8,PLATE);p.rect(-18,11,25,3,flash);
        }
        p.tile(-23,-21,46,33,DARK,8);
        p.rect(-16,-23,35,11,b.kind==MORTAR?O:flash);p.rect(-22,-14,43,6,PLATE);
        p.rect(-22,-4,24,7,flash);p.rect(-20,-3,13,4,Y);
        p.rect(8,-9,11,18,PLATE);p.rect(12,-8,4,14,ICE);
        p.rect(-33,8,27,9,DARK);p.rect(-31,8,16,3,PLATE);
        if(b.cool<23){p.dot(-34,11,6,Y);p.dot(-34,11,3,W);}
        if(player>b.x)p.pop();p.pop();
    }
    static void mech(P p,float x,float y,float s,int level,int t,boolean hit,boolean charging){
        int c=hit?W:SKY[level-1][4],armor=hit?ICE:0x56748b;
        float f=sinf(t*.065f);
        p.at(x,y,s);
        if(level==3){
            p.ring(0,0,124,5,c,DARK);p.ring(0,0,110,2,armor,DARK);
            for(int j=0;j<8;j++){
                p.push(0,0,1,j*45+t*.38f);
                p.poly(DARK,-28,-92,0,-162,28,-92);
                p.poly(c,-15,-106,0,-150,15,-106,0,-90);
                p.poly(armor,0,-150,15,-106,0,-90);p.pop();
            }
        }
        if(level==2){
            for(int d=-1;d<=1;d+=2){
                p.push(0,-26,1,d*(17+7*f));
                p.poly(DARK,-35,0,-86,-34,-154,-157,-37,-133,11,-67,36,-156,91,-174,86,-22);
                p.poly(armor,-43,-12,-131,-142,-51,-119,23,-38,50,-127,80,-150,64,-29);
                p.poly(c,-112,-122,-55,-101,-26,-59,-68,-79);
                for(int j=0;j<3;j++)p.rect(44,-105+j*20,26,8,c);
                p.pop();
            }
        }
        if(level==4){
            p.poly(DARK,-193,-97,-55,-81,32,-143,106,-176,92,-26,123,72,50,41,-58,65,-140,17);
            p.poly(armor,-161,-86,-46,-63,82,-147,63,-10,96,55,-63,32);
            for(int i=0;i<4;i++)p.line(27+i*12,-59-i*9,43+i*10,-34-i*5,5,c);
            for(int j=0;j<3;j++){
                for(int i=0;i<12;i++){
                    float u=-42-i*12,v=23+13*j+18*sinf(i*.48f+t*.055f+j);
                    p.rect(u-7,v-5,16,11,DARK);p.rect(u-5,v-4,10,6,i%3==0?c:armor);
                }
            }
        }else if(level==6){
            for(int i=0;i<9;i++){
                p.push(0,0,1,i*40+f*7);
                p.poly(DARK,-4,-47,-41,-99,-12,-144,10,-116,33,-81,14,-39);
                p.poly(c,-9,-56,-33,-99,-12,-133,0,-93);
                p.poly(0x178c7a,-9,-56,0,-93,-12,-133,24,-82);
                p.dot(-13,-95,6,W);p.pop();
            }
        }else if(level==7){
            for(int d=-1;d<=1;d+=2){
                float u=99*d;
                p.line(0,13,u,-48,19,DARK);
                p.tile(u-22,-152,44,176,PLATE,8);
                p.rect(u-5,-196,10,56,ICE);
                for(int j=0;j<7;j++)p.rect(u-30,-143+j*21,60,6,j%3==t/5%3?W:c);
                p.dot(u,-196,11,c);
                p.poly(c,u,-196,u*.4f,-157,u*.5f,-165,0,-119,u*.61f,-165,u*.47f,-163);
            }
        }else if(level==8){
            for(int j=0;j<12;j++){
                p.push(0,0,1,t*.55f+j*30);
                float r=130+10*sinf(t*.044f+j*3);
                p.poly(DARK,0,-r-31,22,-r,9,-r+23,-26,-r+8);
                p.poly(c,0,-r-22,14,-r,-16,-r+4);
                p.rect(-6,-r+10,11,5,RED);p.pop();
            }
            p.ring(0,0,105,9,0x58164d,DARK);p.ring(0,0,90,3,c,DARK);
        }
        if(level!=4&&level!=6&&level!=8)for(int i=-1;i<=1;i+=2){
            p.line(i*20,29,i*69,53,40,DARK);p.line(i*20,29,i*69,53,24,armor);
            p.tile(i*61-33,50,66,31,PLATE,5);p.rect(i*61-27,61,43,5,c);
        }
        if(level==1||level==5){
            for(int i=-1;i<=1;i+=2){
                p.push(0,0,1,i*(6+5*f));
                float u=-110,v=i*61;
                p.line(-19,0,u,v,32,DARK);p.line(-19,0,u,v,21,armor);
                p.tile(u-25,v-21,58,42,PLATE,6);
                p.poly(c,u,v-24,u-62,v-11,u-22,v-3,u-57,v+14,u,v+22);
                if(level==5)p.tile(u-49,v-33,38,66,RED,4);
                p.pop();
            }
        }
        p.tile(-70,-72,140,137,DARK,33);
        p.tile(-64,-69,129,115,armor,28);
        p.poly(DARK,-62,-43,-27,-28,46,-55,65,-16,59,31,-16,48,-71,14);
        p.poly(c,-66,-51,-12,-34,-18,-19,-65,-34);
        p.poly(c,-66,-51,-29,-82,22,-88,60,-49,10,-64);
        p.rect(-44,34,85,15,PLATE);
        for(int j=0;j<5;j++)p.rect(-35+j*15,37,7,8,ICE);
        p.ring(-10,0,39,6,0x223d57,DARK);
        p.ring(-10,0,30,4,charging?W:RED,0x681d42);
        p.dot(-10,0,charging?23:16+f*2,charging?Y:RED);
        p.dot(-13,-3,9,W);
        if(level==8){
            for(int i=-1;i<=1;i+=2){
                p.poly(RED,13*i,-35,30*i,-90,57*i,-106,42*i,-69,47*i,-45);
                p.poly(c,27*i,-62,42*i,-91,57*i,-106);
            }
        }
        p.tile(32,-29,27,55,PLATE,5);
        for(int i=0;i<3;i++)p.rect(38,-20+i*14,15,6,charging?RED:c);
        p.pop();
    }
    static int danger(Play g){
        return g.attack==LOW?O:g.attack==HIGH?RED:V;
    }
    static void blast(P p,Play g){
        if(g.clock>64||g.clearing>0)return;
        int c=danger(g);
        float y=FLOOR-(g.attack==LOW?16:53);
        if(g.attack==RAIN){
            float x=g.mark;
            for(int i=0;i<2;i++){
                p.rect(x-52+i*104,100,3,FLOOR-100,c);
                p.rect(x-52+i*82,FLOOR-9,22,9,c);
            }
            if(g.clock==0){p.rect(x-52,62,104,FLOOR-62,c);p.rect(x-32,62,64,FLOOR-62,W);}
            else for(int j=0;j<5;j++)p.rect(x-27,125+j*72+g.t%24,54,7,c);
        }else if(g.clock==0){
            p.rect(g.arena(),y-13,695,26,c);p.rect(g.arena(),y-5,695,10,W);
        }else{
            for(int i=0;i<19;i++)p.rect(g.arena()+i*36+g.clock%17,y-2,19,4,c);
            p.ring(g.coreX()-59,y,12+(g.clock%9),3,c,DARK);
        }
    }
    static void flare(P p,float x,float y,int age,int c,float scale){
        float f=age/22f;
        p.at(x,y,scale);
        if(f<.6f){p.dot(0,0,25-38*f,c);p.dot(0,0,16-26*f,W);}
        for(int i=0;i<11;i++){
            float a=i*.571f,r=(i%3*15+41)*f+5;
            p.rect(cosf(a)*r,sinf(a)*r+f*f*24,10-8*f,8-6*f,i%2==0?c:Y);
        }
        p.pop();
    }
    static void loot(P p,Cache b,int t){
        float u=b.x,v=b.y+4*sinf(t*.064f+b.x);
        int c=b.kind==MED?MINT:b.kind==BUBBLE?B:b.kind==SIGNAL?Y:b.kind==SCATTER?O:M;
        p.ring(u,v,20,3,c,DARK);
        if(b.kind==SIGNAL){
            p.ring(u,v,11,3,Y,DARK);p.dot(u,v,4,W);
            p.rect(u-2,v-26,4,11,Y);
        }else if(b.kind==MED){p.rect(u-11,v-3,22,6,MINT);p.rect(u-3,v-11,6,22,MINT);}
        else if(b.kind==BUBBLE)p.poly(B,u-11,v-9,u+11,v-9,u+9,v+4,u,v+13,u-9,v+4);
        else p.text(b.kind==CELL?"R":"S",u,v,22,c);
    }
    static void scene(P p,Play g){
        sky(p,g.level-1,g.camera,g.t);
        p.at(-g.camera,0,1);
        floor(p,g);
        if(!g.boss&&g.camera>g.arena()-790){
            int u=g.arena()+84;
            p.rect(u-13,FLOOR-205,26,205,EDGE);p.rect(u-5,FLOOR-194,10,182,PLATE);
            p.tile(u-79,FLOOR-237,158,61,DARK,6);
            p.text(g.missing()?"缺 "+(3-g.signals)+" 枚信标":"机甲区  →",u,FLOOR-207,23,g.missing()?Y:MINT);
            if(g.missing())for(int i=0;i<10;i++)p.rect(u-15,FLOOR-168+i*17,30,7,RED);
        }
        for(Cache b:g.pickups)if(abs(g.camera+400-b.x)<458)loot(p,b,g.t);
        for(Bot b:g.bots)if(abs(g.camera+400-b.x)<462)bot(p,b,g.x);
        if(g.boss){
            if(g.clearing==0||g.clearing>70)
                mech(p,g.coreX(),g.coreY(),1,g.level,g.t,g.blink>0||g.clearing>0,g.clock<41);
            blast(p,g);
        }
        if(g.smoke>0)for(int i=0;i<4;i++)p.rect(g.x-g.face*(10+i*9),g.y-13+i*3,g.smoke,4,ICE);
        if(g.shield>0){
            float u=g.x,v=g.y-33;
            for(int j=0;j<18;j++){
                float a=g.t*.025f+j*.349f;
                p.rect(u+cosf(a)*39,v+sinf(a)*42,4,5,B);
            }
        }
        if(g.inv==0||g.inv>60||g.t%7>1)
            ranger(p,g.x,g.y,1,g.face,g.moving&&g.wait==0?g.run:0,!g.ground,g.duck,g.flash>0,g.gun);
        float u=g.x,v=g.y-g.height()-18;
        p.poly(MINT,u-8,v-5,u+8,v-5,u,v+4);
        for(Bolt b:g.shots){
            float x=b.x,y=b.y;
            if(b.kind>=PLASMA){
                int c=b.kind==PLASMA?RED:O;
                p.ring(x,y,b.kind==PLASMA?9:13,3,DARK,c);p.dot(x,y,4,W);
            }else{
                int c=b.kind==RIFLE?Y:MINT;
                p.line(x-1.4f*b.vx,y-1.4f*b.vy,x,y,b.kind==RIFLE?5:9,c);
                p.dot(x,y,3,W);
            }
        }
        for(Spark a:g.bursts)flare(p,a.x,a.y,a.age,a.color,1);
        p.pop();
        hud(p,g);
    }
    private static void hud(P p,Play g){
        p.box(18,28,764,59,DARK,12);
        for(int i=0;i<5;i++){
            int x=34+i*26;
            p.rect(x,48,21,19,i<g.hp?MINT:PLATE);
            if(i<g.hp)p.rect(x,48,21,4,W);
        }
        p.label("×"+g.lives,174,58,24,W,45);
        if(g.boss){
            p.label(NAMES[g.level-1],233,58,23,Y,136);
            p.box(373,50,380,16,PLATE,4);
            p.box(373,50,380f*g.bossHp/g.maxBoss(),16,RED,4);
        }else{
            p.label(ZONES[g.level-1],231,58,22,W,131);
            p.box(360,52,300,10,PLATE,5);
            p.box(360,52,300*g.x/g.arena(),10,MINT,5);
            p.dot(360+300*g.x/g.arena(),57,7,W);
            p.word(g.mode==1?"信标 "+g.signals+"/3":(int)(g.x*100/g.arena())+"%",720,58,21,Y,101,0);
        }
        p.box(20,565,760,54,DARK,12);
        String action=g.duck?"下蹲":(!g.moving?"停止":g.face>0?"右行":"左行");
        p.label(action,42,592,22,MINT,66);
        p.label(g.gun==0?"步枪 + 重弹":LOOT[g.gun]+" "+(g.ammo+59)/60+"s",119,592,20,W,156);
        if(g.shield>0)p.label("盾 ×"+g.shield,289,592,20,B,77);
        String hint="反向按一次停，再按一次转身";
        if(g.boss)hint="核心暴露  ·  朝右射击";
        else if(g.missing()){
            float nearest=10000;
            for(Cache b:g.pickups)if(b.kind==SIGNAL&&abs(b.x-g.x)<abs(nearest))nearest=b.x-g.x;
            hint=abs(nearest)<145?"按上跳到金色信标台":"最近信标   "+(nearest<0?"← 左方  ":"→ 右方  ")+(int)abs(nearest)/10+" m";
        }
        else if(g.streak>0&&g.combo>1)hint="连续击破   × "+g.combo;
        else if(g.mode==1)hint="信标齐全  ·  前往右侧机甲区";
        int index=g.tile(g.x+g.face*148);
        char c=g.site(index);
        if((c=='_'||c=='^'||c=='=')&&!g.boss)hint="前方障碍    /    上键或 OK 跳跃";
        if(g.wait==0&&g.duck)hint="再按下起身   /   方向键恢复行进";
        p.word(hint,754,592,20,SOFT,388,1);
        if(g.boss&&g.clock<=64&&g.clearing==0){
            int color=danger(g);
            p.box(252,132,296,78,DARK,9);
            p.text(g.attack==LOW?(g.clock>34?"冲击波   准备跳":"↑  现在跳跃"):
                    g.attack==HIGH?"高能束   ↓ 下蹲":"落雷   ← → 移开",400,162,25,color);
            p.rect(271,190,258,6,PLATE);p.rect(271,190,g.clock*258/64f,6,color);
        }
        if(g.tip>0){
            p.box(221,92,358,37,DARK,8);
            p.word(g.note,400,110,20,Y,337,0);
        }
        if(g.wait>0||g.clearing>0){
            p.box(165,168,470,125,DARK,13);
            p.rect(192,190,5,79,MINT);
            p.label(g.clearing>0?g.note:"0"+g.level+"    "+ZONES[g.level-1],221,211,34,Y,385);
            p.label(g.clearing>0?"战区奖励   +"+(1200+g.hp*200):g.mode==2?"橙波跳跃 · 红线下蹲 · 落雷移开":
                    g.mode==1?"跳上三座信标台   ·   回收后开启机库":"自动跑射   ·   按上跳跃   ·   按左刹停",221,256,21,W,384);
        }
    }
    static void cover(P p){
        sky(p,0,55,300);
        mech(p,532,243,1.18f,2,17,false,true);
        p.poly(0x15243d,-20,430,230,378,413,474,800,376,800,540,-20,540);
        p.poly(0x273d5d,-10,431,179,384,300,421,294,436,-10,466);
        for(int j=0;j<6;j++)p.rect(20+j*36,436-j*4,20,6,AMBER);
        ranger(p,224,401,4.3f,1,1.17f,false,false,true,1);
        p.line(434,231,491,231,8,Y);p.line(481,231,497,231,4,W);
        flare(p,636,356,8,O,2.7f);
        flare(p,47,247,18,Y,1.23f);
    }
}
