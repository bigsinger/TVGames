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

    // 远处输送管和近处舱壁采用不同的卷轴速度，舱壁在载具、油库和首领背后让出轮廓。
    static void industry(P p,Play g){
        int[] palette=SKY[g.level-1];
        int shade=mix(palette[3],DARK,.28f),metal=mix(palette[2],DARK,.42f);
        float camera=g.camera;
        for(int i=-1;i<=4;i++){
            int n=i+(int)(camera*.68f/307)+20+g.level;
            float x=i*307-camera*.68f%307;
            float y=421-((n%3)*27);
            if(n%2==0){
                p.rect(x+8,y-33,79,173,shade);
                p.rect(x+5,y-36,85,12,metal);p.rect(x+11,y-20,61,6,DARK);
                for(int j=0;j<3;j++){
                    p.rect(x+17+j*18,y-18,9,2,palette[4]);
                    p.rect(x+11+j*23,y-5,9,111,DARK);
                }
                p.rect(x+27,y-88,13,53,shade);p.rect(x+25,y-88,17,6,metal);
                for(int j=0;j<4;j++){
                    float at=((g.t+j*24)%96)/96f;
                    p.dot(x+32+34*at,y-95-53*at,6+at*10,mix(metal,palette[2],.5f*at));
                }
                p.rect(x+63,y-112,3,78,shade);p.rect(x+60,y-114,8,4,AMBER);
            }
            p.rect(x-40,451,310,11,shade);p.rect(x-40,450,310,3,metal);
            p.rect(x-40,469,310,6,shade);
            for(int j=0;j<4;j++){
                float post=x-32+j*77;
                p.rect(post,444,8,64,shade);p.rect(post,444,8,3,metal);
                p.line(post+6,461,post+39,486,6,shade);
            }
        }
    }
    static void depot(P p,Play g){
        if(g.mode==2||g.boss)return;
        float x=g.center(OUTPOSTS[g.level-1][3]);
        if(abs(x-g.camera-400)>552)return;
        int fall=g.collapse;
        p.at(x,FLOOR,1);
        for(int j=-1;j<=1;j+=2){
            p.rect(j*92-6,-105,12,105,DARK);
            p.rect(j*92-4,-104,5,103,PLATE);
            p.rect(j*92-7,-104,14,6,fall>0?DARK:RED);
        }
        p.rect(-100,-77,200,77,DARK);
        for(int i=0;i<9;i++)p.rect(-96+22*i,-71,16,62,0x303949);
        if(fall<59){
            // 顶部两座油罐先后从铆接处脱落。
            for(int j=-1;j<=1;j+=2){
                int d=max(0,fall-9*j-9);
                if(d>40)continue;
                p.push(40*j,-80+d*d*.044f,1,d*j*.84f);
                p.oval(0,-93,39,17,DARK);
                p.rect(-39,-92,78,96,DARK);p.rect(-35,-91,70,86,0x6b4a49);
                p.rect(-29,-89,43,81,0x965a46);p.rect(-24,-88,11,82,0xba7751);
                for(int i=0;i<3;i++){
                    p.rect(-39,-90+i*35,78,10,DARK);p.rect(-38,-89+i*35,75,4,0x957575);
                }
                p.rect(-12,-118,25,13,DARK);p.rect(-11,-118,24,4,PLATE);
                p.poly(Y,-13,-30,0,-52,13,-30);p.rect(-2,-45,4,8,DARK);p.rect(-2,-35,4,3,DARK);
                p.pop();
            }
        }
        p.rect(-109,-84,218,18,DARK);p.rect(-108,-84,216,3,ICE);
        for(int j=0;j<12;j++){
            int u=-107+j*18;
            p.poly(AMBER,u,-70,u+8,-80,u+16,-80,u+8,-70);
        }
        if(fall>40)for(int i=0;i<9;i++){
            float a=(g.t+i*13)%91;
            p.dot(53*sinf(i*9)+a*.44f,-85-a,19-.13f*a,0x372a3a);
            p.poly(i%2==0?O:RED,-67+i*15,-85,-60+i*15,-103-14*sinf(i+g.t*.26f),-50+i*15,-85);
        }
        p.pop();
    }
    static void gantry(P p,Play g){
        int c=SKY[g.level-1][3],u=g.arena();
        if(u>g.camera+1030)return;
        p.at(u+687,0,1);
        p.rect(-67,153,246,357,c);
        p.rect(-56,183,190,314,DARK);
        for(int j=0;j<13;j++){
            p.rect(-55,177+j*26,193,19,c);p.rect(-54,177+j*26,193,5,PLATE);
        }
        for(int j=-1;j<=1;j+=2){
            float x=28+j*116;
            p.rect(x-21,128,42,380,DARK);p.rect(x-16,142,31,361,c);
            p.rect(x-15,156,5,336,PLATE);
            for(int i=0;i<6;i++){
                p.rect(x-20,169+i*55,40,11,DARK);
                p.rect(x-11,170+i*55,11,3,PLATE);
            }
            p.rect(x-11,123,24,12,g.furious?RED:Y);
        }
        p.rect(-121,147,285,28,DARK);p.rect(-117,147,280,4,PLATE);
        p.label("HANGAR   0"+g.level,-55,163,16,SOFT,146);
        p.pop();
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
        for(int i=0;i<w-36;i+=50){
            p.rect(x+i+4,floor+6,4,6,DARK);
            p.rect(x+i+15,floor+6,28,2,0x253049);
            p.rect(x+i+12,floor+35,25,4,PLATE);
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
    static void bot(P p,Bot b,float player){
        int flash=b.flash>0?W:RED;
        p.at(b.x,b.y,1);
        if(player>b.x)p.fold(0,-1);
        if(b.kind==RAIDER){
            if(b.y<FLOOR-30){
                for(int i=-1;i<=1;i++){
                    float u=i*32;
                    p.line(u,-66,i*9,-9,2,ICE);
                    p.oval(u,-69+abs(i)*9,23,17,DARK);
                    p.oval(u,-71+abs(i)*9,22,14,i==0?O:RED);
                    p.rect(u-12,-79+abs(i)*9,17,4,AMBER);
                }
            }
            p.rect(-16,-25,32,47,DARK);
            p.rect(-13,-12,26,26,0x914143);
            for(int i=-1;i<=1;i+=2){
                p.rect(i*9-7,14,15,16,DARK);p.rect(i*9-5,16,9,6,PLATE);
            }
            p.rect(-19,-30,38,16,flash);p.rect(-24,-20,41,5,DARK);
            p.rect(-14,-12,18,6,Y);p.line(8,7,-23,b.cool<22?-8:10,11,PLATE);
            p.dot(-24,b.cool<22?-9:8,8,b.cool<22?Y:O);
            if(player>b.x)p.pop();p.pop();return;
        }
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
        for(int side=-1;side<=1;side+=2){
            p.rect(45*side-9,16,20,16,0x273249);
            p.rect(45*side-8,17,17,7,armor);
            p.dot(49*side,-12,5,DARK);p.dot(49*side,-13,3,ICE);
        }
        for(int i=0;i<3;i++)p.rect(12+i*11,-68,7,14,DARK);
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
        if(g.clock>64||g.clearing>0||g.stun>0)return;
        int c=danger(g);
        float y=FLOOR-(g.attack==LOW?16:53);
        if(g.attack>=RAIN){
            for(int column=0;column<(g.attack==BARRAGE?2:1);column++){
            float x=column==0?g.mark:g.secondMark();
            for(int i=0;i<2;i++){
                p.rect(x-52+i*104,100,3,FLOOR-100,c);
                p.rect(x-52+i*82,FLOOR-9,22,9,c);
            }
            if(g.clock==0){p.rect(x-52,62,104,FLOOR-62,c);p.rect(x-32,62,64,FLOOR-62,W);}
            else for(int j=0;j<5;j++)p.rect(x-27,125+j*72+g.t%24,54,7,c);
            }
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
        int c=b.kind==MED?MINT:b.kind==BUBBLE?B:b.kind==SIGNAL?Y:b.kind==SCATTER?O:b.kind==SALVO?RED:b.kind==LANCE?MINT:M;
        p.ring(u,v,20,3,c,DARK);
        if(b.kind==SIGNAL){
            p.ring(u,v,11,3,Y,DARK);p.dot(u,v,4,W);
            p.rect(u-2,v-26,4,11,Y);
        }else if(b.kind==MED){p.rect(u-11,v-3,22,6,MINT);p.rect(u-3,v-11,6,22,MINT);}
        else if(b.kind==BUBBLE)p.poly(B,u-11,v-9,u+11,v-9,u+9,v+4,u,v+13,u-9,v+4);
        else p.text(b.kind==CELL?"R":b.kind==SALVO?"H":b.kind==LANCE?"L":"S",u,v,22,c);
    }
    static void scene(P p,Play g){
        sky(p,g.level-1,g.camera,g.t);
        industry(p,g);
        // 爆炸只给场景施加短促位移，计分、提示和触控坐标保持稳定。
        p.at(-g.camera+sinf(g.t*2.3f)*g.shake*.48f,cosf(g.t*2)*g.shake*.27f,1);
        gantry(p,g);depot(p,g);floor(p,g);
        if(!g.boss&&g.camera>g.arena()-790){
            int u=g.arena()+84;
            p.rect(u-13,FLOOR-205,26,205,EDGE);p.rect(u-5,FLOOR-194,10,182,PLATE);
            p.tile(u-79,FLOOR-237,158,61,DARK,6);
            p.text(g.missing()?"缺 "+(3-g.signals)+" 枚信标":"机甲区  →",u,FLOOR-207,23,g.missing()?Y:MINT);
            if(g.missing())for(int i=0;i<10;i++)p.rect(u-15,FLOOR-168+i*17,30,7,RED);
        }
        for(Prop a:g.props)if(abs(g.camera+400-a.x)<590)Squad.prop(p,a,g.t);
        for(Cache b:g.pickups)if(abs(g.camera+400-b.x)<458)loot(p,b,g.t);
        for(Bot b:g.bots)if(abs(g.camera+400-b.x)<462)bot(p,b,g.x);
        if(g.boss)BattleFX.boss(p,g);
        if(g.smoke>0)for(int i=0;i<4;i++)p.rect(g.x-g.face*(10+i*9),g.y-13+i*3,g.smoke,4,ICE);
        if(g.shield>0){
            float u=g.x,v=g.y-33;
            for(int j=0;j<18;j++){
                float a=g.t*.025f+j*.349f;
                p.rect(u+cosf(a)*(g.ride==0?39:61),v+sinf(a)*42,4,5,B);
            }
        }
        if(!g.bridge(g.x))p.oval(g.x,g.platform(g.x)>=g.y?g.platform(g.x):FLOOR,g.ride!=0?47:20,4,DARK);
        if(g.ride!=0){
            Squad.vehicle(p,g.ride,g,g.x,g.y,1);
            if(g.mount>0)p.oval(g.x,g.y-23,60-g.mount,3,MINT);
        }else{
            if(g.inv==0||g.inv>60||g.t%7>1)Squad.hero(p,g,g.x,g.y,1);
            if(g.flash>0&&g.gun!=LANCE){
                float f=6-g.flash;
                p.rect(g.x-g.face*5*f,g.muzzle()-sinf(f*.55f)*22,5,3,Y);
            }
        }
        float u=g.x,v=g.y-g.height()-25;
        p.poly(MINT,u-8,v-5,u+8,v-5,u,v+4);
        for(Bolt b:g.shots)BattleFX.round(p,b);
        for(Spark a:g.bursts)BattleFX.draw(p,a);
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
            p.label(NAMES[g.level-1],226,58,23,Y,g.furious?79:136);
            p.box(373,50,380,16,PLATE,4);
            if(g.plating>0)p.rect(373,39,380f*g.plating/(10+g.level*2),7,Y);
            if(g.furious)p.label("过载",309,58,17,RED,50);
            p.box(373,50,380f*g.bossHp/g.maxBoss(),16,RED,4);
        }else{
            p.label(ZONES[g.level-1],231,58,22,W,131);
            p.box(360,52,300,10,PLATE,5);
            p.box(360,52,300*g.x/g.arena(),10,MINT,5);
            p.dot(360+300*g.x/g.arena(),57,7,W);
            p.word(g.mode==1?"信标 "+g.signals+"/3":(int)(min(g.x,g.arena())*100/g.arena())+"%",720,58,21,Y,101,0);
        }
        if(!g.boss&&g.mode!=2){
            p.box(22,94,151,38,DARK,5);p.label("救援",36,113,20,ICE,53);
            for(int j=0;j<2;j++){
                float x=110+j*35;
                p.rect(x-12,102,24,23,j<g.rescued?MINT:PLATE);
                p.rect(x-8,110,16,6,DARK);p.rect(x-3,105,6,16,DARK);
            }
        }
        p.box(20,565,760,54,DARK,12);
        String action=g.duck?"下蹲":(!g.moving?"停止":g.face>0?"右行":"左行");
        p.label(action,42,592,22,MINT,66);
        if(g.ride==0)p.label(g.gun==0?"步枪 + 重弹":LOOT[g.gun]+" "+(g.ammo+59)/60+"s",119,592,20,W,156);
        else{
            p.label(RIDES[g.ride]+"  "+g.fuel,119,592,21,Y,136);
            for(int j=0;j<3;j++)p.rect(265+j*11,583,8,18,j<g.armor?Y:PLATE);
        }
        if(g.shield>0)p.label("盾×"+g.shield,307,592,19,B,57);
        String hint="反向按一次停，再按一次转身";
        if(g.boss)hint=g.turret>0?"跳射拆肩炮  ·  平射攻核心":"肩炮已毁  ·  朝右射击";
        else if(g.ride!=0)hint="黄格为车甲  ·  上跳下蹲不变";
        else if(g.missing()){
            float nearest=10000;
            for(Cache b:g.pickups)if(b.kind==SIGNAL&&abs(b.x-g.x)<abs(nearest))nearest=b.x-g.x;
            hint=abs(nearest)<145?"按上跳到金色信标台":"最近信标   "+(nearest<0?"← 左方  ":"→ 右方  ")+(int)abs(nearest)/10+" m";
        }
        else if(g.streak>0&&g.combo>1)hint="连续击破   × "+g.combo;
        else if(g.mode==1)hint="信标齐全  ·  前往右侧机甲区";
        for(Prop a:g.props)if(!a.taken&&(a.x-g.x)*g.face>0&&(a.x-g.x)*g.face<300){
            if(a.kind==PRISON)hint=a.floor==FLOOR?"靠近解救人质，获得武器":"跳到高台，靠近救援";
            if(a.kind==HANGAR)hint="走近登车   /   跳过保留步兵";
        }
        int index=g.tile(g.x+g.face*148);
        char c=g.site(index);
        if((c=='_'||c=='^'||c=='=')&&!g.boss)hint="前方障碍    /    上键或 OK 跳跃";
        if(g.wait==0&&g.duck)hint="再按下起身   /   方向键恢复行进";
        p.word(hint,754,592,20,SOFT,388,1);
        if(g.boss&&g.clock<=64&&g.clearing==0&&g.stun==0){
            int color=danger(g);
            p.box(252,132,296,78,DARK,9);
            p.text(g.attack==LOW?(g.clock>34?"冲击波   准备跳":"↑  现在跳跃"):
                    g.attack==HIGH?"高能束   ↓ 下蹲":g.clock>=48?"正在锁定落点":
                    (g.attack==RAIN?"落雷":"双重齐射")+(g.mark-g.arena()<252?"  → 向右避开":"  ← 向左避开"),400,162,25,color);
            p.rect(271,190,258,6,PLATE);p.rect(271,190,g.clock*258/64f,6,color);
        }
        if(g.tip>0){
            p.box(221,92,358,37,DARK,8);
            p.word(g.note,400,110,20,Y,337,0);
        }
        if(g.wait>0||g.clearing>0&&g.clearing<70){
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
        BattleFX.explosion(p,570,326,13,2.1f);
        Squad.vehicle(p,TANK,null,474,424,1.72f);
        Squad.hero(p,null,211,418,4.75f);
        p.line(491,207,557,202,8,Y);p.line(541,203,571,200,4,W);
        flare(p,636,356,8,O,2.7f);
        flare(p,47,247,18,Y,1.23f);
    }
}
