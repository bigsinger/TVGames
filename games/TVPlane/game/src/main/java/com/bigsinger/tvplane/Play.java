package com.bigsinger.tvplane;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "默认持续开火，方向键轻按微调，长按移动。\n敌弹密集时按 OK 清弹并短暂护盾。手机拖动飞机。";}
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
        if(hp==0){
            detail="装甲耗尽";
            confirm="已撤离";
            return;
        }
        detail=shield>0?"护盾生效中":energy==480?"护盾已就绪":"充能 "+(energy*100/480)+"%";
    }
    public void key(int k){
        if(result!=0)return;
        if(k==A){
            if(energy<480)return;
            energy=0;shield=max(shield,75);hud();fx(8);
            for(int i=shots.size()-1;i>=0;i--)if(shots.get(i).type==1)shots.remove(i);
        }else{
            drag=false;x=clip(x+DX[k]*22,28,772);y=clip(y+DY[k]*22,50,605);
        }
    }
    public void resetInput(){drag=false;}
    public void releaseTouch(){drag=false;}
    public void touch(float u,float v,boolean first){
        targetX=clip(u,28,772);targetY=clip(v-48,50,605);drag=true;
        if(first)followFinger();
    }
    private void followFinger(){
        float r=max(1,dist(x,y,targetX,targetY)/8);
        x+=(targetX-x)/r;y+=(targetY-y)/r;
    }
    void spawn(){
        boss=mode==2||wave>=(mode==0?4:6);
        if(boss){
            bossHp=61+min(5,level)*21;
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
    // 提前给出弹幕类型。瞄准弹仍在发射瞬间锁定，预告不用虚假的固定落点。
    int bossWarning(Unit e){
        if(e.type!=3||e.y<=25||42-e.age%42>18)return 0;
        return e.age/42%2==0?1:4;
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
        streak=0;power=max(1,power-1);
        explode(x,y,16);fx(3);
        // 只在战机能继续作战时给受击保护，避免结算画面重新亮起护盾。
        if(--hp>0){shield=106;return;}
        notice=0;
        note="装甲耗尽  ·  "+(mode==2?"击破 "+kills+" 艘旗舰":"击落 "+kills+" 架");
        end(false);
        hud();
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
        else if(drag)followFinger();
        x=clip(x,28,772);y=clip(y,50,605);
        if(enemies.isEmpty()&&--delay<=0){spawn();delay=32;}
        if(t%10==1){
            for(int wing=-1;wing<=1;wing+=2)for(int i=0;i<power;i++)
                shots.add(new Unit(x+wing*(12+i*9),y-26+i*5,wing*i*.83f,-10,0,0));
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
    void clouds(P p){
        for(int i=0;i<9;i++){
            float u=(i*263+40)%896-50,v=(t*.56f+i*177)%950-136;
            for(int j=0;j<5;j++){
                int r=16+(i*13+j*31)%25;
                float x=u+j*32,y=v-7*sinf(i+j);
                p.oval(x,y+7,r*1.35f,r*.68f,0x508eb2);
                p.oval(x,y,r*1.35f,r*.68f,j%2==0?0x9bcce2:0x83c0de);
            }
        }
    }
    void harbor(P p){
        p.grad(0x111340,0x283572);
        for(int i=0;i<100;i++){
            float x=i*149%800,y=(i*379+t*.65f)%650;
            p.line(x,y,x+3+i%17,y,1.7f,0x3f5085);
        }
        for(int k=0;k<2;k++)for(int i=0;i<13;i++){
            float x=k==0?0:800,y=(i*65+t*1.12f)%845-87;
            p.push(x,y,k==0?1:-1,0);
            p.box(0,0,42+i*37%85,59,0x111731,3);
            for(int j=0;j<5;j++){
                int w=39+i*37%85;
                p.rect((j*29+i*13)%w,6+j*10,9,3,(i+j)%3==0?0x9163be:0xcb925e);
            }
            p.pop();
        }
        float v=(t*.87f)%920-130;
        p.rect(0,v,800,34,0x26305b);
        for(int i=0;i<30;i++){p.rect(27*i,v+15,12,3,0x5e639b);p.dot(27*i,v,3,0xffb566);}
        p.dot(643,105,49,0x707dba);p.dot(657,92,46,0x1b2253);
    }
    void orbit(P p){
        p.grad(0x090e28,0x332155);
        float x=160+48*cosf(t*.0018f),y=201+sinf(t*.0023f)*47;
        p.push(x,y,1,-23);
        p.oval(0,0,216,44,0x74578d);p.oval(0,0,199,34,0x171633);
        for(int i=0;i<20;i++)p.dot(i*1.4f,-i*1.1f,119-i*2.3f,
                mix(i==0?0x9f82d7:0x332565,0x765397,i/20f));
        for(int i=-208;i<=208;i+=3){
            float h=42*(float)sqrt(max(0,1-i*i/43264f));
            p.line(i,h,i+3,h,7,0xb78299);
        }
        p.pop();
        for(int i=0;i<136;i++){
            float a=i*277%799,v=(i*319+t*(.34f+i%3*.44f))%662;
            if(i%17==0)p.star(a,v,4,0xbfc0f5);else p.dot(a,v,1+i%3*.44f,0x6984b4);
        }
        for(int j=0;j<3;j++){
            float u=626+j*44,v=(j*389+t*.63f)%788-84;
            p.dot(u,v,21+j*6,0x41354e);p.dot(u+4,v-6,19+j*6,0x725a79);
            p.dot(u-6,v,8,0x57475b);p.dot(u+11,v-11,5,0x4d3758);
        }
    }
    public void paint(P p){
        if(mode==0){sea(p,t);clouds(p);}else if(mode==1)harbor(p);else orbit(p);
        for(Unit e:enemies){
            int c=e.flash>0?W:e.type==1?V:e.type==2?O:F;
            if(e.type==3){
                jet(p,e.x-68,e.y-18,.67f,O,false,t);jet(p,e.x+68,e.y-18,.67f,O,false,t);
                p.box(149,7,502,16,INK,7);p.box(152,10,496f*e.hp/bossHp,10,F,5);
            }
            jet(p,e.x,e.y,e.type==3?1.74f:e.type==2?.68f:.5f,c,false,t);
            int warning=bossWarning(e);
            if(warning>0){
                int color=warning==4?Y:F;
                p.box(e.x-45,e.y-36,90,34,INK,9);
                p.text(warning==4?"扇射":"瞄准",e.x,e.y-21,19,color);
                p.rect(e.x-39,e.y-8,78*(e.age%42-23)/18f,3,color);
            }
        }
        if(shield>0)for(int j=0;j<42;j++){
            float a=.15f*j+t*.045f;p.dot(x+45*cosf(a),y+45*sinf(a),2.8f,shield<=18?Y:M);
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
