package com.bigsinger.tvburst;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "水泡沿十字爆开，放好后马上拐弯躲避。水柱会引爆相邻水泡。\n木箱一次、铁箱两次，深色墙体不可破坏。铁箱掉护盾。\n连爆按最早的水泡预警。被困时连按三次 OK。星星加射程，加号加容量。";}
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("泡泡爆破","海岛清洁队",B,
              new String[]{"海滩清障","捉蟹行动","连环试炼"},
              new String[]{"冲开十五个箱子","用水花捉住三只沙蟹","一次连爆冲开四个箱子"});
    }

    int[] b=new int[165],bomb=new int[165],splash=new int[165],crabs={14,150,164};
    static final int STEEL_BOX=4,DENT=5,EXTRA=6,ARMOR=7;
    int shield,trapped,walk,prev,taps;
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
        for(int i=6;i<165;i++)if(b[i]==2&&rand(5)==0)b[i]=STEEL_BOX;
        b[5]=2;b[6]=STEEL_BOX;b[45]=2;b[46]=STEEL_BOX;
        b[32]=2;b[33]=STEEL_BOX;b[19]=2;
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
    boolean free(int z){return b[z]!=1&&b[z]!=STEEL_BOX&&b[z]!=DENT&&b[z]!=2&&bomb[z]==0;}
    public void key(int k){
        if(trapped>0){
            if(k==A){if(++taps>=3){trapped=0;guard=80;msg("成功脱困");}fx(9);}
            return;
        }
        if(k==A){
            int n=0;for(int v:bomb)if(v>0)n++;
            if(n>=capacity||bomb[hero]>0){fx(2);return;}
            bomb[hero]=120;fx(1);
        }else{
            int z=near(hero,k);if(!free(z)||z==hero)return;prev=hero;walk=5;hero=z;
            if(b[z]==3||b[z]==EXTRA||b[z]==ARMOR){
                if(b[z]==3){reach=min(5,reach+1);msg("水柱增强");}
                else if(b[z]==EXTRA){capacity=min(6,capacity+1);msg("水泡容量提升");}
                else{shield=min(2,shield+1);msg("获得护盾");}
                b[z]=0;fx(4);score+=80;
            }
        }
    }
    public void touch(float u,float v,boolean first){if(first)key(toward(hero,u,v));}
    // 倒计时只作预警，不改引信。后放的水泡也可能被更早的水泡连锁引爆。
    transient int[] warning;
    int[] warningTimes(){
        if(warning==null)warning=new int[bomb.length];
        System.arraycopy(bomb,0,warning,0,bomb.length);
        for(int i=0;i<bomb.length;i++)if(bomb[i]>0)warnChain(i,warning[i]);
        return warning;
    }
    private void warnChain(int i,int when){
        for(int k=0;k<4;k++){
            int z=i;
            for(int r=0;r<reach;r++){
                int u=near(z,k);
                if(u==z||b[u]==1||b[u]==2||b[u]==STEEL_BOX||b[u]==DENT)break;
                z=u;
                if(bomb[z]>0){
                    if(when<warning[z]){
                        warning[z]=when;
                        warnChain(z,when);
                    }
                    break;
                }
            }
        }
    }
    int blast(int i){
        bomb[i]=0;splash[i]=23;int count=0;
        for(int k=0;k<4;k++){
            int z=i;
            for(int r=0;r<reach;r++){
                int u=near(z,k);if(u==z||b[u]==1)break;
                z=u;splash[z]=23;
                if(b[z]==STEEL_BOX){b[z]=DENT;score+=15;break;}
                if(b[z]==DENT||b[z]==2){
                    int drop=rand(12);
                    b[z]=b[z]==DENT?ARMOR:z==32?3:z==5?EXTRA:drop<2?3:drop==2?EXTRA:drop==3?ARMOR:0;
                    count++;break;
                }
                if(bomb[z]>0){count+=blast(z);break;}
            }
        }
        return count;
    }
    public void step(){
        if(walk>0)walk--;
        if(guard>0)guard--;
        if(trapped>0&&--trapped==0){
            guard=125;hero=0;walk=0;fx(3);
            if(--life==0){note="水泡耗尽";end(false);return;}
        }
        for(int i=0;i<165;i++)if(splash[i]>0)splash[i]--;
        for(int i=0;i<165;i++)if(bomb[i]>0&&--bomb[i]==0){
            int n=blast(i);boxes+=n;score+=n*n*20;fx(3);
            if(mode==2&&n>=4){note="连爆 "+n+" 只箱子";end(true);return;}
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
        if(hit&&guard==0&&trapped==0){
            if(shield>0){shield--;guard=96;msg("护盾挡下攻击");fx(5);}
            else{trapped=138;taps=0;msg("困在水泡中！连按三次 OK 脱困");fx(3);}
        }
        confirm=trapped>0?"挣脱 "+taps+"/3":"放水泡";
        if(mode==0&&boxes>=15||mode==1&&caught==3){note="海滩清理完成";end(true);}
        if(mode==2&&t%360==0){
            for(int j=0;j<3;j++){
                int z=rand(165);if(z>17&&b[z]==0&&free(z)&&z!=hero&&splash[z]==0)b[z]=2;
            }
        }
        status="爱心 × "+life;detail=mode==1?"捉蟹 "+caught+" / 3":"破箱 "+boxes;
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
            if(b[i]==STEEL_BOX||b[i]==DENT){
                p.tile(-23,-24,46,43,0xaec5db,5);
                p.box(-17,-18,34,32,0x455971,4);
                for(int j=0;j<4;j++)p.dot((j%2==0?-19:18),j<2?-19:14,3,W);
                p.text(b[i]==DENT?"1":"2",0,-2,22,b[i]==DENT?O:W);
                if(b[i]==DENT)p.poly(O,-22,-7,-9,-3,-16,4,-6,16,-21,4,-15,0);
            }
            if(b[i]==ARMOR){p.poly(M,-17,-16,17,-16,15,7,0,20,-15,7);p.star(0,-2,10,INK);}
            if(b[i]==EXTRA){p.bead(0,-1,19,B);p.text("+",0,-2,31,W);}
            if(splash[i]>0){
                float f=1-splash[i]/23f;p.dot(0,0,24-13*f,B);p.star(0,0,splash[i],W);
                for(int j=0;j<6;j++)p.dot((8+21*f)*cosf(j*1.047f),(8+21*f)*sinf(j*1.047f),5-f*4,j%2==0?M:W);
            }
            p.pop();
        }
        int[] due=warningTimes();
        for(int i=0;i<165;i++)if(bomb[i]>0){
            for(int d=0;d<4;d++){
                int z=i;
                for(int j=0;j<reach;j++){
                    int u=near(z,d);if(u==z||b[u]==1)break;
                    p.line(x(z),y(z),x(u),y(u),8,due[i]<35?O:B);z=u;
                    if(b[z]==2||b[z]==STEEL_BOX||b[z]==DENT||bomb[z]>0)break;
                }
            }
            p.bead(x(i),y(i),21+3*sinf(t*.27f),due[i]<35?O:B);p.text(""+((due[i]+59)/60),x(i),y(i),23,INK);
        }
        if(mode==1)for(int i:crabs)if(i>=0){
            p.oval(x(i),y(i),17,13,F);
            for(int d=-1;d<=1;d+=2){p.dot(x(i)+d*16,y(i)-12,8,O);p.dot(x(i)+d*7,y(i)-3,3,W);}
        }
        p.at(x(hero)+(x(prev)-x(hero))*walk*.2f,y(hero)+(y(prev)-y(hero))*walk*.2f,1);
        if(trapped>0){p.ring(0,0,29,4,B,0x146e94);p.oval(-10,-17,6,4,W);}
        bot(p,guard>0?G:Y);p.pop();
        if(trapped>0){
            p.text("连按 OK 挣脱    "+taps+" / 3",276,620,21,W);
            p.box(409,614,208,12,INK,5);
            p.box(409,614,208*trapped/138f,12,trapped<48?F:Y,5);
        }else p.text("护盾 "+shield+"    ·    水泡上限 "+capacity+"    ·    水花范围 "+reach+" 格",400,620,19,W);
    }
    public void cover(P p){
        p.grad(0x115f82,0x11325e);
        for(int i=-1;i<=1;i++){p.at(360+i*183,230+i*64,3);if(i==0)bot(p,Y);else crate(p);p.pop();}
        p.bead(471,139,52,B);p.star(430,182,19,W);
    }
}
