package com.bigsinger.tvsokoban;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "站到箱子后面推它，每次一只，不能拉。全部箱子到位就过关。\n红叉提示可能卡死，按 OK 连续撤销。手机点附近格子。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("推箱子","北港物流",O,
              new String[]{"重载仓库","精算搬运","冰湖码头","双门车站","每日货单"},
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
        "########### .$   # ####  @$oo##. .     ###     $#####  #   ##        ###########",
        "############ ## #  ##   @  $ ## #   #  ## # .# $ ##     $  ## #  ..  ###########",
        "############@      ## # $    ## #$.$   ##      ..##   #    ##  ##    ###########",
        "###########       ### $# @ $ ##        ###  #    ## .. #.$ ##       ############",
        "############       ###   ##$ ##  $ #   ##  # $$@ ##.  #. ..## #   #  ###########",
        "###########   #    ## .#  #  ## $#  $  ##   ##.  ## ### $$###  .@.   ###########",
        "############ #     ## #   #  ##   @#  ###.$# $   ##. $ $#  ## ..  ## ###########",
        "###########   #  . ##   .$$  ## ## #@$### $   #  ###.   .  ##     #  ###########",
        "########### .      ## .## #  ### .$ #$###  .$ $ ### $. # @ ###  #    ###########",
        "###########   #   ### #  $$  ## #..$  .### $$ #  ## .@.#  ###  # #   ###########",
        "###########    #   ## # . $  ##  . #$$ ## $ #  #.##.$#   # ##@. #   ############",
        "########### #   #  ##.$ $##  ##.$ .#   ##  #. $ ### #  #$  ### @  .  ###########",
        "########### ..     #### #$## ## $ #.$  ##   #   @##   #$.$.##   #  # ###########",
        "############ #    ~## ~~     ## $ ~# $####~~..~  ###$~#   ### @. ~~ ############",
        "########### . ~~#  ##.  $$  ### ~~~~##### #.#    ##   ~~$@ ## #~ #~# ###########",
        "###########  #    ~##~~~  # ###@ $ #~# ## ~  #.~.## $  ~$ .##~   ~   ###########",
        "###########  @  #  ### $ .# ###~..~~ #~###.# $# ~## ~$$~ ~ ##   ~ #~############",
        "########### . .~# ###    $.~###~ ~ # # ###  #   @###~$$$##~##~~.  ~~ ###########",
        "############  #   ###  $  @$ ##~# ~##  ##~ #~$~~ ## ~.$~..###~  .~  ############",
        "###########    @   ###$ $## ###   ~$ #~##.~##~ #.##~~ .~~$~##  . # ~ ###########",
        "########### #    ~~##.$~  #~~## $$~~$  ### ##  $ ## ..~.  ~## ##@.~#############",
        "########### #~  ~ ~##     #~####$~##~$ ###@~~~$~.##  #$ $#.##  ... # ###########",
        "########### ~~~#  @## ~~.$ $.##~#  #$. ##~ ##  $ ##.~$ .# ###~# #  ~############",
        "########### ~.. ~ ####~#~$  ~## # #~ $###.  ~ $$ ##@$.##~ ~##~# # .  ###########",
        "###########~  #~. ###.~  ~~$###~$$#~@. ### ~# $# ##~ $#.  ###~ .   # ###########",
        "########### #      ###o $@o$ ##   #   #### . ### ## .  .$  ##       ############",
        "###########      # ## $   $ ####     $###  @   o ##.     .###   .  o############",
        "########### . #   ####   ..  ##   o# $ ###  o    ## # $$   ## #  @   ###########",
        "############ ## # ###@   #   ##  $ #$..## # $$   ##. #  o  ## # .o   ###########",
        "###########  . # # ##  $$    #### #..o ##  .   ####   $#$# ##o     @ ###########",
        "###########  # ##  ## $  $  ###  .#o # ## #   .  ##. # $$  ## @ o# . ###########",
        "########### . #    ##.  #    ##  .$ .o#### $$ #  ### $o  # ##  #  #@ ###########",
        "########### ..  . ### @#$#$# ##    .$. ## $o $# ### #    ####   o #  ###########",
        "############     @ ## #$  $ .##   ## $.##     #$ ###.# # $o##  # .o. ###########",
        "########### . . #  ###$#$.#  ##  o$$ $ ## #   #  ##    o#  ## .@  .  ###########",
        "###########   #o   ###  ## .###@.#  $  ##  #$.$$ ## . $ #  ##o # . # ###########",
        "###########    .   ### o$ .  ##@$$ #   ##  # #. ### ##$$ . ##o# . #  ###########"
    };
    static final int[] TARGET={3,4,5,6,7,8,9,10,11,4,5,6,7,8,9,10,11,12,4,5,6,7,8,9,10,11,12,
        12,12,13,13,15,15,15,16,18,18,18,18,12,12,13,13,13,16,18,16,16,16,17,18,12,12,13,13,13,15,17,16,18,18,18,18},DIR={-1,-10,1,10};
    // 前 27 个编号保留给升级前的未完成对局。
    int tween,origin,destination,oldPlayer;
    private transient boolean[] canReachGoal;
    int map,player,portal,pushes,steps,face=2;
    boolean[] boxes=new boolean[80];
    ArrayList<int[]> history=new ArrayList<>();
    public void init(){
        keys="方向键移动";confirm="撤销";repeat=true;
        Calendar day=Calendar.getInstance();
        room(27+(mode==4?day.get(Calendar.DAY_OF_YEAR)%36:mode<=1?0:(mode-1)*12));
    }
    void room(int id){
        map=id;canReachGoal=null;portal=steps=pushes=tween=0;history.clear();
        for(int i=0;i<80;i++){
            boxes[i]=at(i)=='$';
            if(at(i)=='@')player=i;
            if(at(i)=='o')portal+=i;
        }
        hud();
    }
    char at(int i){return MAPS[map].charAt(i);}
    boolean clear(int cell){return at(cell)!='#'&&!boxes[cell];}
    // 由目标倒推空场可达格。只检查推箱站位和墙，冰面允许任意位置停下，
    // 传送门也按地板处理。放宽规则后仍无路的格子才会被标为死格。
    private boolean[] reachable(){
        boolean[] possible=new boolean[boxes.length];
        int[] queue=new int[boxes.length];
        int size=0;
        for(int i=0;i<boxes.length;i++)if(at(i)=='.'){
            possible[i]=true;queue[size++]=i;
        }
        for(int j=0;j<size;j++)for(int d:DIR){
            int cell=queue[j]-d;
            if(at(cell)=='#'||possible[cell]||at(cell-d)=='#')continue;
            possible[cell]=true;queue[size++]=cell;
        }
        return possible;
    }
    boolean blocked(int i){return boxes[i]||at(i)=='#';}
    boolean stuck(int i){
        if(at(i)=='.')return false;
        if(canReachGoal==null)canReachGoal=reachable();
        if(!canReachGoal[i])return true;
        // 墙与箱子构成的实心 2×2 里，往里推没有空间，往外推没有站位。
        for(int dx=-1;dx<=1;dx+=2)for(int dy=-10;dy<=10;dy+=20)
            if(blocked(i+dx)&&blocked(i+dy)&&blocked(i+dx+dy))return true;
        return false;
    }
    void hud(){
        int ready=0,count=0;
        for(int i=0;i<80;i++)if(boxes[i]){count++;if(at(i)=='.')ready++;}
        status="就位 "+ready+"/"+count+"   "+steps+" 步";
        detail="推动  "+pushes+" / "+TARGET[map]+(mode==1?" 上限":" 参考");
    }
    public void key(int k){
        if(k==A){
            if(history.isEmpty())return;
            int[] a=history.remove(history.size()-1);
            oldPlayer=player;origin=a[2];destination=a[1];tween=7;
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
        oldPlayer=player;origin=b;destination=to;tween=7;
        history.add(new int[]{player,b,to});player=x;steps++;hud();
        if(b==0)return;
        boolean complete=true;
        for(int i=0;i<80;i++)if(boxes[i]&&at(i)!='.'){
            if(stuck(i)){msg("箱子已卡死  ·  按 OK 撤销");return;}
            complete=false;
        }
        if(!complete)return;
        score+=max(100,1500-steps*3-(pushes-TARGET[map])*50);
        if(level==(map<27?9:12)||mode==4){note="货物全部送达";end(true);}
        else{level++;room(map+1);msg("全部就位   ·   第 "+level+" 间");fx(8);}
    }
    public void touch(float x,float y,boolean first){
        if(!first||x<20||x>=780||y<16||y>=624)return;
        int cell=(int)((y-16)/76)*10+(int)((x-20)/76);
        for(int k=0;k<4;k++)if(cell-player==DIR[k]){key(k);return;}
    }
    public void step(){if(tween>0)tween--;}
    void loader(P p,float x,float y,float scale){
        p.push(x,y,scale,face*90);
        for(int s=-1;s<=1;s+=2){
            p.box(-18,s*20-8,40,16,INK,4);p.rect(-33,s*12-3,20,6,SOFT);
        }
        p.tile(-23,-21,47,39,Y,7);p.box(-15,-15,24,27,INK,5);
        p.box(-12,-11,11,19,B,3);p.rect(14,-12,5,22,O);
        p.dot(-20,-13,4,W);p.dot(-20,13,4,W);p.pop();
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
                p.tile(x-37,y-39,74,71,0x344661,5);p.box(x-33,y-35,65,52,0x425973,5);
                for(int j=-1;j<=1;j++)p.line(x-20,y+j*10-8,x+20,y+j*10-8,4,0x223149);
                for(int j=-1;j<=1;j+=2)p.dot(x+j*27,y+24,3,SOFT);
            }else{
                p.box(x-37,y-37,74,74,i%2==i/10%2?0x182737:0x1b2d43,4);
                if(c=='.'){p.ring(x,y,30,3,Y,0x3e3740);p.star(x,y,20+2*sinf(t*.08f),Y);}
                if(c=='~'){p.tile(x-36,y-37,72,69,B,6);p.line(x-28,y+8,x+12,y-29,4,W);p.line(x,y+21,x+29,y-8,3,W);}
                if(c=='o'){p.ring(x,y,30,6,V,INK);p.star(x,y,17,M);}
            }
        }
        float f=tween/7f;f*=f;
        for(int i=0;i<80;i++)if(boxes[i]){
            float u=i==destination?f:0,x=58+76*(i%10+u*(origin%10-i%10)),y=54+76*(i/10+u*(origin/10-i/10));
            crate(p,x,y,1,at(i)=='.');
            if(stuck(i)){p.dot(x+21,y-20,13,0xad1f34);p.text("×",x+21,y-20,19,W);}
        }
        if(abs(oldPlayer-player)!=1&&abs(oldPlayer-player)!=10)f=0;
        loader(p,58+76*(player%10+f*(oldPlayer%10-player%10)),54+76*(player/10+f*(oldPlayer/10-player/10)),1);
    }
    public void cover(P p){
        p.grad(0x0c1b34,0x315978);
        for(int i=0;i<13;i++)p.line(i*72,32,i*72-52,93,23,O);
        for(int i=0;i<13;i++)p.line(i*72,393,i*72-52,454,23,O);
        loader(p,266,243,4);crate(p,517,243,3.3f,true);
    }
}
