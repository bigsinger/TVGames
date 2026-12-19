package com.bigsinger.tvmarble;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("星轨弹珠","月轮工坊",Y,
              new String[]{"月轮远征","静心解阵","潮汐之夜"},
              new String[]{"在出口前清空五条珠链","在限定发数内清空珠链","应对交替快慢的星轨"});
    }

    static final float GAP=39;
    final int[] balls=new int[72];
    final float[] pathX=new float[901],pathY=new float[901],s=new float[901];
    float lead,limit;
    int n,aim,color1,color2,ammo,flight,chain,sign=1,blink;
    float bx,by;
    public void init(){repeat=true;keys="左右选珠 · 上换侧";confirm="发射";load();}
    @Override public void hold(int k){
        if((k!=L&&k!=R)||flight>0||n<2)return;
        for(int d=1;d<n;d++){
            int j=(aim+n+DX[k]*d)%n;
            if(balls[j]==color1){aim=j;fx(0);return;}
        }
    }
    void load(){
        for(int i=0;i<=900;i++){
            float a=2.15f+i*5.2f/900;
            float r=1+.075f*sinf(a*(level+1)+level);
            pathX[i]=400+329*r*cosf(a);pathY[i]=310+242*r*sinf(a);
            if(i>0)s[i]=s[i-1]+dist(pathX[i],pathY[i],pathX[i-1],pathY[i-1]);
        }
        limit=s[900];n=12+level*2;lead=GAP*n;aim=n/2;ammo=n+10;
        for(int j=0;j<n;j++){
            do{balls[j]=rand(level>2?5:4);}while(j>1&&balls[j]==balls[j-1]&&balls[j]==balls[j-2]);
        }
        color1=balls[aim];color2=balls[0];hud();
    }
    void hud(){status="珠链  "+n+"  颗";detail=mode==1?"剩余 "+ammo+" 发":"距出口 "+(int)((limit-lead)/GAP)+" 格";}
    int pos(float i){
        float v=lead-(n-1-i)*GAP;
        int lo=0,hi=900;
        while(lo<hi){int mid=(lo+hi)/2;if(s[mid]<v)lo=mid+1;else hi=mid;}
        return lo;
    }
    public void key(int k){
        if(flight>0)return;
        if(k==L||k==R)aim=(aim+n+DX[k])%n;
        if(k==U)sign=-sign;
        if(k==D){int tmp=color1;color1=color2;color2=tmp;}
        if(k==A){flight=15;ammo--;fx(1);}else fx(0);
    }
    public void touch(float x,float y,boolean first){
        if(!first||flight!=0)return;
        if(dist(x,y,400,395)<42){key(D);return;}
        int best=-1;float d=58;
        for(int i=0;i<n;i++){
            int j=pos(i);float r=dist(x,y,pathX[j],pathY[j]);
            if(r<d){best=i;d=r;}
        }
        if(best<0){if(dist(x,y,400,294)<72)key(A);return;}
        if(aim==best)key(A);else{aim=best;fx(0);}
    }
    boolean has(int color){for(int i=0;i<n;i++)if(balls[i]==color)return true;return false;}
    void insert(){
        int k=aim+(sign>0?1:0);
        System.arraycopy(balls,k,balls,k+1,n-k);balls[k]=color1;n++;lead+=GAP;
        chain=0;
        while(k>=0&&k<n){
            int a=k,b=k;
            while(a>0&&balls[a-1]==balls[k])a--;
            while(b+1<n&&balls[b+1]==balls[k])b++;
            int count=b-a+1;
            if(count<3)break;
            int j=pos(k);bx=pathX[j];by=pathY[j];blink=25;
            score+=count*45*++chain;
            System.arraycopy(balls,b+1,balls,a,n-b-1);n-=count;
            lead=max(n*GAP,lead-count*GAP-(mode==2?62:19));
            k=a;
            if(k==0||k>=n||balls[k-1]!=balls[k])break;
        }
        aim=Math.max(0,Math.min(n-1,k));
        fx(chain>1?8:chain==1?4:5);
        if(chain>1)msg("连锁回退   × "+chain);
        if(n==0){
            score+=500;
            if(level==5){note="月轮已点亮";end(true);}
            else{level++;load();msg("第 "+level+" 环");}
        }else{
            color1=has(color2)?color2:balls[rand(n)];color2=balls[rand(n)];
            if(mode==1&&ammo<=0){note="弹药耗尽";end(false);}
        }
    }
    public void step(){
        if(blink>0)blink--;
        if(mode!=1)lead+=min(.45f,.21f+level*.032f)*(mode==2?1+.71f*sinf(t*.035f):1);
        if(flight>0&&--flight==0)insert();
        if(lead>=limit){note="珠链抵达出口";end(false);}
        hud();
    }
    void gem(P p,float x,float y,float r,int i){
        p.bead(x,y,r,COLORS[i]);
        p.text(new String[]{"◆","●","★","▲","✚"}[i],x,y+r*.1f,r*.82f,0x202345);
    }
    void sky(P p){
        p.grad(0x19163c,0x103c51);
        for(int j=0;j<85;j++)p.dot(j*197%797,j*79%636,1+j%2,0x46637d);
        for(int i=0;i<24;i++){
            p.push(400,310,1,i*15);
            p.poly(0x243650,-9,-101,0,-173,9,-101,0,-80);
            p.pop();
        }
    }
    void center(P p){
        p.ring(400,300,83,5,0xb47645,INK);
        p.ring(400,300,72,2,Y,0x183050);
        for(int i=0;i<16;i++){
            float a=i*.3927f+t*.004f;p.dot(400+62*cosf(a),300+62*sinf(a),4,Y);
        }
        gem(p,400,300,39,color1);gem(p,400,395,22,color2);
    }
    public void paint(P p){
        sky(p);
        for(int j=0;j<3;j++)for(int i=0;i<900;i+=6)
            p.line(pathX[i],pathY[i],pathX[i+6],pathY[i+6],50-4*j,j==0?0x855130:j==1?Y:INK);
        p.ring(pathX[900],pathY[900],32,6,F,0x590f37);p.text("!",pathX[900],pathY[900],31,W);
        int mid=pos(aim),to=pos(aim+sign*.5f);
        float a=pathX[to],b=pathY[to];
        for(int j=0;j<21;j++){
            float u=j/21f;p.dot(400+(a-400)*u,300+(b-300)*u,2.4f,W);
        }
        for(int i=0;i<n;i++){
            int j=pos(i);
            if(i==aim)p.dot(pathX[j],pathY[j],25+2*sinf(t*.15f),W);
            gem(p,pathX[j],pathY[j],18,balls[i]);
        }
        p.ring(a,b,8,2,INK,Y);center(p);
        if(flight>0)gem(p,a+(400-a)*flight/15,b+(300-b)*flight/15,16,color1);
        if(blink>0)for(int j=0;j<10;j++)p.star(bx+(25-blink)*3*cosf(j*2.4f),by+(25-blink)*3*sinf(j*2.4f),blink*.31f,Y);
        p.text("↓ 交换备用珠",400,452,19,W);
    }
    public void cover(P p){
        sky(p);
        p.push(360,214,1.56f,-12);p.at(-400,-300,1);center(p);p.pop();p.pop();
        for(int i=0;i<18;i++){
            float a=2.38f+i*.287f;gem(p,360+291*cosf(a),240+204*sinf(a),39,(i/2+1)%5);
        }
        p.star(514,139,45,Y);p.star(561,186,16,W);
    }
}
