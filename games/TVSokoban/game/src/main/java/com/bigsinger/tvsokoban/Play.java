package com.bigsinger.tvsokoban;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("推箱子","松果货运",O,
              new String[]{"林间仓库","精算搬运","冰湖码头","双门车站","每日货单"},
              new String[]{"将所有木箱推到星标上","用最少推动次数过关","让木箱滑过冰面","借助传送门绕到箱后","完成今日抽取的仓库"});
    }

    static final String[] MAPS={
        "###########        ## ##     ##.  #.   ##$#  #$  ## @      ##        ###########",
        "###########        ##       ###.  $ @  ## #  ##  ##  #     ## #   .$ ###########",
        "###########        ###     # ##.$      ##      # ##.@  $   ##   # ##############",
        "###########.    $  ## #    @ ### ##    ##.$      ##     #  ##  #  # ############",
        "###########   @ #  ##$     ####  #    .##. $  # $##  #     ##.  # # ############",
        "###########  @  # .##     .  ##      # ##   .$ $ ## #  #  $## #      ###########",
        "############  #    ##        ##    $   ## #     ###. # @   ### .$. $ ###########",
        "###########..$     ###     #.##   # $  ##   ##  $###     @ ##     #  ###########",
        "###########@.$  # .###  # ## ##. #     ##       $##   # $  ###       ###########",
        "###########  .$~   ###    # ###.~~     ##$   ~ ~~## @ #    ##  #   ~ ###########",
        "###########~ . ~$  ## ~ $ #  ##.~  # ~ ####@~    ##      # ##  ~#    ###########",
        "########### .$ #. ~##~## # ~ ## $ @~ # ##~      ###  ~     ##   # ~  ###########",
        "###########   #    ##.     #### ~#     ##  @$~  ~### ~##~~ ###.  $  ~###########",
        "############.@    ### ~#  #.####    $  ##~ # ~#$ ##  .$ ~~ ##  ~  ~# ###########",
        "########### #~~#   ##        ## ~~ ~#  ##~. #    ##.  ~$ $ ##.$   @# ###########",
        "############~  .$  ##. ~~~   ## ~   ~ ###    # @ ## ### ~$ ##.   $   ###########",
        "###########.~# @  ###~   . ~ ##$  #    ##  # #$ ~##   ~# ~ ##~   .$ ############",
        "###########~~ #~  .## ~  # ~$##.   #   ### #~$  ###@   ~   ##.  $ # ############",
        "###########.   #   ##  $ ##  ## o  .$  ## #      ##o      ###    @   ###########",
        "############.   $  ###  #    ##@   o   ##    #  ### #.$   o##        ###########",
        "############   #   ## #.  o# ##   #  @ ##.    $  ##$    # o##    #   ###########",
        "###########o      o##  $ #   ## #  #   ##@##   # ##  .$    ##.  ##   ###########",
        "############. o #  ##o       ##   ## # ## # .$   ### @$.$  ####      ###########",
        "###########.    . .##  o## $@##      #$##  $#    ##     o ###        ###########",
        "############ #     ##. .  $  ##.  # #  ##  @$   ###$  o    ##o     # ###########",
        "###########    $ ..##  # # #### $#     ##  o# o .## #     $##      @ ###########",
        "########### .$   # ####  @$oo##. .     ###     $#####  #   ##        ###########"
    };
    static final int[] TARGET={3,4,5,6,7,8,9,10,11,4,5,6,7,8,9,10,11,12,4,5,6,7,8,9,10,11,12},DIR={-1,-10,1,10};
    int map,player,portal,pushes,steps,face=2;
    boolean[] boxes=new boolean[80];
    ArrayList<int[]> history=new ArrayList<>();
    public void init(){
        keys="方向键移动";confirm="撤销";repeat=true;
        Calendar day=Calendar.getInstance();
        room(mode==4?day.get(Calendar.DAY_OF_YEAR)%27:mode<=1?0:(mode-1)*9);
    }
    void room(int id){
        map=id;portal=steps=pushes=0;history.clear();
        for(int i=0;i<80;i++){
            boxes[i]=at(i)=='$';
            if(at(i)=='@')player=i;
            if(at(i)=='o')portal+=i;
        }
        hud();
    }
    char at(int i){return MAPS[map].charAt(i);}
    boolean clear(int cell){return at(cell)!='#'&&!boxes[cell];}
    boolean stuck(int i){
        return at(i)!='.'&&(at(i-1)=='#'||at(i+1)=='#')&&(at(i-10)=='#'||at(i+10)=='#');
    }
    void hud(){
        status="步数  "+steps;
        detail="推动  "+pushes+" / "+TARGET[map]+(mode==1?" 上限":" 参考");
    }
    public void key(int k){
        if(k==A){
            if(history.isEmpty())return;
            int[] a=history.remove(history.size()-1);
            player=a[0];steps--;notice=0;
            if(a[1]!=0){boxes[a[2]]=false;boxes[a[1]]=true;pushes--;}
            fx(0);hud();return;
        }
        int d=DIR[k],x=player+d,b=0,to=0;
        face=k;
        if(at(x)=='#')return;
        if(boxes[x]){
            b=x;to=x+d;
            if(!clear(to))return;
            if(mode==1&&pushes>=TARGET[map]){msg("已达推动上限   ·   OK 撤销");return;}
            while(at(to)=='~'&&clear(to+d))to+=d;
            boxes[to]=true;boxes[x]=false;pushes++;fx(at(to)=='.'?4:2);
        }else if(at(x)=='o'){
            x=portal-x;if(!clear(x))return;fx(9);
        }else fx(0);
        history.add(new int[]{player,b,to});player=x;steps++;hud();
        if(b==0)return;
        for(int i=0;i<80;i++)if(boxes[i]&&at(i)!='.')return;
        score+=max(100,1500-steps*3-(pushes-TARGET[map])*50);
        if(level==9||mode==4){note="货物全部送达";end(true);}
        else{level++;room(map+1);msg("全部就位   ·   第 "+level+" 间");fx(8);}
    }
    public void touch(float x,float y,boolean first){
        if(!first||x<20||x>=780||y<16||y>=624)return;
        int cell=(int)((y-16)/76)*10+(int)((x-20)/76);
        for(int k=0;k<4;k++)if(cell-player==DIR[k])key(k);
    }
    void bear(P p,float x,float y,float r){
        p.at(x,y,r);
        for(int d=-1;d<=1;d+=2){
            p.dot(21*d,-19,12,0x61382b);p.dot(21*d,-19,7,0xf39b6c);
            p.oval(14*d,23,10,7,0x493028);
        }
        p.oval(0,8,24,17,0x337190);p.oval(0,-4,29,24,0x703723);
        p.oval(0,-6,27,22,0xd48149);p.oval(0,2,14,10,0xffe5af);
        for(int d=-1;d<=1;d+=2){p.dot(12*d+DX[face]*3,-8,4,INK);p.dot(12*d+DX[face]*3-1,-9,1,W);}
        p.oval(DX[face]*3,0,5,3,INK);p.box(-20,14,40,6,F,3);
        p.pop();
    }
    void crate(P p,float x,float y,float s,boolean ok){
        int c=ok?0x37bd87:0xe18b38;
        p.at(x,y,s);p.tile(-32,-34,64,62,c,5);
        p.rect(-24,-26,48,47,shade(c,.57f));
        p.line(-21,-23,21,18,7,c);p.line(21,-23,-21,18,7,c);
        for(int d=-1;d<=1;d+=2){p.dot(d*27,23,2,INK);p.dot(d*27,-28,2,INK);}
        if(ok)p.star(0,-3,19,Y);
        p.pop();
    }
    public void paint(P p){
        p.grad(0x193831,0x0c2229);
        for(int i=0;i<80;i++){
            int x=i%10*76+58,y=i/10*76+54;
            char c=at(i);
            if(c=='#'){
                p.tile(x-37,y-39,74,71,0x326357,7);p.box(x-33,y-35,65,52,0x477c64,6);
                p.oval(x+15,y-22,9,5,0x78a85e);p.oval(x+4,y-15,6,4,0x6f985b);
            }else{
                p.box(x-37,y-37,74,74,i%2==i/10%2?0xa67d58:0xb98e66,4);
                if(c=='.'){p.dot(x,y,30,0x6a412c);p.star(x,y,23+2*sinf(t*.08f),Y);}
                if(c=='~'){p.tile(x-36,y-37,72,69,B,6);p.line(x-28,y+8,x+12,y-29,4,W);p.line(x,y+21,x+29,y-8,3,W);}
                if(c=='o'){p.ring(x,y,30,6,V,INK);p.star(x,y,17,M);}
                if(boxes[i]){crate(p,x,y,1,c=='.');if(stuck(i)){p.dot(x+21,y-20,13,0xad1f34);p.text("×",x+21,y-20,19,W);}}
                if(i==player)bear(p,x,y,1);
            }
        }
    }
    public void cover(P p){
        p.grad(0x3b7471,0xaed97b);
        for(int i=0;i<11;i++){p.dot(74*i,140+i*117%136,93,0x1e5443);p.dot(74*i,121+i*117%136,79,0x318151);}
        for(int i=0;i<5;i++)p.tile(0,295+45*i,725,43,0xad6a43,4);
        crate(p,596,202,3,false);crate(p,622,342,3,false);
        bear(p,248,233,5.4f);crate(p,482,326,3.4f,true);
        p.star(129,96,25,Y);p.star(424,108,40,W);
    }
}
