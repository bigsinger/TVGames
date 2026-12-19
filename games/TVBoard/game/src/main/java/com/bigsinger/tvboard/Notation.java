package com.bigsinger.tvboard;

import static java.lang.Math.abs;

/** 从走子前的局面生成纵线记谱。红方从右往左数，黑方相反。 */
final class Notation {
    private static final String RED=" 帅仕车相马兵炮",BLACK=" 将士车象马卒炮";
    static String piece(int v){return String.valueOf((v>0?RED:BLACK).charAt(abs(v)));}
    static String digit(boolean red,int n){return String.valueOf((red?"〇一二三四五六七八九":"０１２３４５６７８９").charAt(n));}
    static String move(int[] before,int[] after){
        int from=-1,to=-1;
        for(int i=0;i<90;i++)if(before[i]!=after[i]){
            if(after[i]==0)from=i;else to=i;
        }
        if(from<0||to<0)return "—";
        int v=before[from],col=from%9,dy=to/9-from/9;
        boolean red=v>0;
        String file=digit(red,red?9-col:col+1);
        int same=0,ahead=0;
        for(int i=col;i<90;i+=9)if(before[i]==v){
            same++;
            if(red?i<from:i>from)ahead++;
        }
        String head=piece(v)+file;
        if(same>1&&abs(v)!=Royal.B&&abs(v)!=Royal.Q){
            String prefix=ahead==0?"前":ahead==same-1?"后":same==3?"中":digit(red,ahead+1);
            boolean multi=false;
            if(abs(v)==Royal.P)for(int j=0;j<9;j++)if(j!=col){
                int total=0;
                for(int i=j;i<90;i+=9)if(before[i]==v)total++;
                if(total>1)multi=true;
            }
            head=prefix+(multi?file:piece(v));
        }
        String action=dy==0?"平":(dy<0)==red?"进":"退";
        return head+action+digit(red,col==to%9?abs(dy):red?9-to%9:1+to%9);
    }
}
