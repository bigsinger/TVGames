package com.bigsinger.tvsnake;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("贪吃蛇","薄荷果园",G,
              new String[]{"苹果林","环形星球","迷宫猎手","双蛇竞食","步数谜题"},
              new String[]{"吃满十五颗果实","穿越边界，吃满二十颗","穿过栅栏，收集十二颗","比橙蛇先吃到十颗","在步数内抵达金色果实"});
    }

    static final int COL=22,ROW=17,SIZE=COL*ROW;
    int[] body=new int[SIZE],rival=new int[SIZE],queue=new int[2];
    boolean[] wall=new boolean[SIZE];
    int dir,queued,length,other,food,ate,enemy,cooldown,leaves=2,slow,budget;
    static final int[] GOAL={15,20,12,10,1};
    public void init(){
        keys="方向键转弯";confirm=mode==4?"重试本关":"薄荷减速";
        board();
    }
    void board(){
        Arrays.fill(wall,false);length=5;other=mode==3?4:0;dir=R;queued=0;cooldown=43;
        for(int i=0;i<length;i++)body[i]=COL*8+6-i;
        for(int i=0;i<other;i++)rival[i]=COL*5+17+i;
        if(mode==2||mode==4){
            for(int y=0;y<ROW;y++){
                if(y>=3&&y<=13)wall[y*COL+9]=true;
                if(y<=8||y>=12)wall[y*COL+15]=true;
                if(y>=4&&y<=11)wall[y*COL+2]=true;
            }
            wall[COL*8+2]=false;
        }
        food=mode==4?(level==1?8*COL+12:level==2?10*COL+19:2*COL+20):mode==2?COL*8+8:COL*8+13;
        budget=level==1?18:level==2?23:32;
        hud();
    }
    int pace(){return max(8,15-ate/2)+(slow>0?7:0);}
    void hud(){
        status="果实  "+ate+" / "+GOAL[mode];
        detail=mode==4?"剩余 "+budget+" 步":mode==3?"对手  "+enemy+" / 10":"薄荷叶  "+leaves;
    }
    int next(int cell,int k){
        int x=cell%COL+DX[k],y=cell/COL+DY[k];
        if(mode==1)return ((y+ROW)%ROW)*COL+(x+COL)%COL;
        return x<0||x>=COL||y<0||y>=ROW?-1:x+y*COL;
    }
    boolean free(int x,int a,int b){
        if(x<0||wall[x])return false;
        for(int i=0;i<a;i++)if(body[i]==x)return false;
        for(int i=0;i<b;i++)if(rival[i]==x)return false;
        return true;
    }
    void place(){
        int start=rand(SIZE);
        for(int i=0;i<SIZE;i++){
            int x=(start+i)%SIZE;
            if(free(x,length,other)&&!(x%COL==2&&x/COL==8)){food=x;return;}
        }
        end(true);
    }
    public void key(int k){
        if(k==A){
            if(mode==4)board();
            else if(leaves>0&&slow==0){leaves--;slow=300;fx(8);hud();}
            return;
        }
        int current=queued==0?dir:queue[queued-1];
        if((k+2)%4==current)return;
        if(mode==4){dir=k;move();return;}
        if(k!=current&&queued<2)queue[queued++]=k;
    }
    public void touch(float x,float y,boolean first){
        if(!first)return;
        float u=x-(43+body[0]%COL*34),v=y-(48+body[0]/COL*34);
        key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    int hunt(){
        int best=-1,minCost=999;
        for(int k=0;k<4;k++){
            int x=next(rival[0],k);if(!free(x,length,other-1))continue;
            int cost=abs(x%COL-food%COL)+abs(x/COL-food/COL);
            if(cost<minCost){minCost=cost;best=x;}
        }
        return best;
    }
    void move(){
        if(queued>0){dir=queue[0];queue[0]=queue[1];queued--;}
        int head=next(body[0],dir),r=other>0?hunt():-1;
        if(!free(head,length-(head==food?0:1),other)||head==r){note="小心前方";end(false);return;}
        if(other>0&&r<0){note="对手无路可走";score+=350;end(true);return;}
        boolean hit=head==food;
        System.arraycopy(body,0,body,1,length-(hit?0:1));body[0]=head;
        if(hit){length++;ate++;score+=100+ate*10;fx(4);if(ate%5==0)leaves=min(3,leaves+1);}
        if(other>0){
            System.arraycopy(rival,0,rival,1,other);rival[0]=r;
            if(r==food){other++;enemy++;fx(2);}
        }
        if(ate>=GOAL[mode]){
            if(mode==4&&level<3){level++;ate=0;board();msg("下一座果园");return;}
            note="采摘完成";end(true);
        }else if(enemy>=10||(mode==4&&--budget==0)){note=mode==4?"步数耗尽":"对手领先";end(false);}
        else if(hit||r==food)place();
        hud();
    }
    public void step(){
        if(slow>0)slow--;
        if(mode!=4&&--cooldown<=0){move();cooldown=pace();}
    }
    void apple(P p,float x,float y,float s){
        p.at(x,y,s);p.line(0,-7,4,-18,3,INK);
        p.oval(7,-15,6,3,M);p.oval(-4,0,10,13,0xa43140);p.oval(4,0,10,13,0xbe373e);
        p.oval(-4,-2,9,10,mode==4?Y:F);p.oval(4,-2,9,10,mode==4?Y:F);p.oval(-7,-6,3,4,W);p.pop();
    }
    void face(P p,float x,float y,float s,int c,int d){
        p.push(x,y,s,(d-2)*90);
        p.line(9,0,22,0,3,F);p.line(22,0,25,3,2,F);p.line(22,0,25,-3,2,F);
        p.tile(-16,-16,34,30,c,12);
        for(int i=-1;i<=1;i+=2){p.dot(4,i*7,6,W);p.dot(6,i*7,3.5f,INK);}
        p.pop();
    }
    void snake(P p,int[] b,int n,int c,int d){
        for(int j=n-1;j>0;j--){
            int x=43+b[j]%COL*34,y=48+b[j]/COL*34;
            int u=43+b[j-1]%COL*34,v=48+b[j-1]/COL*34;
            if(abs(x-u)+abs(y-v)==34)p.line(x,y,u,v,25,shade(c,.77f));
            p.tile(x-14,y-15,28,27,j%2==0?c:shade(c,.86f),10);
        }
        face(p,43+b[0]%COL*34,48+b[0]/COL*34,1,c,d);
    }
    public void paint(P p){
        p.grad(0x0b252c,0x1d4740);p.box(18,23,764,594,mode==1?B:0x559872,16);
        p.box(23,28,754,584,INK,12);
        for(int i=0;i<SIZE;i++){
            int x=26+i%COL*34,y=31+i/COL*34;
            p.rect(x,y,34,34,(i+i/COL)%2==1?0x1f4b43:0x204f49);
            if(i%11==0)p.oval(x+13,y+9,5,2,0x306356);
            if(wall[i]){p.tile(x+1,y,32,29,0x865235,6);p.dot(x+16,y+14,10,0xb27751);p.dot(x+16,y+14,5,0x8c5a42);}
        }
        apple(p,43+food%COL*34,48+food/COL*34,1+.1f*sinf(t*.13f));
        snake(p,body,length,slow>0?B:G,dir);
        if(other>0){int diff=rival[0]-rival[1];snake(p,rival,other,O,diff==1?R:diff==-1?L:diff>0?D:U);}
        if(slow>0)p.rect(24,621,752*slow/300f,6,B);
    }
    public void cover(P p){
        p.grad(0x123e46,0x4a9966);
        for(int i=0;i<56;i++)p.oval(i*37%750,i*113%510,23,10,0x34795c);
        for(int j=0;j<12;j++)p.bead(65+j*31,342+48*sinf(j*.52f),62,j%2==0?G:0x67bb64);
        face(p,364,207,6,G,R);apple(p,567,169,4);
        p.star(490,79,22,Y);p.star(620,241,16,W);
    }
}
