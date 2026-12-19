package com.bigsinger.tvbubble;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("泡泡海湾","蓝洞探险",B,
              new String[]{"深潜航线","珍珠救援","节弹挑战"},
              new String[]{"清空五片珊瑚礁","让白色珍珠脱离珠群","在二十发内清空珠群"});
    }

    final int[] cell=new int[225];
    float a,bx,by,vx,vy;
    int current,next,ceiling,miss,left,burst,pulse,at;
    boolean firing;
    int px(int i){return 106+i%15*40+(i/15%2)*20;}
    int py(int i){return 32+i/15*35+ceiling;}
    public void init(){repeat=true;keys="左右瞄准 · 下换色";confirm="发射";setup();}
    void setup(){
        miss=ceiling=0;left=20;
        Arrays.fill(cell,0);
        for(int i=0;i<(mode==2?3:4+level/2)*15;i++)
            cell[i]=1+((i%15/3+i/30+rand(2))%(level<3?3:4));
        if(mode==1){cell[36]=6;cell[48]=6;cell[55]=6;}
        current=pick();next=pick();hud();
    }
    int pick(){
        int start=rand(cell.length);
        for(int i=0;i<cell.length;i++){
            int k=cell[(start+i)%cell.length];if(k>0&&k<6)return k;
        }
        return 1;
    }
    boolean contains(int d){for(int c:cell)if(c==d)return true;return false;}
    public void key(int k){
        if(firing)return;
        if(k==A){firing=true;bx=396;by=574;vx=sinf(a)*12;vy=-cosf(a)*12;left--;fx(1);}
        else if(k==D){int z=current;current=next;next=z;fx(0);}
        else a=clip(a+DX[k]*.038f,-1.27f,1.27f);
    }
    public void touch(float x,float y,boolean first){
        if(!firing)a=clip((float)atan2(x-396,max(1,574-y)),-1.27f,1.27f);
    }
    void hud(){status=mode==2?"剩余 "+left+" 发":"下压倒计时 "+(5-miss);detail="连落  "+burst+" 颗";}
    boolean near(int i,int j){return abs(px(i)-px(j))<=40&&abs(py(i)-py(j))<=35;}
    boolean hit(float x,float y){
        if(y<=32+ceiling)return true;
        int r=max(0,(int)(y-32-ceiling)/35);
        for(int i=max(0,r-1)*15;i<min(225,(r+3)*15);i++)
            if(cell[i]>0&&dist(px(i),py(i),x,y)<39)return true;
        return false;
    }
    boolean linked(int i){
        if(i<15)return true;
        for(int n=max(0,i-16);n<=min(224,i+16);n++)if(cell[n]!=0&&near(i,n))return true;
        return false;
    }
    int fill(int start,boolean[] seen){
        int[] q=new int[225];int n=0;
        if(start<0){
            for(int i=0;i<15;i++)if(cell[i]>0){q[n++]=i;seen[i]=true;}
        }else{seen[start]=true;q[n++]=start;}
        for(int k=0;k<n;k++){
            int r=q[k];
            for(int j=max(0,r-16);j<=min(224,r+16);j++)
                if(!seen[j]&&cell[j]>0&&(start<0||cell[j]==cell[start])&&near(r,j)){q[n++]=j;seen[j]=true;}
        }
        return n;
    }
    void resolve(int best){
        at=best;cell[best]=current;
        boolean[] seen=new boolean[225];
        burst=fill(best,seen);
        if(burst>=3){
            for(int i=0;i<225;i++)if(seen[i])cell[i]=0;
            Arrays.fill(seen,false);fill(-1,seen);
            for(int i=0;i<225;i++)if(cell[i]>0&&!seen[i]){cell[i]=0;burst++;}
            score+=burst*45;pulse=22;fx(burst>5?8:4);miss=0;
        }else{burst=0;fx(5);if(++miss==5){miss=0;ceiling+=32;}}
        boolean empty=true;
        for(int i=0;i<225;i++)if(cell[i]!=0){
            empty=false;if(py(i)>475){note="越过警戒线";end(false);return;}
        }
        if(empty||mode==1&&!contains(6)){
            if(level==5){note="海湾恢复清澈";end(true);}
            else{level++;setup();msg("航线 "+level+" / 5");}
        }else if(mode==2&&left<=0){note="气泡已用完";end(false);}
        else {current=contains(next)?next:pick();next=pick();}
        hud();
    }
    public void step(){
        if(pulse>0)pulse--;
        if(!firing)return;
        for(int n=0;n<3;n++){
            bx+=vx/3;by+=vy/3;
            if(bx<106||bx>686){vx=-vx;bx=clip(bx,106,686);fx(0);}
            if(hit(bx,by)){
                int best=-1;float d=68;
                for(int i=0;i<225;i++)if(cell[i]==0&&dist(px(i),py(i),bx,by)<d&&linked(i)){
                    best=i;d=dist(px(i),py(i),bx,by);
                }
                firing=false;
                if(best<0){note="航道已满";end(false);}else resolve(best);return;
            }
        }
    }
    void pearl(P p,float x,float y,float r,int n){
        p.bead(x,y,r,n==6?W:COLORS[n-1]);
        if(n==6)p.star(x,y,r*.7f,Y);
        else p.oval(x+r*.22f,y+r*.39f,r*.28f,r*.09f,mix(W,COLORS[n-1],.55f));
    }
    void sea(P p){
        p.grad(0x225aa2,0x081734);
        for(int i=0;i<7;i++)p.poly(0x154677,i*170,0,i*170+51,0,i*170-53,248);
        for(int i=0;i<38;i++)p.ring(i*131%810,(i*89+660-t%660)%660,6+i%5,1,0x3579a5,0x12406c);
    }
    public void paint(P p){
        sea(p);p.rect(80,12+ceiling,633,5,M);p.rect(80,12,5,573,B);p.rect(711,12,5,573,B);
        for(int j=0;j<32;j++)p.rect(87+19*j,497,10,2,F);
        for(int i=0;i<225;i++)if(cell[i]!=0)pearl(p,px(i),py(i),19,cell[i]);
        if(firing)pearl(p,bx,by,19,current);
        else{
            float u=396,v=574,dx=sinf(a)*4;
            for(int i=0;i<440;i++){
                u+=dx;v-=cosf(a)*4;
                if(u<106||u>686){dx=-dx;u=clip(u,106,686);}
                if(hit(u,v)){p.dot(u,v,5,W);break;}
                if(i%5==0)p.dot(u,v,2.5f,W);
            }
        }
        if(pulse>0)for(int j=0;j<10;j++)p.star(px(at)+cosf(j*2.4f)*(23-pulse)*4,py(at)+sinf(j*2.4f)*(23-pulse)*4,pulse*.38f,Y);
        p.ring(396,574,50,5,Y,INK);p.line(396,574,396+55*sinf(a),574-55*cosf(a),24,Y);
        pearl(p,396,574,27,current);pearl(p,510,574,20,next);p.text("↓ 交换",581,574,20,W);
    }
    public void cover(P p){
        sea(p);
        for(int i=0;i<21;i++)if(i<12||i%7<2||i%7>4)pearl(p,34+i%7*107+i/7%2*42,33+i/7*91,53,1+i%4);
        pearl(p,369,215,65,6);pearl(p,221,409,62,1);
        for(int i=0;i<5;i++)p.dot(265+15*i,350-i*17,5,W);
    }
}
