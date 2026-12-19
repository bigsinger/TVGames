package com.bigsinger.tvlink;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("水果连连看","柑橘花园",G,
              new String[]{"采摘时光","落果瀑布","抢收季节"},
              new String[]{"清空果园，可从场外绕行","每次配对后水果向下滑落","两分钟内集齐二十四对"});
    }

    int[] b=new int[80],path=new int[4];
    int cur=11,pick=-1,h1,h2,flash,last,pairs,combo,idle;
    public void init(){
        repeat=true;keys="移动到水果";confirm="配对";detail="空格提示";
        for(int i=0;i<48;i++)b[11+i/8*10+i%8]=1+(i/2)%12;
        shuffle();
    }
    boolean clear(int a,int z){
        if(a==z)return true;
        int d=(a/10==z/10?1:10)*(a<z?1:-1);
        for(int i=a+d;i!=z;i+=d)if(b[i]!=0)return false;
        return true;
    }
    boolean via(int a,int u,int v,int z){
        if((u!=a&&b[u]!=0)||(v!=z&&b[v]!=0)||!clear(a,u)||!clear(u,v)||!clear(v,z))return false;
        path[0]=a;path[1]=u;path[2]=v;path[3]=z;return true;
    }
    boolean link(int a,int z){
        if(a==z||b[a]==0||b[a]!=b[z])return false;
        for(int x=0;x<10;x++)if(via(a,a/10*10+x,z/10*10+x,z))return true;
        for(int y=0;y<80;y+=10)if(via(a,y+a%10,y+z%10,z))return true;
        return false;
    }
    boolean hint(){
        for(int i=11;i<=68;i++)for(int j=i+1;j<=68;j++)
            if(link(i,j)){h1=i;h2=j;return true;}
        return false;
    }
    void shuffle(){
        int[] ix=new int[48];int n=0;
        for(int i=0;i<80;i++)if(b[i]>0)ix[n++]=i;
        for(int r=0;r<16;r++){
            for(int i=n-1;i>0;i--){int k=ix[rand(i+1)],v=b[k];b[k]=b[ix[i]];b[ix[i]]=v;}
            if(hint())return;
        }
        for(int i=2;i<n;i++)if(b[ix[i]]==b[ix[0]]){b[ix[i]]=b[ix[1]];b[ix[1]]=b[ix[0]];break;}
        hint();
    }
    public void key(int k){
        if(flash>0)return;
        idle=0;
        if(k!=A){cur=11+(cur%10+7+DX[k])%8+10*((cur/10+5+DY[k])%6);return;}
        if(b[cur]==0){pick=-1;idle=360;fx(4);return;}
        if(pick==cur)pick=-1;
        else if(pick<0){pick=cur;fx(0);}
        else if(link(pick,cur)){
            combo=t-last<220?combo+1:1;last=t;score+=100+min(5,combo-1)*20;
            flash=16;pairs++;fx(combo>1?8:4);
        }else{msg(b[pick]==b[cur]?"转弯太多，试试另一对":"改选了新水果");pick=cur;fx(2);}
    }
    public void step(){
        idle++;status=pairs+" / 24 对";detail=mode==2?"倒计时 "+clock(7200-t):"连摘  × "+combo;
        if(flash>0&&--flash==0){
            b[cur]=b[pick]=0;pick=-1;
            if(pairs==24){note="果园大丰收";end(true);return;}
            if(mode==1)for(int x=1;x<=8;x++){
                int k=60+x;
                for(int i=k;i>9;i-=10)if(b[i]>0){int v=b[i];b[i]=0;b[k]=v;k-=10;}
            }
            if(!hint()){shuffle();msg("果篮已重排");}
        }
        if(mode==2&&t>=7200&&flash==0){note="抢收结束";end(false);}
    }
    int x(int i){return 49+i%10*78;} int y(int i){return 47+i/10*78;}
    public void touch(float x,float y,boolean first){
        if(!first||flash>0||x<88||y<86||x>=712||y>=554)return;
        cur=11+(int)(x-88)/78+10*((int)(y-86)/78);key(A);
    }
    public void paint(P p){
        p.grad(0x0f423a,0x172641);
        for(int i=0;i<80;i++){
            int u=x(i),v=y(i);
            if(i<10||i>=70||i%10==0||i%10==9){p.dot(u,v,4,0x497862);continue;}
            if(i==cur||i==pick||idle>=360&&(i==h1||i==h2))
                p.box(u-39,v-39,78,78,i==cur?Y:i==pick?B:G,14);
            if(b[i]>0){p.tile(u-32,v-33,64,63,i==pick?0xbbf4ff:W,10);p.fruit(b[i]-1,u,v,58);}
            else p.box(u-33,v-33,66,66,0x153431,11);
        }
        if(flash>0)for(int j=1;j<4;j++){
            int a=path[j-1],b=path[j];
            p.line(x(a),y(a),x(b),y(b),12,0x209965);p.line(x(a),y(a),x(b),y(b),6,Y);p.star(x(b),y(b),16,W);
        }
        p.text("外圈可通行    ·    停留六秒自动提示",400,599,19,M);
    }
    public void cover(P p){
        p.grad(0x1c7658,0x093335);
        p.line(195,216,195,95,16,Y);p.line(195,95,525,95,16,Y);p.line(525,95,525,216,16,Y);
        for(int i=0;i<3;i++){p.tile(122+165*i,170,146,156,W,21);p.fruit(i==1?6:2,195+165*i,244,135);}
        p.star(365,96,35,W);
    }
}
