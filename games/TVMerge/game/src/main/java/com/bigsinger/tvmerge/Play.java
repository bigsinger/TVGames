package com.bigsinger.tvmerge;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("数字合并","数字星图",Y,
              new String[]{"经典四阶","迷你三阶","广域五阶"},
              new String[]{"合成一块 2048","在九格中合成 256","合成一块 4096"});
    }

    int n,goal,steps,fresh=-1,bloom;
    int[] cells,previous;
    int oldScore;
    public void init(){
        n=mode==0?4:mode==1?3:5;goal=mode==0?2048:mode==1?256:4096;
        cells=new int[n*n];spawn();spawn();
        keys="方向键滑动";confirm="撤销一步";hud();
    }
    void spawn(){
        int empty=0;for(int v:cells)if(v==0)empty++;
        if(empty==0)return;
        int skip=rand(empty);
        for(int i=0;i<cells.length;i++)if(cells[i]==0&&skip--==0){fresh=i;cells[i]=rand(10)==0?4:2;bloom=13;break;}
    }
    int index(int line,int offset,int dir){
        int j=dir>=2?n-1-offset:offset;
        return dir%2==0?line*n+j:j*n+line;
    }
    boolean slide(int d){
        int[] before=cells.clone();int start=score;
        for(int i=0;i<n;i++){
            int w=0,last=0;
            for(int j=0;j<n;j++){
                int id=index(i,j,d),v=cells[id];cells[id]=0;
                if(v==0)continue;
                if(v==last){
                    cells[index(i,w-1,d)]*=2;score+=v*2;last=0;
                }else{cells[index(i,w++,d)]=v;last=v;}
            }
        }
        if(Arrays.equals(before,cells))return false;
        previous=before;oldScore=start;steps++;fx(start==score?0:4);return true;
    }
    boolean legal(){
        for(int i=0;i<cells.length;i++)if(cells[i]==0||i%n!=0&&cells[i]==cells[i-1]||i>=n&&cells[i]==cells[i-n])return true;
        return false;
    }
    void hud(){
        int high=0;for(int v:cells)high=max(high,v);
        detail="步数 "+steps;status="最大 "+high;
        if(high>=goal){note="目标达成";end(true);}
        else if(!legal()){note="没有可合并的方块";end(false);}
    }
    public void key(int k){
        if(k==A){
            if(previous==null)return;
            cells=previous;previous=null;score=oldScore;steps--;bloom=0;fx(5);
        }else if(slide(k))spawn();
        hud();
    }
    public void step(){if(bloom>0)bloom--;}
    public void touch(float x,float y,boolean first){
        if(!first)return;
        float u=x-400,v=y-320;
        if(max(abs(u),abs(v))>242)key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    void square(P p,float x,float y,float s,int v){
        if(v==0){p.box(x,y,s,s,0x253350,10);return;}
        int z=Integer.numberOfTrailingZeros(v);
        int col=new int[]{W,0xffebbe,Y,O,F,0xff87b4,V,0x839bff,B,M,G,Y,O}[min(12,z)];
        p.tile(x,y,s,s-4,col,s*.105f);
        if(v>=128)p.star(x+s*.81f,y+s*.15f,s*.089f,W);
        p.word(""+v,x+s/2,y+s/2,s*.41f,INK,s*.88f,0);
    }
    void stars(P p){
        p.grad(0x102444,0x372451);for(int j=0;j<45;j++)p.star(j*137%790,j*97%612,3+j%4,0x4b5781);
    }
    public void paint(P p){
        stars(p);float s=508f/n;
        p.box(137,57,526,526,INK,18);
        for(int i=0;i<cells.length;i++){
            float f=i==fresh?bloom*.94f:0;
            square(p,149+i%n*s+f,69+i/n*s+f,s-7-f*2,cells[i]);
        }
        for(int i=0;i<4;i++)p.text(new String[]{"◀","▲","▶","▼"}[i],400+DX[i]*320,320+DY[i]*290,30,Y);
    }
    public void cover(P p){
        stars(p);p.push(344,240,1,-11);
        for(int i=0;i<6;i++)square(p,i%3*194-279,i/3*197-194,182,new int[]{2,4,16,128,512,2048}[i]);
        p.pop();p.star(95,108,27,W);p.star(632,315,39,Y);
    }
}
