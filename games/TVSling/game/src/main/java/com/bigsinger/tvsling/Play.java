package com.bigsinger.tvsling;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "左右调角度，上下调力度，观察虚线和风向再发射。\n瞄准支撑点。分裂与震爆模式可在空中再次按 OK。";}
    @Override public boolean sideNotice(){return true;}
    @Override public int instrument(){return SLING;}
    private static final long serialVersionUID=1;
    public Play(){
        super("弹弓拆堡","风石山谷",O,
              new String[]{"山谷攻城","碎星分裂","雷鸣震爆"},
              new String[]{"用有限弹药摧毁核心","空中分裂击穿双塔","在空中引爆冲击波"});
    }

    static class Piece implements java.io.Serializable {
        private static final long serialVersionUID=1;
        float x,y,w,h,vy,vx;int hp,type,tilt,hit;
        Piece(float x,float y,float w,float h,int type,int hp){this.x=x;this.y=y;this.w=w;this.h=h;this.type=type;this.hp=hp;}
    }
    ArrayList<Piece> blocks=new ArrayList<>(),shots=new ArrayList<>();
    float angle=37,speed=14.3f,blastX,blastY;
    int ammo,wait,blast,age;
    boolean spent;
    int transition,shake,trace;
    float wind;
    float[] tx=new float[80],ty=new float[80],dust=new float[72*6];
    int particle;

    public void restored(){if(tx==null){tx=new float[80];ty=new float[80];dust=new float[72*6];}}
    public void init(){repeat=true;keys="左右角度 · 上下力度";build();}
    void build(){
        ammo=level==1?3:level<5?4:5;
        shots.clear();blocks.clear();trace=wait=age=transition=0;
        wind=level<3?0:((mode+level)%2==0?1:-1)*(.011f*level);
        int[] heights=new int[][]{{2,1},{1,3},{3,2},{2,4},{4,3}}[level-1];
        for(int i=0;i<2;i++){
            int x=(i==0?437:685)+(mode==1?9-i*12:mode==2?-19+i*18:0);
            int floors=heights[(i+(mode==1?1:0))%2];
            for(int f=0;f<floors;f++){
                int base=540-f*98;
                for(int d=-1;d<=1;d+=2){
                    int material=(level>=2&&f==0&&d==(i==0?-1:1)||level>=4&&d==1&&f==1)?1:
                            (f+i+mode)%3==1?4:0;
                    blocks.add(new Piece(x+49*d,base-40,20,80,material,material==1?3:1));
                }
                blocks.add(new Piece(x,base-89,144,18,f==1&&level>2?1:0,f==1&&level>2?2:1));
                if(f==floors-1||level>=3&&f==0&&(i==1||level==5))
                    blocks.add(new Piece(x,base-21,42,42,2,1));
            }
            if(level>1||i>0){
                int h=64+(mode*21+i*19+level*13)%91;
                blocks.add(new Piece(x-91,540-h*.5f,23,h,1,3));
                if(i>0&&level>1)blocks.add(new Piece(x-120,445,23,190,1,4));
            }
        }
        hud();
    }
    float vx(){return speed*cosf(angle*.0174533f);}
    float vy(){return -speed*sinf(angle*.0174533f);}
    void hud(){
        confirm=transition>0?"破城":shots.isEmpty()&&wait>0?"结算中":shots.isEmpty()?"发射":spent||mode==0?"飞行中":mode==1?"分裂":"震爆";
        status="角度 "+(int)angle+"°  力 "+(int)(speed*5);
        detail="剩余弹丸  "+ammo;
    }
    public void key(int k){
        if(transition>0)return;
        if(!shots.isEmpty()){
            if(k!=A||spent||mode==0)return;
            Piece s=shots.get(0);spent=true;
            if(mode==1){
                for(int i=-1;i<=1;i+=2){
                    Piece b=new Piece(s.x,s.y,23,23,3,1);b.vx=s.vx*.96f;b.vy=s.vy+4.2f*i;shots.add(b);
                }
                fx(1);
            }else{
                for(Piece a:blocks){
                    a.hp-=blastDamage(a,dist(a.x,a.y,s.x,s.y));
                }
                flash(s.x,s.y,24);shots.clear();wait=46;
            }
            return;
        }
        // 允许趁上一发结算时调好下一发，不预存发射键。
        if(wait>0&&(k==A||ammo==0))return;
        if(k!=A){angle=clip(angle+DX[k],7,79);speed=clip(speed-DY[k]*.35f,8,19);fx(0);}
        if(k==A&&ammo>0){
            Piece b=new Piece(116,438,28,28,3,1);b.vx=vx();b.vy=vy();
            shots.add(b);ammo--;age=trace=0;spent=false;fx(9);
        }
        hud();
    }
    public void touch(float x,float y,boolean first){
        if(transition>0)return;
        if(!shots.isEmpty()){if(first)key(A);return;}
        if(ammo==0)return;
        angle=clip((float)toDegrees(atan2(438-y,x-116)),7,79);
        speed=clip(dist(x,y,116,438)/30,8,19);hud();
    }
    static final int REACH=84,CORE_REACH=65;
    int blastDamage(Piece target,float r){
        return r<44?3:r<CORE_REACH?2:r<REACH&&target.type!=2?1:0;
    }
    void flash(float u,float v,int n){blastX=u;blastY=v;blast=n;shake=n/3;fx(n==24?8:2);}
    void shards(Piece b){
        for(int k=0;k<12;k++){
            int i=(particle++%72)*6;
            dust[i]=b.x+(k%4-1.5f)*b.w/5;dust[i+1]=b.y+(k/4-1)*b.h/4;
            dust[i+2]=sinf(k*14+t)*4;dust[i+3]=-2-k%5;dust[i+4]=28+k;dust[i+5]=b.type;
        }
    }
    // 梁的重心落在支承范围外时先挠曲，再折断。破碎后楼上会继续下落。
    void physics(){
        for(Piece b:blocks){
            if(b.hp<=0)continue;
            if(b.hit>0)b.hit--;
            float old=b.y+b.h/2,top=540,left=800,right=0;
            Piece contact=null;
            for(Piece d:blocks)if(d!=b&&d.hp>0&&abs(b.x-d.x)<(b.w+d.w)/2-1){
                float edge=d.y-d.h/2;
                if(edge<old-.06f||edge>top+.04f)continue;
                if(edge<top-.04f){left=800;right=0;}
                top=min(edge,top);contact=d;left=min(left,d.x-d.w/2);right=max(right,d.x+d.w/2);
            }
            b.vy+=.32f;b.y+=b.vy;
            if(b.y+b.h/2>=top){
                if(contact!=null&&b.w>100&&(b.x<left||b.x>right)){
                    b.tilt+=b.x<left?1:-1;
                    if(abs(b.tilt)>=(b.type==1?36:21)){b.hp=0;fx(b.type==1?2:3);}
                }else b.tilt=0;
                if(b.vy>5.2f){
                    if(b.type==2||b.type==4)b.hp=0;
                    if(contact!=null&&contact.type!=1)contact.hp--;
                    flash(b.x,top,11);
                }
                b.y=top-b.h/2;b.vy=0;
            }
        }
    }
    // 圆对轴对齐矩形的最近点，法向反弹、切向保留。只有迎面的一次冲量计伤。
    void collide(Piece b,Piece d){
        float u=b.x-clip(b.x,d.x-d.w/2,d.x+d.w/2),v=b.y-clip(b.y,d.y-d.h/2,d.y+d.h/2);
        float r=b.w/2,len=(float)hypot(u,v);
        if(len>=r)return;
        if(len<.001f){
            float x=d.w/2-abs(b.x-d.x),y=d.h/2-abs(b.y-d.y);
            if(x<y)u=b.x<d.x?-1:1;else v=b.y<d.y?-1:1;
            len=-min(x,y);
        }else{u/=len;v/=len;}
        float impact=-(u*b.vx+v*(b.vy-d.vy));
        if(impact>(d.type==1?6:d.type==4?2.5f:4)&&d.hit==0){
            d.hp-=impact>14&&d.type==1&&b.w>24?2:1;d.hit=8;
            flash(b.x,b.y,12);fx(d.type==1?2:d.type==4?5:3);
        }
        if(d.hp<=0){
            float retained=d.type==4?.78f:d.type==1?.24f:d.type==2?.17f:.52f;
            b.vx*=retained;b.vy*=retained;return;
        }
        b.x+=u*(r-len+.02f);b.y+=v*(r-len+.02f);
        if(impact>0){
            float impulse=(d.type==1?1.64f:1.28f)*impact;
            b.vx=(b.vx+impulse*u)*.94f;b.vy=(b.vy+impulse*v)*.94f;
        }
    }
    public void step(){
        if(blast>0)blast--;if(shake>0)shake--;
        for(int i=0;i<dust.length;i+=6)if(dust[i+4]>0){
            dust[i]+=dust[i+2];dust[i+1]+=dust[i+3];dust[i+3]+=.29f;dust[i+4]--;
        }
        if(transition>0){
            if(--transition==0){
                if(level==5){note="山谷解放";end(true);}
                else{level++;build();msg("第 "+level+" 座  ·  "+(wind==0?"先攻承重柱":"注意风向"));fx(4);}
            }
            return;
        }
        if(wait>0)wait--;
        age++;
        for(int i=shots.size()-1;i>=0;i--){
            Piece b=shots.get(i);b.vy+=.36f;b.vx+=wind;
            if(i==0&&age%2==0&&trace<80){tx[trace]=b.x;ty[trace++]=b.y;}
            for(int s=0;s<6;s++){
                b.x+=b.vx/6;b.y+=b.vy/6;
                if(b.y>540-b.w/2){b.y=540-b.w/2;b.vy=-abs(b.vy)*.47f;b.vx*=.78f;}
                for(Piece d:blocks)if(d.hp>0)collide(b,d);
            }
            if(b.x>819||b.x<0||age>138||abs(b.vx)+abs(b.vy)<.85f)shots.remove(i);
            wait=40;
        }
        physics();
        int cores=0;
        for(int i=blocks.size()-1;i>=0;i--){
            Piece d=blocks.get(i);
            if(d.hp<=0){score+=d.type==2?500:65;shards(d);blocks.remove(i);if(d.type==2)fx(4);}
            else{
                if(d.type==2)cores++;
                if(abs(d.vy)>0||d.tilt!=0)wait=max(wait,12);
            }
        }
        if(cores==0){
            score+=ammo*125;shots.clear();transition=78;msg("堡垒瓦解    +"+ammo*125);fx(8);
        }else if(ammo==0&&shots.isEmpty()&&wait==0){note="弹药用尽";end(false);}
        hud();
    }
    // 与发射采用同一风力、重力和六次子步。只预览首次接触，保留反弹和坍塌的判断空间。
    int preview(P p){
        float x=116,y=438,u=vx(),v=vy();
        for(int frame=1;frame<=139;frame++){
            u+=wind;v+=.36f;
            for(int part=0;part<6;part++){
                x+=u/6;y+=v/6;
                if(x>819||x<0)return -1;
                if(y>526){
                    if(p!=null)p.ring(x,526,8,3,Y,INK);
                    return frame;
                }
                for(int i=0;i<blocks.size();i++){
                    Piece d=blocks.get(i);
                    if(d.hp<=0)continue;
                    float a=max(0,abs(x-d.x)-d.w/2);
                    if(a>=14)continue;
                    float b=max(0,abs(y-d.y)-d.h/2);
                    if(a*a+b*b<196){
                        if(p!=null)p.ring(x,y,9,3,Y,INK);
                        return frame;
                    }
                }
            }
            if(p!=null&&frame%2==1)p.dot(x,y,4,W);
        }
        return -1;
    }
    void sky(P p){
        p.grad(mode==1?0x154367:mode==2?0x27224e:0x5261af,mode==1?0x91dac7:mode==2?0xd35c80:0xffbd87);p.dot(536,182,91,0xffdc9e);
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
    int tint(int type){return type==1?SOFT:type==4?B:type==2?V:0xe69952;}
    public void paint(P p){
        sky(p);p.at(shake*sinf(t*2),shake*cosf(t*3),1);sling(p);
        for(Piece d:blocks)if(d.type==2)robot(p,d.x,d.y,1);
        else{
            p.push(d.x,d.y,1,d.tilt*.6f);
            float x=-d.w/2,y=-d.h/2;
            p.tile(x,y,d.w,d.h-3,d.hit>4?W:tint(d.type),3);
            p.dot(x+7,y+6,3,INK);p.dot(-x-7,-y-8,3,INK);
            if(d.type==4)p.line(x+3,3,-x-3,-16,3,W);
            if(d.type==1&&d.hp<3||d.tilt!=0){
                p.line(x,-6,1,1,3,INK);p.line(1,1,-3,4,3,INK);p.line(-3,4,-x,7,2,INK);
            }
            p.pop();
        }
        for(int i=0;i<trace;i++)p.dot(tx[i],ty[i],shots.isEmpty()?2:3,shots.isEmpty()?SOFT:Y);
        if(shots.isEmpty()&&transition==0&&ammo>0)preview(p);
        if(mode==2&&!spent&&!shots.isEmpty()){
            Piece shot=shots.get(0);
            for(int i=0;i<32;i++){
                float a=i*(float)PI/16,x=cosf(a),y=sinf(a);
                p.dot(shot.x+REACH*x,shot.y+REACH*y,2,W);
                p.dot(shot.x+CORE_REACH*x,shot.y+CORE_REACH*y,2.5f,Y);
            }
        }
        for(Piece b:shots)p.bead(b.x,b.y,b.w/2,mode==1?M:mode==2?F:B);
        for(int i=0;i<dust.length;i+=6)if(dust[i+4]>0&&dust[i+1]<547){
            p.push(dust[i],dust[i+1],min(1,dust[i+4]*.1f),t*13+i);p.rect(-6,-4,12,8,tint((int)dust[i+5]));p.pop();
        }
        if(blast>0)for(int i=0;i<16;i++)p.star(blastX+4*(25-blast)*cosf(i*2.4f),blastY+4*(25-blast)*sinf(i*2.4f),blast*.7f,Y);
        p.pop();
        p.box(24,25,224,46,INK,16);p.text((int)angle+"°     "+(int)(speed*5)+"%     × "+ammo,136,48,22,Y);
        if(wind!=0){p.box(592,25,184,46,INK,16);p.text(wind<0?"←  逆风 "+level:"顺风 "+level+"  →",684,48,22,M);}
    }
    public void cover(P p){
        sky(p);p.tile(419,331,270,63,O,7);robot(p,549,236,4.4f);
        p.at(-165,-800,2.6f);sling(p);p.pop();
        for(int j=0;j<11;j++)p.dot(126+j*29,305-53*j+3*j*j,7,W);
        p.bead(403,81,49,B);
    }
}
