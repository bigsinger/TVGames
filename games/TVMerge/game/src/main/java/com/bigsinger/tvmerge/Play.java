package com.bigsinger.tvmerge;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("2048","数字星图",Y,
              new String[]{"轻松 512","进阶 1024","经典 2048"},
              new String[]{"OK 选中 · 按右合成第一对","合成 1024 · 单块移动","合成 2048 · 终极挑战"});
    }

    int n,goal,steps,fresh=-1,bloom;
    int[] cells,previous;
    int oldScore,anim,queued,cursor,origin,blocked,oldRandom;
    boolean selected,single;
    transient float sx,sy;
    transient boolean tracking;
    @Override public String guide(){
        return "方向键移光标，OK 选中数字，再按方向每次移动一格。\n相同数字相遇合并，挪动不添数字。再按 OK 放下。\n在空格按 OK 撤销上一步。手机可点数字再点相邻格。";
    }
    @Override public String visibleState(){
        if(cells==null)return "";
        return "cursor="+cursor+" selected="+selected+" value="+cells[cursor]+" steps="+steps+
                " board="+Arrays.toString(cells);
    }
    public void restored(){
        if(n==3){
            cells=expand(cells);if(previous!=null)previous=expand(previous);
            n=4;
        }
        goal=512<<mode;anim=bloom=queued=blocked=0;fresh=-1;
        if(!single){
            single=true;selected=false;cursor=0;
            for(int i=0;i<cells.length;i++)if(cells[i]>0){cursor=i;break;}
            // 旧版允许盘面没有成对的数字。首次读档时只补齐缺少的搭档。
            ensureMatch();
        }
        if(cursor<0||cursor>=cells.length)cursor=0;
        if(cells[cursor]==0)selected=false;
        hud();
    }
    int[] expand(int[] a){
        int[] b=new int[16];for(int row=0;row<3;row++)System.arraycopy(a,3*row,b,4*row,3);
        return b;
    }
    public void resetInput(){tracking=false;queued=0;}
    public void init(){
        n=4;goal=512<<mode;single=true;
        cells=new int[n*n];cursor=5;cells[5]=cells[6]=2;
        spawn(4);spawn(4);hud();
    }
    void spawn(int value){
        int empty=0;for(int v:cells)if(v==0)empty++;
        if(empty==0)return;
        int skip=rand(empty);
        for(int i=0;i<cells.length;i++)if(cells[i]==0&&skip--==0){
            cells[i]=value;fresh=i;bloom=7;return;
        }
    }
    void ensureMatch(){
        int smallest=Integer.MAX_VALUE;
        for(int i=0;i<cells.length;i++)if(cells[i]!=0){
            smallest=min(smallest,cells[i]);
            for(int j=0;j<i;j++)if(cells[j]==cells[i])return;
        }
        if(smallest!=Integer.MAX_VALUE&&smallest<goal)spawn(smallest);
    }
    int neighbor(int dir){
        int col=cursor%n+DX[dir],row=cursor/n+DY[dir];
        return col<0||col>=n||row<0||row>=n?-1:row*n+col;
    }
    boolean available(int dest){return dest>=0&&(cells[dest]==0||cells[dest]==cells[cursor]);}
    void move(int dir){
        int dest=neighbor(dir);
        if(!available(dest)){blocked=12;fx(3);return;}
        previous=cells.clone();oldScore=score;oldRandom=randomState();origin=cursor;steps++;
        int v=cells[origin];
        boolean merged=cells[dest]!=0;
        cells[origin]=0;cells[dest]+=v;cursor=dest;
        anim=6;fresh=-1;blocked=bloom=0;
        if(merged){
            score+=cells[dest];fx(4);
            if(cells[dest]<goal){
                // 挪动不添块。保留至少一个空位，数字较大时加快收尾。
                int high=0,space=0;
                for(int value:cells){high=max(high,value);if(value==0)space++;}
                if(space>1)spawn(rand(4)==0?max(4,high/8):max(2,high/16));
                ensureMatch();
            }
        }else fx(0);
        hud();
        if(result!=0)anim=bloom=0;
    }
    int partners(){
        int n=0;
        for(int i=0;i<cells.length;i++)if(i!=cursor&&cells[i]==cells[cursor])n++;
        return n;
    }
    boolean legal(){
        for(int i=0;i<cells.length;i++)if(cells[i]==0||i%n!=0&&cells[i]==cells[i-1]||i>=n&&cells[i]==cells[i-n])return true;
        return false;
    }
    void hud(){
        int high=0;for(int v:cells)high=max(high,v);
        detail=steps+" 步";status=high+" / "+goal;
        keys=selected?"移动数字":"移动光标";
        confirm=selected?"放下":cells[cursor]!=0?"选中":previous==null?"空格":"撤销";
        if(high>=goal){note="目标达成";end(true);}
        else if(!legal()){note="没有可合并的方块";end(false);}
    }
    void undo(){
        if(previous==null||result!=0)return;
        cells=previous;previous=null;score=oldScore;steps=max(0,steps-1);cursor=origin;
        // 新局复原补牌前的随机序列。旧版没有快照，沿用原有的补搭档逻辑。
        if(oldRandom!=0)restoreRandomState(oldRandom);
        else ensureMatch();
        oldRandom=0;
        anim=bloom=queued=blocked=0;selected=false;fresh=-1;fx(5);hud();
    }
    public void key(int k){
        if(result!=0)return;
        blocked=0;
        if(k==A){
            queued=anim=0;
            if(selected){selected=false;fx(0);}
            else if(cells[cursor]!=0){selected=true;fx(1);}
            else undo();
        }else if(k>=L&&k<=D){
            if(!selected){int dest=neighbor(k);if(dest>=0){cursor=dest;fx(0);}}
            else if(anim>0){queued=k+1;return;}
            else{move(k);return;}
        }
        hud();
    }
    public void step(){
        if(blocked>0)blocked--;
        if(anim>0){if(--anim==0&&queued!=0){int k=queued-1;queued=0;key(k);}}
        else if(bloom>0)bloom--;
    }
    int hit(float x,float y){
        if(x<146||x>=654||y<66||y>=574)return -1;
        float s=508f/n;
        return (int)((y-66)/s)*n+(int)((x-146)/s);
    }
    public void touch(float x,float y,boolean first){
        if(result!=0)return;
        if(first){
            if(y>=585&&x>538&&x<700){undo();return;}
            sx=x;sy=y;tracking=hit(x,y)>=0;return;
        }
        if(!tracking)return;
        float u=x-sx,v=y-sy;
        if(max(abs(u),abs(v))<32)return;
        tracking=false;
        int i=hit(sx,sy);
        if(!selected&&cells[i]==0)return;
        if(!selected){cursor=i;selected=true;hud();}
        key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    public void releaseTouch(){
        if(!tracking||result!=0)return;
        tracking=false;int index=hit(sx,sy);
        if(index<0)return;
        if(selected){
            if(index==cursor){key(A);return;}
            for(int d=0;d<4;d++)if(neighbor(d)==index){key(d);return;}
        }
        anim=queued=blocked=0;cursor=index;selected=cells[index]!=0;fx(0);hud();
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
        int tint=blocked>0?F:selected?M:Y;
        p.text(blocked>0?"这里不能移动":selected?"已选 "+cells[cursor]+"   ·   同数搭档 "+partners()+" 个":
                "移动光标   ·   OK 选中数字",400,30,23,tint);
        for(int i=0;i<cells.length;i++){
            float x=149+i%n*s,y=69+i/n*s;
            if(i==cursor)p.box(x-4,y-4,s+1,s+1,tint,14);
            else if(selected&&anim==0&&cells[i]==cells[cursor])p.box(x-3,y-3,s-1,s-1,G,13);
            square(p,x,y,s-7,0);
            int v=anim>0?previous[i]:cells[i];
            if(v!=0&&(anim==0||i!=origin)){
                float f=anim==0&&i==fresh?min(5,bloom)*.55f:0;
                square(p,x+f,y+f,s-7-f*2,v);
            }
        }
        if(anim>0){
            float u=1-anim*anim/36f;
            float x=origin%n+(cursor%n-origin%n)*u,y=origin/n+(cursor/n-origin/n)*u;
            square(p,149+x*s,69+y*s,s-7,previous[origin]);
        }
        float cx=146+(cursor%n+.5f)*s,cy=66+(cursor/n+.5f)*s;
        if(selected){
            for(int d=0;d<4;d++)if(available(neighbor(d))){
                float x=cx+DX[d]*s*.47f,y=cy+DY[d]*s*.47f;
                p.push(x,y,1,d*90);p.dot(0,0,14,INK);
                p.poly(cells[neighbor(d)]==0?M:G,-9,0,5,-8,5,8);p.pop();
            }
        }else{
            p.dot(cx-s*.33f,cy-s*.33f,10,INK);
            p.dot(cx-s*.33f,cy-s*.33f,6,Y);
        }
        p.label(selected?"OK 放下，换一个数字":previous==null?"同数相碰翻倍":"空格按 OK 撤销一步",146,611,21,SOFT,379);
        p.box(554,591,104,40,previous!=null?Y:0x263650,9);
        p.text("撤销",606,611,21,previous!=null?INK:SOFT);
    }
    public void cover(P p){
        stars(p);p.push(344,240,1,-11);
        for(int i=0;i<6;i++)square(p,i%3*194-279,i/3*197-194,182,new int[]{2,4,16,128,512,2048}[i]);
        p.pop();p.star(95,108,27,W);p.star(632,315,39,Y);
    }
}
