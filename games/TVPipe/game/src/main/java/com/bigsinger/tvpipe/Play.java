package com.bigsinger.tvpipe;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "每按一次 OK 旋转一段管道。让水流从水源传到所有终点。\n优先处理通水管道的红点。十字管无需旋转，不扣工时。";}
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("云山水渠","山城水务",B,
              new String[]{"河谷水站","山城限工","抢修行动"},
              new String[]{"修通三座水站","在旋转预算内修复三站","每站限时两分钟"});
    }

    int[] b=new int[36],solution=new int[36],q=new int[36];boolean[] wet=new boolean[36];
    int spin,spun;
    int cur,count,budget,since,delay;
    public void init(){keys="移动到水管";confirm="旋转";repeat=true;station();}

    int x(int i){return 175+i%6*90;}
    int y(int i){return 81+i/6*90;}
    int next(int i,int k){
        int a=i%6+DX[k],b=i/6+DY[k];return a<0||b<0||a>=6||b>=6?i:b*6+a;
    }
    int hit(float u,float v){
        u-=130;v-=36;
        return u<0||v<0||u>=540||v>=540?-1:(int)u/90+(int)v/90*6;
    }
    int rot(int v){return v>>3|(v<<1)&15;}
    void station(){
        Arrays.fill(solution,0);since=t;cur=0;budget=10;
        int n=1;q[0]=0;
        while(n<36){
            int i=q[rand(n)],k=rand(4),z=next(i,k);
            if(i==z||z==0||solution[z]!=0)continue;
            solution[i]|=1<<k;solution[z]=1<<(k^2);q[n++]=z;
        }
        for(int i=0;i<36;i++){
            b[i]=solution[i];int r=rand(4);while(r-->0)b[i]=rot(b[i]);
            for(int v=b[i];v!=solution[i];v=rot(v))budget++;
        }
        flow();
    }
    void flow(){
        Arrays.fill(wet,false);wet[0]=true;q[0]=0;count=1;
        for(int j=0;j<count;j++){
            int i=q[j];
            for(int k=0;k<4;k++){
                int z=next(i,k);
                if(wet[z]||(b[i]&(1<<k))==0||(b[z]&(1<<(k^2)))==0)continue;
                wet[z]=true;q[count++]=z;
            }
        }
    }
    int leaks(int i){
        int mask=0;
        for(int k=0;k<4;k++)if((b[i]&(1<<k))!=0){
            int z=next(i,k);
            if(z==i||(b[z]&(1<<(k^2)))==0)mask|=1<<k;
        }
        return mask;
    }
    int activeLeaks(){
        int n=0;
        for(int i=0;i<36;i++)if(wet[i])n+=Integer.bitCount(leaks(i));
        return n;
    }
    public void key(int k){
        if(delay!=0)return;
        if(k!=A){cur=next(cur,k);return;}
        if(rot(b[cur])==b[cur]){msg("十字管已固定，工时不变");return;}
        int prev=count;
        spin=10;spun=cur;
        budget--;b[cur]=rot(b[cur]);flow();fx(count>prev?4:0);
        if(count==36){score+=500+max(0,budget)*8;fx(8);msg("全线通水");delay=65;}
        else if(mode==1&&budget<=0){note="工时耗尽";end(false);}
    }
    public void step(){
        if(spin>0)spin--;
        status="接通 "+count+" / 36";detail=mode==1?"余 "+budget+" 次":mode==2?clock(7200-t+since):"水站 "+level+" / 3";
        if(delay>0){
            if(--delay==0){if(level==3){note="泉水流遍山城";end(true);}else{level++;station();}}
        }else if(mode==2&&t-since>=7200){note="抢修超时";end(false);}
    }
    public void touch(float u,float v,boolean first){
        int z=hit(u,v);if(first&&z>=0){cur=z;key(A);}
    }
    void pipe(P p,int bits,boolean on,int leak){
        int c=on?B:0xd99054;
        for(int k=0;k<4;k++)if((bits&(1<<k))!=0){
            p.line(0,0,45*DX[k],45*DY[k],26,shade(c,.52f));p.line(0,0,45*DX[k],45*DY[k],17,c);
            p.line(0,-4,42*DX[k],42*DY[k]-4,4,mix(c,W,.5f));
            if(on){
                float r=20+(t%25);p.dot(r*DX[k],r*DY[k],3,W);
            }
            if((leak&(1<<k))!=0)p.dot(38*DX[k],38*DY[k],7,F);
        }
        p.ring(0,0,21,5,shade(c,.55f),c);p.dot(-6,-6,5,W);
    }
    public void paint(P p){
        p.grad(0x132e41,0x0b474c);
        for(int i=0;i<36;i++){
            p.box(x(i)-44,y(i)-44,88,88,i==cur?Y:0x1b3a4e,9);
            p.box(x(i)-39,y(i)-39,78,78,INK,7);
            int leak=leaks(i);
            float v=spun==i?spin*.1f:0;
            p.push(x(i),y(i),1,-90*v*v*(3-2*v));pipe(p,b[i],wet[i],leak);p.pop();
        }
        p.poly(W,175,64,165,81,185,81);p.dot(175,82,10,W);
        p.text("蓝管漏口 "+activeLeaks()+" 处   ·   红点是缺口",400,605,23,B);
    }
    public void cover(P p){
        p.grad(0x17445b,0x0f716a);
        for(int i=-1;i<=1;i++){p.at(360+180*i,240,2);pipe(p,i<0?6:i>0?9:13,i<1,0);p.pop();}
        p.star(414,156,30,W);
    }
}
