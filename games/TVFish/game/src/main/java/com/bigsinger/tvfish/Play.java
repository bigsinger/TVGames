package com.bigsinger.tvfish;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("星湖垂钓","星湖渔舍",B,
              new String[]{"黄昏小钓","鱼图鉴","月下渔赛"},
              new String[]{"钓上三条鱼","分别钓起三种鱼","两分钟累积八百克"});
    }

    static final String[] NAMES={"银尾鱼","橙鳍鱼","蓝斑鱼"};
    int phase,age,kind,weight,fish,collection,due;float cast=.5f,tension,away;
    public void init(){keys="全程只需 OK";confirm="抛竿";}
    void set(int n){phase=n;age=0;confirm=new String[]{"抛竿","落钩","等待","提竿","收线","下一竿"}[n];}
    void escape(String why){msg(why);set(0);fx(3);}
    public void key(int k){
        if(k!=A)return;
        if(phase==0||phase==5){set(1);cast=0;fx(0);}
        else if(phase==1){kind=min(2,(int)(cast*3));due=140+rand(165);set(2);fx(1);}
        else if(phase==2)escape("提竿太早了");
        else if(phase==3){set(4);tension=41;away=79+kind*12;fx(5);}
        else{
            tension+=18;away-=12;fx(0);
            if(tension>=100){escape("张力过大，钓线断了");return;}
            if(away<=0){
                weight=116+rand(88)+kind*121;fish++;collection|=1<<kind;score+=weight;fx(8);set(5);
                if(mode==0&&fish>=3||mode==1&&collection==7||mode==2&&score>=800)msg("达成目标！");
            }
        }
    }
    public void step(){
        age++;status="鱼获 "+fish+" 条";detail=mode==2?clock(7200-t):"图鉴 "+Integer.bitCount(collection)+" / 3";
        if(mode==0&&fish>=3||mode==1&&collection==7||mode==2&&score>=800){
            if(phase!=5||age>96){note="总重 "+score+" 克";end(true);}return;
        }
        if(mode==2&&t>=7200){note="渔赛结束";end(false);return;}
        if(phase==1)cast=1-abs(1-age%200*.01f);
        if(phase==2&&age>=due){set(3);fx(4);}
        if(phase==3&&age>78)escape("鱼游走了");
        if(phase==4){
            tension-=.52f+.21f*sinf(age*.08f+kind);
            away+=.029f*kind;
            if(tension<=0)escape("线太松了");
        }
    }
    void fish(P p,int i){
        int c=i==0?0xaccce1:i==1?O:B;
        p.poly(c,-19,0,-46,-18,-42,0,-46,18);p.poly(shade(c,.63f),-13,-11,-4,-25,16,-10);
        p.oval(0,0,32,18,c);p.oval(0,8,27,9,mix(c,W,.64f));
        for(int j=0;j<=i;j++)p.dot(-15+9*j,-4,3,shade(c,.6f));
        p.dot(19,-3,6,W);p.dot(21,-4,3,INK);p.line(-5,3,-13,10,5,c);
    }
    void lake(P p){
        p.grad(mode==2?0x28244a:0xe17973,0xffce8b);p.dot(566,150,72,W);
        for(int j=0;j<8;j++)p.poly(j%2==0?0x413957:0x6c526c,j*122-243,237,j*122,81+j*43%128,j*122+163,237);
        p.rect(0,229,800,411,0x175576);
        for(int i=0;i<85;i++){
            float x=(i*139+t*.21f)%820,y=242+i*79%376;
            p.oval(x,y,8+i%23,2,abs(x-566)<i%49+26?0xe4b48c:0x347a96);
        }
    }
    public void paint(P p){
        lake(p);
        for(int j=0;j<3;j++){
            p.at(260+j*169+sinf(t*.017f+j)*36,397+29*sinf(j+t*.03f),1.04f);
            fish(p,j);p.pop();
        }
        for(int i=0;i<4;i++)p.tile(0,305+i*21,178-i*8,18,0x9b5b44,3);
        p.line(56,315,216,123,10,0x492742);p.line(63,313,215,131,3,Y);
        float x=207+cast*509,y=303+5*sinf(t*.12f)+(phase==3?26:phase==2&&age%83<10?10:0);
        if(phase==4)x=174+(x-174)*away/(79+kind*12);
        if(phase>=2&&phase<5){
            p.line(216,123,x,y,2,W);p.oval(x,y+6,37,6,B);p.oval(x,y+5,32,4,0x175576);
            p.bead(x,y-8,11,F);p.line(x,y-10,x,y-28,5,W);if(phase==3)p.star(x,y-54,22,Y);
        }
        p.box(48,467,704,145,INK,22);
        if(phase==5){p.at(205,540,2.5f);fish(p,kind);p.pop();p.text(NAMES[kind]+"    "+weight+" 克",510,540,32,Y);}
        else if(phase==1){
            for(int j=0;j<3;j++){
                p.box(94+j*205,545,202,20,COLORS[j+1],6);p.text(NAMES[j],195+j*205,510,22,W);
            }
            p.box(87+cast*615,531,12,50,W,4);
        }else if(phase==4){
            p.text("还剩 "+(int)ceil(away)+" 米   ·   "+(tension>77?"暂停收线":tension<25?"快收线":"保持节奏"),400,505,26,W);
            p.box(100,551,600,19,M,8);p.rect(100,551,108,19,O);p.rect(580,551,120,19,F);
            p.box(94+tension*6,538,12,45,W,5);
        }else{
            p.text(phase==0?"按 OK 开始抛竿":phase==2?"等浮标下沉…":"咬钩了！按 OK 提竿",400,521,32,phase==3?Y:W);
            for(int i=0;i<3;i++)p.text(NAMES[i],221+i*178,575,21,(collection&(1<<i))!=0?M:SOFT);
        }
    }
    public void cover(P p){
        lake(p);p.push(351,246,4.9f,-18);fish(p,1);p.pop();p.line(534,0,534,238,5,INK);p.bead(534,246,26,F);
    }
}
