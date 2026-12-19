package com.bigsinger.tvmaze;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("萤火追逐","夜林巡游",Y,
              new String[]{"露珠之夜","三重花园","星猎行动"},
              new String[]{"收集林中全部露珠","完成三片不同的夜林","借星光反追六只甲虫"});
    }

    int[] b=new int[165],bugs={14,150,164},dist=new int[165],queue=new int[165];
    int hero,dir=R,wish=R,dots,lives=3,power,slow,caught,shield;
    boolean go;
    public void init(){keys="提前转向";confirm="停 / 走";garden();}
    int x(int i){return 36+i%15*52;}
    int y(int i){return 60+i/15*52;}
    int near(int i,int k){
        int a=i%15+DX[k],b=i/15+DY[k];
        return a<0||a>=15||b<0||b>=11?i:b*15+a;
    }
    int toward(int i,float u,float v){
        u-=x(i);v-=y(i);return max(abs(u),abs(v))<24?A:abs(u)>abs(v)?u<0?L:R:v<0?U:D;
    }
    int visit(int start){
        Arrays.fill(dist,-1);dist[start]=0;int n=1;queue[0]=start;
        for(int j=0;j<n;j++)for(int k=0;k<4;k++){
            int z=near(queue[j],k);if(b[z]<0||dist[z]>=0)continue;
            dist[z]=dist[queue[j]]+1;queue[n++]=z;
        }
        return n;
    }
    void garden(){
        dots=0;
        for(int i=0;i<165;i++)b[i]=i%15%2==1&&i/15%2==1?-1:1;
        int n=visit(0);
        for(int j=0;j<16+level*2;j++){
            int i=rand(165);
            if(i%15<1||i%15>13||i/15<1||i/15>9||b[i]<0)continue;
            b[i]=-1;if(visit(0)==n-1)n--;else b[i]=1;
        }
        b[0]=0;stars();dots=n-1;reset();
    }
    void stars(){
        for(int i:new int[]{4,74,90,160}){
            if(b[i]==0)dots++;b[i]=2;
        }
    }
    void reset(){go=false;hero=0;bugs[0]=14;bugs[1]=150;bugs[2]=164;shield=100;power=0;dir=wish=R;}
    public void key(int k){if(k==A)go=!go;else{wish=k;go=true;}}
    int move(int i,int k){int z=near(i,k);return b[z]<0?i:z;}
    public void touch(float u,float v,boolean first){if(first)key(toward(hero,u,v));}
    boolean contact(){
        for(int j=0;j<(mode==0?2:3);j++)if(bugs[j]==hero){
            if(power>0){bugs[j]=hero<82?164:0;score+=240;caught++;fx(8);}
            else if(shield<=0){
                fx(3);if(--lives==0){note="萤火熄灭";end(false);}else reset();
                return true;
            }
        }
        return false;
    }
    void chase(){
        visit(hero);
        for(int j=0;j<(mode==0?2:3);j++){
            int i=bugs[j],z=i,best=Integer.MIN_VALUE;boolean roam=rand(4)==0;
            for(int k=0;k<4;k++){
                int a=move(i,k);if(a==i)continue;
                int s=(roam?0:dist[a]*(power>0?5:-5))+rand(5);
                if(s>best){best=s;z=a;}
            }
            bugs[j]=z;
        }
    }
    public void step(){
        status="露珠 "+dots;detail=power>0?"反追 "+clock(power):mode==2?"捕获 "+caught+" / 6":"爱心 × "+lives;
        if(!go)return;
        if(shield>0)shield--;if(power>0&&--power==0&&mode==2)stars();
        slow++;
        if(slow%11==0){
            if(move(hero,wish)!=hero)dir=wish;
            hero=move(hero,dir);
            if(b[hero]>0){
                if(b[hero]==2){power=360;fx(4);}else fx(5);
                b[hero]=0;score+=10;dots--;
            }
            if(contact())return;
        }
        if(slow%max(15,21-level*2)==0){chase();if(contact())return;}
        if(mode==2?caught>=6:dots==0){
            if(mode==1&&level<3){level++;garden();fx(8);}
            else{note="夜林重现光明";end(true);}
        }
    }
    void bug(P p,int c){
        p.oval(0,0,19,21,INK);p.oval(0,5,17,16,c);p.rect(-2,-6,4,27,INK);
        for(int d=-1;d<=1;d+=2){p.dot(d*8,-9,7,W);p.dot(d*8,-8,3,INK);p.dot(d*10,5,4,INK);}
    }
    void fly(P p){
        p.oval(-12,-8,11,15,M);p.oval(12,-8,11,15,M);p.bead(0,7,15,Y);
        p.oval(0,-6,14,11,INK);p.dot(-6,-7,4,W);p.dot(6,-7,4,W);
    }
    public void paint(P p){
        p.grad(0x183e3d,0x111c35);p.box(9,33,782,574,INK,15);
        for(int i=0;i<165;i++){
            if(b[i]<0){
                p.tile(x(i)-24,y(i)-25,48,46,0x246455,11);p.oval(x(i)-6,y(i)-5,12,6,0x459567);
            }else if(b[i]==2)p.star(x(i),y(i),17+3*sinf(t*.09f),Y);
            else if(b[i]==1)p.dot(x(i),y(i),5,M);
        }
        for(int i=0;i<(mode==0?2:3);i++){
            p.at(x(bugs[i]),y(bugs[i]),1);bug(p,power>0?B:i==0?F:i==1?V:O);p.pop();
        }
        if(shield>0||power>0)p.ring(x(hero),y(hero),25,3,power>0?Y:B,INK);
        p.at(x(hero),y(hero),1+.1f*sinf(t*.2f));fly(p);p.pop();
        p.dot(x(hero)+DX[wish]*24,y(hero)+DY[wish]*24,5,Y);
        if(!go)p.text("按方向起飞",400,622,20,Y);
    }
    public void cover(P p){
        p.grad(0x174448,0x0a1633);
        for(int i=0;i<8;i++)p.star(i*80+80,255+115*sinf(i),17,Y);
        p.at(305,228,5);fly(p);p.pop();p.at(525,283,2.9f);bug(p,F);p.pop();
    }
}
