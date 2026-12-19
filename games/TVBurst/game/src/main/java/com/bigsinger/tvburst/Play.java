package com.bigsinger.tvburst;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("泡泡爆破","海岛清洁队",B,
              new String[]{"海滩清障","捉蟹行动","连环试炼"},
              new String[]{"冲开十五个木箱","用水花捉住三只沙蟹","一次连爆冲开四个木箱"});
    }

    int[] b=new int[165],bomb=new int[165],splash=new int[165],crabs={14,150,164};
    int hero,reach=2,life=4,boxes,caught,guard,capacity;
    public void init(){
        keys="四向移动";confirm="放水泡";repeat=true;capacity=mode==2?4:2;
        for(int i=0;i<165;i++){
            if(i%15%2==1&&i/15%2==1)b[i]=1;
            else if(rand(100)<43)b[i]=2;
        }
        for(int i:new int[]{0,1,15,2,30,3,17,4,14,13,29,150,151,135,164,163,149})b[i]=0;
        b[45]=b[5]=b[32]=b[19]=2;
        int n=0;for(int v:b)if(v==2)n++;
        for(int i=50;n<19&&i<130;i++)if(b[i]==0){b[i]=2;n++;}
    }
    int x(int i){return 36+i%15*52;}
    int y(int i){return 60+i/15*52;}
    int near(int i,int k){
        int a=i%15+DX[k],b=i/15+DY[k];
        return a<0||a>=15||b<0||b>=11?i:b*15+a;
    }
    int toward(int i,float u,float v){
        u-=x(i);v-=y(i);return max(abs(u),abs(v))<24?A:abs(u)>abs(v)?u<0?L:R:v<0?U:D;
    }
    boolean free(int z){return b[z]!=1&&b[z]!=2&&bomb[z]==0;}
    public void key(int k){
        if(k==A){
            int n=0;for(int v:bomb)if(v>0)n++;
            if(n>=capacity||bomb[hero]>0){fx(2);return;}
            bomb[hero]=120;fx(1);
        }else{
            int z=near(hero,k);if(!free(z))return;hero=z;
            if(b[z]==3){b[z]=0;reach=min(5,reach+1);fx(4);score+=80;}
        }
    }
    public void touch(float u,float v,boolean first){if(first)key(toward(hero,u,v));}
    int blast(int i){
        bomb[i]=0;splash[i]=23;int count=0;
        for(int k=0;k<4;k++){
            int z=i;
            for(int r=0;r<reach;r++){
                int u=near(z,k);if(u==z||b[u]==1)break;
                z=u;splash[z]=23;
                if(b[z]==2){b[z]=rand(5)==0?3:0;count++;break;}
                if(bomb[z]>0){count+=blast(z);break;}
            }
        }
        return count;
    }
    public void step(){
        if(guard>0)guard--;
        for(int i=0;i<165;i++)if(splash[i]>0)splash[i]--;
        for(int i=0;i<165;i++)if(bomb[i]>0&&--bomb[i]==0){
            int n=blast(i);boxes+=n;score+=n*n*20;fx(3);
            if(mode==2&&n>=4){note="连爆 "+n+" 只木箱";end(true);return;}
        }
        boolean hit=splash[hero]>0;
        if(mode==1)for(int i=0;i<crabs.length;i++){
            int a=crabs[i];if(a<0)continue;
            if(splash[a]==0&&t%32==0){
                int k=rand(4);for(int j=0;j<4;j++){
                    int u=near(a,(j+k)%4);if(free(u)&&u!=a){crabs[i]=a=u;break;}
                }
            }
            if(splash[a]>0){crabs[i]=-1;caught++;score+=400;fx(8);}
            else if(a==hero)hit=true;
        }
        if(hit&&guard==0){
            guard=125;hero=0;fx(3);
            if(--life==0){note="水泡耗尽";end(false);return;}
        }
        if(mode==0&&boxes>=15||mode==1&&caught==3){note="海滩清理完成";end(true);}
        if(mode==2&&t%360==0){
            for(int j=0;j<3;j++){
                int z=rand(165);if(z>17&&free(z)&&z!=hero&&splash[z]==0)b[z]=2;
            }
        }
        status="爱心 × "+life;detail=mode==1?"捉蟹 "+caught+" / 3":"木箱 "+boxes;
    }
    void bot(P p,int c){
        p.bead(0,0,21,c);p.box(-17,-9,34,18,INK,7);
        p.dot(-7,-1,4,W);p.dot(7,-1,4,W);p.box(-12,15,24,6,Y,2);
    }
    void crate(P p){
        p.tile(-23,-24,46,43,0xb86438,5);
        p.line(-16,-16,16,13,7,0xffb45a);p.line(16,-16,-16,13,7,0xffb45a);
    }
    public void paint(P p){
        p.grad(0x153054,0x19546a);
        for(int i=0;i<165;i++){
            p.at(x(i),y(i),1);p.box(-25,-25,50,50,0x183847,4);
            if(b[i]==1)p.tile(-24,-25,48,46,0x688ca3,10);
            if(b[i]==2)crate(p);if(b[i]==3)p.star(0,0,18,Y);
            if(splash[i]>0){p.dot(0,0,24,B);p.star(0,0,splash[i],W);}
            p.pop();
        }
        for(int i=0;i<165;i++)if(bomb[i]>0){
            for(int d=0;d<4;d++){
                int z=i;
                for(int j=0;j<reach;j++){
                    int u=near(z,d);if(u==z||b[u]==1)break;
                    p.line(x(z),y(z),x(u),y(u),8,bomb[i]<35?O:B);z=u;
                    if(b[z]==2||bomb[z]>0)break;
                }
            }
            p.bead(x(i),y(i),21+3*sinf(t*.27f),B);p.text(""+((bomb[i]+59)/60),x(i),y(i),23,INK);
        }
        if(mode==1)for(int i:crabs)if(i>=0){
            p.oval(x(i),y(i),17,13,F);
            for(int d=-1;d<=1;d+=2){p.dot(x(i)+d*16,y(i)-12,8,O);p.dot(x(i)+d*7,y(i)-3,3,W);}
        }
        p.at(x(hero),y(hero),1);bot(p,guard>0?G:Y);p.pop();
        p.text("水泡上限 "+capacity+"    ·    水花范围 "+reach+" 格",400,620,19,W);
    }
    public void cover(P p){
        p.grad(0x115f82,0x11325e);
        for(int i=-1;i<=1;i++){p.at(360+i*183,230+i*64,3);if(i==0)bot(p,Y);else crate(p);p.pop();}
        p.bead(471,139,52,B);p.star(430,182,19,W);
    }
}
