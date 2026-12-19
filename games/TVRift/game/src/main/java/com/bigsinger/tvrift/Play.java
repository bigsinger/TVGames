package com.bigsinger.tvrift;

import com.bigsinger.arcade.Game;
import com.bigsinger.arcade.P;
import java.io.Serializable;
import java.util.ArrayList;
import static java.lang.Math.*;

/** 60 Hz 横版战役。行进意图独立于实体按键抬起和长按重复事件。 */
public final class Play extends Game {
    private static final long serialVersionUID=1L;
    static final int FLOOR=508, TILE=200, HULL=5, CELL=1, SCATTER=2, MED=3, BUBBLE=4, SIGNAL=5;
    static final int WALKER=0, GUN=1, GLIDER=2, MORTAR=3;
    static final int RIFLE=0, MISSILE=1, PLASMA=2, ROLLER=3;
    static final int LOW=0, HIGH=1, RAIN=2;
    static final float SPEED=2.68f, GRAVITY=.41f, JUMP=11.65f;

    // 每格 200 像素。B 为信标台，C 为检查站，_ 为断桥，^ 为地刺，= 为高压线。
    // w 巡逻机，g 机枪台，d 飞翼，m 滚雷炮，+ 医疗，s 散射，r 速射，o 护盾，- 跳台。
    static final String[] MAPS={
        "..wB.rg._.dCwB.=.sw^.Bd+.",
        ".d.wB._sg.=.C.dBmw.-_^.B+.",
        ".wg.B^.d_r.wCB.=.mg-^s.dB+.",
        ".dB.g.=w.-_m.C.dB^d.wog_.B+.",
        ".w^r.B_d.g.mCB.=-d^.sw.g=B+.",
        ".m.B-d_.sw.=.CwB.g^r._dmg.B+.",
        ".dg.B^w.m_s.dC.B=-.d^g._omB+.",
        ".wB.=g._ds^m.C.Bw-g_..d=r^m.B+."
    };
    static final String[] ZONES={"赤霞栈桥","风塔群岛","霜矿前哨","雨夜船坞","熔炉走廊","浮空花园","雷暴尖塔","极夜裂隙"};
    static final String[] NAMES={"钳王","旋翼蜂后","棱镜战车","潜潮巨鳐","熔岩重锤","花冠机兵","风暴哨卫","零号星核"};
    static final String[] PATTERNS={"0101","10110","0210","1201","00120","21102","102012","2012100"};
    static final String[] LOOT={"","急速芯片","三路散射","装甲修复","双层力场","信标已回收"};
    static final class Bot implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y,home;
        int kind,hp,cool,flash,age;
        Bot(float u,int k){
            x=home=u;kind=k;y=FLOOR-(k==GLIDER?137:k==MORTAR?38:29);
            hp=k==WALKER?3:k==GLIDER?2:k==GUN?5:6;
            cool=k==GLIDER?38:k==MORTAR?43:40;
        }
    }
    static final class Bolt implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y,vx,vy;
        int kind;
        Bolt(float u,float v,float a,float b,int k){x=u;y=v;vx=a;vy=b;kind=k;}
    }
    static final class Cache implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y;int kind;
        Cache(float u,float v,int k){x=u;y=v;kind=k;}
    }
    static final class Spark implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y;int age,color;
        Spark(float u,float v,int c){x=u;y=v;color=c;}
    }

    final ArrayList<Bot> bots=new ArrayList<>();
    final ArrayList<Bolt> shots=new ArrayList<>();
    final ArrayList<Cache> pickups=new ArrayList<>();
    final ArrayList<Spark> bursts=new ArrayList<>();
    float x,y,vy,camera,safe,checkpoint,mark,run;
    int face,hp,lives,shield,gun,ammo,signals,inv,wait,cool,volley,coyote,buffer,flash,smoke;
    int bossHp,cycle,attack,clock,phase,blink,stageTime,clearing,combo,streak,tip;
    boolean moving,duck,ground,boss;
    public Play(){
        super("裂隙突击","边境机动队",0x55efce,
              new String[]{"破晓战役","信标搜救","机甲连战"},
              new String[]{"穿越八个战区，摧毁裂隙核心","跃上高台，集齐每区三枚信标再迎战","直达首领，连续迎击八座机甲"});
    }
    @Override public String guide(){
        return "自动跑射。反方向按一次刹停，再按一次转身前进。\n上或 OK 跳跃，下蹲避光束，再按下起身。\n橙波起跳，红线下蹲，紫色落点要移开。";
    }
    @Override public void init(){
        keys="左右行进 · 上跳下蹲";confirm="跳跃";lives=3;hp=HULL;load();
    }
    String map(){return MAPS[level-1];}
    int width(){return (mode==2?0:map().length()*TILE)+800;}
    int arena(){return width()-800;}
    int gap(){return 68+4*level;}
    int maxBoss(){return 48+level*6+(mode==2?10:0);}
    int period(){return max(98,144-level*5)-(mode==2?6:0);}
    int height(){return duck?25:59;}
    float muzzle(){return y-(duck?17:40);}
    boolean missing(){return mode==1&&signals<3;}
    int tile(float at){return (int)floor(at/TILE);}
    char site(int i){return i>=0&&i<map().length()&&mode!=2?map().charAt(i):'.';}
    int center(int i){return i*TILE+TILE/2;}
    boolean bridge(float at){int i=tile(at);return site(i)=='_'&&abs(at-center(i))<gap()/2;}
    int platform(float at){
        int i=tile(at);char c=site(i);
        if((c=='B'||c=='-')&&abs(at-center(i))<=78)return c=='B'?398:423;
        return -1;
    }

    private void load(){
        bots.clear();shots.clear();pickups.clear();bursts.clear();
        signals=gun=ammo=shield=clearing=stageTime=cycle=attack=clock=phase=blink=streak=combo=tip=0;
        boss=false;bossHp=maxBoss();
        if(mode!=2){
            for(int i=0;i<map().length();i++){
                int u=center(i);char c=site(i);
                int bot="wgdm".indexOf(c);
                if(bot>=0)bots.add(new Bot(u,bot));
                int item="rs+o".indexOf(c);
                if(item>=0)pickups.add(new Cache(u,FLOOR-35,item+1));
                if(c=='B')pickups.add(new Cache(u,366,mode==1?SIGNAL:BUBBLE));
            }
        }
        checkpoint=104;
        respawn();camera=0;wait=75;
        if(mode==2){beginBoss();tip=0;}
        hud();
    }
    private void respawn(){
        x=safe=checkpoint;y=FLOOR;vy=0;face=1;moving=true;ground=true;duck=false;
        buffer=volley=flash=smoke=cool=0;coyote=7;inv=95;wait=54;
        shots.clear();
    }
    @Override public void resetInput(){buffer=0;}
    @Override public void msg(String text){note=text;tip=76;}
    @Override public void key(int k){
        if(result!=0||clearing>0)return;
        if(k==L||k==R){
            int d=DX[k];
            if(moving&&!duck&&face!=d){
                moving=false;smoke=12;
            }else{
                face=d;moving=true;duck=false;
            }
            fx(0);
        }else if(k==D){
            if(ground){duck=!duck;buffer=0;fx(0);}
            else vy=max(4,vy);
        }else if(k==U||k==A){
            duck=false;
            if(wait>0)wait=0;
            buffer=8;
            tryJump();
        }
        hud();
    }
    private void tryJump(){
        if(buffer>0&&coyote>0){
            ground=false;vy=-JUMP;coyote=buffer=0;smoke=9;fx(9);
        }
    }
    @Override public void touch(float u,float v,boolean first){
        if(!first)return;
        key(v>525?D:u<180?L:u>620?R:U);
    }
    @Override public String visibleState(){
        return "x="+round(x)+" y="+round(y)+" face="+face+" moving="+(moving&&!duck)+
                " duck="+duck+" hp="+hp+" lives="+lives+" shots="+volley+" signals="+signals+
                " boss="+boss+" core="+bossHp+" phase="+phase+" timer="+clock;
    }
    void hud(){
        status=ZONES[level-1]+" "+level+"/8";
        detail=boss?NAMES[level-1]+" "+bossHp:mode==1?"信标 "+signals+"/3":"装甲 "+hp+"/5  ×"+lives;
    }
    private void burst(float u,float v,int color){
        if(bursts.size()>=20)bursts.remove(0);
        bursts.add(new Spark(u,v,color));
    }
    private void hurt(boolean fall){
        if(!fall&&inv>0)return;
        combo=streak=0;
        burst(x,y-22,F);fx(5);
        if(fall){
            x=safe;y=FLOOR;vy=0;ground=true;coyote=7;buffer=0;wait=42;duck=false;
            shots.clear();msg("踏上黄线时按上跳过断桥");
        }
        if(shield>0&&!fall)shield--;
        else hp--;
        inv=83;
        if(hp>0)return;
        if(--lives<=0){
            note=ZONES[level-1]+"  ·  第 "+level+" 战区";end(false);return;
        }
        hp=HULL;gun=ammo=shield=0;
        respawn();camera=clip(x-222,0,arena());
        if(boss){bossHp=min(maxBoss(),bossHp+12);nextAttack();}
        msg("装甲重启   ·   余机 "+lives);
    }
    private void move(){
        if(moving&&!duck){
            x+=face*SPEED;
            run+=.22f;
        }
        float minX=boss?arena()+32:32, maxX=arena()+(missing()?54:472);
        if(x<minX||x>maxX){x=clip(x,minX,maxX);moving=false;}
        float from=y;
        vy+=GRAVITY;y+=vy;
        int top=platform(x);
        boolean landed=vy>=0&&top>0&&from<=top&&y>=top;
        if(!landed&&vy>=0&&from<=FLOOR&&y>=FLOOR&&!bridge(x)){landed=true;top=FLOOR;}
        if(landed){
            if(!ground&&vy>6)smoke=7;
            ground=true;vy=0;y=top;coyote=7;
            if(y==FLOOR){
                int i=tile(x);char c=site(i);
                if(!boss&&c!='='&&c!='^'&&c!='_'&&!bridge(x+face*94))safe=x;
                if(!boss&&c=='C'&&checkpoint<center(i)){
                    checkpoint=safe=center(i);msg("检查站已激活");fx(4);
                }
            }
        }else{
            ground=false;
            if(coyote>0)coyote--;
        }
        int here=tile(x);
        float dx=abs(x-center(here));
        if((site(here)=='^'&&dx<38&&y>FLOOR-33)||(site(here)=='='&&dx<24&&y>FLOOR-85))hurt(false);
        if(wait>0||result!=0)return;
        tryJump();
        if(buffer>0)buffer--;
        if(y>690){hurt(true);return;}
        if(!boss&&x>=arena()+36&&!missing())beginBoss();
        float want=boss?arena():clip(x-(face>0?224:566),0,arena());
        camera+=clip((want-camera)*.09f,-8,8);
        if(boss&&arena()-camera<1)camera=arena();
    }
    private void collect(){
        for(int i=pickups.size()-1;i>=0;i--){
            Cache c=pickups.get(i);
            if(abs(c.x-x)>34||abs(c.y-(y-height()*.5f))>41)continue;
            pickups.remove(i);score+=c.kind==SIGNAL?500:80;
            if(c.kind==SIGNAL)signals++;
            else if(c.kind==MED)hp=min(HULL,hp+2);
            else if(c.kind==BUBBLE)shield=2;
            else{gun=c.kind;ammo=465;}
            burst(c.x,c.y,M);msg(LOOT[c.kind]+(c.kind==SIGNAL?"  "+signals+"/3":""));fx(4);
        }
    }
    private void shoot(){
        if(--cool>0)return;
        cool=gun==CELL?7:12;
        boolean rocket=++volley%6==0;
        float sx=x+face*37,sy=muzzle(),slope=0,nearest=610;
        // 只辅助对准面前的目标，急转身时不会偷打身后。
        for(Bot b:bots){
            float d=(b.x-x)*face;
            if(d>0&&d<nearest){nearest=d;slope=clip((b.y-sy)/max(50,d-37),-.62f,.62f);}
        }
        if(boss&&face==1)slope=clip((coreY()-sy)/max(60,coreX()-sx),-.74f,.74f);
        float speed=rocket?9.7f:12.8f;
        shots.add(new Bolt(sx,sy,face*speed,slope*speed,rocket?MISSILE:RIFLE));
        if(gun==SCATTER&&!rocket){
            shots.add(new Bolt(sx,sy,face*speed,(slope-.18f)*speed,RIFLE));
            shots.add(new Bolt(sx,sy,face*speed,(slope+.18f)*speed,RIFLE));
        }
        flash=4;
        if(sound<0)fx(rocket?8:1);
    }
    private void machines(){
        for(Bot b:bots){
            if(b.flash>0)b.flash--;
            if(abs(b.home-x)>510)continue;
            b.age++;
            if(b.kind==WALKER)b.x=b.home+63*sinf(.031f*b.age);
            if(b.kind==GLIDER){
                b.x=b.home+70*sinf(.035f*b.age);
                b.y=FLOOR-150+41*sinf(.05f*b.age);
            }
            if(abs(x-b.x)<32&&abs(y-height()*.5f-b.y)<height()*.5f+18)hurt(false);
            if(wait>0||result!=0)return;
            if(--b.cool<=0){
                b.cool=143-level*4+(b.kind==GUN?0:21);
                float d=x<b.x?-1:1;
                if(b.kind==MORTAR)shots.add(new Bolt(b.x,b.y+24,d*3.8f,0,ROLLER));
                else {
                    float speed=3.3f+level*.12f,sy=b.kind==GLIDER?b.y:FLOOR-44;
                    float aim=b.kind==GLIDER?clip((FLOOR-44-sy)/max(55,abs(x-b.x)),0,.62f):0;
                    shots.add(new Bolt(b.x,sy,d*speed,aim*speed,PLASMA));
                }
            }
        }
    }
    private void hit(Bot b,int damage){
        b.hp-=damage;b.flash=5;
        if(b.hp>0){if(sound<=1)fx(2);return;}
        burst(b.x,b.y,O);bots.remove(b);fx(3);
        combo=streak>0?min(combo+1,5):1;streak=151;score+=combo*100;
    }
    private void ballistics(){
        for(int i=shots.size()-1;i>=0;i--){
            Bolt s=shots.get(i);
            s.x+=s.vx;s.y+=s.vy;
            if(abs(s.x-x)>750||s.y>650||s.y<0){shots.remove(i);continue;}
            if(s.kind>=PLASMA){
                float r=s.kind==ROLLER?12:7;
                if(abs(s.x-x)<13+r&&s.y>=y-height()-r&&s.y<=y+r){
                    shots.remove(i);hurt(false);
                    if(wait>0||result!=0)return;
                }
                continue;
            }
            // 常规火力有效距离留在可视范围，避免尚未出场的机器提前被打空。
            if(!boss&&abs(s.x-x)>445){shots.remove(i);continue;}
            boolean used=false;
            int damage=s.kind==MISSILE?3:1;
            for(int n=bots.size()-1;n>=0;n--){
                Bot b=bots.get(n);
                if(abs(s.x-b.x)<26&&abs(s.y-b.y)<28){
                    hit(b,damage);used=true;break;
                }
            }
            if(!used&&boss&&abs(s.x-coreX())<46&&abs(s.y-coreY())<50){
                used=true;bossHp=max(0,bossHp-damage);blink=4;score+=5;
                if(bossHp==0){winZone();return;}
                if(sound<=1)fx(2);
            }
            if(used){
                if(damage==3)burst(s.x,s.y,Y);
                shots.remove(i);
            }
        }
    }
    float coreX(){return width()-137;}
    float coreY(){return FLOOR-95+18*sinf((stageTime+level*50)*.032f);}
    private void beginBoss(){
        boss=true;bots.clear();shots.clear();checkpoint=arena()+105;
        cycle=0;nextAttack();clock+=38;msg("警报   /   "+NAMES[level-1]);fx(8);
    }
    private void nextAttack(){
        String seq=PATTERNS[level-1];
        attack=seq.charAt(cycle++%seq.length())-'0';clock=period();phase=0;
        mark=x;
    }
    private void mech(){
        if(blink>0)blink--;
        if(clock>0){
            clock--;
            if(clock>=48)mark=x;
            if(clock==54)fx(0);
            if(clock==0){phase=attack==LOW?18:attack==HIGH?28:15;fx(3);}
        }
        if(clock!=0)return;
        if(attack==LOW?y>=FLOOR-29:attack==HIGH?y>=FLOOR-57&&!duck:abs(x-mark)<52)hurt(false);
        if(phase>0&&--phase==0)nextAttack();
    }
    private void winZone(){
        score+=1200+200*hp;
        shots.clear();clearing=136;
        burst(coreX(),coreY(),Y);fx(3);
        note=level==8?"裂隙已封闭":"战区解除封锁";
        tip=0;
    }
    private void celebrate(){
        if(clearing%13==0&&clearing>68){
            burst(coreX()+rand(160)-80,coreY()+rand(160)-80,clearing%2==0?O:M);fx(3);
        }
        if(clearing==68&&level<8)fx(7);
        if(--clearing==0){
            if(level==8){end(true);return;}
            level++;hp=min(HULL,hp+2);load();
        }
    }
    @Override public void step(){
        if(tip>0)tip--;
        for(int i=bursts.size()-1;i>=0;i--)if(++bursts.get(i).age>21)bursts.remove(i);
        if(clearing>0){celebrate();return;}
        if(wait>0){wait--;return;}
        stageTime++;
        if(inv>0)inv--;
        if(flash>0)flash--;
        if(smoke>0)smoke--;
        if(streak>0)streak--;
        if(ammo>0&&--ammo==0)gun=0;
        move();
        if(result!=0||wait>0){hud();return;}
        collect();
        if(boss)mech();else machines();
        if(wait==0&&result==0){shoot();ballistics();}
        hud();
    }
    @Override public void paint(P p){RiftArt.scene(p,this);}
    @Override public void cover(P p){RiftArt.cover(p);}
}
