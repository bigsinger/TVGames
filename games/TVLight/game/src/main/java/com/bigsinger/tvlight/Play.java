package com.bigsinger.tvlight;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "选中镜片后旋转它，让光束抵达对应颜色的终点。\n镜片下的彩点标出途经的光束。先想清翻转会影响哪几路。";}
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("光路反射","极光实验室",M,
              new String[]{"晨光入门","双星交错","三原色"},
              new String[]{"接通一道光，完成五关","同时点亮两个接收环","三束光分别接通对应颜色的光环"});
    }

    static final String[] SET={
        "0112110220000000000020002001000002220120001010000",
        "1010000000020100010000000001102000001200120201122",
        "0002000010002001000010101010000021011010200010000",
        "0220202000020000202121000000000010010200200102220",
        "0001000211000000200002000000000101100001000000020",
        "1000210001020000012010000021210000000100010010010",
        "0200010020000000000000011012110001101210010000000",
        "1011111010110220001001001201110000001010010210200",
        "2000021000000200200000121200202000100002000110200",
        "0000102001100102200000020000122022020011000220000",
        "2120020000000100100010010000001000020001200002000",
        "2000000000001201000100120000010000001002020100001",
        "2001002202000000002020010020001020000101111121010",
        "0000200000000122001020012000121000010000121022002",
        "2002000000220200200010020100101001000002020100010"
    };
    static final int[][] TARGET={{25},{12},{24},{15},{22},{9,27},{7,13},{24,18},{23,26},{16,7},{18,16,22},{18,16,27},{14,26,8},{18,14,22},{25,14,20}};
    static final int[] BEAM={M,F,Y},ROW={3,1,5};
    int spun,spin;
    int[] mirror=new int[49];int cur,tries,delay,stage,hits;
    public void init(){repeat=true;keys="移动光标";confirm="翻转";load();}

    int x(int i){return 178+i%7*74;}
    int y(int i){return 98+i/7*74;}
    int next(int i,int k){
        int a=i%7+DX[k],b=i/7+DY[k];return a<0||b<0||a>=7||b>=7?i:b*7+a;
    }
    int hit(float u,float v){
        u-=141;v-=61;
        return u<0||v<0||u>=518||v>=518?-1:(int)u/74+(int)v/74*7;
    }
    void load(){
        stage=mode*5+level-1;cur=24;tries=0;
        do{
            for(int i=0;i<49;i++)mirror[i]=SET[stage].charAt(i)=='0'?0:1+rand(2);
        }while(count()==mode+1);
        for(int i=0;i<7;i++)if(mirror[21+i]>0){cur=21+i;break;}
        hits=count();
    }
    // 仅用于绘制。一次追踪同时记录每面镜子影响的通道，不把提示写进存档。
    transient int[] channels;
    int trace(int j,P p){return trace(j,p,null);}
    int trace(int j,P p,int[] paths){
        int v=ROW[j],u=0,k=R,x=104,y=98+74*v,c=BEAM[j];
        for(int h=0;h<200;h++){
            int xx=178+u*74,yy=98+v*74;
            if(p!=null){
                p.line(x,y,xx,yy,11,shade(c,.55f));p.line(x,y,xx,yy,5,c);
                float f=t%32/32f;p.dot(x+(xx-x)*f,y+(yy-y)*f,4,W);
            }
            if(u<0||v<0||v>=7||u>=7)return k*7+(k%2==0?v:u);
            int cell=v*7+u,m=mirror[cell];
            if(m!=0){
                if(paths!=null)paths[cell]|=1<<j;
                k^=m==1?1:3;
            }
            x=xx;y=yy;u+=DX[k];v+=DY[k];
        }
        return -1;
    }
    int count(){int n=0;for(int j=0;j<=mode;j++)if(trace(j,null)==TARGET[stage][j])n++;return n;}
    public void key(int k){
        if(delay>0)return;
        if(k!=A){cur=next(cur,k);return;}
        if(mirror[cur]==0){msg("请选择有银镜的格子");fx(2);return;}
        spun=cur;spin=11;
        mirror[cur]=3-mirror[cur];tries++;
        int n=count();fx(n>hits?4:0);hits=n;
        if(n==mode+1){delay=60;fx(8);score+=max(200,1200-tries*15);}
    }
    public void touch(float u,float v,boolean first){int z=hit(u,v);if(first&&z>=0){cur=z;key(A);}}
    public void step(){
        if(spin>0)spin--;
        status="点亮 "+hits+" / "+(mode+1);detail="翻转 "+tries+" 次";
        if(delay>0&&--delay==0){if(level==5){note="星光归位";end(true);}else{level++;load();}}
    }
    void glass(P p,int x,int y,int d){
        p.line(x-23,y-23*d,x+23,y+23*d,15,0x5995bf);
        p.line(x-23,y-23*d-3,x+23,y+23*d-3,7,W);
        p.bead(x,y,8,B);
    }
    public void paint(P p){
        p.grad(0x101931,0x232151);
        for(int i=0;i<49;i++){
            p.box(x(i)-36,y(i)-36,72,72,i==cur?Y:0x324667,8);
            p.box(x(i)-31,y(i)-31,62,62,INK,7);p.dot(x(i),y(i),3,0x334560);
        }
        if(channels==null)channels=new int[49];
        Arrays.fill(channels,0);
        for(int j=0;j<=mode;j++){
            int a=TARGET[stage][j],k=a/7,w=178+74*(a%7),h=w-80;
            int x=k==R?696:w,y=k==R?h:k==U?24:616;
            boolean lit=trace(j,p,channels)==a;
            p.bead(104,98+ROW[j]*74,21,BEAM[j]);
            p.ring(x,y,21,6,BEAM[j],lit?W:INK);if(lit)p.star(x,y,13,BEAM[j]);
        }
        for(int i=0;i<49;i++)if(mirror[i]>0){
            float v=i==spun?spin/11f:0;
            p.push(x(i),y(i),1,-90*v*v*(3-2*v));
            glass(p,0,0,mirror[i]==1?1:-1);p.pop();
            if(v>0)p.star(x(i)+21,y(i)-20,14*sinf(v*3.14f),Y);
            for(int j=0;j<=mode;j++)if((channels[i]&(1<<j))!=0)
                p.ring(x(i)+(j*2-mode)*7,y(i)+24,7,2,INK,BEAM[j]);
        }
    }
    public void cover(P p){
        p.grad(0x152450,0x381b50);
        for(int i=0;i<3;i++){
            int x=215+145*i,y=350-106*i;
            p.line(74,y,x,y,15,BEAM[i]);p.line(x,y,x,37,15,BEAM[i]);p.ring(x,37,21,6,BEAM[i],INK);
            p.at(x,y,1.7f);glass(p,0,0,-1);p.pop();
        }
    }
}
