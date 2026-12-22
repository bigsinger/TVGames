package com.bigsinger.tvslide;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "把数字从左到右、从上到下排好，空格留在右下角。\n按亮起的箭头移动空格，旁边木牌会滑入空格。手机点木牌。\n绿色圆钉表示已经放对。先拼第一行，走错按 OK 撤销。";}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("数字华容道","榉木拼图",O,
              new String[]{"九宫入门","十六宫","大师二十五宫"},
              new String[]{"按顺序排好八枚木牌","完成十五枚木牌的排序","恢复五阶数字方阵"});
    }

    int n,blank,steps,from,to,motion;
    int[] tiles,proof;
    ArrayList<int[]> log=new ArrayList<>();
    public void init(){n=3+mode;repeat=false;keys="箭头移动空格";confirm="撤销";layout();}
    // 反向随机游走可能绕圈。用所有木牌到目标格的距离和作为最少步数的下界。
    int distance(){
        int d=0;
        for(int i=0;i<tiles.length;i++)if(tiles[i]!=0){
            int target=tiles[i]-1;
            d+=abs(i%n-target%n)+abs(i/n-target/n);
        }
        return d;
    }
    int floorSteps(){return n==3&&level==1?3:6+2*(n-3)+4*(level-1);}
    void layout(){
        int best=-1,bestBlank=0;
        int[] bestTiles=null,bestProof=null;
        for(int attempt=0;attempt<32;attempt++){
            shuffle();
            int d=distance();
            if(d>best){best=d;bestTiles=tiles;bestProof=proof;bestBlank=blank;}
            if(best>=floorSteps())break;
        }
        tiles=bestTiles;proof=bestProof;blank=bestBlank;motion=0;hud();
    }
    void shuffle(){
        tiles=new int[n*n];log.clear();steps=motion=0;
        for(int i=0;i<n*n-1;i++)tiles[i]=i+1;
        blank=n*n-1;proof=new int[n==3&&level==1?3:(n-2)*10+level*6];
        int last=-4;
        for(int i=0;i<proof.length;i++){
            int k=-1;
            if(proof.length==3)k=new int[]{L,U,L}[i];
            else{
                int choices=0;
                for(int d=0;d<4;d++)
                    if(can(d)&&last!=(d+2)%4&&rand(++choices)==0)k=d;
            }
            move(k);last=k;proof[proof.length-i-1]=(k+2)%4;
        }

    }
    boolean can(int k){
        int x=blank%n+DX[k],y=blank/n+DY[k];
        return x>=0&&x<n&&y>=0&&y<n;
    }
    void move(int k){
        to=blank;from=blank+DX[k]+n*DY[k];tiles[to]=tiles[from];tiles[from]=0;blank=from;motion=7;
    }
    int correct(){int r=0;for(int i=0;i<n*n;i++)if(tiles[i]==i+1)r++;return r;}
    void hud(){status="归位 "+correct()+" / "+(n*n-1);detail="步数  "+steps;}
    int solved;
    public void restored(){repeat=false;}
    public void key(int k){
        if(solved>0||result!=0)return;
        if(k==A){
            if(log.isEmpty())return;
            move(log.remove(log.size()-1)[0]);steps--;
        }else{
            if(!can(k))return;
            move(k);steps++;log.add(new int[]{(k+2)%4});
        }
        fx(0);hud();
        if(correct()==n*n-1){
            score+=max(100,3000-steps*8);
            if(level==3){motion=0;note="全部木牌归位";end(true);}
            else{solved=65;motion=0;fx(8);msg("顺序正确  ·  下一盘");}
        }
    }
    public void step(){if(motion>0)motion--;if(solved>0&&--solved==0){level++;layout();notice=0;}}
    public void touch(float x,float y,boolean first){
        if(!first||x<27||x>=563||y<52||y>=588)return;
        int tile=(int)((x-27)*n/536)+n*(int)((y-52)*n/536);
        for(int k=0;k<4;k++)if(can(k)&&tile==blank+DX[k]+n*DY[k]){key(k);return;}
    }
    String firstLesson(){
        if(n!=3||level!=1||proof==null||proof.length!=3||solved>0)return "";
        for(int i=0;i<log.size();i++)
            if(i>=proof.length||log.get(i)[0]!=(proof[i]+2)%4)return "OK 可撤销";
        if(log.size()==proof.length)return "";
        int k=proof[log.size()];
        return "试试向"+(k==D?"下":"右")+"移";
    }
    void wood(P p){
        p.grad(0x49293a,0x211c2d);
        for(int i=0;i<26;i++){
            p.line(i*34,0,i*34,640,4,0x291c28);
            p.oval(i*34+16,i*97%600,7,34,0x402433);
        }
    }
    void tile(P p,float x,float y,float s,int v,boolean right){
        p.tile(x,y,s,s-5,0xda8e45,10);
        p.box(x+5,y+5,s-10,s-15,0xffcd80,8);
        p.box(x+9,y+10,s-18,s-24,0xeab46b,6);
        p.text(""+v,x+s*.5f,y+s*.48f,s*.5f,0x52302a);
        p.dot(x+s*.84f,y+s*.15f,s*.055f,right?0x35825a:0xc98c4e);
    }
    public void paint(P p){
        wood(p);p.tile(11,36,568,564,0x955639,16);p.box(21,46,548,548,0x291923,12);
        float s=536f/n;
        for(int i=0;i<n*n;i++){
            float a=i%n,b=i/n;
            if(i==to&&motion>0){a+=(from%n-a)*motion/7;b+=(from/n-b)*motion/7;}
            if(tiles[i]!=0)tile(p,29+a*s,54+b*s,s-4,tiles[i],tiles[i]==i+1);
        }
        if(motion==0&&solved==0)for(int j=0;j<4;j++)if(can(j)){
            float x=27+(blank%n+.5f+.34f*DX[j])*s,y=52+(blank/n+.5f+.34f*DY[j])*s;
            p.dot(x,y,s*.127f,0xffda7f);p.text(new String[]{"←","↑","→","↓"}[j],x,y,s*.19f,INK);
        }
        p.text("目标顺序",691,139,26,Y);
        float r=180f/n;
        for(int i=0;i<n*n;i++){
            float x=601+i%n*r,y=178+i/n*r;
            p.box(x,y,r-3,r-3,tiles[i]==i+1?0x8ee4b4:i==n*n-1?0x211721:0xfbc58d,5);
            if(i<n*n-1)p.text(""+(i+1),x+r*.46f,y+r*.46f,r*.53f,INK);
        }
        p.text("右下角留空",691,389,21,W);
        String hint=firstLesson();
        p.word(hint.isEmpty()?"距离和  "+distance():hint,691,429,22,G,182,0);
        p.text("方向键移空格",691,466,23,Y);
        p.text("点相邻木牌",691,507,21,W);
        p.text("绿点表示归位",691,548,21,M);
    }
    public void cover(P p){
        wood(p);p.push(346,230,1,10);
        for(int i=0;i<6;i++)if(i!=4)tile(p,i%3*179-256,i/3*179-160,166,i+1,i<3);
        p.text("←",4,106,93,Y);p.pop();
    }
}
