package com.bigsinger.tvpaint;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "选方向后会一直滑到障碍，经过的地板都会染色。\n落点的数字表示这次能涂几个新格。灰色 0 表示只换位置。";}
    @Override public int instrument(){return WATER;}
    private static final long serialVersionUID=1;
    public Play(){
        super("彩墨迷宫","霓彩画室",M,
              new String[]{"泼彩旅行","限笔工坊","每日一画"},
              new String[]{"滑行涂满十二幅图","用限定笔数涂满全部格子","完成今天的方形画布"});
    }

    static final String[] MAPS={"....@..###.....#..##.#.........##...",".....#.......###...###..#..@........","....#@.#.....#.#...#.#.........#...#",".....#........@.....##....#...#...##","...##...#...@........##.##..........#.###.....##.","#........#.##...#.##...#.##.....@....#.##...#....","#.@##....###.........#..##..#..##.........##.....","#...@#..........####...###....###...............#","##.....#...................@#.#..##.#.#..##.#.#..##.#.#.......#.","....#.....#.#.#...#.#.#.......#...#.###.........#.#.....#@#####.","###.....###..##.........##...##........@.#.#.##..#.#.##....#....",".#......@######.........######.....#...#.#.#.##..#.#.##........."};
    static final int[] LIMIT={14,14,18,18,18,18,19,17,18,16,23,23};
    int n,pos,remaining,index;
    int[] cells;
    ArrayList<int[]> undo=new ArrayList<>();
    float px,py;
    public void init(){
        keys="选方向滑行";confirm="撤销";
        load(mode==2?Calendar.getInstance().get(Calendar.DAY_OF_YEAR)%12:0);
    }
    void load(int id){
        index=id;undo.clear();remaining=0;
        String map=MAPS[id];n=(int)sqrt(map.length());cells=new int[n*n];
        for(int i=0;i<cells.length;i++){
            if(map.charAt(i)=='@'){pos=i;cells[i]=2;}
            else if(map.charAt(i)=='#')cells[i]=-1;else remaining++;
        }
        px=pos%n;py=pos/n;hud();
    }
    void hud(){status="留白  "+remaining;detail=mode==1?"还可 "+(LIMIT[index]-undo.size())+" 笔":"用笔  "+undo.size();}
    int next(int at,int k){
        int x=at%n+DX[k],y=at/n+DY[k];
        return x<0||y<0||x>=n||y>=n||cells[y*n+x]<0?-1:y*n+x;
    }
    // 预览和移动用同一个碰墙条件，途经已涂过的格子不重复计数。
    int landing(int k){
        int at=pos,after;
        while((after=next(at,k))>=0)at=after;
        return at;
    }
    int gain(int dest,int k){
        int count=0;
        for(int at=pos;at!=dest;){
            at=next(at,k);
            if(at<0)break;
            if(cells[at]==0)count++;
        }
        return count;
    }
    public void key(int k){
        if(result!=0)return;
        if(k==A){
            if(undo.isEmpty())return;
            int[] a=undo.remove(undo.size()-1);pos=a[0];remaining=a[1];
            System.arraycopy(a,2,cells,0,cells.length);notice=0;hud();fx(0);return;
        }
        if(mode==1&&undo.size()>=LIMIT[index]){msg("笔数已尽，按 OK 撤回");return;}
        if(next(pos,k)<0)return;
        int[] state=new int[cells.length+2];state[0]=pos;state[1]=remaining;
        System.arraycopy(cells,0,state,2,cells.length);
        int after;
        while((after=next(pos,k))>=0){
            pos=after;
            if(cells[pos]==0){remaining--;cells[pos]=1+(level+undo.size()/2)%7;}
        }
        undo.add(state);fx(5);hud();
        if(remaining==0){
            score+=max(100,1200-20*undo.size());
            if(mode==2||level==12){note="画布完成";end(true);}
            else{level++;load(index+1);msg("画布 "+level+" / 12");fx(8);}
        }
    }
    public void step(){px+=(pos%n-px)*.29f;py+=(pos/n-py)*.29f;}
    public void touch(float x,float y,boolean first){
        if(!first||x<110||x>=690||y<30||y>=610)return;
        float u=x-400+(n*.5f-pos%n-.5f)*580/n,v=y-320+(n*.5f-pos/n-.5f)*580/n;
        if(max(abs(u),abs(v))<290f/n)return;
        key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    void blob(P p,float x,float y,float r){
        p.bead(x,y,r,W);p.dot(x-r*.33f,y, r*.14f,INK);p.dot(x+r*.33f,y,r*.14f,INK);
        p.oval(x,y+r*.33f,r*.14f,r*.17f,INK);
    }
    public void paint(P p){
        p.grad(0x211447,0x391b52);float s=580f/n;
        p.box(99,18,602,609,INK,24);
        for(int i=0;i<n*n;i++){
            float x=110+i%n*s,y=30+i/n*s;
            if(cells[i]<0)p.tile(x+2,y+2,s-4,s-9,0x443761,9);
            else if(cells[i]==0){p.box(x+1,y+1,s-2,s-2,0x22233f,6);p.dot(x+s/2,y+s/2,4,SOFT);}
            else p.box(x+1,y+1,s-2,s-2,COLORS[cells[i]-1],8);
        }
        if(result==0&&abs(px-pos%n)+abs(py-pos/n)<.1f&&(mode!=1||undo.size()<LIMIT[index])){
            for(int k=0;k<4;k++){
                int dest=landing(k);
                if(dest==pos)continue;
                float x=110+(dest%n+.5f)*s,y=30+(dest/n+.5f)*s;
                int count=gain(dest,k),tint=count>0?Y:SOFT;
                p.ring(x,y,s*.22f,2,tint,INK);
                p.text(""+count,x,y,s*.26f,tint);
            }
        }
        blob(p,110+(px+.5f)*s,30+(py+.5f)*s,s*.38f);
    }
    public void cover(P p){
        p.grad(0x211447,0x391b52);
        for(int i=0;i<35;i++)p.tile(i%7*108-18,i/7*108-21,100,96,(i*53%8<5)?COLORS[i/7]:0x403159,16);
        blob(p,363,239,118);
    }
}
