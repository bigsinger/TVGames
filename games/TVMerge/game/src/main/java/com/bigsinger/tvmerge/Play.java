package com.bigsinger.tvmerge;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "按一个方向，所有数字向那边滑到底。相同数字相碰会翻倍。\n每块每步只合并一次，没动就不会添新块。手机在盘内滑动。\n把最大的数字留在角落，沿两条边排出递减的数字。";}
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("2048","数字星图",Y,
              new String[]{"轻松 512","进阶 1024","经典 2048"},
              new String[]{"合成 512 · 短局热身","合成 1024 · 保持边线","合成 2048 · 终极挑战"});
    }

    int n,goal,steps,fresh=-1,bloom;
    int[] cells,previous;
    int oldScore,anim,queued;
    int[] landing;
    transient float sx,sy;
    transient boolean tracking;
    public void restored(){
        // 老三阶棋盘扩到四阶，避免在九格里追求 1024。五阶旧局保留所有方块。
        if(n==3){
            cells=expand(cells);if(previous!=null)previous=expand(previous);
            n=4;anim=bloom=0;
        }
        goal=512<<mode;hud();
    }
    int[] expand(int[] a){
        int[] b=new int[16];for(int row=0;row<3;row++)System.arraycopy(a,3*row,b,4*row,3);
        return b;
    }
    public void resetInput(){tracking=false;queued=0;}
    public void init(){
        n=4;goal=512<<mode;
        cells=new int[n*n];spawn();spawn();
        keys="方向键滑动";confirm="撤销一步";hud();
    }
    void spawn(){
        int empty=0;for(int v:cells)if(v==0)empty++;
        if(empty==0)return;
        int skip=rand(empty);
        for(int i=0;i<cells.length;i++)if(cells[i]==0&&skip--==0){fresh=i;cells[i]=rand(10)==0?4:2;bloom=6;break;}
    }
    int index(int line,int offset,int dir){
        int j=dir>=2?n-1-offset:offset;
        return dir%2==0?line*n+j:j*n+line;
    }
    boolean slide(int d){
        int[] before=cells.clone();int start=score;landing=new int[cells.length];
        for(int i=0;i<n;i++){
            int w=0,last=0;
            for(int j=0;j<n;j++){
                int id=index(i,j,d),v=cells[id];cells[id]=0;
                if(v==0)continue;
                landing[id]=index(i,v==last?w-1:w,d);
                if(v==last){
                    cells[index(i,w-1,d)]*=2;score+=v*2;last=0;
                }else{cells[index(i,w++,d)]=v;last=v;}
            }
        }
        if(Arrays.equals(before,cells))return false;
        anim=7;previous=before;oldScore=start;steps++;fx(start==score?0:4);return true;
    }
    boolean legal(){
        for(int i=0;i<cells.length;i++)if(cells[i]==0||i%n!=0&&cells[i]==cells[i-1]||i>=n&&cells[i]==cells[i-n])return true;
        return false;
    }
    void hud(){
        int high=0;for(int v:cells)high=max(high,v);
        detail=steps+" 步";status=high+" / "+goal;
        if(high>=goal){note="目标达成";end(true);}
        else if(!legal()){note="没有可合并的方块";end(false);}
    }
    public void key(int k){
        if(result!=0)return;
        if(k==A){
            queued=anim=0;
            if(previous==null)return;
            cells=previous;previous=null;score=oldScore;steps--;bloom=0;fx(5);
        }else if(anim>0){queued=k+1;return;}
        else if(slide(k))spawn();
        hud();if(result!=0)anim=bloom=0;
    }
    public void step(){
        if(anim>0){if(--anim==0&&queued!=0){int k=queued-1;queued=0;key(k);}}
        else if(bloom>0)bloom--;
    }
    public void touch(float x,float y,boolean first){
        if(first){sx=x;sy=y;tracking=true;return;}
        if(!tracking)return;
        float u=x-sx,v=y-sy;
        if(max(abs(u),abs(v))<36)return;
        tracking=false;key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    public void releaseTouch(){
        if(tracking&&max(abs(sx-400),abs(sy-320))>264)
            key(abs(sx-400)>abs(sy-320)?sx<400?L:R:sy<320?U:D);
        tracking=false;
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
            square(p,149+i%n*s,69+i/n*s,s-7,0);
        }
        for(int i=0;i<cells.length;i++){
            int v=anim>0?previous[i]:cells[i];if(v==0)continue;
            float x=i%n,y=i/n;
            if(anim>0){
                float u=1-anim*anim/49f;
                x+=(landing[i]%n-x)*u;y+=(landing[i]/n-y)*u;
            }
            float f=anim==0&&i==fresh?min(5,bloom)*.55f:0;
            square(p,149+x*s+f,69+y*s+f,s-7-f*2,v);
        }
        for(int i=0;i<4;i++)p.text(new String[]{"◀","▲","▶","▼"}[i],400+DX[i]*320,320+DY[i]*290,30,Y);
    }
    public void cover(P p){
        stars(p);p.push(344,240,1,-11);
        for(int i=0;i<6;i++)square(p,i%3*194-279,i/3*197-194,182,new int[]{2,4,16,128,512,2048}[i]);
        p.pop();p.star(95,108,27,W);p.star(632,315,39,Y);
    }
}
