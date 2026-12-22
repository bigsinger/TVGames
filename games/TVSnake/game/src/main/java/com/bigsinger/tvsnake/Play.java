package com.bigsinger.tvsnake;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "按方向开始移动，提前转向，吃果实并避开身体。\n对战时给自己留出转弯空间。步数谜题撞墙不走，OK 重试本关。";}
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
    int second=-1,turns,gold=-1,ttl,chain,comboUntil,pop,prize,danger=-1,shield;
    boolean ready;
    static final int[] GOAL={15,20,12,10,1};
    public void init(){
        keys="方向键转弯";confirm=mode==4?"重试本关":"薄荷减速";
        board();
    }
    @Override public void restored(){
        // 旧档没有双果、起步保护和连击计时。
        if(turns==0&&second==0&&gold==0){
            gold=second=danger=-1;
            if(mode==3)second=empty(food);
        }
    }
    void board(){
        notice=0;Arrays.fill(wall,false);length=5;other=mode==3?4:0;dir=R;queued=0;cooldown=20;
        ready=mode!=4;turns=0;second=gold=danger=-1;shield=mode==4?0:1;
        ttl=pop=chain=comboUntil=0;
        for(int i=0;i<length;i++)body[i]=COL*8+6-i;
        for(int i=0;i<other;i++)rival[i]=COL*4+17+i;
        if(mode==2||mode==4){
            for(int y=0;y<ROW;y++){
                if(y>=3&&y<=13)wall[y*COL+9]=true;
                if(y<=8||y>=12)wall[y*COL+15]=true;
                if(y>=4&&y<=11)wall[y*COL+2]=true;
            }
            wall[COL*8+2]=false;
        }
        food=mode==4?(level==1?8*COL+12:level==2?10*COL+19:2*COL+20):mode==2?COL*8+8:COL*8+13;
        if(mode==3){food=COL*8+10;second=COL*4+13;}
        budget=level==1?18:level==2?23:32;
        hud();
    }
    int pace(){return max(8,15-ate/2)+(slow>0?7:0);}
    void hud(){
        status="果实  "+ate+" / "+GOAL[mode];
        detail=mode==4?"剩余 "+budget+" 步":mode==3?"对手  "+enemy+" / 10":"薄荷叶  "+leaves;
        if(mode!=4)confirm=slow>0?"减速中":"减速 × "+leaves;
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
    int distance(int a,int b){return abs(a%COL-b%COL)+abs(a/COL-b/COL);}
    int empty(int except){
        int pick=-1,count=0;
        for(int i=0;i<SIZE;i++){
            if(i==except||i==gold||!free(i,length,other))continue;
            if(mode==2&&i%COL==2&&i/COL==8)continue;
            if(other>0&&(distance(i,body[0])<3||distance(i,rival[0])<3))continue;
            if(rand(++count)==0)pick=i;
        }
        return pick;
    }
    // 防撞拦下的是下一步。实际颈部仍在上一步的位置，不能把撞墙的方向当作蛇身方向。
    int escapeMask(){
        int mask=0;
        for(int k=0;k<4;k++){
            int cell=next(body[0],k);
            if(free(cell,length-1,other))mask|=1<<k;
        }
        return mask;
    }
    public void key(int k){
        if(ready&&danger>=0){
            if(k==A)return;
            int mask=escapeMask();
            if(mask!=0&&(mask&(1<<k))==0){fx(2);return;}
            dir=k;queued=0;ready=false;danger=-1;
            return;
        }
        if(ready){
            if(k!=A&&(k+2)%4==dir)return;
            ready=false;if(k==A)return;
        }
        if(k==A){
            if(mode==4)board();
            else if(leaves>0&&slow==0){leaves--;slow=300;fx(8);hud();}
            return;
        }
        int current=queued==0?dir:queue[queued-1];
        if((k+2)%4==current)return;
        if(mode==4){
            int cell=next(body[0],k);
            if(!free(cell,length-(cell==food?0:1),0)){
                msg(escapeMask()==0?"无路可走  ·  OK 重试本关":
                        cell<0?"已到边界  ·  换个方向":wall[cell]?"前方是栅栏  ·  换个方向":"蛇身挡路  ·  换个方向");
                fx(2);return;
            }
            notice=0;dir=k;move();
            if(result==0&&turns>0&&minimumSteps()>budget)msg("剩余步数不足  ·  OK 重试本关");
            return;
        }
        if(k!=current&&queued<2)queue[queued++]=k;
    }
    public void touch(float x,float y,boolean first){
        if(!first)return;
        float u=x-(43+body[0]%COL*34),v=y-(48+body[0]/COL*34);
        key(abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    // 只在谜题走完一步时求静态最短路。忽略会移动的身体，保证提示步数不足时确实无解。
    int minimumSteps(){
        int[] cells=new int[SIZE],cost=new int[SIZE];
        Arrays.fill(cost,-1);cells[0]=body[0];cost[body[0]]=0;
        int end=1;
        for(int i=0;i<end;i++){
            int cur=cells[i];
            if(cur==food)return cost[cur];
            for(int k=0;k<4;k++){
                int z=next(cur,k);
                if(z<0||wall[z]||cost[z]>=0)continue;
                cost[z]=cost[cur]+1;cells[end++]=z;
            }
        }
        return SIZE;
    }
    @Override public String visibleState(){
        return "head="+body[0]%COL+","+body[0]/COL+" turns="+turns+" ready="+ready;
    }
    int hunt(int playerNext){
        int best=-1,bestValue=Integer.MIN_VALUE;
        int[] q=new int[SIZE],dist=new int[SIZE];
        for(int k=0;k<4;k++){
            int start=next(rival[0],k);
            if(!free(start,length,other-1))continue;
            Arrays.fill(dist,-1);q[0]=start;dist[start]=0;
            int count=1,goal=999;
            for(int i=0;i<count;i++){
                int cell=q[i];
                if(cell==food||cell==second)goal=min(goal,dist[cell]);
                for(int j=0;j<4;j++){
                    int z=next(cell,j);
                    if(z==playerNext||!free(z,length,other)||dist[z]>=0)continue;
                    q[count++]=z;dist[z]=dist[cell]+1;
                }
            }
            int value=min(28,count)-min(48,goal)*7;
            if(count<other+1)value-=500;
            if(start==playerNext)value-=900;
            if(turns<=10&&start/COL>=7)value-=200;
            if(value>bestValue){bestValue=value;best=start;}
        }
        return best;
    }
    void move(){
        if(queued>0){dir=queue[0];queue[0]=queue[1];queued--;}
        int head=next(body[0],dir);
        boolean rivalMoves=other>0&&(turns%4!=0||enemy>=8);
        int r=rivalMoves?hunt(head):other>0?rival[0]:-1;
        boolean hit=head>=0&&(head==food||head==second);
        if(!free(head,length-(hit?0:1),other)||head==r){
            if(shield>0){
                shield--;ready=true;danger=dir;queued=0;cooldown=15;fx(2);return;
            }
            note=head<0?"碰到边界":wall[head]?"撞上栅栏":head==r?"两蛇迎面相撞":"碰到蛇身";
            end(false);return;
        }
        danger=-1;turns++;
        if(other>0&&r<0){note="对手无路可走";score+=350;end(true);return;}
        System.arraycopy(body,0,body,1,length-(hit?0:1));body[0]=head;
        if(hit){
            length++;ate++;chain=t<comboUntil?min(5,chain+1):1;comboUntil=t+260;
            score+=(100+ate*10)*chain;fx(chain>1?8:4);
            if(ate%5==0)leaves=min(3,leaves+1);
            pop=26;prize=head;
        }
        if(rivalMoves){
            boolean got=r==food||r==second;
            System.arraycopy(rival,0,rival,1,other-(got?0:1));rival[0]=r;
            if(got){other++;enemy++;if(!hit)fx(2);}
        }
        if(gold>=0&&head==gold){
            score+=500;leaves=min(3,leaves+1);shield=1;gold=-1;ttl=0;fx(8);msg("金果  +500  ·  恢复防撞");
        }else if(gold>=0&&r==gold)gold=-1;
        if(mode!=4){
            if(head==food||r==food)food=empty(second);
            if(second>=0&&(head==second||r==second))second=empty(food);
            if(food<0){note="果园已满";end(true);return;}
            if(hit&&ate%3==0&&gold<0){
                gold=empty(food);if(gold==second)gold=-1;ttl=360;
            }
        }
        if(ate>=GOAL[mode]){
            if(mode==4&&level<3){level++;ate=0;board();msg("下一座果园");return;}
            note="采摘完成";end(true);
        }else if(enemy>=10||(mode==4&&--budget==0)){note=mode==4?"步数耗尽":"对手领先";end(false);}
        hud();
    }
    public void step(){
        if(ready)return;
        if(ttl>0&&--ttl==0)gold=-1;
        if(pop>0)pop--;
        if(slow>0&&--slow==0)hud();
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
    float offset(int[] b,int n,int j,boolean horizontal){
        if(mode==4||ready||j+1>=n||distance(b[j],b[j+1])!=1)return 0;
        float u=clip(1-(pace()-cooldown)/6f,0,1);
        int delta=horizontal?b[j+1]%COL-b[j]%COL:b[j+1]/COL-b[j]/COL;
        return 34*delta*u*u*(3-2*u);
    }
    void snake(P p,int[] b,int n,int c,int d){
        for(int j=n-1;j>0;j--){
            float x=43+b[j]%COL*34+offset(b,n,j,true),y=48+b[j]/COL*34+offset(b,n,j,false);
            float u=43+b[j-1]%COL*34+offset(b,n,j-1,true),v=48+b[j-1]/COL*34+offset(b,n,j-1,false);
            if(abs(x-u)+abs(y-v)<=69)p.line(x,y,u,v,25,shade(c,.77f));
            p.tile(x-14,y-15,28,27,j%2==0?c:shade(c,.86f),10);
        }
        float x=43+b[0]%COL*34+offset(b,n,0,true),y=48+b[0]/COL*34+offset(b,n,0,false);
        if(b==body&&shield>0)p.ring(x,y,22,2,B,0x194237);
        face(p,x,y,1,c,d);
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
        if(second>=0)apple(p,43+second%COL*34,48+second/COL*34,1+.1f*cosf(t*.13f));
        if(gold>=0){
            int x=43+gold%COL*34,y=48+gold/COL*34;
            p.star(x,y,17+sinf(t*.14f)*4,Y);p.dot(x,y,5,W);
            p.rect(x-15,y+17,30*ttl/360f,3,Y);
        }
        if(pop>0)for(int i=0;i<8;i++){
            float d=2*(26-pop);p.dot(43+prize%COL*34+d*cosf(i*.785f),48+prize/COL*34+d*sinf(i*.785f),pop*.2f,Y);
        }
        snake(p,body,length,slow>0?B:G,dir);
        if(other>0){int diff=rival[0]-rival[1];snake(p,rival,other,O,diff==1?R:diff==-1?L:diff>0?D:U);}
        if(slow>0)p.rect(24,621,752*slow/300f,6,B);
        if(ready){
            int y=body[0]/COL>=12?114:556;
            int mask=danger>=0?escapeMask():0;
            if(danger>=0)for(int k=0;k<4;k++)if((mask&(1<<k))!=0){
                int cell=next(body[0],k);
                p.push(43+cell%COL*34,48+cell/COL*34,1,(k-2)*90);
                p.line(-4,-7,4,0,4,W);p.line(-4,7,4,0,4,W);p.pop();
            }
            p.box(166,y-28,468,58,INK,15);
            p.text(danger<0?"方向键出发  ·  蓝圈可防撞一次":
                    mask!=0?"护盾拦截  ·  沿白箭头继续":"无路可走  ·  方向键结算",400,y,23,danger>=0?Y:W);
        }else if(chain>=2&&comboUntil>t)p.text("连吃 × "+chain,400,16,19,Y);
    }
    public void cover(P p){
        p.grad(0x123e46,0x4a9966);
        for(int i=0;i<56;i++)p.oval(i*37%750,i*113%510,23,10,0x34795c);
        for(int j=0;j<12;j++)p.bead(65+j*31,342+48*sinf(j*.52f),62,j%2==0?G:0x67bb64);
        face(p,364,207,6,G,R);apple(p,567,169,4);
        p.star(490,79,22,Y);p.star(620,241,16,W);
    }
}
