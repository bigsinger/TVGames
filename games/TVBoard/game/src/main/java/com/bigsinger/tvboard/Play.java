package com.bigsinger.tvboard;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("棋局雅集","竹影棋社",Y,
              new String[]{"四子连线","黑白棋","五子棋","双人 · 四子","双人 · 黑白棋","双人 · 五子"},
              new String[]{"抢先在任意方向连成四子","夹住对方，终场棋多者胜","横竖斜任意五子相连","轮流落子，率先连四","轮流夹击，争夺四个角","轮流落子，率先连五"});
    }

    int[] board=new int[169],history=new int[170];
    int kind,w,h,turn=1,cursor,last=-1,count,think,winner=-1,review;
    static final int[] VX={1,1,0,-1,-1,-1,0,1},VY={0,1,1,1,0,-1,-1,-1};
    public void init(){
        kind=mode%3;w=kind==0?7:kind==1?8:13;h=kind==0?6:w;
        repeat=true;keys=kind==0?"左右选列":"方向键定位";confirm="落子";
        reset();hud();
    }
    void reset(){
        Arrays.fill(board,0);
        turn=1;last=-1;cursor=w*(h/2)+w/2;
        if(kind==1){board[27]=board[36]=2;board[28]=board[35]=1;cursor=19;}
    }
    int index(int x,int y){return x>=0&&x<w&&y>=0&&y<h?y*w+x:-1;}
    int stepFrom(int i,int k){return index(i%w+VX[k],i/w+VY[k]);}
    int bottom(int x){
        for(int r=h-1;r>=0;r--)if(board[r*w+x]==0)return r*w+x;
        return -1;
    }
    int flips(int i,int p,boolean apply){
        if(i<0||board[i]!=0)return 0;
        int total=0;
        for(int d=0;d<8;d++){
            int a=stepFrom(i,d),n=0;
            while(a>=0&&board[a]==3-p){n++;a=stepFrom(a,d);}
            if(a>=0&&board[a]==p){
                total+=n;if(apply)for(int j=0;j<n;j++){a=stepFrom(a,d+4&7);board[a]=p;}
            }
        }
        return total;
    }
    boolean legal(int i,int p){
        return i>=0&&i<w*h&&board[i]==0&&(kind==0?bottom(i%w)==i:kind!=1||flips(i,p,false)>0);
    }
    int line(int i,int d,int p){
        int n=0;
        for(int a=stepFrom(i,d);a>=0&&board[a]==p;a=stepFrom(a,d))n++;
        return n;
    }
    int weight(int i,int p){
        int v=0;
        for(int d=0;d<4;d++){
            int a=line(i,d,p),b=line(i,d+4,p),n=a+b+1;
            if(n>=(kind==0?4:5))return 100000;
            int ends=0;
            for(int s=-1;s<=1;s+=2){
                int len=(s==1?a:b)+1,q=index(i%w+s*VX[d]*len,i/w+s*VY[d]*len);
                if(q>=0&&board[q]==0)ends++;
            }
            v+=(1<<(n*2))*ends;
        }
        return v;
    }
    int best(int p){
        int pick=-1,value=Integer.MIN_VALUE;
        for(int i=0;i<w*h;i++)if(legal(i,p)){
            int x=i%w,y=i/w,score;
            if(kind==1){
                int dx=min(x,7-x),dy=min(y,7-y);
                score=flips(i,p,false)*4+(dx+dy==0?180:dx<2&&dy<2?-42:dx==0||dy==0?25:0);
            }else{
                score=weight(i,p)*10+weight(i,3-p)*8-abs(x-w/2)-abs(y-h/2);
                if(kind==0&&i>=w&&weight(i-w,3-p)>=100000)score-=5000;
            }
            if(score>value){pick=i;value=score;}
        }
        return pick;
    }
    int stones(int p){int n=0;for(int x:board)if(x==p)n++;return n;}
    void hud(){
        status=winner<0?(turn==1?"先手行棋":mode<3?"电脑思考":"后手行棋"):note;
        detail=winner<0?"先手 "+stones(1)+"  后手 "+stones(2):"复盘 "+review+" / "+count;
    }
    void put(int i,int p){
        if(kind==1)flips(i,p,true);
        board[i]=p;last=i;
    }
    void play(int i){
        if(!legal(i,turn))return;
        put(i,turn);history[count++]=turn*200+i;fx(5);
        if(kind!=1&&weight(i,turn)>=100000)winner=turn;
        turn=3-turn;
        if(winner<0){
            int next=best(turn);
            if(next<0){
                turn=3-turn;next=best(turn);
                if(next<0)winner=0;
                else msg("无合法落点，自动让手");
                if(next<0&&kind==1)winner=stones(1)==stones(2)?0:stones(1)>stones(2)?1:2;
            }
            if(kind==1&&next>=0)cursor=next;
        }
        if(winner>=0){
            score=winner==1?1000+max(0,170-count):winner==0?300:mode>=3?1000:0;
            note=winner==1?"先手获胜":winner==2?"后手获胜":"平局";review=count;
            keys="左右逐手复盘";confirm="查看结算";fx(8);
        }else if(turn==2&&mode<3)think=30;
        hud();
    }
    public void step(){
        if(think>0&&--think==0)play(best(2));
    }
    int target(){return kind==0?bottom(cursor%w):cursor;}
    public void key(int k){
        if(winner>=0){
            if(k==A){end(winner!=2||mode>=3);return;}
            review=max(0,min(count,review+DX[k]));
            reset();
            for(int i=0;i<review;i++)put(history[i]%200,history[i]/200);
            hud();return;
        }
        if(think>0)return;
        if(k==A){play(target());return;}
        int dx=DX[k],dy=DY[k];
        if(kind==1){
            int v=cursor;
            for(int i=0;i<w*h;i++){
                v=(v+w*h+dx+(w+1)*dy)%(w*h);
                if(legal(v,turn)){cursor=v;break;}
            }
        }else cursor=(cursor%w+dx+w)%w+w*((cursor/w+dy+h)%h);
        fx(0);
    }
    int scale(){return kind==0?87:kind==1?70:43;}
    public void touch(float x,float y,boolean first){
        if(!first||think>0)return;
        if(winner>=0){key(x<400?L:R);return;}
        int i=index((int)floor((x-400)/scale()+w*.5),(int)floor((y-324)/scale()+h*.5));
        if(i<0)return;
        if(i==cursor||kind==0&&i%w==cursor%w)key(A);
        else if(kind!=1||legal(i,turn)){cursor=i;fx(0);}
    }
    void stone(P p,float x,float y,float r,int side){
        int c=kind==0?(side==1?F:Y):side==1?0x1b2131:0xf7ead6;
        p.dot(x,y+3,r+1,0x182536);p.dot(x,y,r,c);
        p.oval(x-r*.24f,y-r*.5f,r*.51f,r*.22f,mix(c,0xffffff,.27f));
    }
    public void paint(P p){
        int s=scale(),u=400-s*w/2,v=324-s*h/2;
        p.grad(0x143736,0x091e2a);
        p.tile(u-13,v-14,w*s+26,h*s+28,kind==2?0xe9bc79:kind==1?0x238062:0x2361ae,14);
        for(int i=0;i<w*h;i++){
            int x=u+i%w*s,y=v+i/w*s;
            if(kind==2){
                p.line(x+(i%w==0?s/2:0),y+s/2,x+(i%w==w-1?s/2:s),y+s/2,1.6f,0x85552f);
                p.line(x+s/2,y+(i/w==0?s/2:0),x+s/2,y+(i/w==h-1?s/2:s),1.6f,0x85552f);
            }else if(kind==1)p.box(x+1,y+1,s-2,s-2,0x155741,4);
            else p.dot(x+s/2,y+s/2,s*.44f,INK);
            if(winner<0&&i==target())p.box(x+1,y+1,s-2,s-2,turn==1?0xffb84a:B,5);
            if(board[i]!=0)stone(p,x+s/2,y+s/2,s*.403f,board[i]);
            else if(kind==1&&winner<0&&legal(i,turn))p.text(""+flips(i,turn,false),x+s/2,y+s/2,23,i==cursor?INK:M);
            if(last==i)p.dot(x+s/2,y+s/2,5,kind==0?INK:F);
        }
        if(kind==0&&winner<0)p.text("▼",u+cursor%w*s+s/2,26,31,Y);
        if(winner>=0){p.box(230,9,340,43,INK,14);p.text(note+"   ·   左右复盘",400,30,22,Y);}
    }
    public void cover(P p){
        p.grad(0xf5cd87,0xb87346);
        for(int i=0;i<10;i++){p.line(i*88,0,i*88,480,3,0x995e38);p.line(0,i*88,720,i*88,3,0x995e38);}
        int saved=kind;kind=2;
        for(int i=0;i<4;i++){stone(p,176+i*88,352-i*88,41,1);stone(p,264+i*88,352,41,2);}
        stone(p,264,176,42,2);stone(p,352,264,42,1);p.dot(352,264,9,F);kind=saved;
    }
}
