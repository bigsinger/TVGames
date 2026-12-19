package com.bigsinger.tvlines;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("五彩连珠","星云棋盘",M,
              new String[]{"星河五连","四连启程","七色无尽"},
              new String[]{"五颗连线，累计消除五十颗","四颗即可消除，共消三十颗","七种颜色，尽量延长对局"});
    }

    int[] b=new int[81],incoming=new int[3],parent=new int[81],route=new int[81];
    boolean[] gone=new boolean[81];
    int cur=40,pick=-1,num,turn,total,pulse;
    public void init(){
        repeat=true;keys="移动光标";confirm="选择";
        b[40]=rand(5)+1;roll();spawn();spawn();spawn();clear();
    }

    int x(int i){return 152+i%9*62;}
    int y(int i){return 51+i/9*62;}
    int next(int i,int k){
        int a=i%9+DX[k],b=i/9+DY[k];return a<0||b<0||a>=9||b>=9?i:b*9+a;
    }
    int hit(float u,float v){
        u-=121;v-=20;
        return u<0||v<0||u>=558||v>=558?-1:(int)u/62+(int)v/62*9;
    }
    void roll(){for(int i=0;i<3;i++)incoming[i]=1+rand(mode==2?7:mode==1?4:5);}
    void spawn(){
        for(int c:incoming){
            int a=-1,n=0;
            for(int j=0;j<81;j++)if(b[j]==0&&rand(++n)==0)a=j;
            if(a<0)break;
            b[a]=c;
        }
        roll();
    }
    boolean clear(){
        Arrays.fill(gone,false);
        for(int k=0;k<81;k++)if(b[k]!=0)for(int d:new int[]{1,9,8,10}){
            int n=1,dx=d==9?0:d==8?-1:1;
            while(k+d*n<81&&k%9+dx*n>=0&&k%9+dx*n<9&&b[k+d*n]==b[k])n++;
            if(n>=(mode==1?4:5))for(int j=0;j<n;j++)gone[k+j*d]=true;
        }
        int n=0;for(int i=0;i<81;i++)if(gone[i]){b[i]=0;n++;}
        if(n==0)return false;
        total+=n;score+=n*n*5;pulse=24;fx(n>5?8:4);return true;
    }
    void trace(){
        num=0;if(pick<0||b[cur]!=0)return;
        Arrays.fill(parent,-1);int[] q=new int[81];int size=1;q[0]=pick;parent[pick]=pick;
        for(int j=0;j<size;j++)for(int k=0;k<4;k++){
            int z=next(q[j],k);
            if(parent[z]>=0||b[z]!=0)continue;
            parent[z]=q[j];q[size++]=z;
        }
        if(parent[cur]>=0)for(int i=cur;i!=pick;i=parent[i])route[num++]=i;
    }
    public void key(int k){
        if(k!=A){cur=next(cur,k);trace();return;}
        if(b[cur]>0){pick=pick==cur?-1:cur;fx(0);trace();return;}
        if(pick<0){msg("先选一颗彩珠");return;}
        trace();if(num==0){fx(2);msg("路线被挡住了");return;}
        b[cur]=b[pick];b[pick]=0;num=0;pick=-1;turn++;fx(5);
        if(!clear()){spawn();clear();}
        if(mode<2&&total>=(mode==0?50:30)){note="连线目标完成";end(true);return;}
        for(int v:b)if(v==0)return;
        note="棋盘已满";end(mode==2);
    }
    public void step(){if(pulse>0)pulse--;status="消除 "+total+" 颗";detail="第 "+turn+" 步";confirm=pick<0?"选球":"落位";}
    public void touch(float x,float y,boolean first){
        int z=hit(x,y);if(first&&z>=0){cur=z;key(A);}
    }
    void ball(P p,int i,float x,float y,float r){
        p.bead(x,y,r,COLORS[i-1]);
        for(int k=0;k<i;k++){
            float a=(k*6.283f)/i;
            p.dot(x+(i==1?0:.4f*r)*cosf(a),y+(i==1?0:.4f*r)*sinf(a),.092f*r,INK);
        }
    }
    public void paint(P p){
        p.grad(0x172341,0x143444);
        for(int i=0;i<81;i++){
            int x=x(i),y=y(i);
            p.box(x-30,y-30,60,60,i==cur?Y:i==pick?M:0x345367,11);
            p.box(x-26,y-26,52,52,0x142338,9);
            if(b[i]!=0)ball(p,b[i],x,y-(i==pick?4+4*sinf(t*.18f):0),23);
            if(pulse>0&&gone[i])p.star(x,y,pulse,Y);
        }
        for(int i=0;i<num;i++)p.dot(x(route[i]),y(route[i]),5+2*sinf(.2f*t+i),M);
        p.text("下一轮",315,606,22,W);
        for(int i=0;i<3;i++)ball(p,incoming[i],404+50*i,606,18);
    }
    public void cover(P p){
        p.grad(0x204066,0x24224e);
        for(int i=0;i<5;i++)ball(p,i+1,144+i*108,239+82*sinf(i*1.5f),60);
        for(int i=0;i<3;i++)p.star(253+i*121,125+i*13,19,W);
    }
}
