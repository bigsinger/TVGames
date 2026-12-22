package com.bigsinger.tvbrick;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "左右接球，击中球板边缘可以打出斜线。\n开球前用上下调整角度，按 OK 发球。手机横拖移动球板。\n板下黄三角提示落点，变绿表示对准。多球时先看最近一颗。";}
    @Override public int instrument(){return GLASS;}
    private static final long serialVersionUID=1;
    public Play(){
        super("打砖块","霓虹反应堆",M,
              new String[]{"霓虹阶梯","连锁爆破","多球风暴","精准弹道","核心攻坚"},
              new String[]{"清除五组不同砖阵","用炸弹瓦解装甲砖","三球齐发，守住最后一球","用有限接球次数清场","穿透屏障击破移动核心"});
    }

    static class Ball implements java.io.Serializable {
        private static final long serialVersionUID=1;
        float x,y,v,w;
        Ball(float x,float y,float v,float w){this.x=x;this.y=y;this.v=v;this.w=w;}
    }
    ArrayList<Ball> balls=new ArrayList<>(),loot=new ArrayList<>(),dust=new ArrayList<>();
    int[] bricks=new int[96];
    int remaining,life=3,combo,wide,contacts=12,core=12,cool;
    float bar=400,aim=.26f;
    static final int PARTS=4,LEFT=18,RIGHT=782,HIT_TOP=563,HIT_END=575;
    int widthAt(int frames){return wide>frames?198:138;}
    int width(){return widthAt(0);}
    boolean aligned(float x,int frames){return abs(x-bar)<widthAt(frames)/2+6;}
    float boss(){return 400+253*sinf(t*.021f);}
    float speed(){return min(6.35f,4.52f+level*.31f);}
    public void init(){
        keys="左右移动 · 上下调角";confirm="发球";layout();
    }
    void layout(){
        balls.clear();loot.clear();remaining=0;wide=combo=0;contacts=12;
        for(int i=0;i<96;i++){
            int x=i%12,y=i/12;float dx=abs(x-5.5f),dy=abs(y-3.5f);
            boolean set=level==1?y<5:level==2?dx+dy<5:level==3?x%3!=1||y%3==1:
                    level==4?dx+dy>3&&dx+dy<7:y%3==0||dx<2;
            if(mode==3)set=(x+2*y+level)%4==0&&y<5;
            if(mode==4)set=y>=3&&y<=5&&dx<5;
            bricks[i]=!set?0:mode==1&&i%5==2?4:mode==1?2:mode!=3&&level>=3&&i%6==0?2:1;
            if(set)remaining++;
        }
        hud();
    }
    void hud(){
        status="生命  "+life+"   ×"+(1+combo/5);
        detail=mode==4?"核心装甲  "+core:mode==3?"剩余接球  "+contacts:"剩余砖块  "+remaining;
        confirm=balls.isEmpty()?"发球":"控板反弹";
    }
    void move(float u){
        float r=width()/2f;
        bar=clip(u,r+10,790-r);
    }
    public void key(int k){
        if(k==L||k==R)move(bar+34*DX[k]);
        if(k==U||k==D)aim=clip(aim+DY[k]*.13f,-1.05f,1.05f);
        if(k==A&&balls.isEmpty()){
            for(int i=0;i<(mode==2?3:1);i++){
                float a=i==0?aim:i==1?-.62f:.75f;
                balls.add(new Ball(bar,556,sinf(a),-cosf(a)));
            }
            fx(1);
        }
    }
    public void touch(float x,float y,boolean first){
        if(first&&balls.isEmpty()&&y<465){
            aim=clip((float)atan2(x-bar,556-y),-1.05f,1.05f);
            key(A);return;
        }
        move(x);
    }
    void smash(int i,boolean force){
        int old=bricks[i];
        if(old==0)return;
        if(!force&&old==2){bricks[i]=1;fx(2);return;}
        bricks[i]=0;remaining--;score+=25*(1+combo++/5);fx(old==4?3:5);
        float x=48+i%12*64,y=97+i/12*32;
        for(int j=-3;j<=3;j++)dust.add(new Ball(x,y,j,-rand(5)));
        if(rand(9)==0)loot.add(new Ball(x,y,rand(2),2.5f));
        if(old==4)for(int z=0;z<96;z++)if(abs(z/12-i/12)<2&&abs(z%12-i%12)<2)smash(z,true);
    }
    boolean bounce(Ball b,float x,float y,float w,float h){
        float dx=b.x-clip(b.x,x,x+w),dy=b.y-clip(b.y,y,y+h);
        if(dx*dx+dy*dy>81||dx*b.v+dy*b.w>=0)return false;
        if(abs(dx)>abs(dy)){b.x=dx<0?x-9:x+w+9;b.v=-b.v;}
        else{b.y=dy<0?y-9:y+h+9;b.w=-b.w;}
        return true;
    }
    void travel(Ball b){
        for(int part=0;part<PARTS;part++){
            b.x+=b.v*speed()/PARTS;b.y+=b.w*speed()/PARTS;
            if(b.x<LEFT||b.x>RIGHT){b.x=clip(b.x,LEFT,RIGHT);b.v=-b.v;fx(0);}
            if(b.y<18){b.y=18;b.w=abs(b.w);fx(0);}
            if(b.y>=HIT_TOP&&b.y<HIT_END&&b.w>0&&aligned(b.x,0)){
                float a=clip((b.x-bar)*2/width(),-1,1)*1.14f;
                b.v=sinf(a);b.w=-cosf(a);b.y=562;combo=0;fx(2);
                if(mode==3){
                    if(contacts<=0){note="接球次数已用尽";end(false);return;}
                    if(--contacts==0)msg("最后一次反弹  ·  这球要清场");
                }
            }
            // 闪白只阻止重复扣血。核心与每颗球仍按实际位置发生碰撞。
            if(mode==4&&bounce(b,boss()-79,42,158,54)&&cool==0){
                score+=150;cool=5;fx(3);
                if(--core==0){note="核心已击破";end(true);return;}
            }
            int col=(int)(b.x-16)/64,row=(int)(b.y-84)/32;
            for(int r=max(0,row-1);r<=min(7,row+1);r++)
                for(int c=max(0,col-1);c<=min(11,col+1);c++){
                    int i=r*12+c;
                    if(bricks[i]!=0&&bounce(b,18+c*64,84+r*32,60,26)){smash(i,false);return;}
                }
        }
    }
    public void step(){
        if(wide>0)wide--;if(cool>0)cool--;
        if(held==L||held==R)move(bar+DX[held]*12);
        for(int i=balls.size()-1;i>=0&&result==0;i--){
            Ball b=balls.get(i);travel(b);
            // 同一帧另一颗分裂球落板时，已清空的关卡不能再被判负。
            if(mode!=4&&remaining==0)break;
            if(b.y>655){
                balls.remove(i);
                if(balls.isEmpty()){
                    combo=0;wide=0;loot.clear();fx(3);
                    if(--life==0){note="挡板失守";end(false);}else msg("准备再次发球");
                }
            }
        }
        if(result!=0){hud();return;}
        for(int i=loot.size()-1;i>=0;i--){
            Ball b=loot.get(i);b.y+=b.w;
            if(b.y>642)loot.remove(i);
            else if(b.y>=560&&b.y<602&&abs(b.x-bar)<width()/2+12){
                if(b.v==0){wide=610;move(bar);}
                else if(balls.size()<5)balls.add(new Ball(bar,554,-.5f,-.866f));
                loot.remove(i);score+=65;fx(4);
            }
        }
        for(int i=dust.size()-1;i>=0;i--){
            Ball d=dust.get(i);d.x+=d.v;d.y+=d.w;d.w+=.3f;if(d.w>5)dust.remove(i);
        }
        if(mode!=4&&remaining==0){
            if(level==5){note="五座反应堆已清空";end(true);}
            else{level++;layout();msg("第 "+level+" 关   ·   OK 发球");fx(8);}
        }
        hud();
    }
    float previewX(float distance){
        float x=bar+sinf(aim)*distance;
        // 预览段比场地宽度短，至多遇到一次边墙。
        return x<18?36-x:x>782?1564-x:x;
    }
    static final class Landing {
        final float x;
        final int frames;
        final boolean ready;
        Landing(float x,int frames,boolean ready){this.x=x;this.frames=frames;this.ready=ready;}
    }
    Landing landing(){
        if(balls.isEmpty()||result!=0)return null;
        int floor=mode==4?42+54+9:18;
        for(int i=bricks.length-1;i>=0;i--)if(bricks[i]!=0){floor=84+i/12*32+26+9;break;}
        // 出砖层后只可能撞侧墙。与 travel 一样逐小步截到墙边再折返，不修改实球。
        int first=Integer.MAX_VALUE,frames=0;
        float target=0;
        boolean ready=false;
        float speed=speed();
        for(int i=balls.size()-1;i>=0;i--){
            Ball b=balls.get(i);
            if(b.w<=0||b.y<floor||b.y>=HIT_END)continue;
            float x=b.x,y=b.y,dx=b.v*speed/PARTS,dy=b.w*speed/PARTS;
            // 最斜回球从顶到底不足 300 帧，限制异常存档的预估开销。
            boolean entering=true;
            for(int n=1;n<=300*PARTS;n++){
                x+=dx;y+=dy;
                if(x<LEFT||x>RIGHT){x=clip(x,LEFT,RIGHT);dx=-dx;}
                if(y<HIT_TOP)continue;
                if(y>=HIT_END)break;
                if(entering){
                    if(n>=first)break;
                    first=n;entering=false;
                    frames=(n+PARTS-1)/PARTS;target=x;ready=false;
                }
                // 板边擦球可能稍晚接上，加宽倒计时在碰撞前递减。
                int at=(n+PARTS-1)/PARTS;
                if(aligned(x,at)){frames=at;target=x;ready=true;break;}
            }
        }
        return frames==0?null:new Landing(target,frames,ready);
    }
    @Override public String visibleState(){
        Landing hit=landing();
        return "balls="+balls.size()+" bar="+round(bar)+" landing="+
                (hit==null?"none":round(hit.x)+" eta="+hit.frames+" aligned="+hit.ready);
    }
    void drawLanding(P p){
        Landing hit=landing();
        if(hit==null)return;
        float x=hit.x;
        int color=hit.ready?G:Y;
        p.poly(INK,x,596,x+15,617,x-15,617);
        p.poly(color,x,600,x+10,614,x-10,614);
        p.line(max(12,x-18),621,min(788,x+18),621,4,color);
    }
    void grid(P p){
        p.grad(0x1a123e,0x092842);
        for(int j=-5;j<21;j++)p.line(400+(j-8)*23,366,400+(j-8)*86,650,2,0x233e66);
        for(int j=0;j<10;j++)p.rect(0,366+j*j*3,800,2,0x284472);
        p.dot(400,330,123,0x332456);
        for(int j=0;j<10;j++){
            float y=242+20*j,x=(float)sqrt(123*123-(y-330)*(y-330));
            p.rect(400-x,y,2*x,13-j,0x583367);
        }
    }
    void block(P p,float x,float y,int c,int kind){
        p.tile(x,y,60,24,c,5);
        if(kind==2)p.rect(x+10,y+12,40,6,INK);
        if(kind==4)p.poly(INK,x+32,y+1,x+21,y+14,x+29,y+14,x+26,y+24,x+40,y+9,x+32,y+9);
    }
    void paddle(P p,float x,float y,float w){
        p.tile(x-w/2,y,w,19,B,10);
        p.box(x-w/2+20,y+2,w-40,14,W,6);p.box(x-18,y+4,36,10,0x3e5395,6);
    }
    public void paint(P p){
        grid(p);
        p.rect(4,0,5,617,B);p.rect(791,0,5,617,V);
        if(mode==4){p.tile(boss()-79,42,158,54,cool>0?W:F,16);p.text("◆  "+core,boss(),69,26,INK);}
        for(int i=0;i<96;i++)if(bricks[i]!=0)block(p,18+i%12*64,84+i/12*32,bricks[i]==4?Y:COLORS[(i/12+level)%7],bricks[i]);
        for(Ball b:loot){p.bead(b.x,b.y,17,b.v==0?M:O);p.text(b.v==0?"↔":"+",b.x,b.y,21,INK);}
        for(Ball d:dust)p.rect(d.x,d.y,6,6,Y);
        paddle(p,bar,572,width());
        drawLanding(p);
        if(balls.isEmpty()){
            for(int j=1;j<12;j++)p.dot(previewX(18*j),556-cosf(aim)*18*j,3,B);
            p.bead(bar,556,10,W);
            p.text("上 / 下调角度   ·   OK 发球   ·   轻触场地瞄准发球",400,612,17,W);
        }
        for(Ball b:balls){
            for(int j=5;j>0;j--)p.dot(b.x-b.v*j*6,b.y-b.w*j*6,9-j,mix(M,0x203761,j*.17f));
            p.dot(b.x,b.y,11,M);p.dot(b.x,b.y,8,W);
        }
    }
    public void cover(P p){
        grid(p);p.at(-26,12,2);
        for(int i=0;i<18;i++)if(i!=15)block(p,i%6*65,i/6*33,COLORS[i/6],i==8?4:1);
        paddle(p,168,201,133);p.pop();
        p.line(188,236,305,391,9,M);p.line(305,391,478,173,12,M);p.bead(478,173,32,W);
        for(int j=0;j<9;j++){p.push(477+95*cosf(j),161+73*sinf(j),1,j*40);p.rect(-6,-12,16,30,Y);p.pop();}
    }
}
