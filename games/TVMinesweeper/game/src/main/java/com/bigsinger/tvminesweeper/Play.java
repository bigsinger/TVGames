package com.bigsinger.tvminesweeper;

import com.bigsinger.arcade.*;
import com.bigsinger.tvminesweeper.game.GameEngine;
import com.bigsinger.tvminesweeper.game.Cell;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){
        return "数字是周围八格中地雷的数量。确定有雷就插旗。\n快速按两次 OK 翻开安全格。手机可直接点方格。"
                +(mode==4?"\n核对旗数后双击数字，可一次展开周围的安全格。":"");
    }
    @Override public boolean sideNotice(){return true;}
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("扫雷","极地勘探",M,
              new String[]{"冰原排雷","精准标雷","每日勘探","推理训练","九十秒营救","原版与记录"},
              new String[]{"五档难度，翻开全部安全格","标出全部地雷后提交","从固定中心出发破解今日题","根据已知数字寻找必然格","在九十秒内翻开五十格","继续原版对局和通关榜"});
    }

    static final String[] NAMES={"初级","中级","高级","困难","挑战"};
    static final int[] NUM={0,B,M,F,V,O,Y,W,G};
    int x,y,difficulty,seed,elapsed,day,submit,opened;
    transient int pending;
    boolean choosing;
    // 老档缺少此字段时为 false，连尚未首翻的旧局也保留原随机序列。
    boolean limitedRescueOpening;
    transient GameEngine mine;
    String saved;
    public void init(){
        repeat=true;keys="单击插旗 · 双击翻开";confirm="插旗 / 翻开";
        Calendar c=Calendar.getInstance();day=c.get(Calendar.YEAR)*1000+c.get(Calendar.DAY_OF_YEAR);
        seed=mode==2?day:rand(2000000000);
        limitedRescueOpening=mode==4;
        difficulty=mode==2?1:0;choosing=mode==0;setup();
    }
    void setup(){
        mine=new GameEngine(GameEngine.Difficulty.values()[difficulty],new Random(seed));
        x=mine.getCols()/2;y=mine.getRows()/2;
        if(mode==2||mode==3||mode==1)mine.openCell(y,x);
        opened=mine.getOpenedCount();
        saved=mine.serialize();level=difficulty+1;hud();
    }
    void restore(){
        if(mine!=null)return;
        mine=GameEngine.restore(saved);
        if(mine==null)throw new IllegalStateException();
        if(mine.getState()==GameEngine.State.READY){
            GameEngine flags=mine;
            mine=new GameEngine(flags.getDifficulty(),new Random(seed));
            for(int j=0;j<mine.getRows();j++)for(int i=0;i<mine.getCols();i++)
                if(flags.getCell(j,i).isFlagged())mine.toggleFlag(j,i);
        }
    }
    @Override public void restored(){restore();opened=mine.getOpenedCount();hud();}
    public void resetInput(){pending=0;}
    void hud(){
        if(choosing){status="选择难度";detail=NAMES[difficulty];confirm="确认难度";return;}
        status=mode==4?"营救 "+min(GameEngine.RESCUE_GOAL,opened)+" / "+GameEngine.RESCUE_GOAL:"余雷 "+(mine.getMineCount()-mine.getFlagCount());
        detail=mode==4?"倒计时 "+clock(5459-elapsed):"已翻开 "+mine.getOpenedCount();
        confirm=submit==1?"确认提交":"插旗 / 翻开";
    }
    void act(boolean open){
        Cell target=mine.getCell(y,x);
        if(open){
            if(target.isFlagged()){msg("先单击取消旗帜，再双击翻开");return;}
            if(target.isOpened()){
                int flags=around(y,x,true),number=target.getAdjacentMines();
                if(number==0||around(y,x,false)==0){msg("周围没有可展开的格子");return;}
                if(flags!=number){msg("周围有 "+flags+" 面旗，需 "+number+" 面才能展开");return;}
                mine.chord(y,x);
            }else if(limitedRescueOpening)mine.openRescueCell(y,x);
            else mine.openCell(y,x);
        }else if(!mine.toggleFlag(y,x)){
            if(mode==1&&mine.getFlagCount()==mine.getMineCount()){
                submit=1;msg("OK 提交标记   ·   移动可取消");hud();
            }else msg(target.isOpened()?"双击数字可展开周围格子":"旗帜已用完，先取消一面旗");
            return;
        }
        notice=0;
        // 插旗用短敲击，撤旗用轻点音，翻开仍沿用原来的低音。
        if(open)fx(mine.getOpenedCount()>opened?5:0);
        else fx(target.isFlagged()?2:0);
        opened=mine.getOpenedCount();score=opened*(difficulty+1)*10;
        saved=mine.serialize();hud();
        if(mine.getState()==GameEngine.State.LOST){note="触发地雷";end(false);}
        else if(mine.getState()==GameEngine.State.WON||mode==4&&opened>=GameEngine.RESCUE_GOAL){
            note="安全区域已确认";score+=max(50,1000-elapsed/60);end(true);
        }else if(mode==1&&mine.getFlagCount()==mine.getMineCount()){
            submit=1;msg("OK 提交标记   ·   移动可取消");hud();
        }
    }
    void checkFlags(){
        for(int j=0;j<mine.getRows();j++)for(int i=0;i<mine.getCols();i++){
            Cell c=mine.getCell(j,i);
            if(c.isMine()!=c.isFlagged()){submit=0;msg("标记有误，请重新推理");hud();return;}
        }
        score+=1500;note="标记全部正确";end(true);
    }
    // 只使用公开格子。旗帜是玩家的假设，互相冲突时不能先返回“安全”。
    int around(int row,int col,boolean flags){
        int n=0;
        for(int j=row-1;j<=row+1;j++)for(int i=col-1;i<=col+1;i++){
            Cell c=mine.getCell(j,i);
            if(c!=null&&!c.isOpened()&&c.isFlagged()==flags)n++;
        }
        return n;
    }
    String hint(){
        Cell here=mine.getCell(y,x);
        if(here.isOpened()){
            int n=here.getAdjacentMines(),f=around(y,x,true);
            if(f>n)return "周围旗帜过多";
            if(around(y,x,false)==0)return "周围已标完";
            return n==f?"核对旗后双击展开":"数字 "+n+" · 已标 "+f;
        }
        if(here.isFlagged())return "单击可撤旗";
        int proof=0;
        for(int j=max(0,y-1);j<=min(mine.getRows()-1,y+1);j++)for(int i=max(0,x-1);i<=min(mine.getCols()-1,x+1);i++){
            Cell c=mine.getCell(j,i);if(!c.isOpened())continue;
            int left=c.getAdjacentMines()-around(j,i,true),hidden=around(j,i,false);
            if(left<0||left>hidden)return "标记矛盾，请查旗";
            if(left==0)proof|=1;
            if(left==hidden)proof|=2;
        }
        if(proof==3)return "标记矛盾，请查旗";
        if(proof==1)return "旗对则此格安全";
        if(proof==2)return "旗对则此格有雷";
        return "观察相邻数字";
    }
    public String visibleState(){
        return "cursor="+x+","+y+" opened="+opened+
                (mine==null?"":" flags="+mine.getFlagCount()+" mines="+mine.getMineCount());
    }
    public void key(int k){
        restore();
        if(choosing){
            if(k==A){choosing=false;t=0;}else difficulty=(difficulty+(k==L||k==U?4:1))%5;
            setup();fx(0);return;
        }
        if(k==A){
            if(submit==1){checkFlags();return;}
            if(pending>0){pending=0;act(true);}
            else pending=22;
        }else{
            if(pending>0)msg("已取消插旗");
            pending=submit=0;
            x=max(0,min(mine.getCols()-1,x+DX[k]));y=max(0,min(mine.getRows()-1,y+DY[k]));hud();
        }
    }
    public void step(){
        restore();if(choosing)return;
        if(pending>0&&--pending==0)act(false);
        if(mine.getState()!=GameEngine.State.READY||mode==4)elapsed++;
        if(mode==4&&elapsed>=5400){note="救援时限已到";end(false);}
        hud();
    }
    int sz(){return min(586/mine.getCols(),578/mine.getRows());}
    int left(){return 498-sz()*mine.getCols()/2;}
    int top(){return 328-sz()*mine.getRows()/2;}
    public void touch(float u,float v,boolean first){
        restore();if(!first)return;
        if(choosing){
            if(u>=190&&u<610&&v>=133&&v<533&&(v-133)%80<65){difficulty=(int)(v-133)/80;key(A);}
            return;
        }
        if(u<left()||v<top())return;
        int i=(int)(u-left())/sz(),j=(int)(v-top())/sz();
        if(i>=mine.getCols()||j>=mine.getRows())return;
        if(i!=x||j!=y){pending=submit=0;x=i;y=j;hud();}
        key(A);
    }
    void bomb(P p,float x,float y,float r){
        for(int k=0;k<8;k++)p.line(x,y,x+r*cosf(k*.7854f),y+r*sinf(k*.7854f),r*.16f,INK);
        p.bead(x,y,r*.78f,0x405273);p.dot(x,y,r*.31f,F);
    }
    void cell(P p,int row,int col,float u,float v,float size){
        Cell c=mine.getCell(row,col);if(c==null)return;
        float r=size/2;boolean on=row==y&&col==x;
        if(c.isOpened()){
            p.box(u+1,v+1,size-2,size-2,0x1a2e48,3);
            if(c.getAdjacentMines()>0)p.text(""+c.getAdjacentMines(),u+r,v+r,size*.63f,NUM[c.getAdjacentMines()]);
        }else p.tile(u+1,v+1,size-2,size-6,0x3f82ac,4);
        if(c.isFlagged()){
            p.rect(u+r*.65f,v+r*.34f,size*.08f,size*.65f,INK);
            p.poly(F,u+r*.74f,v+r*.27f,u+r*1.72f,v+r*.64f,u+r*.74f,v+r);
        }
        if(result<0&&c.isMine())bomb(p,u+r,v+r,r*.84f);
        if(on){
            int z=pending>0?M:Y;
            p.rect(u,v,size,3,z);p.rect(u,v+size-3,size,3,z);p.rect(u,v,3,size,z);p.rect(u+size-3,v,3,size,z);
        }
    }
    public void paint(P p){
        restore();
        p.grad(0x1e4a6a,0x0a172c);
        if(choosing){
            p.text("选择勘探区域",400,72,34,W);
            for(int i=0;i<5;i++){
                GameEngine.Difficulty d=GameEngine.Difficulty.values()[i];
                p.tile(190,133+i*80,420,65,i==difficulty?M:0x102c48,11);
                p.text(NAMES[i]+"   "+d.cols+" × "+d.rows+"    "+d.minMines+"–"+d.maxMines+" 雷",400,165+i*80,24,i==difficulty?INK:W);
            }
            p.text("首次翻开的格子和周围八格安全",400,581,20,SOFT);return;
        }
        int s=sz();
        p.box(12,78,176,478,INK,14);
        p.text(NAMES[difficulty],100,122,24,W);p.text((y+1)+" 行 "+(x+1)+" 列",100,175,19,M);
        for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++)cell(p,y+j,x+i,74+52*i,266+52*j,52);
        p.text("局部放大",100,400,18,SOFT);
        p.word(mode==3?hint():mode==4?"余雷 "+(mine.getMineCount()-mine.getFlagCount()):mode==2?"每日 "+day:mode==1?"旗齐后确认":"双击展开",100,472,20,Y,157,0);
        p.word("用时 "+clock(elapsed),100,517,19,W,157,0);
        for(int j=0;j<mine.getRows();j++)for(int i=0;i<mine.getCols();i++)cell(p,j,i,left()+i*s,top()+j*s,s);
    }
    public void cover(P p){
        p.grad(0x2778ac,0xc5fff1);
        for(int i=0;i<6;i++){int a=155*i-101;p.poly(0x348494,a-160,420,a,84+i%3*63,a+174,420);p.poly(W,a-46,179+i%3*63,a,84+i%3*63,a+52,179+i%3*63,a+4,153+i%3*63);}
        for(int i=0;i<8;i++)p.tile(i*92,375,89,90,0x3679ae,7);
        bomb(p,313,235,185);p.rect(485,99,18,298,INK);p.poly(F,501,99,666,158,501,241);
    }
}
