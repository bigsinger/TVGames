package com.bigsinger.tvsudoku;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "每行、每列、每个九宫都要填入 1 至 9，不能重复。\n选格按 OK 打开数字盘，选好再按 OK。清空可擦掉自填数字，继续向下选取消则不改动。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("数独","青瓷书屋",B,
              new String[]{"入门","进阶","大师"},
              new String[]{"补齐每一行、列和九宫","从三十六个已知数推理","破解仅有二十九个提示的题"});
    }

    static final String[] PUZZLES={"860001409135920870492670153709000030040897000516030098021700605650200907004506010",
        "607430298103000600089506000010249786024680350760153942490728500000305410000000807",
        "012004000460500091785219006506092000341005829290043650109450002020930400650028013",
        "800090570009700804570008619981673000067000081402019360148967200006352108000081706",
        "054628009079401200006973010085206090002709040910504362093007658000390471041005003",
        "000045000006790400250368010625000174038407026401050830547826390800039745100070260",
        "738056004600410080001307609860295047104030002520740036356129070400563001010004005",
        "400793850073080400052046070530208060004359128100004030047005081000860347601430295",
        "401005020209801500700620108526008000940003652000200004000007035017500000300064001",
        "009080007051070064023906050006007000005000681902018573000401000604800000030720016",
        "407210600001509700006470032150004027600082050020000900810000409900021000360900010",
        "000100094380000600040620038098400003600809000000060019010000046879240301460050907",
        "103007000000800097000240380570004000019025000408190205000370052000502140056000739",
        "200178000450000100700005320000200009597460001802700000008500610045600007106800534",
        "050820036610450080008000507087900401230600805140705300000200700400098000060004050",
        "086050370003800002090001004008000000000106905549270016004027138000010000800649057",
        "000300005632090140009000300000700600001000084903500000890001203045003060020000050",
        "000070060010500072000103000037050098506000310020000000000020030080709041070001025",
        "000078002000005963501000000107000400050390078000000605049010000300000081218003000",
        "827000500903600080000200000590007108700003000000065074600040000250080060070000405",
        "610007800030980506200000437006000000040800003180000700500004900009005060003790000",
        "000100900407000305105009000000000504001000060050687030046008059203090000500064000",
        "039000000608070019200001000006097001300040972000003050000020000405000000010368045",
        "000070103670100090004000000006300000000000009205796018900000400800012970000900836"};
    int[] grid=new int[81];
    int stamp,ink;
    int cursor,pick,filled,edits;
    boolean panel;
    String puzzle;
    static int mask(int[] g,int i){
        int m=1022;
        for(int k=0;k<9;k++){
            int a=i/9*9+k,b=i%9+9*k,c=i/27*27+i%9/3*3+k/3*9+k%3;
            if(a!=i)m&=~(1<<g[a]);if(b!=i)m&=~(1<<g[b]);if(c!=i)m&=~(1<<g[c]);
        }
        return m;
    }
    public void init(){repeat=true;keys="移动或选数字";setup();}
    void setup(){
        puzzle=PUZZLES[mode*8+level-1];cursor=puzzle.indexOf('0');edits=stamp=0;panel=false;
        for(int i=0;i<81;i++)grid[i]=puzzle.charAt(i)-48;hud();
    }
    void hud(){
        filled=0;boolean valid=true;
        for(int i=0;i<81;i++)if(grid[i]!=0){
            filled++;if((mask(grid,i)&(1<<grid[i]))==0)valid=false;
        }
        status="剩余  "+(81-filled)+" 格";detail=valid?"暂无冲突":"检查红色数字";confirm=panel?action():"选数字";
        if(valid&&filled==81){
            score+=max(100,1400-edits*4);
            if(level==8){note="八道题全部解开";end(true);}
            else{level++;setup();msg("进入第 "+level+" 题");fx(8);}
        }
    }
    String action(){return pick==10?"取消":pick==9?"清空":"落笔";}
    void write(){
        panel=false;
        int value=pick==9?0:pick+1;
        if(pick==10||grid[cursor]==value){fx(0);hud();return;}
        ink=cursor;stamp=15;
        grid[cursor]=value;edits++;
        fx(pick!=9&&(mask(grid,cursor)&(1<<(pick+1)))==0?3:5);hud();
    }
    public void key(int k){
        if(panel){
            if(k==A){write();return;}
            if(k==U||k==D){
                if(pick==10)pick=k==U?9:1;
                else if(pick==9)pick=k==U?7:10;
                else{
                    pick+=3*DY[k];
                    if(pick<0||pick>8)pick=9;
                }
            }else if(pick<9)pick=(pick+DX[k]+9)%9;
            confirm=action();
        }else if(k==A){
            if(puzzle.charAt(cursor)!='0'){msg("题面数字不可修改");return;}
            panel=true;pick=max(0,grid[cursor]-1);hud();
        }else cursor=(cursor/9+DY[k]+9)%9*9+(cursor%9+DX[k]+9)%9;
        fx(0);
    }
    public void touch(float x,float y,boolean first){
        if(!first)return;
        if(x>=20&&x<587&&y>=36&&y<603){
            cursor=(int)(y-36)/63*9+(int)(x-20)/63;panel=false;confirm="选数字";key(A);
        }else if(panel&&x>=606&&x<786&&y>=220&&y<520){
            pick=y>=460?10:min(9,(int)(y-220)/60*3+(int)(x-606)/60);write();
        }
    }
    public void step(){if(stamp>0)stamp--;}
    public void paint(P p){
        p.grad(0x122c4b,0x16434a);
        p.box(14,30,579,579,INK,9);
        for(int i=0;i<81;i++){
            int x=20+i%9*63,y=36+i/9*63,n=grid[i];
            boolean same=i/9==cursor/9||i%9==cursor%9||i/27==cursor/27&&i%9/3==cursor%9/3;
            int color=n!=0&&(mask(grid,i)&(1<<n))==0?F:puzzle.charAt(i)=='0'?M:W;
            p.box(x+1,y+1,61,61,i==cursor?Y:n!=0&&n==grid[cursor]?0x345478:same?0x27415e:0x192e48,4);
            if(n!=0)p.text(""+n,x+31,y+31,33+(i==ink?7*sinf(stamp*.20944f):0),i==cursor&&color!=F?INK:color);
        }
        for(int k=1;k<=2;k++){p.rect(20+k*189-2,36,4,567,B);p.rect(20,36+k*189-2,567,4,B);}
        int options=mask(grid,cursor),count=Integer.bitCount(options);
        p.text("第 "+level+" / 8 题",696,105,24,W);
        p.text(puzzle.charAt(cursor)!='0'?"固定数字":count==0?"无可填数字":"候选  "+count+" 个",696,179,21,count==0?F:B);
        for(int j=0;j<11;j++){
            int x=606+(j>=9?0:j%3*60),y=220+(j>=9?j-6:j/3)*60,w=j>=9?174:54;
            boolean on=panel&&pick==j;
            p.tile(x,y,w,50,on?Y:INK,8);
            p.text(j==10?"取消":j==9?"清空":""+(j+1),x+w/2,y+25,23,on?INK:j>=9||(options&(2<<j))!=0?W:0x3a506b);
        }
        p.text(panel&&pick<9&&(options&(2<<pick))==0?"与已有数冲突":"青色为自填",696,558,20,panel&&pick<9&&(options&(2<<pick))==0?F:M);
    }
    public void cover(P p){
        p.grad(0x174674,0x118071);p.push(345,210,1,-10);
        for(int i=0;i<15;i++){
            int x=i%5*135-315,y=i/5*136-176;p.tile(x,y,119,116,i==7?Y:INK,12);
            p.text(i==7?"?":""+(i*4%9+1),x+59,y+57,69,i==7?INK:W);
        }
        p.pop();
    }
}
