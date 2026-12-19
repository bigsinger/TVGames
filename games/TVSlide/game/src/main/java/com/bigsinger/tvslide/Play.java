package com.bigsinger.tvslide;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("数字华容道","榉木拼图",O,
              new String[]{"九宫入门","十六宫","大师二十五宫"},
              new String[]{"按顺序排好八枚木牌","完成十五枚木牌的排序","恢复五阶数字方阵"});
    }

    int n,blank,steps,from,to,motion;
    int[] tiles,proof;
    ArrayList<int[]> log=new ArrayList<>();
    public void init(){n=3+mode;repeat=true;keys="移动空位";confirm="撤销";layout();}
    void layout(){
        tiles=new int[n*n];log.clear();steps=motion=0;
        for(int i=0;i<n*n-1;i++)tiles[i]=i+1;
        blank=n*n-1;proof=new int[(n-2)*10+level*6];
        int last=-4;
        for(int i=0;i<proof.length;i++){
            int k=rand(4);
            while(!can(k)||last==(k+2)%4)k=(k+1)%4;
            move(k);last=k;proof[proof.length-i-1]=(k+2)%4;
        }
        motion=0;if(correct()==n*n-1)layout();hud();
    }
    boolean can(int k){
        int x=blank%n+DX[k],y=blank/n+DY[k];
        return x>=0&&x<n&&y>=0&&y<n;
    }
    void move(int k){
        to=blank;from=blank+DX[k]+n*DY[k];tiles[to]=tiles[from];tiles[from]=0;blank=from;motion=7;
    }
    int correct(){int r=0;for(int i=0;i<n*n;i++)if(tiles[i]==i+1)r++;return r;}
    void hud(){status="归位 "+correct()+" / "+(n*n-1);detail="步数  "+steps;}
    public void key(int k){
        if(k==A){
            if(log.isEmpty())return;
            move(log.remove(log.size()-1)[0]);steps--;
        }else{
            if(!can(k))return;
            move(k);steps++;log.add(new int[]{(k+2)%4});
        }
        fx(0);hud();
        if(correct()==n*n-1){
            score+=max(100,3000-steps*8);
            if(level==3){note="全部木牌归位";end(true);}
            else{level++;layout();fx(8);msg("下一盘");}
        }
    }
    public void step(){if(motion>0)motion--;}
    public void touch(float x,float y,boolean first){
        if(!first||x<122||x>=678||y<42||y>=598)return;
        int tile=(int)((x-122)*n/556)+n*(int)((y-42)*n/556);
        for(int k=0;k<4;k++)if(can(k)&&tile==blank+DX[k]+n*DY[k])key(k);
    }
    void wood(P p){
        p.grad(0x49293a,0x211c2d);
        for(int i=0;i<26;i++){
            p.line(i*34,0,i*34,640,4,0x291c28);
            p.oval(i*34+16,i*97%600,7,34,0x402433);
        }
    }
    void tile(P p,float x,float y,float s,int v,boolean right){
        p.tile(x,y,s,s-5,0xda8e45,10);
        p.box(x+5,y+5,s-10,s-15,0xffcd80,8);
        p.box(x+9,y+10,s-18,s-24,0xeab46b,6);
        p.text(""+v,x+s*.5f,y+s*.48f,s*.5f,0x52302a);
        p.dot(x+s*.84f,y+s*.15f,s*.055f,right?0x35825a:0xc98c4e);
    }
    public void paint(P p){
        wood(p);p.tile(105,24,590,586,0x955639,16);p.box(116,36,568,568,0x291923,12);
        float s=556f/n;
        for(int i=0;i<n*n;i++){
            float a=i%n,b=i/n;
            if(i==to&&motion>0){a+=(from%n-a)*motion/7;b+=(from/n-b)*motion/7;}
            if(tiles[i]!=0)tile(p,124+a*s,44+b*s,s-4,tiles[i],tiles[i]==i+1);
        }
        for(int j=0;j<4;j++)if(can(j))p.text(new String[]{"←","↑","→","↓"}[j],122+(blank%n+.5f+.29f*DX[j])*s,42+(blank/n+.5f+.29f*DY[j])*s,s*.2f,Y);
    }
    public void cover(P p){
        wood(p);p.push(346,230,1,10);
        for(int i=0;i<6;i++)if(i!=4)tile(p,i%3*179-256,i/3*179-160,166,i+1,i<3);
        p.text("←",4,106,93,Y);p.pop();
    }
}
