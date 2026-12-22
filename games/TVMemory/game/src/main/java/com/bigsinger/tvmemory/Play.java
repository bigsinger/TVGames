package com.bigsinger.tvmemory;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "翻开两张相同的牌就能收集。不同的牌会翻回背面。\n先记住角落的图案，再逐行配对。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("果园翻牌","露珠花园",G,
              new String[]{"清晨采摘","午后速记","亲子轮流"},
              new String[]{"记住位置，找齐八对水果","九十秒配对十二组","两人交替，配对多者获胜"});
    }

    int[] cards;
    boolean[] done;
    int flip,opened;
    int w,cursor,first=-1,second=-1,timer,preview=179,turn,tries,pairs;
    int[] wins=new int[2];
    public void init(){
        w=mode==1?6:4;cards=new int[w*4];done=new boolean[cards.length];
        for(int i=0;i<cards.length;i++){int j=rand(i+1);cards[i]=cards[j];cards[j]=i/2;}
        repeat=true;keys="方向键选牌";confirm="翻开";hud();
    }
    void hud(){
        status="配对 "+pairs+" / "+cards.length/2;
        detail=mode==2?"蓝 "+wins[0]+"   红 "+wins[1]:mode==1?"剩余 "+clock(5459-max(0,t-179)):"尝试 "+tries+" 次";
    }
    public void key(int k){
        if(result!=0)return;
        if(k!=A){cursor=((cursor/w+DY[k]+4)%4)*w+(cursor%w+DX[k]+w)%w;fx(0);return;}
        if(preview>0||timer>0||done[cursor]||cursor==first)return;
        flip=12;opened=cursor;
        if(first<0){first=cursor;fx(5);}
        else{second=cursor;timer=cards[first]==cards[second]?20:55;tries++;fx(timer==20?4:2);}
    }
    public void step(){
        if(flip>0)flip--;
        if(preview>0){preview--;return;}
        if(timer>0&&--timer==0){
            if(cards[first]==cards[second]){
                done[first]=done[second]=true;wins[turn]++;pairs++;
                score+=max(35,210-tries*3);
            }else if(mode==2)turn=1-turn;
            first=second=-1;
            if(pairs*2==cards.length){
                note=mode!=2?"水果全部入篮":wins[0]==wins[1]?"平局":wins[0]>wins[1]?"蓝方获胜":"红方获胜";hud();end(true);return;
            }
        }
        if(mode==1&&t>=5579&&timer==0){note="时间到";end(false);}
        hud();
    }
    String prompt(){
        if(preview>0)return "记住画面    "+(1+preview/60);
        if(timer>0){
            if(cards[first]==cards[second])return mode==2?"配对成功  ·  继续翻牌":"配对成功";
            return mode==2?(turn==0?"下一手  ·  红方":"下一手  ·  蓝方"):"记住这两个位置";
        }
        String who=mode==2?(turn==0?"蓝方  ·  ":"红方  ·  "):"";
        return who+(first<0?"选第一张":"找相同的另一张");
    }
    int size(){return w==6?121:135;}
    public void touch(float x,float y,boolean start){
        int s=size();x-=400-s*w/2;y-=348-s*2;
        if(start&&x>=0&&y>=0&&x<s*w&&y<s*4){cursor=(int)y/s*w+(int)x/s;key(A);}
    }
    void back(P p,float x,float y,float s){
        p.tile(x,y,s,s,0x126771,10);p.box(x+8,y+8,s-16,s-18,0x268b8d,8);
        p.star(x+s*.5f,y+s*.5f,s*.28f,0x126771);p.dot(x+s*.5f,y+s*.5f,s*.085f,M);
    }
    public void paint(P p){
        p.grad(0x123334,0x09514e);
        int s=size();
        boolean miss=timer>0&&cards[first]!=cards[second];
        int active=mode==2&&miss?1-turn:turn;
        p.text(prompt(),400,40,25,preview>0?Y:mode==2?(active==1?F:B):timer>0&&!miss?M:W);
        if(mode==1&&t>=4979)p.text(clock(5638-t),692,40,25,Y);
        for(int i=0;i<cards.length;i++){
            int x=400-s*w/2+i%w*s+6,y=348-s*2+i/w*s+6,z=s-13;
            if(i==cursor)p.box(x-5,y-5,z+10,z+14,Y,13);
            float angle=(i==opened&&flip>0?flip:preview>0&&preview<=12?12-preview:
                    timer>0&&timer<=12&&(i==first||i==second)&&cards[first]!=cards[second]?12-timer:0)*.2617994f;
            boolean face=preview>0||done[i]||i==first||i==second;
            if(angle!=0)p.fold(x+z*.5f,max(.04f,abs(cosf(angle))));
            if(face&&cosf(angle)>=0){
                p.tile(x,y,z,z,done[i]?0x98e3b1:W,11);
                p.fruit(cards[i],x+z/2,y+z/2,z*.83f);
                if(done[i])p.text("✓",x+16,y+16,18,INK);
            }else back(p,x,y,z);
            if(angle!=0)p.pop();
        }
    }
    public void cover(P p){
        p.grad(0x15393b,0x128a7e);
        for(int i=0;i<6;i++)back(p,61+i%3*212,39+i/3*211,184);
        for(int d=-1;d<=1;d+=2){
            p.push(360+d*119,246,1,d*13);p.tile(-117,-133,234,266,W,24);p.fruit(2,0,0,211);p.pop();
        }
    }
}
