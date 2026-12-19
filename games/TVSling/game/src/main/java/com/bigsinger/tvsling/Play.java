package com.bigsinger.tvsling;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("弹弓拆堡","风石山谷",O,
              new String[]{"山谷攻城","碎星分裂","雷鸣震爆"},
              new String[]{"在六发内摧毁全部核心","空中分裂击穿双塔","在空中引爆冲击波"});
    }

    static class Piece implements java.io.Serializable {
        private static final long serialVersionUID=1;
        float x,y,w,h,vy,vx;int hp,type;
        Piece(float x,float y,float w,float h,int type,int hp){this.x=x;this.y=y;this.w=w;this.h=h;this.type=type;this.hp=hp;}
    }
    ArrayList<Piece> blocks=new ArrayList<>(),shots=new ArrayList<>();
    float angle=37,speed=14.3f,blastX,blastY;
    int ammo,wait,blast,age;
    boolean spent;
    public void init(){repeat=true;keys="左右角度 · 上下力度";build();}
    void build(){
        ammo=6;shots.clear();blocks.clear();
        int count=level<2&&mode!=1?1:2;
        for(int i=0;i<count;i++){
            int x=count==1?593:504+170*i;
            for(int f=0;f<(level+i)/2+1;f++){
                int base=540-f*98;
                for(int d=-1;d<=1;d+=2){
                    int stone=(level>=3&&f==0&&d==1)?1:0;
                    blocks.add(new Piece(x+49*d,base-40,19,80,stone,stone+1));
                }
                blocks.add(new Piece(x,base-89,136,18,0,1));
                if(f==(level+i)/2||level>=4&&f==0)blocks.add(new Piece(x,base-21,42,42,2,1));
            }
        }
        hud();
    }
    float vx(){return speed*cosf(angle*.0174533f);}
    float vy(){return -speed*sinf(angle*.0174533f);}
    void hud(){
        confirm=shots.isEmpty()?"发射":spent||mode==0?"飞行中":mode==1?"分裂":"震爆";
        status="角度 "+(int)angle+"°  力 "+(int)(speed*5);
        detail="剩余弹丸  "+ammo;
    }
    public void key(int k){
        if(!shots.isEmpty()){
            if(k!=A||spent||mode==0)return;
            Piece s=shots.get(0);spent=true;
            if(mode==1){
                for(int i=-1;i<=1;i+=2){
                    Piece b=new Piece(s.x,s.y,23,23,3,1);b.vx=s.vx;b.vy=s.vy+3*i;shots.add(b);
                }
                fx(1);
            }else{
                for(Piece a:blocks)if(dist(a.x,a.y,s.x,s.y)<107)a.hp=0;
                flash(s.x,s.y,24);shots.clear();
            }
            return;
        }
        if(wait>0)return;
        if(k!=A){angle=clip(angle+DX[k],7,79);speed=clip(speed-DY[k]*.35f,8,19);}
        if(k==A&&ammo>0){
            Piece b=new Piece(116,438,28,28,3,1);b.vx=vx();b.vy=vy();
            shots.add(b);ammo--;age=0;spent=false;fx(9);
        }
        hud();
    }
    public void touch(float x,float y,boolean first){
        if(shots.size()>0){if(first)key(A);return;}
        angle=clip((float)toDegrees(atan2(438-y,x-116)),7,79);
        speed=clip(dist(x,y,116,438)/30,8,19);hud();
    }
    void flash(float u,float v,int n){blastX=u;blastY=v;blast=n;fx(3);}
    void physics(){
        for(Piece b:blocks){
            if(b.hp<=0)continue;
            float old=b.y+b.h/2,top=540;
            for(Piece d:blocks)if(d!=b&&d.hp>0&&abs(b.x-d.x)<(b.w+d.w)/2-1&&d.y-d.h/2>=old-.03f)
                top=min(top,d.y-d.h/2);
            b.vy+=.32f;b.y+=b.vy;
            if(b.y+b.h/2>=top){
                if(b.vy>5.5f&&b.type==2)b.hp=0;
                b.y=top-b.h/2;b.vy=0;
            }
        }
    }
    public void step(){
        if(blast>0)blast--;
        if(wait>0)wait--;
        age++;
        for(int i=shots.size()-1;i>=0;i--){
            Piece b=shots.get(i);b.vy+=.36f;
            for(int s=0;s<3;s++){
                b.x+=b.vx/3;b.y+=b.vy/3;
                if(b.y>526){b.y=526;b.vy=-abs(b.vy)*.54f;b.vx*=.76f;}
                for(Piece d:blocks)if(d.hp>0&&abs(d.x-b.x)<d.w/2+12&&abs(d.y-b.y)<d.h/2+12){
                    if(hypot(b.vx,b.vy)>3.5f){
                        d.hp--;flash(b.x,b.y,10);
                        b.vx*=.81f;b.vy*=.8f;
                    }
                    if(d.hp>0)b.vx=-abs(b.vx);
                }
            }
            if(b.x>819||b.x<0||age>145||abs(b.vx)+abs(b.vy)<1.1f)shots.remove(i);
            wait=45;
        }
        physics();
        int cores=0;
        for(int i=blocks.size()-1;i>=0;i--){
            Piece d=blocks.get(i);
            if(d.hp<=0){score+=d.type==2?500:65;blocks.remove(i);}
            else if(d.type==2)cores++;
        }
        if(cores==0){
            score+=ammo*125;
            if(level==5){note="山谷解放";end(true);}
            else{level++;build();msg("堡垒瓦解  ·  第 "+level+" 座");fx(8);}
        }else if(ammo==0&&shots.isEmpty()&&wait==0){note="弹药用尽";end(false);}
        hud();
    }
    void sky(P p){
        p.grad(0x5261af,0xffbd87);p.dot(536,182,91,0xffdc9e);
        for(int j=0;j<9;j++){
            int x=j*119-100;p.poly(0x7d638b,x-160,540,x,186+j*157%215,x+150,540);
        }
        for(int i=0;i<11;i++)p.oval(i*103-80,496+41*sinf(i),145,84,0x3a4a62);
        p.rect(0,540,800,100,0x522f41);p.rect(0,540,800,13,0x9db963);
        for(int i=0;i<23;i++)p.oval(i*43,563+i*57%77,12,5,0x744753);
    }
    void robot(P p,float x,float y,float s){
        p.at(x,y,s);p.tile(-21,-22,42,38,V,8);p.box(-17,-14,34,20,INK,5);
        p.dot(-8,-4,4,F);p.dot(8,-4,4,F);p.rect(-9,11,18,3,W);p.pop();
    }
    void sling(P p){
        p.line(102,539,102,476,21,0x592735);
        for(int i=0;i<2;i++){p.line(102,480,76+i*59,427,19,0x743832);p.line(100,477,76+i*59,427,8,O);}
        p.line(76,427,135,427,8,INK);p.bead(114,429,18,B);
    }
    public void paint(P p){
        sky(p);sling(p);
        for(Piece d:blocks)if(d.type==2)robot(p,d.x,d.y,1);
        else{
            float x=d.x-d.w/2,y=d.y-d.h/2;
            p.tile(x,y,d.w,d.h-3,d.type==1?SOFT:0xe69952,3);
            p.dot(x+7,y+6,3,INK);p.dot(x+d.w-7,y+d.h-8,3,INK);
        }
        if(shots.isEmpty())for(int i=1;i<81;i+=2){
            float x=116+vx()*i,y=438+vy()*i+.18f*i*(i+1);
            if(y>540)break;
            p.dot(x,y,3,W);
        }
        for(Piece b:shots)p.bead(b.x,b.y,b.w/2,B);
        if(blast>0)for(int i=0;i<14;i++)p.star(blastX+4*(25-blast)*cosf(i*2.4f),blastY+4*(25-blast)*sinf(i*2.4f),blast,Y);
        p.box(24,25,224,46,INK,16);p.text((int)angle+"°     "+(int)(speed*5)+"%     × "+ammo,136,48,22,Y);
    }
    public void cover(P p){
        sky(p);p.tile(419,331,270,63,O,7);robot(p,549,236,4.4f);
        p.at(-165,-800,2.6f);sling(p);p.pop();
        for(int j=0;j<11;j++)p.dot(126+j*29,305-53*j+3*j*j,7,W);
        p.bead(403,81,49,B);
    }
}
