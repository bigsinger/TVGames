package com.bigsinger.tvtetris;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "左右移动，上旋转，下加速，快速双击下直落。\n填满一整行即可消除。给长条保留一条竖井。";}
    @Override public int touchKey(){return U;}
    @Override public String touchLabel(){return "旋转";}
    private static final long serialVersionUID=1;
    public Play(){
        super("俄罗斯方块","暮光之城",V,
              new String[]{"霓虹经典","四十行竞速","两分钟冲刺","地下挖掘","完美拼图","原版与记录"},
              new String[]{"持续消行，冲击最高分","尽快完成四十行","在两分钟内打出连消","清掉底部八行矿层","用指定方块补全七张图","继续原版对局和排行榜"});
    }

    static final int[] TINT={B,Y,V,G,F,0x6387ff,O,0x697590};
    int[] board=new int[200],queue=new int[14],flash=new int[20];
    int size,type,rotation,x,y,lines,cool,combo,placed,targetX,targetRot,comboTime;
    transient int downAt=-100;
    public void init(){
        repeat=true;keys="上旋转 · 双下直落";confirm="暂停";
        fill();spawn();
        if(mode==3)for(int row=12;row<20;row++)for(int c=0;c<10;c++)if(c!=(row/2*3)%10)board[row*10+c]=8;
        if(mode==4)puzzle();
        hud();
    }
    void fill(){
        if(size>7)return;
        for(int i=0;i<7;i++){
            int j=size+rand(i+1);
            queue[size+i]=queue[j];queue[j]=i;
        }
        size+=7;
    }
    void spawn(){
        fill();type=queue[0];size--;System.arraycopy(queue,1,queue,0,size);
        x=3;y=rotation=0;cool=interval();resetInput();
    }
    void puzzle(){
        Arrays.fill(board,0);type=level-1;targetX=level%6;targetRot=(level*3)%4;
        int top=20,bot=0;
        for(int[] q:shape(type,targetRot)){top=min(top,q[1]);bot=max(bot,q[1]);}
        // 上方预置矿层不能挡住须穿过它的方块，只保留可从上方落入的连续行。
        int rows=1;
        for(int row=bot-1;row>=top;row--){
            int below=0,above=0;
            for(int[] cell:shape(type,targetRot)){
                if(cell[1]>row)below|=1<<cell[0];
                if(cell[1]==row)above|=1<<cell[0];
            }
            if((below&~above)!=0)break;
            rows++;
        }
        Arrays.fill(board,(20-rows)*10,200,8);
        for(int[] q:shape(type,targetRot))board[(19-bot+q[1])*10+targetX+q[0]]=0;
        x=3;rotation=y=0;cool=interval();
    }
    int[][] shape(int k,int r){return GameEngine.getBlocks(k,r);}
    int interval(){return (int)ceil((850-min(4,lines/10)*65)*.06);}
    boolean fits(int col,int row,int rot){
        for(int[] q:shape(type,rot)){
            int a=col+q[0],b=row+q[1];
            if(a<0||a>9||b>=20||b<0||board[b*10+a]!=0)return false;
        }
        return true;
    }
    int ghost(){int v=y;while(fits(x,v+1,rotation))v++;return v;}
    public void resetInput(){downAt=-100;}
    public int backWindow(){return 2000;}
    public boolean pauseOnOk(){return true;}
    void hud(){
        status="已消 "+lines+" 行";
        if(mode==1)detail="还差 "+max(0,40-lines)+" 行";
        else if(mode==2)detail="倒计时 "+clock(7259-t);
        else if(mode==3)detail="剩余矿层 "+ore();
        else if(mode==4)detail="图纸 "+level+" / 7";
        else detail="速度 "+min(5,1+lines/10)+" / 5";
    }
    int ore(){
        int rows=0;
        for(int i=0;i<200;i+=10)for(int j=0;j<10;j++)if(board[i+j]==8){rows++;break;}
        return rows;
    }
    public void key(int k){
        if(k!=D)resetInput();
        if(k==U){
            for(int dx:new int[]{0,-1,1,-2,2})if(fits(x+dx,y,rotation+1)){
                x+=dx;rotation=(rotation+1)%4;fx(1);break;
            }
        }else if(k==D){
            if(t-downAt<=25)hard();
            else {downAt=t;drop(true);}
        }else if(k==L||k==R){if(fits(x+DX[k],y,rotation)){x+=DX[k];fx(0);}}
    }
    public void hold(int k){if(k==D)drop(true);else if(k!=U)key(k);}
    public void touch(float a,float b,boolean first){
        if(!first)return;
        if(a>12&&a<220&&b>=435&&b<580)hard();
        else if(a>210&&a<590)key(U);
    }
    int comet,dropX,dropY;
    public String visibleState(){return "placed="+placed+" rotation="+rotation+" col="+x+" row="+y;}
    void hard(){int dest=ghost();comet=min(12,dest-y);dropX=x;dropY=dest;score+=2*(dest-y);y=dest;lock();}
    void drop(boolean manual){
        cool=interval();
        if(fits(x,y+1,rotation)){y++;if(manual)score++;}
        else lock();
    }
    void lock(){
        placed++;
        for(int[] q:shape(type,rotation))board[(y+q[1])*10+x+q[0]]=type+1;
        int cleared=0;
        for(int row=19;row>=0;row--){
            boolean full=true;
            for(int i=0;i<10;i++)if(board[row*10+i]==0)full=false;
            if(full){flash[row]=20;cleared++;}
            else if(cleared>0)System.arraycopy(board,row*10,board,(row+cleared)*10,10);
        }
        Arrays.fill(board,0,cleared*10,0);
        if(cleared>0){
            combo++;comboTime=80;
            score+=new int[]{0,100,300,500,800}[cleared]*(1+lines/10)+(combo-1)*50;
            lines+=cleared;fx(cleared==1?4:cleared==2?5:cleared==3?9:8);
        }else{combo=0;fx(2);}
        if(mode==4){
            if(ore()>0){msg("再试一次   ·   对准缺口");score=(level-1)*500;puzzle();return;}
            score=level*500;
            if(level==7){note="七张图纸完成";end(true);return;}
            level++;puzzle();hud();return;
        }
        level=1+lines/10;hud();
        if(mode==1&&lines>=40){score+=max(0,18000-t);note="用时 "+clock(t);end(true);return;}
        if(mode==3&&ore()==0){note="矿层清空";end(true);return;}
        spawn();if(!fits(x,y,rotation)){note="堆叠到顶";end(false);}
    }
    public void step(){
        if(comet>0)comet--;
        if(mode==2&&t>=7200){note="两分钟完成";end(true);return;}
        if(mode!=4&&--cool<=0)drop(false);
        if(comboTime>0)comboTime--;
        for(int i=0;i<20;i++)if(flash[i]>0)flash[i]--;
        hud();
    }
    void city(P p){
        p.grad(0x130f40,0xa14581);
        for(int i=0;i<90;i++)p.dot(i*157%799,i*63%407,1+i%2,0xad9cdc);
        p.dot(619,218,112,0xffab85);
        for(int j=0;j<8;j++)p.rect(500,215+j*15,233,1+j,0x793b79);
        for(int i=0;i<22;i++){
            int a=i*39,b=303+(i*47)%138;p.rect(a,b,38,640-b,0x2b264e);
            for(int j=0;j<11;j++)if((j+i)%4!=0)p.rect(a+6,b+9+j*18,19,5,0x704989);
        }
        for(int i=0;i<18;i++){
            int a=i*49,b=424+(i*87)%127;p.rect(a,b,48,640-b,0x110f32);
            for(int j=0;j<7;j++)if((j+i)%4!=0)p.rect(a+8,b+11+j*19,11,5,0x965390);
        }
    }
    void cube(P p,float u,float v,float s,int color){
        p.box(u,v,s-1,s-1,shade(color,.6f),4);p.box(u+2,v+1,s-5,s-6,color,3);
        p.rect(u+4,v+3,s-10,3,mix(color,W,.55f));p.rect(u+4,v+7,3,s-17,mix(color,W,.3f));
    }
    void preview(P p,int k,int u,int v,int size){
        for(int[] q:shape(k,0))cube(p,u+size*q[0],v+size*q[1],size,TINT[k]);
    }
    public void paint(P p){
        city(p);
        p.box(233,3,334,634,V,13);p.box(236,6,328,628,INK,11);
        for(int i=0;i<200;i++){
            float u=245+i%10*31,v=10+i/10*31;
            if(board[i]==0)p.box(u,v,30,30,0x15213d,3);
            else cube(p,u,v,31,TINT[board[i]-1]);
        }
        if(comet>0)for(int j=0;j<3;j++){
            float u=clip(260+(dropX+j)*31,251,549),v=clip(10+dropY*31,18,620);
            p.line(u,max(15,v-comet*(8+j*3)),u,v,comet*.38f,mix(0x15213d,M,comet/12f));
        }
        int gy=ghost();
        for(int[] q:shape(type,rotation)){
            int u=245+(x+q[0])*31,v=10+(gy+q[1])*31;
            p.box(u,v,30,30,TINT[type],5);p.box(u+2,v+2,26,26,INK,4);
            cube(p,u,10+(y+q[1])*31,31,TINT[type]);
        }
        for(int i=0;i<20;i++)if(flash[i]>0)p.rect(245,10+i*31,311,flash[i],W);
        p.box(24,69,184,182,INK,18);p.text("消除行数",116,108,22,SOFT);
        p.text(""+lines,116,163,51,Y);p.text("已放置 "+placed,116,219,20,W);
        if(comboTime>0)p.text(combo+" 连消",117,310,30,Y);
        p.box(590,63,185,344,INK,16);
        p.text(mode==4?"图纸目标":"即将落下",682,105,22,W);
        if(mode==4){
            for(int[] q:shape(type,targetRot))cube(p,622+30*q[0],157+30*q[1],30,TINT[type]);
            p.text("填满所有缺口",682,332,21,Y);
        }else{
            preview(p,queue[0],622,143,32);p.rect(610,258,145,2,0x314168);preview(p,queue[1],632,298,26);
        }
        p.tile(26,466,180,70,V,11);p.text("↓↓   直落",116,499,24,INK);
    }
    public void cover(P p){
        city(p);
        for(int i=0;i<10;i++)for(int j=0;j<(i<4?4-i:i>6?i-5:1);j++)cube(p,i*73,411-j*73,73,TINT[(i+j/2)%7]);
        preview(p,2,232,91,82);
    }
}
