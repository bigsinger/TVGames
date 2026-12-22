package com.bigsinger.tvgem;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "按 OK 选中一块，再按方向键与相邻块交换。\n横竖凑齐三个同类就能消除。没有消除的交换会弹回，不扣步。\n手机依次点两块，或再次点原处取消。";}
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("消消乐","缤纷连锁",V,
              new String[]{"宝石矿脉","冰糖派对","水果冲刺"},
              new String[]{"二十五步收集七十五颗","三十步敲碎全部蓝冰","九十秒内获得三千分"});
    }

    int[] b=new int[64],fall=new int[64];boolean[] ice=new boolean[64],mark=new boolean[64];
    int cur=27,h,j,wait,drop,moves,total,chain,idle,frozen;boolean picked;
    public void init(){
        repeat=true;keys="移动光标";confirm="选择";moves=mode==1?30:25;
        if(mode==1)for(int i=0;i<64;i++)if(abs(i%8-3.5)+abs(i/8-3.5)==3){ice[i]=true;frozen++;}
        deal();
    }

    int x(int i){return 162+i%8*68;}
    int y(int i){return 72+i/8*68;}
    int next(int i,int k){
        int a=i%8+DX[k],b=i/8+DY[k];return a<0||b<0||a>=8||b>=8?i:b*8+a;
    }
    int hit(float u,float v){
        u-=128;v-=38;
        return u<0||v<0||u>=544||v>=544?-1:(int)u/68+(int)v/68*8;
    }
    void deal(){
        do{
            for(int i=0;i<64;i++){
                do{b[i]=1+rand(mode==2?5:6);}
                while(i%8>=2&&b[i]==b[i-1]&&b[i]==b[i-2]||i>=16&&b[i]==b[i-8]&&b[i]==b[i-16]);
            }
        }while(!hint());
    }
    boolean matches(boolean apply){
        if(apply)Arrays.fill(mark,false);
        boolean any=false;
        for(int d=1;d<=8;d*=8)for(int a=0;a<64;a++){
            int at=d==1?a%8:a/8;
            if(at>5||at>0&&b[a-d]==b[a])continue;
            int n=1;while(n+at<8&&b[a+n*d]==b[a])n++;
            if(n<3)continue;
            if(!apply)return true;
            any=true;for(int i=n>=4?-at:0;i<(n>=4?8-at:n);i++)mark[a+i*d]=true;
        }
        return any;
    }
    void swap(int a,int b1){int v=b[a];b[a]=b[b1];b[b1]=v;}
    // 只对本次交换立刻产生的消除评分，不预读掉落，也不动随机数。
    int hintValue(){
        int gain=0;
        for(int i=0;i<64;i++)if(mark[i])gain+=mode==1&&ice[i]?66:1;
        return gain;
    }
    boolean hint(){
        boolean[] saved=mark;
        mark=new boolean[64];
        int best=0;
        for(int i=0;i<64;i++)for(int k=2;k<4;k++){
            int z=next(i,k);if(b[z]==b[i])continue;
            swap(i,z);int gain=matches(true)?hintValue():0;swap(i,z);
            if(gain>best){best=gain;h=i;j=z;}
        }
        mark=saved;
        return best!=0;
    }
    int origin,dest,travel;
    boolean valid;
    void exchange(int z){
        origin=cur;dest=z;travel=10;fx(1);
        picked=false;swap(cur,z);
        valid=matches(true);if(!valid){swap(cur,z);return;}
        cur=z;if(mode!=2)moves--;chain=1;wait=15;
    }
    boolean locked(){return result!=0||wait+drop+travel>0||mode==2&&t>=5400;}
    public void key(int k){
        if(locked())return;
        idle=0;
        if(k==A){picked=!picked;fx(0);}
        else if(!picked)cur=next(cur,k);
        else if(cur!=next(cur,k))exchange(next(cur,k));
    }
    public void touch(float x,float y,boolean first){
        int z=hit(x,y);
        if(!first||z<0||locked())return;
        idle=0;
        if(picked)for(int k=0;k<4;k++)if(z!=cur&&next(cur,k)==z){exchange(z);return;}
        picked=z!=cur||!picked;cur=z;fx(0);
    }
    void collapse(){
        for(int i=0;i<8;i++){
            int q=i+56;
            for(int k=q;k>=0;k-=8){
                if(mark[k]){
                    total++;score+=10*min(chain,8);
                    if(ice[k]){ice[k]=false;frozen--;}
                }else{b[q]=b[k];fall[q]=(q-k)/8;q-=8;}
            }
            for(int n=q/8+1;q>=0;q-=8){b[q]=1+rand(mode==2?5:6);fall[q]=n;}
        }
        drop=14;fx(chain==1?4:8);
    }
    public void step(){
        status=mode==2?"剩余 "+clock(5459-t):"剩余 "+moves+" 步";
        detail=mode==1?"蓝冰 "+frozen:mode==2?score+" / 3000 分":"收集 "+total+" / 75";confirm=picked?"取消":"选择";keys=picked?"方向键交换":"移动光标";
        if(travel>0){if(--travel==0)fx(valid?5:2);return;}
        if(wait>0){if(--wait==0)collapse();return;}
        if(drop>0){
            if(--drop>0)return;
            if(matches(true)){chain++;wait=13;return;}
            if(!hint()){msg("图案已重排");deal();}
        }
        idle++;
        if(mode==0&&total>=75||mode==1&&frozen==0||mode==2&&score>=3000){note="采集完成";end(true);}
        else if(moves==0||mode==2&&t>=5400){note="采集结束";end(false);}
    }
    void gem(P p,int i,int x,int y,float s){
        if(mode==2){p.fruit(i,x,y,58*s);return;}
        if(mode==1){
            p.push(x,y,s,(i%3-1)*30);int tint=COLORS[i];
            if(i%2==0){
                p.poly(tint,-11,0,-30,-14,-30,14);p.poly(tint,11,0,30,-14,30,14);
                p.bead(0,0,20,tint);p.line(-9,9,9,-9,5,W);
            }else{
                p.tile(-16,-25,32,47,tint,14);
                for(int k=-1;k<=1;k++)p.line(-11,k*10+4,11,k*10-4,4,W);
            }
            p.pop();return;
        }
        p.push(x,y,s,i==1?45:0);int c=COLORS[i],n=3+i%4;
        if(i==4)n=8;if(i==5)n=10;
        for(int k=0;k<n;k++){
            float a=6.283185f*k/n,z=6.283185f*(k+1)/n;
            p.poly(k<n/2?shade(c,.61f):mix(c,W,.38f),0,0,31*sinf(a),-31*cosf(a),31*sinf(z),-31*cosf(z));
        }
        p.dot(0,0,15,c);p.star(-7,-8,7,W);p.pop();
    }
    public String visibleState(){return "cursor="+cur+" tiles="+Arrays.toString(b);}
    public void paint(P p){
        p.grad(mode==1?0x753165:mode==2?0x125347:0x1d113b,0x381d4b);
        for(int i=0;i<64;i++){
            int x=x(i),y=y(i);
            p.box(x-33,y-33,66,66,cur==i?(picked?M:Y):idle>360&&(i==h||i==j)?G:ice[i]?B:0x493764,10);
            p.box(x-28,y-28,56,56,ice[i]?0x417bb0:INK,8);
            if(travel>0&&(i==origin||i==dest))continue;
            if(travel==0&&wait>0&&mark[i]){
                p.star(x,y,32-wait,W);
                for(int k=0;k<5;k++)p.dot(x+cosf(k*1.257f)*(35-wait),y+sinf(k*1.257f)*(35-wait),wait*.32f,COLORS[b[i]-1]);
            }
            else if(y-drop*drop*fall[i]*68/196>15)gem(p,b[i]-1,x,y-drop*drop*fall[i]*68/196,.91f);
        }
        if(travel>0){
            float v=1-travel*.1f;
            float f=valid?v*v*(3-2*v):.84f*sinf(v*3.141593f);
            int dx=(int)((x(dest)-x(origin))*f),dy=(int)((y(dest)-y(origin))*f);
            gem(p,b[valid?origin:dest]-1,x(dest)-dx,y(dest)-dy,.85f);
            gem(p,b[valid?dest:origin]-1,x(origin)+dx,y(origin)+dy,1);
        }
        if(idle>360){
            float x=(x(h)+x(j))*.5f,y=(y(h)+y(j))*.5f;
            p.dot(x,y,17,INK);
            p.text(x(h)==x(j)?"↕":"↔",x,y,24,G);
            p.text(mode==1?"建议交换绿框两格  ·  优先破冰":"建议交换绿框两格  ·  优先多消",400,610,22,G);
        }else p.text(chain>1?chain+" 连锁  ·  "+total+" 颗":"四连可清除整行或整列",400,610,22,chain>1?Y:SOFT);
    }
    public void cover(P p){
        p.grad(0x301759,0x682b63);
        for(int i=-1;i<2;i++)gem(p,i==0?3:4,360+i*191,244,i==0?4.5f:2.7f);
        p.star(453,114,39,Y);p.star(280,340,24,W);
    }
}
