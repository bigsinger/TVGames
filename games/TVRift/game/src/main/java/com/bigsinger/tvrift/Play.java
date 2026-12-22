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
    static final int SALVO=6, LANCE=7, TANK=1, STRIDER=2;
    static final int PRISON=1, DRUM=2, CASE=3, WALL=4, HANGAR=5;
    static final int FLASH=0, FIRE=1, SPLINTER=2, METAL=3, DUST=4, SALUTE=5;
    static final int WALKER=0, GUN=1, GLIDER=2, MORTAR=3, RAIDER=4;
    static final int RIFLE=0, MISSILE=1, PLASMA=2, ROLLER=3, TRACKER=4, BEAM=5, SHELL=6, TWIN=7, PELLET=8, GRENADE=9;
    static final int LOW=0, HIGH=1, RAIN=2, BARRAGE=3;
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
    static final String[] LOOT={"","急速芯片","三路散射","装甲修复","双层力场","信标已回收","追踪火箭","贯穿光束"};
    // 地面囚笼、军需箱、防护墙、油库、伏兵。第二名人质在末座高台，载具停在检查站旁。
    static final int[][] OUTPOSTS={
        {4,7,9,16,20},{2,5,9,18,22},{3,6,10,16,22},{3,5,12,19,24},
        {4,8,10,22,19},{2,7,10,16,25},{3,7,11,18,22},{3,6,12,20,27}
    };
    static final String[] RIDES={"徒步","山猫战车","雨燕步行机"};
    static final class Prop implements Serializable {
        private static final long serialVersionUID=1L;
        int x,floor,kind,hp,age,flash,reward;
        boolean taken;
        Prop(int x,int floor,int kind,int health,int reward){
            this.x=x;this.floor=floor;this.kind=kind;hp=health;this.reward=reward;
        }
        int radius(){return kind==DRUM?19:kind==WALL?34:30;}
    }
    static final class Bot implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y,home;
        int kind,hp,cool,flash,age;
        Bot(float u,int k){
            x=home=u;kind=k;y=FLOOR-(k==GLIDER?137:k==MORTAR?38:29);
            if(k==RAIDER)y=118;
            hp=k==RAIDER?8:k==WALKER?3:k==GLIDER?2:k==GUN?5:6;
            cool=k==GLIDER?38:k==MORTAR?43:40;
        }
    }
    static final class Bolt implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y,vx,vy;
        int kind,age;
        boolean hostile(){return kind==PLASMA||kind==ROLLER||kind==GRENADE;}
        Bolt(float u,float v,float a,float b,int k){x=u;y=v;vx=a;vy=b;kind=k;}
    }
    static final class Cache implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y;int kind;
        Cache(float u,float v,int k){x=u;y=v;kind=k;}
    }
    static final class Spark implements Serializable {
        private static final long serialVersionUID=1L;
        float x,y;int age,color,style;
        Spark(float u,float v,int c){x=u;y=v;color=c;}
    }

    final ArrayList<Bot> bots=new ArrayList<>();
    final ArrayList<Bolt> shots=new ArrayList<>();
    final ArrayList<Cache> pickups=new ArrayList<>();
    final ArrayList<Spark> bursts=new ArrayList<>();
    ArrayList<Prop> props;
    int collapse,slash;
    int rescued,ride,armor,fuel,land,brake,turn,flinch,mount,shake;
    float aim;
    int plating,turret,stun,support,hitPlate;
    boolean furious;
    // 行进、计时与存档均独立于声音播放。
    @Override public int music(){return clearing>0?-1:boss?24:23;}
    float x,y,vy,camera,safe,checkpoint,mark,run;
    int face,hp,lives,shield,gun,ammo,signals,inv,wait,cool,volley,coyote,buffer,flash,smoke;
    int bossHp,cycle,attack,clock,phase,blink,stageTime,clearing,combo,streak,tip;
    boolean moving,duck,ground,boss;
    public Play(){
        super("裂隙突击","边境机动队",0x55efce,
              new String[]{"破晓战役","信标搜救","机甲连战"},
              new String[]{"解救人质，驾驶装甲车突入八大战区","跃上高台，集齐每区三枚信标再迎战","迎击八大机甲，跳射拆除肩炮"});
    }
    @Override public String guide(){
        return "自动跑射。反方向按一次刹停，再按一次转身前进。\n上或 OK 跳，下蹲避光束。靠近救人或登车。\n橙波跳，红线蹲，离开紫框。跳射可拆肩炮。";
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
    int height(){return duck?25:ride!=0?68:59;}
    float muzzle(){return y-(duck?17:ride!=0?47:40);}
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

    @Override public void restored(){
        // 1.0.1 之前的存档没有据点。保留已在进行的首领招式和生命值。
        if(props==null){
            props=new ArrayList<>();
            if(!boss)outposts(false);
            else furious=bossHp<=maxBoss()/2;
        }
        hud();
    }
    private void outposts(boolean fresh){
        int[] plan=OUTPOSTS[level-1];
        int reward=level%2==1?SALVO:LANCE;
        int high=map().lastIndexOf('B');
        props.add(new Prop(center(plan[0]),FLOOR,PRISON,4,reward));
        props.add(new Prop(center(high)+47,398,PRISON,4,MED));
        props.add(new Prop(center(plan[1]),FLOOR,CASE,3,reward==SALVO?LANCE:SALVO));
        props.add(new Prop(center(plan[2]),FLOOR,WALL,9,0));
        int depot=center(plan[3]);
        props.add(new Prop(depot+42,FLOOR,DRUM,2,0));
        props.add(new Prop(depot-42,FLOOR,DRUM,2,0));
        props.add(new Prop(center(map().indexOf('C'))+94,FLOOR,HANGAR,0,level%2==1?TANK:STRIDER));
        if(fresh){
            // 被油库连爆波及的敌军，以及守在墙后的炮手。
            bots.add(new Bot(depot+128,GUN));
            bots.add(new Bot(center(plan[2])+99,WALKER));
            bots.add(new Bot(center(plan[4]),RAIDER));
            if(level>1)bots.add(new Bot(center(plan[1])+114,RAIDER));
        }
    }
    private void load(){
        bots.clear();shots.clear();pickups.clear();bursts.clear();
        props=new ArrayList<>();
        collapse=slash=rescued=ride=armor=fuel=flinch=land=brake=turn=mount=shake=0;
        plating=turret=stun=support=hitPlate=0;furious=false;aim=0;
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
        if(mode!=2)outposts(true);
        checkpoint=104;
        respawn();camera=0;wait=75;
        if(mode==2){beginBoss();tip=0;}
        hud();
    }
    private void respawn(){
        slash=land=mount=turn=brake=0;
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
                moving=false;brake=12;smoke=12;
            }else{
                if(face!=d){turn=9;aim=0;}
                face=d;moving=true;duck=false;
            }
            if(brake==12||turn==9)fx(18);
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
            ground=false;vy=-JUMP;coyote=buffer=0;smoke=9;fx(ride!=0?18:9);
        }
    }
    @Override public void touch(float u,float v,boolean first){
        if(!first)return;
        key(v>525?D:u<180?L:u>620?R:U);
    }
    @Override public String visibleState(){
        return "x="+round(x)+" y="+round(y)+" face="+face+" moving="+(moving&&!duck)+
                " duck="+duck+" hp="+hp+" lives="+lives+" shots="+volley+" signals="+signals+
                " boss="+boss+" core="+bossHp+" phase="+phase+" timer="+clock+" rescue="+rescued+
                " weapon="+gun+" ride="+ride+" armor="+armor+" fuel="+fuel+
                " shield="+shield+" plate="+plating+" turret="+turret+" rage="+furious+" attack="+attack;
    }
    void hud(){
        status=ZONES[level-1]+" "+level+"/8";
        detail=boss?NAMES[level-1]+" "+bossHp:mode==1?"信标 "+signals+"/3":"救援 "+rescued+"/2  ×"+lives;
    }
    private void burst(float u,float v,int color){
        if(bursts.size()>=20)bursts.remove(0);
        bursts.add(new Spark(u,v,color));
    }
    void effect(float u,float v,int style,int color){
        burst(u,v,color);
        bursts.get(bursts.size()-1).style=style;
        if(style==FIRE)shake=max(4,shake);
    }
    private void dismount(boolean hit){
        if(hit){effect(x,y-40,FIRE,O);fx(3);flinch=10;}
        else{effect(x,y-18,DUST,SOFT);msg("载具弹尽  ·  恢复步兵武器");fx(18);}
        ride=fuel=armor=0;mount=0;inv=max(inv,52);
    }
    private void hurt(boolean fall){
        if(!fall&&inv>0)return;
        combo=streak=0;
        burst(x,y-22,F);fx(5);flinch=12;shake=5;
        if(fall){
            x=safe;y=FLOOR;vy=0;ground=true;coyote=7;buffer=0;wait=42;duck=false;
            shots.clear();msg("踏上黄线时按上跳过断桥");
        }
        if(shield>0&&!fall)shield--;
        else if(ride!=0&&!fall){
            if(--armor==0)dismount(true);
        }else hp--;
        inv=83;
        if(hp>0)return;
        if(--lives<=0){
            note=ZONES[level-1]+"  ·  第 "+level+" 战区";end(false);return;
        }
        hp=HULL;gun=ammo=shield=ride=armor=fuel=0;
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
            if(!ground&&vy>6){
                land=8;smoke=7;effect(x,top-4,DUST,SOFT);fx(19);
            }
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
    private void demolish(Prop p,int damage){
        if(p.hp<=0)return;
        p.flash=5;p.hp=max(0,p.hp-damage);
        if(p.hp>0){
            if(sound<0||sound==1)fx(2);
            return;
        }
        score+=40;
        if(p.kind==DRUM){
            if(collapse==0)collapse=1;
            effect(p.x,p.floor-30,FIRE,O);fx(3);
            detonate(p.x,p.floor-30,163,6);
        }else if(p.kind==PRISON){
            effect(p.x-25,p.floor-38,METAL,Y);fx(15);
        }else{
            effect(p.x,p.floor-34,p.kind==CASE?SPLINTER:METAL,Y);fx(15);
            if(p.reward>0)pickups.add(new Cache(p.x,p.floor-30,p.reward));
        }
    }
    private void detonate(float u,float v,int radius,int damage){
        for(int n=bots.size()-1;n>=0;n--){
            Bot b=bots.get(n);
            if(dist(b.x,b.y,u,v)<radius)hit(b,damage);
        }
        // 先标记被击毁的油桶再传播爆炸，每个据点只结算一次。
        for(Prop p:props)if(p.hp>0&&dist(p.x,p.floor-31,u,v)<radius)demolish(p,damage);
    }
    private void encounters(){
        for(Prop p:props){
            if(p.flash>0)p.flash--;
            if(p.taken){if(p.age<120)p.age++;continue;}
            if(boss||abs(p.floor-y)>20)continue;
            float d=p.x-x;
            if(p.kind==WALL&&p.hp>0&&abs(d)<46){
                if(ride!=0)demolish(p,10);
                else x=p.x-(d>=0?46:-46);
            }
            if(abs(d)>40)continue;
            if(p.kind==PRISON){
                // 贴近后自动剪锁，避免从另一方向返回时必须先倒退才能射击。
                demolish(p,p.hp);
                p.taken=true;rescued++;score+=400;
                if(p.reward==MED)hp=min(HULL,hp+2);
                else{gun=p.reward;ammo=390;}
                effect(p.x,p.floor-68,SALUTE,Y);
                msg(rescued==2?"全员获救  ·  机库空援待命":"人质获救  +400  ·  "+LOOT[p.reward]);fx(16);
            }else if(p.kind==HANGAR){
                p.taken=true;ride=p.reward;armor=3;
                fuel=ride==TANK?48:105;
                mount=20;inv=max(inv,60);cool=0;
                msg("已登车  ·  "+RIDES[ride]+"  /  三层护甲");fx(17);
            }else if(p.kind==CASE)demolish(p,4);
        }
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
            burst(c.x,c.y,M);msg(LOOT[c.kind]+(c.kind==SIGNAL?"  "+signals+"/3":ride!=0&&gun==c.kind?"  ·  已收进背包":""));fx(4);
        }
    }
    private float targetSlope(float sy){
        float slope=0,nearest=545;
        // 只辅助瞄准面前的目标，空中跳射可以打上层炮台。
        for(Bot b:bots){
            float d=(b.x-x)*face;
            if(d>0&&d<nearest){nearest=d;slope=(b.y-sy)/max(50,d-37);}
        }
        for(Prop p:props){
            float d=(p.x-x)*face;
            if(p.hp>0&&d>0&&d<nearest&&abs(p.floor-33-sy)<83){
                nearest=d;slope=(p.floor-33-sy)/max(50,d-37);
            }
        }
        if(boss&&face==1){
            boolean high=turret>0&&y<FLOOR-68;
            slope=((high?turretY():coreY())-sy)/max(55,(high?turretX():coreX())-x-37);
            return clip(slope,-.82f,.82f);
        }
        return clip(slope,-.67f,.67f);
    }
    private void shoot(){
        float sy=muzzle(),slope=targetSlope(sy);
        aim+=(slope-aim)*.42f;
        if(--cool>0)return;
        if(ride!=0&&fuel==0){dismount(false);return;}
        cool=ride==TANK?17:ride==STRIDER?8:gun==CELL?7:gun==SALVO?16:gun==LANCE?14:12;
        int kind;
        volley++;
        if(ride!=0){kind=ride==TANK?SHELL:TWIN;fuel--;}
        else if(gun==SALVO)kind=TRACKER;
        else if(gun==LANCE)kind=BEAM;
        else kind=volley%6==0?MISSILE:gun==SCATTER?PELLET:RIFLE;
        float speed=kind==TRACKER?8:kind==SHELL?11:kind==BEAM?19:kind==MISSILE?9.7f:12.8f;
        float sx=x+face*(ride!=0?55:37);
        shots.add(new Bolt(sx,sy,face*speed,slope*speed,kind));
        if(kind==PELLET){
            shots.add(new Bolt(sx,sy,face*speed,(slope-.18f)*speed,PELLET));
            shots.add(new Bolt(sx,sy,face*speed,(slope+.18f)*speed,PELLET));
        }else if(kind==TWIN)shots.add(new Bolt(sx,sy+9,face*speed,(slope-.025f)*speed,TWIN));
        flash=5;aim=slope;
        secondary=kind==SHELL?20:kind==TRACKER?12:kind==BEAM?13:kind==PELLET?14:
                kind==MISSILE?8:kind==TWIN||gun==CELL?22:1;
    }
    private void machines(){
        for(int n=bots.size()-1;n>=0;n--){
            Bot b=bots.get(n);
            if(b.flash>0)b.flash--;
            if(abs(b.home-x)>540)continue;
            b.age++;
            if(b.kind==WALKER)b.x=b.home+63*sinf(.031f*b.age);
            if(b.kind==GLIDER){
                b.x=b.home+70*sinf(.035f*b.age);
                b.y=FLOOR-150+41*sinf(.05f*b.age);
            }
            if(b.kind==RAIDER){
                b.y=min(FLOOR-30,b.y+3.7f);
                b.x=b.home+28*sinf(b.age*.05f);
            }
            float range=(b.x-x)*face;
            if(abs(y-height()*.5f-b.y)<height()*.5f+18){
                if(ride==0&&range>=0&&range<58&&slash==0&&!duck){
                    slash=13;hit(b,9);fx(18);continue;
                }
                if(abs(range)<32)hurt(false);
            }
            if(wait>0||result!=0)return;
            if(--b.cool<=0){
                b.cool=143-level*4+(b.kind==GUN?0:21);
                float d=x<b.x?-1:1;
                if(b.kind==RAIDER){
                    // 弹道在发射时锁定，橙色落点给玩家留出移开或跳起的时间。
                    float vx=clip((x-b.x+(moving&&!duck?face*100:0))/72,-7,7);
                    shots.add(new Bolt(b.x,b.y,vx,(FLOOR-10-b.y)/72-.12f*73/2,GRENADE));
                }else if(b.kind==MORTAR)shots.add(new Bolt(b.x,b.y+24,d*3.8f,0,ROLLER));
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
        effect(b.x,b.y,FIRE,O);bots.remove(b);fx(3);
        combo=streak>0?min(combo+1,5):1;streak=151;score+=combo*100;
    }
    private void track(Bolt s){
        float best=415,dy=0;
        for(Bot b:bots){
            float d=(b.x-s.x)*signum(s.vx);
            if(d>0&&d<best){best=d;dy=b.y-s.y;}
        }
        if(boss&&s.vx>0){
            boolean high=turret>0&&s.y<FLOOR-146;
            best=(high?turretX():coreX())-s.x;
            dy=(high?turretY():coreY())-s.y;
        }
        if(best<415&&best>0)s.vy+=clip(dy*8/max(best,12)-s.vy,-.86f,.86f);
    }
    private void ballistics(){
        for(int i=shots.size()-1;i>=0;i--){
            Bolt s=shots.get(i);
            if(s.kind==TRACKER)track(s);
            if(s.kind==GRENADE)s.vy+=.12f;
            s.age++;s.x+=s.vx;s.y+=s.vy;
            if(abs(s.x-x)>750||s.y>650||s.y<0){shots.remove(i);continue;}
            if(s.hostile()){
                if(s.kind==GRENADE){
                    if(s.age>=72){
                        shots.remove(i);effect(s.x,FLOOR-12,FIRE,O);fx(3);
                        if(abs(x-s.x)<67&&y>FLOOR-60)hurt(false);
                        if(wait>0||result!=0)return;
                    }
                    continue;
                }
                float r=s.kind==ROLLER?12:7;
                boolean blocked=false;
                for(Prop p:props)if(p.kind==WALL&&p.hp>0&&abs(p.x-s.x)<32&&s.y>p.floor-80){
                    blocked=true;demolish(p,1);break;
                }
                if(blocked){shots.remove(i);continue;}
                if(abs(s.x-x)<(ride!=0?25:13)+r&&s.y>=y-height()-r&&s.y<=y+r){
                    shots.remove(i);hurt(false);
                    if(wait>0||result!=0)return;
                }
                continue;
            }
            if(!boss&&abs(s.x-x)>445){shots.remove(i);continue;}
            boolean used=false,beam=s.kind==BEAM;
            int damage=s.kind==SHELL?5:s.kind==TRACKER||s.kind==MISSILE?3:beam?2:1;
            // 贯穿光束只在越过目标中心的那一帧结算，不能在同一目标里逐帧扣血。
            for(Prop p:props){
                if(p.hp<=0||s.y>p.floor||s.y<p.floor-(p.kind==WALL?84:65))continue;
                if(beam?crosses(s,p.x):abs(p.x-s.x)<p.radius()){
                    demolish(p,damage);
                    if(!beam){used=true;break;}
                }
            }
            if(!used)for(int n=bots.size()-1;n>=0;n--){
                Bot b=bots.get(n);
                if((beam?crosses(s,b.x):abs(s.x-b.x)<26)&&abs(s.y-b.y)<28){
                    hit(b,damage);
                    if(!beam){used=true;break;}
                }
            }
            if(!used&&boss){
                if(turret>0&&abs(s.x-turretX())<36&&abs(s.y-turretY())<36){
                    used=true;turret=max(0,turret-damage);score+=10;
                    if(turret==0){
                        effect(turretX(),turretY(),FIRE,O);fx(3);score+=240;
                        msg("肩炮摧毁  +240  ·  封锁齐射");
                        if(attack==BARRAGE)nextAttack();
                    }else if(sound<=1)fx(2);
                }else if(abs(s.x-coreX())<55&&abs(s.y-coreY())<56){
                    used=true;score+=5;damageHull(damage);
                    if(clearing>0)return;
                }
            }
            if(used){
                if(damage>=3){
                    effect(s.x,s.y,FIRE,O);
                    if(!boss)detonate(s.x,s.y,s.kind==SHELL?128:85,2);
                    if(sound<=2)fx(3);
                }else if(!boss||s.age%3==0)burst(s.x,s.y,Y);
                shots.remove(i);
            }
        }
    }
    private boolean crosses(Bolt s,float u){
        return s.vx>0?s.x>=u&&s.x-s.vx<u:s.x<=u&&s.x-s.vx>u;
    }
    float coreX(){return width()-148+10*sinf(stageTime*.031f);}
    float coreY(){return FLOOR-124+18*sinf((stageTime+level*50)*.032f);}
    float turretX(){return coreX()-68;}
    float turretY(){return coreY()-105;}
    private void beginBoss(){
        boss=true;bots.clear();shots.clear();props.clear();checkpoint=arena()+105;
        plating=10+level*2;turret=6+level;furious=false;
        support=rescued==2?74:0;
        cycle=0;nextAttack();clock+=38;msg("警报   /   "+NAMES[level-1]);fx(21);
    }
    private void damageHull(int damage){
        if(plating>0){
            plating=max(0,plating-damage);hitPlate=4;
            if(plating==0){
                effect(coreX()-55,coreY(),METAL,Y);fx(15);
                msg("外甲击穿  ·  瞄准红色核心");
            }else if(sound<=1)fx(2);
            return;
        }
        bossHp=max(0,bossHp-damage);blink=4;
        if(bossHp==0){winZone();return;}
        if(!furious&&bossHp<=maxBoss()/2){
            furious=true;stun=36;shake=7;
            effect(coreX()+44,coreY()-51,FIRE,O);
            nextAttack();msg("核心过载  ·  "+(turret>0?"跳射拆除肩炮":"肩炮已失效"));fx(21);
        }else if(sound<=1)fx(2);
    }
    private void nextAttack(){
        String seq=PATTERNS[level-1];
        attack=seq.charAt(cycle%seq.length())-'0';
        if(furious&&turret>0&&cycle%2==0)attack=BARRAGE;
        cycle++;clock=max(93,period()-(furious?14:0));phase=0;
        mark=x;
    }
    float secondMark(){
        // 两处落点之间始终留出安全区，边界处也能只按一个方向避开。
        return mark+(mark-arena()<252?215:-215);
    }
    boolean inStrike(float px){
        return abs(px-mark)<52||attack==BARRAGE&&abs(px-secondMark())<52;
    }
    // 落点锁定后按当前方向预测到攻击结束。已在安全处时不要指挥玩家跑进第二束。
    String dodgeHint(){
        if(clock>=48)return "正在锁定落点";
        if(!inStrike(x)){
            if(moving&&!duck){
                int until=clock>0?clock+14:phase;
                for(int i=1;i<=until;i++){
                    float at=clip(x+face*SPEED*i,arena()+32,arena()+472);
                    if(inStrike(at))return face>0?"← 按一次刹停":"→ 按一次刹停";
                }
            }
            return "已避开  ·  保持位置";
        }
        float near=attack==BARRAGE&&abs(x-secondMark())<52?secondMark():mark;
        int dir=x<near?-1:1;
        if(near-57<arena()+32)dir=1;
        else if(near+57>arena()+472)dir=-1;
        String arrow=dir>0?"→":"←";
        if(!moving||duck)return arrow+" 移出落点";
        if(face==dir)return arrow+" 继续移动";
        // 已在跑动，当前方向有出口时无需额外刹停或调头。
        if(near+face*57>=arena()+32&&near+face*57<=arena()+472)
            return face>0?"→ 继续移动":"← 继续移动";
        return arrow+" 连按两次调头";
    }
    // 同时检查前方一格和本格，避免临近断桥时提示跳到下一障碍上。
    String terrainHint(){
        if(boss||wait>0||!ground||y!=FLOOR||duck)return null;
        for(int i=tile(x),n=0;n<2;n++,i+=face){
            char c=site(i);
            if(c!='_'&&c!='^'&&c!='=')continue;
            float d=(center(i)-x)*face;
            if(d<=0||d>225)continue;
            String name=c=='_'?"断桥":c=='^'?"地刺":"电栅";
            if(!moving)return name+"在前  ·  先行进再跳";
            return name+(d>92?"在前  ·  准备起跳":"  ↑  现在跳");
        }
        return null;
    }
    private void mech(){
        if(blink>0)blink--;
        if(hitPlate>0)hitPlate--;
        if(support>0&&--support==0){
            effect(coreX()-50,coreY()-18,FIRE,Y);if(plating>0)damageHull(plating);
            score+=300;msg("救援队空袭  ·  外甲清除  +300");fx(20);
        }
        if(stun>0){stun--;return;}
        if(clock>0){
            clock--;
            if(clock>=48)mark=x;
            if(clock==54)fx(0);
            if(clock==0){phase=attack==LOW?18:attack==HIGH?28:15;fx(20);shake=5;}
        }
        if(clock!=0)return;
        boolean hit=attack==LOW?y>=FLOOR-29:attack==HIGH?y>=FLOOR-57&&!duck:
                inStrike(x);
        if(hit)hurt(false);
        if(phase>0&&--phase==0)nextAttack();
    }
    private void winZone(){
        score+=1200+200*hp;
        shots.clear();clearing=136;
        effect(coreX(),coreY(),FIRE,Y);shake=10;fx(20);
        note=level==8?"裂隙已封闭":"战区解除封锁";
        tip=0;
    }
    private void celebrate(){
        if(clearing==70){effect(coreX(),coreY()+28,FIRE,Y);shake=10;fx(20);}
        if(clearing%11==0&&clearing>70){
            effect(coreX()+rand(208)-104,coreY()+rand(230)-138,FIRE,clearing%2==0?O:Y);fx(3);
        }
        if(clearing==68&&level<8)fx(7);
        if(--clearing==0){
            if(level==8){end(true);return;}
            level++;hp=min(HULL,hp+2);load();
        }
    }
    @Override public void step(){
        if(tip>0)tip--;
        if(shake>0)shake--;
        if(collapse>0&&collapse<80){
            collapse++;
            if(collapse%13==0&&collapse<=52){
                int u=center(OUTPOSTS[level-1][3]);
                effect(u+rand(127)-63,FLOOR-160+collapse*2,FIRE,O);fx(3);
            }
        }
        if(slash>0)slash--;
        if(land>0)land--;
        if(brake>0)brake--;
        if(turn>0)turn--;
        if(flinch>0)flinch--;
        if(mount>0)mount--;
        for(int i=bursts.size()-1;i>=0;i--){
            Spark s=bursts.get(i);
            if(++s.age>(s.style==FLASH?21:s.style==DUST?15:41))bursts.remove(i);
        }
        if(clearing>0){celebrate();return;}
        if(wait>0){wait--;return;}
        stageTime++;
        if(inv>0)inv--;
        if(flash>0)flash--;
        if(smoke>0)smoke--;
        if(streak>0)streak--;
        if(ride==0&&ammo>0&&--ammo==0)gun=0;
        move();
        if(result!=0||wait>0){hud();return;}
        encounters();collect();
        if(boss)mech();else machines();
        if(wait==0&&result==0){if(slash<6)shoot();ballistics();}
        hud();
    }
    @Override public void paint(P p){RiftArt.scene(p,this);}
    @Override public void cover(P p){RiftArt.cover(p);}
}
