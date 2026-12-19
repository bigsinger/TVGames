package com.bigsinger.tvplane;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("飞机大战","云海中队",B,
              new String[]{"群岛战役","长空巡航","王牌对决"},
              new String[]{"突破三片海域，击落旗舰","无限迎击，保持连杀","挑战三艘重装旗舰"});
    }

    static class Unit implements java.io.Serializable {
        private static final long serialVersionUID=1;
        float x,y,v,w,base;
        int type,hp,age,flash;
        Unit(float x,float y,float v,float w,int type,int hp){
            this.x=base=x;this.y=y;this.v=v;this.w=w;this.type=type;this.hp=hp;
        }
        void move(){x+=v;y+=w;age++;}
    }
    final ArrayList<Unit> enemies=new ArrayList<>(), shots=new ArrayList<>(), sparks=new ArrayList<>();
    float x=400,y=522,targetX,targetY;
    int burst,hp=5,shield,energy=480,power=1,streak,wave,delay=50,bossHp,kills,lastKill;
    boolean boss,drag;
    public void init(){
        keys="方向键驾驶";confirm="脉冲护盾";
        if(mode==2)power=2;
        hud();
    }
    void hud(){
        status="装甲 "+hp+"/5   火力 "+power;
        detail=shield>0?"护盾生效中":energy==480?"护盾已就绪":"充能 "+(energy*100/480)+"%";
    }
    public void key(int k){
        if(k==A){
            if(energy<480)return;
            energy=0;shield=120;fx(8);
            for(int i=shots.size()-1;i>=0;i--)if(shots.get(i).type==1)shots.remove(i);
        }else{
            drag=false;x=clip(x+DX[k]*22,28,772);y=clip(y+DY[k]*22,50,605);
        }
    }
    public void touch(float u,float v,boolean first){
        targetX=clip(u,28,772);targetY=clip(v-48,50,605);drag=true;
    }
    void spawn(){
        boss=mode==2||wave>=(mode==0?4:6);
        if(boss){
            bossHp=40+min(5,level)*16;
            enemies.add(new Unit(400,-70,0,0,3,bossHp));
            msg("警报   /   敌方旗舰接近");fx(8);
        }else{
            int n=5+wave%3;
            for(int i=0;i<n;i++){
                int kind=(wave+i)%5==4?2:wave%2;
                enemies.add(new Unit(118+i*564f/(n-1),-45-abs(i-n/2)*47,0,
                        1.28f+min(6,level)*.14f+kind*.15f,kind,kind==2?4:2));
            }
            wave++;
        }
    }
    void fire(Unit e){
        float a=(float)atan2(y-e.y,x-e.x),v=2.35f+min(6,level)*.19f;
        int count=e.type==3?(e.age%84==0?4:1):e.type==2?1:0;
        if(count==4)a=1.57f;
        for(int i=-count;i<=count;i++){
            float b=a+i*.24f;
            shots.add(new Unit(e.x,e.y+10,cosf(b)*v,sinf(b)*v,1,0));
        }
    }
    void explode(float u,float v,int n){
        for(int i=0;i<n;i++){
            float a=i*2.4f,s=1+rand(46)*.1f;
            sparks.add(new Unit(u,v,s*cosf(a),s*sinf(a),i%3,0));
        }
    }
    void hurt(){
        if(shield>0||result!=0)return;
        streak=0;power=max(1,power-1);shield=106;
        explode(x,y,16);fx(3);if(--hp==0){note="舰队撤离";end(false);}
    }
    void destroy(int i){
        Unit e=enemies.remove(i);
        if(t-lastKill>150)streak=0;
        lastKill=t;kills++;streak++;
        score+=(e.type==3?1500:100)*(1+min(4,streak/4));
        explode(e.x,e.y,e.type==3?49:17);fx(3);
        if(e.type!=3&&kills%3==0)shots.add(new Unit(e.x,e.y,0,2,kills%9==0?3:2,0));
        if(e.type==3){
            if(mode!=1&&level==3){note="群岛上空已安全";end(true);return;}
            hp=min(5,hp+1);level++;wave=0;delay=125;boss=false;
            shots.clear();msg("空域夺回   ·   装甲补给");fx(8);
        }
    }
    public void step(){
        if(energy<480)energy++;
        if(shield>0)shield--;
        if(held>=0){x+=DX[held]*5.4f;y+=DY[held]*5.4f;}
        else if(drag){
            float r=max(1,dist(x,y,targetX,targetY)/8);
            x+=(targetX-x)/r;y+=(targetY-y)/r;
        }
        x=clip(x,28,772);y=clip(y,50,605);
        if(enemies.isEmpty()&&--delay<=0){spawn();delay=32;}
        if(t%10==1){
            for(int i=1-power;i<power;i++){
                shots.add(new Unit(x+i*9,y-30,i*.76f,-10,0,0));
            }
            if(t%30==1)fx(1);
        }
        for(int i=enemies.size()-1;i>=0;i--){
            Unit e=enemies.get(i);e.move();
            if(e.type==3){e.y=min(105,e.y+2);e.x=400+263*sinf(e.age*.014f);}
            else e.x=e.base+68*sinf(e.age*.022f+e.base*.03f);
            if(e.y>676){enemies.remove(i);continue;}
            if(e.y>25&&e.y<510&&e.age%(e.type==3?42:131)==0)fire(e);
            if(dist(x,y,e.x,e.y)<(e.type==3?60:32))hurt();
        }
        for(int i=shots.size()-1;i>=0&&result==0;i--){
            Unit b=shots.get(i);b.move();
            if(b.x<0||b.x>800||b.y<0||b.y>650){shots.remove(i);continue;}
            if(b.type==0){
                for(int j=enemies.size()-1;j>=0;j--){
                    Unit e=enemies.get(j);
                    if(e.y<0||abs(e.x-b.x)>(e.type==3?78:24)||abs(e.y-b.y)>(e.type==3?42:23))continue;
                    shots.remove(i);e.flash=4;
                    if(--e.hp<=0)destroy(j);else fx(2);
                    break;
                }
                if(i>shots.size())break;
            }else if(dist(x,y,b.x,b.y)<(b.type>1?42:shield>0?42:15)){
                shots.remove(i);
                if(b.type==1)hurt();
                else{
                    if(b.type==2)power=min(3,power+1);else hp=min(5,hp+1);
                    score+=50;fx(4);
                }
            }
        }
        for(int i=sparks.size()-1;i>=0;i--){Unit s=sparks.get(i);s.move();if(s.age>=23)sparks.remove(i);}
        for(Unit e:enemies)if(e.flash>0)e.flash--;
        hud();
    }
    void jet(P p,float u,float v,float sc,int c,boolean player,int frame){
        p.push(u,v,sc,player?0:180);
        for(int side=-1;side<=1;side+=2){
            int d=side;
            p.poly(INK,0,-24,51*d,14,53*d,27,11*d,19,6*d,35,0,36);
            p.poly(shade(c,.63f),4*d,-17,48*d,15,49*d,23,4*d,14);
            p.poly(c,5*d,-20,48*d,15,31*d,16,7*d,7);
            p.poly(W,29*d,0,42*d,10,42*d,18,29*d,14);
            p.box(19*d-4,-4,8,29,INK,4);p.box(19*d-3,-5,6,20,c,3);
            p.poly(INK,0,18,23*d,32,23*d,40,0,35);
            p.poly(c,0,20,21*d,32,21*d,36,0,32);
            p.poly(O,3*d,30,13*d,30,8*d,50+frame%6);
            p.poly(W,5*d,30,11*d,30,8*d,45);
        }
        p.poly(INK,0,-49,10,-19,13,23,9,33,-9,33,-13,23,-10,-19);
        p.poly(c,0,-43,8,-18,10,21,6,28,-6,28,-10,21,-8,-18);
        p.poly(W,0,-43,0,15,-7,18,-7,-16);
        p.oval(0,-7,7,14,INK);p.oval(0,-9,5,10,0x1d6f9f);
        p.oval(-2,-12,2,5,0xbaffff);p.rect(-6,22,12,4,Y);p.pop();
    }
    void sea(P p,int frame){
        int climate=(level-1)%3;
        p.grad(climate==0?0x103865:climate==1?0x442f65:0x101639,
                climate==0?0x137ca1:climate==1?0xbb6263:0x1e4967);
        for(int i=0;i<70;i++){
            float u=i*569%810,v=(63*i+frame*1.7f)%660;
            p.rect(u,v,6+i%5*6,2,climate==0?0x3999b6:climate==1?0xe89780:0x2a5578);
        }
        for(int i=0;i<4;i++){
            float u=i%2==0?41:704,v=(i*289+frame*.74f)%1156-220;
            p.at(u,v,.89f+i%2*.4f);
            for(int layer=0;layer<4;layer++)for(int n=0;n<6;n++){
                float a=32*sinf(n*2),b=n*23,r=69+10*cosf(n)-9*layer;
                p.oval(a,b-layer*2,r,r*.82f,layer==0?0x2199ad:layer==1?0x8edbcb:layer==2?0xf7d595:0x216854);
            }
            for(int n=0;n<40;n++){
                float a=48*sinf(n*1.91f),b=n*3-6,r=8+n%9;
                p.dot(a,b,r,0x155443);
                p.dot(a-3,b-5,r*.91f,n%2==1?0x459452:0x328057);
                p.dot(a-6,b-10,r*.42f,0x80ba54);
            }
            p.pop();
        }
    }
    public void paint(P p){
        sea(p,t);
        for(Unit e:enemies){
            int c=e.flash>0?W:e.type==1?V:e.type==2?O:F;
            if(e.type==3){
                jet(p,e.x-68,e.y-18,.67f,O,false,t);jet(p,e.x+68,e.y-18,.67f,O,false,t);
                p.box(149,7,502,16,INK,7);p.box(152,10,496f*e.hp/bossHp,10,F,5);
            }
            jet(p,e.x,e.y,e.type==3?1.74f:e.type==2?.68f:.5f,c,false,t);
        }
        if(shield>0)for(int j=0;j<42;j++){
            float a=.15f*j+t*.045f;p.dot(x+45*cosf(a),y+45*sinf(a),2.8f,M);
        }
        jet(p,x,y,.77f,0x54d8ff,true,t);
        p.dot(x,y,4,Y);
        for(Unit b:shots){
            if(b.type==0){p.box(b.x-4,b.y-12,8,21,0x26dcfb,4);p.box(b.x-2,b.y-12,4,15,W,2);}
            else if(b.type==1){p.dot(b.x,b.y,9,0x861539);p.dot(b.x,b.y,7,F);p.dot(b.x,b.y,4,W);}
            else {p.bead(b.x,b.y,18,b.type==2?Y:M);if(b.type==2)p.star(b.x,b.y,12,INK);else p.text("+",b.x,b.y,26,INK);}
        }
        for(Unit s:sparks)p.dot(s.x,s.y,(23-s.age)*.37f,s.type==0?W:s.type==1?Y:O);
        if(streak>3&&t-lastKill<150)p.text("× "+(1+min(4,streak/4)),x,y-58,22,Y);
        p.box(26,616,145,11,INK,4);p.box(28,618,energy*141/480f,7,M,3);
    }
    public void cover(P p){
        sea(p,21);
        for(int j=0;j<13;j++){
            float u=j*177%720,v=j*109%480;
            p.line(u,v,u-50,v+83,4,0x60c6df);
        }
        jet(p,164,121,1.08f,F,false,0);jet(p,568,84,.82f,O,false,2);
        p.push(364,234,3.95f,23);jet(p,0,0,1,B,true,4);p.pop();
        for(int i=0;i<3;i++){p.line(542+i*18,190+i*10,580+i*18,116+i*10,10,Y);p.line(542+i*18,190+i*10,580+i*18,116+i*10,4,W);}
    }
}
