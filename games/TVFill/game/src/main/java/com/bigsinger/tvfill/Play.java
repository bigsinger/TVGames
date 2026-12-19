package com.bigsinger.tvfill;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("方块拼盘","拼色工坊",V,
              new String[]{"悠闲拼盘","二十手","彩虹连击"},
              new String[]{"清除二十行或列","二十次放置内尽量得高分","一次同时清除三条线"});
    }

    static final String[] SH={"00","0010","0001","001020","000102","00100111","001001","001011","00102011","00102030","00010212","001020011121021222"};
    int[] board=new int[64],rack=new int[3];
    int pick,x=3,y=3,placed,lines,glow,mask;
    boolean lifting;
    public void init(){repeat=true;deal();hud();}
    void deal(){for(int i=0;i<3;i++)rack[i]=rand(SH.length);pick=0;}
    String shape(){return SH[rack[pick]];}
    int part(String s,int i,int u,int v){
        int col=u+s.charAt(i)-48,row=v+s.charAt(i+1)-48;
        return col>=8||row>=8?-1:row*8+col;
    }
    boolean fits(int piece,int u,int v){
        if(piece<0)return false;
        String s=SH[piece];
        for(int i=0;i<s.length();i+=2){int k=part(s,i,u,v);if(k<0||board[k]>0)return false;}
        return true;
    }
    boolean possible(){
        for(int item:rack)for(int i=0;i<64;i++)if(fits(item,i%8,i/8))return true;
        return false;
    }
    boolean includes(int k){
        if(!lifting)return false;
        String s=shape();for(int i=0;i<s.length();i+=2)if(part(s,i,x,y)==k)return true;return false;
    }
    int complete(){
        int rows=255,cols=255;
        for(int i=0;i<64;i++)if(board[i]==0&&!includes(i)){rows&=~(1<<(i/8));cols&=~(1<<(i%8));}
        return rows|cols<<8;
    }
    boolean flagged(int i,int m){return (m&(1<<(i/8)|256<<(i%8)))!=0;}
    void place(){
        if(!fits(rack[pick],x,y)){fx(2);msg("此处放不下");return;}
        String s=shape();
        for(int i=0;i<s.length();i+=2)board[part(s,i,x,y)]=rack[pick]%7+1;
        placed++;lifting=false;rack[pick]=-1;
        mask=complete();int count=Integer.bitCount(mask);glow=18;
        for(int i=0;i<64;i++)if(flagged(i,mask))board[i]=0;
        score+=s.length()*5+count*count*80;lines+=count;
        fx(count>1?8:count==1?4:5);
        if(rack[0]+rack[1]+rack[2]==-3)deal();else change(1);
        if(mode==0&&lines>=20||mode==1&&placed==20||mode==2&&count>=3){note="完成 "+lines+" 条线";end(true);}
        else if(!possible()){note="拼块无处放置";end(false);}
    }
    void change(int d){do{pick=(pick+3+d)%3;}while(rack[pick]<0);}
    void hud(){status="清除  "+lines+" 条";detail="放置  "+placed+" 块";keys=lifting?"左出边界放回":"方向键选形状";confirm=lifting?"放置":"拿起";}
    public void key(int k){
        if(!lifting){
            if(k==A)lifting=true;else change(k==U||k==L?-1:1);
        }else if(k==A)place();
        else if(k==L&&x==0)lifting=false;
        else{x=max(0,min(7,x+DX[k]));y=max(0,min(7,y+DY[k]));}
        hud();
    }
    public void touch(float u,float v,boolean first){
        if(!first)return;
        if(u>=604&&v>=34&&v<604){int i=(int)(v-34)/190;if(rack[i]>=0){pick=i;lifting=true;hud();}return;}
        if(u<23||v<40||u>=583||v>=600)return;
        int a=(int)(u-23)/70,b=(int)(v-40)/70;
        if(lifting&&x==a&&y==b)key(A);else{x=a;y=b;lifting=true;hud();}
    }
    public void step(){if(glow>0)glow--;}
    void piece(P p,int item,float x,float y,int s){
        String shape=SH[item];int a=0,b=0;
        for(int i=0;i<shape.length();i+=2){a=max(a,shape.charAt(i)-47);b=max(b,shape.charAt(i+1)-47);}
        for(int i=0;i<shape.length();i+=2)p.tile(x-a*s/2+(shape.charAt(i)-48)*s,y-b*s/2+(shape.charAt(i+1)-48)*s,s-3,s-6,COLORS[item%7],6);
    }
    public void paint(P p){
        p.grad(0x241d42,0x371c41);
        p.box(16,32,575,576,INK,12);
        boolean ok=fits(rack[pick],x,y);int lines=ok?complete():0;
        for(int i=0;i<64;i++){
            int u=23+i%8*70,v=40+i/8*70;
            int c=board[i]==0?0x292f50:COLORS[board[i]-1];
            if(includes(i))c=ok?mix(COLORS[rack[pick]%7],W,.45f):F;
            if(flagged(i,lines)||glow>0&&flagged(i,mask))c=W;
            if(board[i]==0&&!includes(i))p.box(u,v,67,67,c,8);else p.tile(u,v,67,63,c,8);
            if(lifting&&i==y*8+x)p.dot(u+34,v+33,7,INK);
        }
        for(int i=0;i<3;i++){
            p.box(607,37+i*190,173,176,i==pick?Y:0x464367,14);
            p.box(612,42+i*190,163,166,INK,12);
            if(rack[i]>=0)piece(p,rack[i],694,125+i*190,36);
            else p.text("✓",694,125+i*190,32,G);
        }
    }
    public void cover(P p){
        p.grad(0x281550,0x392874);piece(p,11,222,226,91);
        piece(p,8,513,177,87);piece(p,3,516,357,86);p.star(403,285,22,W);
    }
}
