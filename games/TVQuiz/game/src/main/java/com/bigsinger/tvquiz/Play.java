package com.bigsinger.tvquiz;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("家庭答题","客厅擂台",Y,
              new String[]{"脑力十题","家庭对决","闪电答题"},
              new String[]{"不限时完成十题","红蓝双方交替，每人五题","每题十二秒，完成十题"});
    }

    int[] options=new int[4],marks=new int[15],wins=new int[2];
    int choice=-1,answer,round,kind,age,offset,n;
    String prompt,clue,why,unit;boolean shown;
    public void init(){keys="按方向选答案";offset=rand(5);question();}
    void question(){
        level=round+1;age=0;choice=-1;shown=false;confirm="锁定";
        int a=rand(9)+3,b=rand(6)+2,c=rand(7)+2;
        kind=(round+offset)%5;unit="";
        switch(kind){
            case 0:
                prompt="数一数，有多少颗五角星？";n=0;clue="";
                for(int i=0;i<15;i++){marks[i]=rand(3);if(marks[i]==0)n++;}
                if(n<1){marks[7]=0;n=1;}
                unit=" 颗";why="只数金色五角星，共 "+n+" 颗";break;
            case 1:
                c=min(c,a*b-1);
                prompt="每个架子有 "+b+" 本书";clue=a+" 个架子，借出 "+c+" 本后还剩几本？";
                n=a*b-c;unit=" 本";why=a+" × "+b+" − "+c+" = "+n;break;
            case 2:
                prompt="按相同的间隔递增";clue=a+"， "+(a+b)+"， "+(a+b*2)+"， "+(a+b*3)+"， ？";
                n=a+4*b;why="每次加 "+b+"，下一项是 "+n;break;
            case 3:
                prompt="看 24 小时制的时钟";a+=8;clue="现在 "+a+" 点，再过 "+c+" 小时是几点？";
                n=(a+c)%24;unit=" 点";why=a+" + "+c+" = "+(a+c)+(a+c>=24?"，过午夜后是 "+n+" 点":" 点");break;
            default:
                prompt="小鹿排队买面包";clue="前面 "+a+" 位，后面 "+b+" 位，全队共几位？";
                n=a+b+1;unit=" 位";why="小鹿也算一位，"+a+" + 1 + "+b+" = "+n;
        }
        answer=rand(4);options[answer]=n;
        int delta=1;
        for(int i=0;i<4;i++)if(i!=answer){
            int v=(delta%2==0||n<(delta+1)/2)?n+delta:n-(delta+1)/2;
            options[i]=kind==3?v%24:v;delta++;
        }
    }
    void submit(){
        shown=true;confirm=round==9?"看成绩":"下一题";
        if(choice==answer){score+=100;wins[mode==1?round%2:0]++;fx(4);}else fx(3);
    }
    public void key(int k){
        if(shown){
            if(k!=A)return;
            if(++round==10){
                note=mode==1?(wins[0]==wins[1]?"平局":wins[0]>wins[1]?"红方胜":"蓝方胜")+"  "+wins[0]+" 比 "+wins[1]:"答对 "+wins[0]+" / 10";
                end(true);
            }else question();
        }else if(k<A){choice=k;fx(0);}
        else if(choice>=0)submit();else msg("请先按方向选择答案");
    }
    public void step(){
        status="第 "+level+" / 10 题";detail=mode==1?"红 "+wins[0]+"  蓝 "+wins[1]:"答对 "+wins[0]+" 题";
        if(!shown&&mode==2&&++age>=720){choice=-1;submit();}
    }
    int x(int i){return 400+DX[i]*246;}int y(int i){return 393+DY[i]*97;}
    public void touch(float u,float v,boolean first){
        if(!first)return;if(shown){key(A);return;}
        for(int i=0;i<4;i++)if(abs(u-x(i))<109&&abs(v-y(i))<42){choice=i;submit();return;}
    }
    public void paint(P p){
        p.grad(0x332050,0x172341);
        int team=mode==1?(round%2==0?F:B):Y;
        p.tile(249,21,302,47,team,15);
        p.text(mode==1?(round%2==0?"红方答题":"蓝方答题"):mode==2?"剩余 "+((720-age+59)/60)+" 秒":"脑力十题",400,44,24,INK);
        p.box(30,90,740,138,0x181b36,18);
        p.text(prompt,400,128,27,SOFT);
        if(kind==0){
            for(int i=0;i<15;i++){
                int x=99+i*43;
                if(marks[i]==0)p.star(x,184,18,Y);else if(marks[i]==1)p.dot(x,184,12,B);else p.box(x-11,173,22,22,V,3);
            }
        }else p.word(clue,400,183,32,W,695,0);
        for(int i=0;i<4;i++){
            int c=shown&&i==answer?M:choice==i?(shown?F:Y):0x45527d;
            p.tile(x(i)-109,y(i)-41,218,78,c,14);
            p.text(new String[]{"←","↑","→","↓"}[i]+"   "+options[i]+unit,x(i),y(i),29,c==0x45527d?W:INK);
        }
        p.text(shown?(choice<0?"超时":choice==answer?"正确":"再想想"):"？",400,393,31,shown?choice==answer?M:F:W);
        p.word(shown?why:"方向选答案，OK 确认",400,580,26,shown?M:SOFT,721,0);
    }
    public void cover(P p){
        p.grad(0x292357,0x683862);
        for(int i=-1;i<=1;i++){
            p.push(360+i*169,230+abs(i)*53,1,i*16);p.tile(-78,-111,156,211,i<0?B:i==0?Y:F,20);
            if(i==0)p.star(0,0,57,0xf57234);else p.ring(0,0,45,12,W,i<0?B:F);
            p.pop();
        }
    }
}
