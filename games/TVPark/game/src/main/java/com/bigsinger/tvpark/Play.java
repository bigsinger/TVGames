package com.bigsinger.tvpark;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "选一辆车，沿车身方向逐格移动，再按 OK 松开。\n青色箭头指向能挪入的空位。红车开到出口过关。空地按 OK 撤销。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("停车场解堵","城市调度",O,
              new String[]{"社区车库","晚高峰","终极调度"},
              new String[]{"从右侧出口驶出，完成五关","拆解五个交叉车阵","挑战五个密集车阵"});
    }

    // 每张图按车号记录首格、步幅和占用长度
    static final int[][][] LOT={
        {{12,9,27,19,24,21,26,1,11},{1,6,6,6,6,1,6,1,6},{2,2,2,2,2,3,2,2,2}},
        {{12,26,1,8,9,24,0,17,3,18},{1,1,6,6,1,1,6,6,1,1},{2,2,2,3,2,2,2,2,2,2}},
        {{13,2,33,5,30,15,20,19,10,27,12,0},{1,6,1,6,1,6,6,6,6,1,6,6},{2,2,3,3,2,2,2,2,2,2,2,2}},
        {{12,24,10,3,21,11,0,18,30,2,9},{1,1,6,1,6,6,1,1,1,6,6},{2,3,3,2,2,3,2,2,2,2,2}},
        {{12,26,8,0,18,10,19,3,22,30,5},{1,1,6,1,6,6,6,6,1,1,6},{2,3,3,2,2,2,2,2,2,3,2}},
        {{13,27,0,30,1,15,3,23,10,20,32,12},{1,1,6,1,6,6,1,6,1,6,1,6},{2,2,2,2,2,2,3,3,2,2,2,2}},
        {{12,25,21,11,18,8,3,26,27,33,19,0},{1,6,1,6,6,1,1,6,1,1,1,1},{2,2,2,3,3,3,2,2,3,2,2,2}},
        {{12,34,21,27,3,18,11,25,14,10,2},{1,1,1,1,1,6,6,6,6,6,6},{2,2,2,2,2,2,3,2,3,2,2}},
        {{13,6,0,3,22,24,33,29,12,26,19,4},{1,1,1,6,1,6,1,6,6,1,6,6},{2,3,2,3,2,2,2,2,2,2,2,2}},
        {{12,11,8,14,26,24,28,2,19,1},{1,6,1,6,1,6,1,1,6,6},{2,2,3,2,2,2,2,3,3,2}},
        {{13,1,23,24,34,4,0,15,19,26,5,32},{1,1,6,6,1,6,6,6,6,1,6,1},{2,3,2,2,2,3,2,2,2,3,2,2}},
        {{13,28,24,2,6,9,1,20,26,19,11,4},{1,6,6,1,6,6,6,1,1,6,6,1},{2,2,2,2,2,2,2,2,2,2,2,2}},
        {{12,30,4,11,3,20,27,22,1,23,8},{1,1,1,6,6,1,6,6,6,6,6},{2,3,2,2,2,2,2,3,2,2,2}},
        {{12,19,28,5,4,32,23,8,1,30,18,21},{1,1,6,6,6,1,6,6,1,1,6,1},{2,2,2,2,2,2,3,2,3,2,2,2}},
        {{12,31,22,9,1,24,10,27,3,6,14,29},{1,1,1,6,1,6,6,1,1,1,6,6},{2,2,2,3,2,2,2,2,2,3,3,2}}
    };
    static final int[] BEST={6,8,10,10,11,12,14,14,15,15,17,19,21,22,23};
    int drift,tween,rolling;
    int[] car,axis,len;int cur,pick=-1,stage,delay;String trail="";
    public void init(){repeat=true;load();}

    int x(int i){return 180+i%6*88;}
    int y(int i){return 84+i/6*88;}
    int next(int i,int k){
        int a=i%6+DX[k],b=i/6+DY[k];return a<0||b<0||a>=6||b>=6?i:b*6+a;
    }
    int hit(float u,float v){
        u-=136;v-=40;
        return u<0||v<0||u>=528||v>=528?-1:(int)u/88+(int)v/88*6;
    }
    void load(){
        stage=mode*5+level-1;int[][] a=LOT[stage];
        car=a[0].clone();axis=a[1];len=a[2];cur=car[0];pick=-1;trail="";
    }
    int at(int z){
        for(int i=0;i<car.length;i++)for(int j=0;j<len[i];j++)if(car[i]+axis[i]*j==z)return i;
        return -1;
    }
    // 提示与实际移动共用车身两端的边界、占位判定。
    int destination(int i,int d){
        int edge=car[i]+(d<0?0:axis[i]*(len[i]-1));
        int z=next(edge,(d<0?0:2)+(axis[i]==1?0:1));
        return z==edge||at(z)>=0?-1:z;
    }
    void slide(int i,int d){
        if(destination(i,d)<0){fx(2);return;}
        drift=-d;tween=9;rolling=i;
        car[i]+=d*axis[i];cur=car[i];trail+=(char)(i*2+(d>0?1:0));fx(5);
        if(car[0]==16){score+=max(100,1000-20*(trail.length()-BEST[stage]));delay=55;fx(8);}
    }
    void undo(){
        int n=trail.length();if(n==0)return;
        int a=trail.charAt(n-1),i=a/2;trail=trail.substring(0,n-1);
        drift=a%2==0?-1:1;tween=9;rolling=i;
        car[i]+=(a%2==0?1:-1)*axis[i];cur=car[i];pick=-1;fx(0);
    }
    void selectCar(int next){
        if(pick!=next){pick=next;fx(0);}
    }
    public void key(int k){
        if(delay>0)return;
        if(k==A){
            if(pick>=0)selectCar(-1);
            else if(at(cur)<0)undo();else selectCar(at(cur));
        }else if(pick<0)cur=next(cur,k);
        else if((axis[pick]==1)==(k%2==0))slide(pick,k<2?-1:1);
        else selectCar(-1);
    }
    public void touch(float u,float v,boolean first){
        if(!first||delay>0)return;
        if(u>=133&&u<667&&v>=578&&v<627){undo();return;}
        int z=hit(u,v);if(z<0)return;
        if(pick>=0&&(axis[pick]==1?z/6==car[pick]/6:z%6==car[pick]%6)&&at(z)!=pick)
            slide(pick,z<car[pick]?-1:1);
        else{cur=z;selectCar(at(z)==pick?-1:at(z));}
    }
    public void step(){
        if(tween>0)tween--;
        keys=pick<0?"移动光标":axis[pick]==1?"左右挪车":"上下挪车";confirm=pick>=0?"松开":at(cur)<0?"撤销":"选车";
        status=trail.length()+" 步";detail="最少 "+BEST[stage]+" 步";
        if(delay>0&&--delay==0){if(level==5){note="车库畅通";end(true);}else{level++;load();}}
    }
    void vehicle(P p,int c,int n){
        int w=n*88-12;
        for(int i=0;i<2;i++){
            p.box(14,i*66-38,26,11,INK,4);p.box(w-40,i*66-38,26,11,INK,4);
        }
        p.tile(0,-32,w,60,c,13);p.box(w-61,-28,35,52,0x192e42,9);
        p.box(14,-26,w-85,48,mix(c,W,.34f),7);p.box(9,-21,8,42,INK,4);
        for(int i=-1;i<=1;i+=2)p.dot(w-9,18*i,6,W);
    }
    public void paint(P p){
        p.grad(0x213044,0x192133);
        for(int i=0;i<36;i++)p.box(x(i)-43,y(i)-43,86,86,i==cur&&pick<0?Y:0x3d4758,8);
        for(int i=0;i<4;i++)p.poly(M,678+i*23,230,693+i*23,260,678+i*23,290);
        for(int i=0;i<car.length;i++){
            int a=car[i];
            float v=i==rolling?tween/9f:0,shift=88*drift*v*v*(3-2*v);
            p.push(x(a)+(axis[i]==1?-38+shift:0)+(i==0&&delay>0?(55-delay)*3:0),y(a)+(axis[i]==6?-38+shift:0),1,axis[i]==1?0:90);
            if(i==pick)p.box(-5,-42,len[i]*88-2,84,M,14);
            vehicle(p,i==0?F:COLORS[1+i%6],len[i]);p.pop();
        }
        if(pick>=0&&delay==0&&tween==0)for(int d=-1;d<=1;d+=2){
            int z=destination(pick,d);if(z<0)continue;
            p.push(x(z),y(z),1,(axis[pick]==1?0:90)+(d<0?180:0));
            p.ring(0,0,25,3,M,INK);
            p.line(-12,0,9,0,5,M);p.poly(M,15,0,1,-11,1,11);
            p.pop();
        }
        p.box(133,578,534,49,INK,14);p.text("空位按 OK 或点这里撤销    ·    "+level+" / 5",400,602,21,Y);
    }
    public void cover(P p){
        p.grad(0x384253,0x161e32);
        for(int i=-1;i<=1;i++){
            p.push(360+172*i,235+68*i,1.75f,i==0?0:90);
            p.at(-82,-5,1);vehicle(p,i==0?F:i>0?Y:B,2);p.pop();p.pop();
        }
    }
}
