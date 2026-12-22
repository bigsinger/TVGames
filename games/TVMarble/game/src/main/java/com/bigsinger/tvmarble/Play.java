package com.bigsinger.tvmarble;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "左右挑选目标珠，长按跳到同色。上键切换插入侧，下键换备用珠。\n按 OK 射出。连成三颗同色珠可消除，小心别让珠链冲入终点。";}
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("星轨弹珠","月轮工坊",Y,
              new String[]{"月轮远征","静心解阵","潮汐之夜"},
              new String[]{"在出口前清空五条珠链","在限定发数内清空珠链","应对交替快慢的星轨"});
    }

    static final float GAP=39;
    static final int COMBO_WINDOW=245;
    final int[] balls=new int[72];
    final float[] pathX=new float[901],pathY=new float[901],s=new float[901];
    float lead,limit;
    int n,aim,color1,color2,ammo,flight,chain,sign=1,blink;
    float bx,by;
    float[] fromX=new float[72],fromY=new float[72],burstX=new float[72],burstY=new float[72];
    int[] burstColor=new int[72],delay=new int[72];
    int cleared,slide,freeze,streak,lastPop;
    boolean pending;
    public void restored(){
        repeat=true;
        if(fromX==null){
            fromX=new float[72];fromY=new float[72];burstX=new float[72];burstY=new float[72];
            burstColor=new int[72];delay=new int[72];
        }
    }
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
            float a=2.08f+i*5.32f/900;
            if(mode==1)a=(float)PI-a;
            float r=1+.112f*sinf(a*(level%4+2)+level)+.033f*cosf(6*a);
            pathX[i]=400+312*r*cosf(a);pathY[i]=313+238*r*sinf(a);
            if(i>0)s[i]=s[i-1]+dist(pathX[i],pathY[i],pathX[i-1],pathY[i-1]);
        }
        limit=s[900];n=12+level*2;lead=GAP*n;aim=n/2;ammo=n+10;
        for(int j=0;j<n;j++){
            do{balls[j]=rand(level>2?5:4);}while(j>1&&balls[j]==balls[j-1]&&balls[j]==balls[j-2]);
        }
        // 新手第一发演示同色三连，保持两边异色，初盘本身不能已经三连。
        if(level==1){
            int c=balls[aim];
            while(c==balls[aim-1]||c==balls[aim+2])c=(c+1)%4;
            balls[aim]=balls[aim+1]=c;
        }
        slide=freeze=streak=0;pending=false;color1=balls[aim];color2=balls[0];hud();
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
        if(k==A){
            if(slide>0){pending=true;return;}
            flight=15;ammo--;fx(1);
        }else fx(0);
    }
    float slideWeight(){
        float f=slide/13f;
        return f*f*(3-2*f);
    }
    float current(float target,float from,float weight){return target+(from-target)*weight;}
    public void touch(float x,float y,boolean first){
        if(!first||flight!=0)return;
        if(dist(x,y,400,395)<42){key(D);return;}
        int best=-1;float d=58,f=slideWeight();
        // 收拢时选择手指下的那颗珠，与画面用同一段插值。
        for(int i=0;i<n;i++){
            int j=pos(i);
            float r=dist(x,y,current(pathX[j],fromX[i],f),current(pathY[j],fromY[i],f));
            if(r<d){best=i;d=r;}
        }
        if(best<0){if(dist(x,y,400,294)<72)key(A);return;}
        if(aim==best)key(A);else{aim=best;fx(0);}
    }
    boolean has(int color){for(int i=0;i<n;i++)if(balls[i]==color)return true;return false;}
    void insert(){
        int k=aim+(sign>0?1:0);
        for(int i=0;i<n;i++){
            int j=pos(i),z=i<k?i:i+1;
            fromX[z]=pathX[j];fromY[z]=pathY[j];
        }
        int contact=pos(aim+sign*.5f);
        fromX[k]=pathX[contact];fromY[k]=pathY[contact];
        cleared=0;slide=13;
        System.arraycopy(balls,k,balls,k+1,n-k);balls[k]=color1;n++;lead+=GAP;
        chain=0;
        while(k>=0&&k<n){
            int a=k,b=k;
            while(a>0&&balls[a-1]==balls[k])a--;
            while(b+1<n&&balls[b+1]==balls[k])b++;
            int count=b-a+1;
            if(count<3)break;
            for(int i=a;i<=b;i++){
                burstX[cleared]=fromX[i];burstY[cleared]=fromY[i];
                burstColor[cleared]=balls[i];delay[cleared++]=min(chain,3)*5;
            }
            blink=36;
            System.arraycopy(fromX,b+1,fromX,a,n-b-1);
            System.arraycopy(fromY,b+1,fromY,a,n-b-1);
            score+=count*45*++chain;
            System.arraycopy(balls,b+1,balls,a,n-b-1);n-=count;
            lead=max(n*GAP,lead-count*GAP-(mode==2?62:19));
            k=a;
            if(k==0||k>=n||balls[k-1]!=balls[k])break;
        }
        aim=Math.max(0,Math.min(n-1,k));
        if(chain>0){
            streak=t-lastPop<=COMBO_WINDOW?streak+1:1;lastPop=t;
            if(streak>=3||chain>=2){
                freeze=165;streak=0;score+=220;
                if(mode==1){ammo+=2;msg("星光补给  +2 发");}
                else msg("冰封轨道  ·  追加 220 分");
            }
        }else streak=0;
        fx(chain>1?8:chain==1?4:5);
        if(chain>1)msg("连锁回退 × "+chain+(mode==1?"   +2 发":"   ·   冰封"));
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
        if(streak>0&&t-lastPop>COMBO_WINDOW)streak=0;
        if(blink>0&&--blink==29&&chain>1)fx(8);
        if(slide>0&&--slide==0&&pending){pending=false;key(A);}
        if(freeze>0)freeze--;
        else if(mode!=1)lead+=min(.45f,.21f+level*.032f)*(mode==2?1+.71f*sinf(t*.035f):1);
        if(flight>0&&--flight==0)insert();
        if(lead>=limit){note="珠链抵达出口";end(false);}
        hud();
    }
    void gem(P p,float x,float y,float r,int i){
        p.bead(x,y,r,COLORS[i]);
        p.text(new String[]{"◆","●","★","▲","✚"}[i],x,y+r*.1f,r*.82f,0x202345);
    }
    void sky(P p){
        p.grad(mode==1?0x1e1636:0x100f29,mode==1?0x652c49:mode==2?0x14356e:0x103c51);
        for(int j=0;j<85;j++)p.dot(j*197%797,j*79%636,1+j%2,0x46637d);
        for(int i=0;i<24;i++){
            p.push(400,310,1,i*15+t*.09f);
            p.poly(mode==1?0x6b3a58:0x243650,-9,-101,0,-173,9,-101,0,-80);
            p.dot(0,-145,2.5f,0x7391ab);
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
        for(int j=0;j<3;j++)for(int i=0;i<900;i+=9)
            p.line(pathX[i],pathY[i],pathX[i+9],pathY[i+9],53-5*j,j==0?0x613852:j==1?(freeze>0?B:Y):INK);
        for(int i=t/3%36;i<900;i+=36)p.dot(pathX[i],pathY[i],3,freeze>0?M:0x925d43);
        p.ring(pathX[900],pathY[900],32,6,F,0x590f37);p.text("!",pathX[900],pathY[900],31,W);
        int to=pos(aim+sign*.5f);
        float a=pathX[to],b=pathY[to];
        for(int j=0;j<21;j++){
            float u=j/21f;p.dot(400+(a-400)*u,300+(b-300)*u,2.4f,W);
        }
        float f=slideWeight();
        for(int i=0;i<n;i++){
            int j=pos(i);
            float u=current(pathX[j],fromX[i],f),v=current(pathY[j],fromY[i],f);
            if(i==aim)p.dot(u,v,25+2*sinf(t*.15f),W);
            gem(p,u,v,18,balls[i]);
        }
        int split=aim+(sign>0?1:0),run=1;
        for(int i=split;i<n&&balls[i]==color1;i++)run++;
        for(int i=split-1;i>=0&&balls[i]==color1;i--)run++;
        if(run>=3&&flight==0&&slide==0){
            p.ring(a,b,14+2*sinf(t*.14f),3,M,INK);
            p.text("可消除 × "+run,400,505,21,M);
        }
        p.ring(a,b,8,2,INK,Y);center(p);
        if(flight>0){
            for(int j=5;j>=0;j--){
                float v=min(1,(flight+j)/15f);
                p.dot(a+(400-a)*v,b+(300-b)*v,13-j*2,COLORS[color1]);
            }
            gem(p,a+(400-a)*flight/15,b+(300-b)*flight/15,16,color1);
        }
        if(blink>0)for(int i=0;i<cleared;i++){
            int age=36-blink-delay[i];float u=burstX[i],v=burstY[i];
            if(age<0){gem(p,u,v,18,burstColor[i]);continue;}
            if(age<9)p.star(u,v,32-3*age,W);
            if(age<21)for(int j=0;j<7;j++){
                float angle=j*.8976f+i;
                p.dot(u+age*3*cosf(angle),v+age*3*sinf(angle)+age*age*.063f,(21-age)*.26f,COLORS[burstColor[i]]);
            }
        }
        for(int i=0;i<3;i++)p.dot(380+20*i,187,6,i<streak?Y:0x66718c);
        if(streak>0){
            p.box(349,199,102,5,INK,2);
            p.rect(350,200,100f*max(0,COMBO_WINDOW-(t-lastPop))/COMBO_WINDOW,3,Y);
        }
        p.text(pending?"下一发已就绪":freeze>0&&mode!=1?"冰封 "+clock(freeze):"↓ 交换备用珠",400,450,19,pending?Y:W);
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
