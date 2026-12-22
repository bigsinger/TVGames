package com.bigsinger.tvtank;

import java.io.Serializable;
import java.util.ArrayList;
import static com.bigsinger.tvtank.Battlefield.*;

/** 逻辑固定为每秒 60 步，所有冷却和移动均只随模拟时间前进。 */
final class Game implements Serializable {
    private static final long serialVersionUID = 1L;
    static final int GUARD=0, FLAGS=1, DUEL=2, RUSH=3, BOSS=4, TEAM=5, PAIR=6, MODE_COUNT=7;
    static final int[] FORTS={2*W+3,2*W+13,8};
    static final int[] FLAG_CELLS = { 2*W+1, 4*W+8, 2*W+15 };
    static final int[] DX = {0,1,0,-1}, DY = {-1,0,1,0};
    static final float[] CAPS = {1.55f, 2.05f, 2.55f};
    static final int STAR=0, SHIELD=1, CLOCK=2, BOMB=3, HEART=4, TOOL=5;
    static final int SHOT=1, HIT=2, BOOM=3, BONUS=4, WIN=5, LOSE=6;
    static final int ACTIVE=0, CLEARED=1, LOST=2, TIME_UP=3;
    static final int SCOUT=1, FAST=2, HEAVY=3, RIVAL=4, TITAN=5, ALLY=6;
    static final float SALVO_OFFSET=.78f;
    static final int TRACK=0, FLANK=1, EVADE=2, AIM=3, BREAK=4;
    static final int HUNTER=0, INTERCEPTOR=1, SENTINEL=2;

    static final class Tank implements Serializable {
        private static final long serialVersionUID = 1L;
        float x,y,travel;
        int kind, dir, hp, vent, cooldown, shield, flash, plan, steps, burst, recoil;
        boolean bonus;
        Tank(int type, int col, int row, int health) {
            x=col; y=row; kind=type; hp=health; dir=type==0?0:2;
        }
        void tick() {
            if (shield>0) shield--;
            if (flash>0) flash--;
            if (recoil>0) recoil--;
            if (cooldown>0) cooldown--;
        }
    }

    static final class Shell implements Serializable {
        private static final long serialVersionUID = 1L;
        float x,y;
        int dir,power;
        boolean friendly, assist;
        Shell(Tank t, float offset, int damage) {
            dir=t.dir; assist=t.kind==ALLY; friendly=t.kind==0||assist; power=damage;
            x=t.x+DX[dir]*.32f+DY[dir]*offset;
            y=t.y+DY[dir]*.32f+DX[dir]*offset;
        }
    }

    static final class Impact implements Serializable {
        private static final long serialVersionUID = 1L;
        float x,y;
        int age,points;
        Impact(float x, float y, int points) { this.x=x; this.y=y; this.points=points; }
    }

    final int mode;
    final long id;
    int speed, level=1, state, time, transition, lives=3, power=1, armor=3;
    int score, kills, spawned, quota, spawnWait, freeze, fortify, slide;
    int flags, rounds, defeats, remaining=90*60, chain, comboTime, bossHp;
    int item=-1, itemPos, itemTime, drops, messageTime;
    String message="";
    boolean coreLost;
    Battlefield map;
    Tank player,ally;
    int[] forts;
    int repair,objective;
    int secondPower=1,secondSlide;
    boolean assault(){return mode==TEAM||mode==PAIR;}
    boolean twins;
    final ArrayList<Tank> foes = new ArrayList<>();
    final ArrayList<Shell> shells = new ArrayList<>();
    final ArrayList<Impact> effects = new ArrayList<>();
    private int random;
    transient int sound;
    transient Pilot pilot;

    Game(int mode, int speed, long id) {
        this.mode=mode; this.speed=speed; this.id=id;
        random=(int)(id ^ (id>>>32));
        if(mode==PAIR)lives=5;
        nextMap();
    }

    int choose(int n) {
        random=random*1664525+1013904223;
        return (random>>>1)%n;
    }

    private void nextMap() {
        map=new Battlefield(mode,level);
        if(mode==PAIR){ally=null;secondSlide=0;if(level>1)lives=Math.min(6,lives+1);}
        foes.clear(); shells.clear(); effects.clear();
        armor=3; state=ACTIVE; item=-1;
        time=spawned=kills=flags=rounds=defeats=freeze=fortify=transition=slide=messageTime=0;
        quota=12+Math.min(8,level-1);
        bossHp=6+Math.min(4,level-1);
        if (mode==DUEL) {
            lives=3;
            startRound();
        } else {
            respawn();
            if (mode==BOSS) {
                twins=true;spawn(4,TITAN);spawn(12,TITAN);
                foes.get(1).cooldown+=55;
                notice("正面装甲  ·  绕到侧后开火");
            } else {
                if (assault()) {
                    forts=new int[]{3,3,4};repair=0;objective=choose(2);
                    if(mode==PAIR)respawnSecond();else deploy();
                    spawn(8,HEAVY);foes.get(0).y=3;
                    notice(mode==PAIR?"分路拆塔  ·  合攻总部":"联手击破两座红塔，再攻总部");
                } else spawn(8,SCOUT);
                spawn(1,SCOUT); spawn(15,FAST);
                // 把额外的侦察车布在友军进攻的一翼，分担玩家与队友的两路火力。
                if (assault()) spawn(objective==0?5:11,SCOUT);
                if(mode==PAIR)spawn(objective==0?11:5,SCOUT);
            }
            spawnWait=mode==PAIR?130:mode==TEAM?165:210;
        }
        if (mode!=DUEL) {
            item=STAR; itemPos=9*W+5;
            map.land[itemPos]=ROAD;
            itemTime=840;
        }
    }

    void upgradeSiege() {
        if (mode!=BOSS || twins || state!=ACTIVE) return;
        for (int i=foes.size()-1;i>=0;i--) if (foes.get(i).kind!=TITAN) foes.remove(i);
        for (int i=shells.size()-1;i>=0;i--) if (!shells.get(i).friendly) shells.remove(i);
        for (int i=0;i<W && foes.size()<2;i++) {
            int x=(12+i)%W;
            if (free(null,x,0)) spawn(x,TITAN);
        }
        twins=true;
    }
    private void deploy() {
        for (int i=0;i<W;i++) {
            int x=((objective==0?4:12)+i)%W;
            if (free(null,x,12)) {ally=new Tank(ALLY,x,12,3);ally.dir=0;ally.shield=45;return;}
        }
    }
    private void startRound() {
        shells.clear(); foes.clear(); freeze=0; slide=0;
        respawn();
        spawn(8,RIVAL);
        foes.get(0).shield=75;
        foes.get(0).cooldown=100;
    }

    int opponent() { return (level-1+rounds+defeats)%3; }

    private void respawnSecond(){
        for(int i=0;i<W;i++){
            int col=(11+i)%W;
            if(free(ally,col,12)){
                ally=new Tank(ALLY,col,12,1);ally.dir=0;ally.shield=150;secondSlide=0;
                return;
            }
        }
    }
    private void respawn() {
        int x=mode==GUARD || mode==FLAGS || mode==PAIR ? 5 : 8;
        for (int i=0;i<W;i++) {
            int col=(x+i)%W;
            if (free(player,col,12)) { x=col; break; }
        }
        player=new Tank(0,x,12,1);
        player.shield=150;
    }

    private void spawn(int x,int type) {
        Tank t=new Tank(type,x,0,type==TITAN ? bossHp : type==HEAVY ? 2 : 1);
        t.bonus=type<RIVAL && (spawned+2)%4==0;
        t.cooldown=60+choose(100);
        t.shield=36;
        foes.add(t); spawned++;
    }

    private static final int[] GATES={1,8,15}, TEAM_GATES={1,5,11,15};
    private void reinforce() {
        if (mode==BOSS || mode==DUEL || (mode==GUARD && spawned>=quota)) return;
        int limit=mode==RUSH||mode==PAIR ? 5 : Math.min(5,(mode==TEAM?4:3)+level/3);
        if (foes.size()>=limit || --spawnWait>0) return;
        int[] gates=assault()?TEAM_GATES:GATES; // 协同模式中央是总部
        int offset=choose(gates.length);
        for (int i=0;i<gates.length;i++) {
            int x=gates[(i+offset)%gates.length];
            if (!free(null,x,0) || Math.abs(player.x-x)+player.y<2) continue;
            if (ally!=null && Math.abs(ally.x-x)+ally.y<2) continue;
            int kind=(spawned%5==4) ? HEAVY : choose(3)==0 ? FAST : SCOUT;
            spawn(x,kind);
            spawnWait=Math.max(105,205-8*Math.min(level,13))+(1-speed)*20;
            if (assault()) spawnWait=Math.max(90,spawnWait*(mode==PAIR?3:4)/5);
            return;
        }
    }

    float enemySpeed(Tank t) {
        float base=t.kind==ALLY?2.0f:t.kind==FAST?1.76f:t.kind==RIVAL?2.05f:t.kind==TITAN?1.18f:1.32f;
        if (t.kind==RIVAL && opponent()==SENTINEL) base-=.35f;
        return Math.min(CAPS[speed],base+.08f*Math.min(level-1,9)+(speed-1)*.27f);
    }

    boolean free(Tank t,float x,float y) {
        if (x<0 || x>W-1 || y<0 || y>H-1) return false;
        for (int k=0;k<4;k++) {
            if (map.blocks(cell(x+((k&1)==0?-.38f:.38f),y+(k<2?-.38f:.38f)))) return false;
        }
        return !occupied(t,x,y);
    }

    boolean occupied(Tank t,float x,float y) {
        if (ally!=null && t!=ally && near(ally,x,y,.82f)) return true;
        if (t!=player && player!=null && near(player,x,y,.82f)) return true;
        for (int i=0;i<foes.size();i++) {
            Tank f=foes.get(i);
            if (t!=f && near(f,x,y,.82f)) return true;
        }
        return false;
    }

    static boolean near(Tank t,float x,float y,float size) {
        return Math.abs(t.x-x)<size && Math.abs(t.y-y)<size;
    }

    boolean move(Tank t,float step) {
        float x=t.x+DX[t.dir]*step, y=t.y+DY[t.dir]*step;
        if (!free(t,x,y)) return false;
        t.x=x; t.y=y; t.travel+=step;
        return true;
    }

    private int drive(Tank player,int direction,int slide) {
        boolean gliding=direction<0 && slide>0;
        if (gliding) { direction=player.dir; slide--; }
        else slide=0;
        if (direction<0) return 0;
        player.dir=direction;
        // 转弯时辅助对准巷口，避免单键遥控器在半格处卡墙。
        boolean vertical=DX[direction]==0;
        float side=vertical?player.x:player.y;
        float delta=Math.round(side)-side;
        if (Math.abs(delta)<.30f) {
            float nudge=Math.signum(delta)*Math.min(.10f,Math.abs(delta));
            float x=player.x+(vertical?nudge:0), y=player.y+(vertical?0:nudge);
            if (free(player,x,y)) { player.x=x; player.y=y; }
        }
        if(!move(player,3.45f/60))return 0;
        if(!gliding && map.land[cell(player.x,player.y)]==ICE)slide=9;
        return slide;
    }

    void fire(Tank t) {
        if (t.cooldown>0) return;
        boolean second=mode==PAIR&&t==ally;
        boolean ours=t==player||second;
        int strength=second?secondPower:power;
        if (ours) {
            int count=0;
            for (int i=0;i<shells.size();i++) if (shells.get(i).friendly&&shells.get(i).assist==second) count++;
            if (count>=strength+1) return;
        }
        t.recoil=4;
        shells.add(new Shell(t,0,ours?strength:1));
        if (t.kind==TITAN) {
            t.vent=48;
            shells.add(new Shell(t,SALVO_OFFSET,1));
            shells.add(new Shell(t,-SALVO_OFFSET,1));
        }
        t.cooldown=ours ? 23-strength*4 : Math.max(62,116-4*Math.min(level,10))-speed*8+choose(36);
        if (t.kind==ALLY&&!second) t.cooldown=38+choose(14);
        if (t.kind==RIVAL) t.cooldown=(opponent()==SENTINEL?45:56)+choose(28);
        if (ours) sound=Math.max(sound,SHOT);
    }

    void step(int direction,boolean trigger) {step(direction,trigger,-1,false);}
    void step(int direction,boolean trigger,int other,boolean otherFire) {
        if (state==CLEARED) {
            if (--transition<=0) { level++; nextMap(); }
            return;
        }
        if (state!=ACTIVE) return;
        time++;
        if (messageTime>0) messageTime--;
        if (comboTime>0 && --comboTime==0) chain=0;
        if (mode==RUSH && --remaining==0) { state=TIME_UP; sound=WIN; return; }
        if (item>=0 && --itemTime==0) item=-1;
        if (fortify>0 && --fortify==0) reinforceWall(BRICK);
        if (freeze>0) freeze--;
        for (int i=effects.size()-1;i>=0;i--) if (++effects.get(i).age>=38) effects.remove(i);
        player.tick();
        slide=drive(player,direction,slide);
        if (trigger) fire(player);
        collect(player);
        if(mode==PAIR){
            ally.tick();secondSlide=drive(ally,other,secondSlide);
            if(otherFire)fire(ally);
            collect(ally);
        }
        if (state!=ACTIVE) return;
        if (mode==TEAM) {
            if (ally==null && --repair<=0) deploy();
            if (pilot==null) pilot=new Pilot();
            if (ally!=null) pilot.act(this,ally);
        }
        if (freeze==0) {
            reinforce();
            if (pilot==null) pilot=new Pilot();
            for (int i=0;i<foes.size();i++) pilot.act(this,foes.get(i));
        }
        for (int i=shells.size()-1;i>=0 && state==ACTIVE;i--) {
            Shell s=shells.get(i);
            if (s.dir<0) { shells.remove(i); continue; }
            if (!s.friendly && freeze>0) continue;
            float distance=(s.friendly?9+(mode==PAIR&&s.assist?secondPower:power):5+speed*.70f)/60;
            s.x+=DX[s.dir]*distance; s.y+=DY[s.dir]*distance;
            if (impact(s,i)) {
                if (shells.isEmpty()) break; // 对决换轮清空炮弹
                shells.remove(i);
            }
        }
        if (mode==GUARD && kills>=quota && state==ACTIVE) clear();
    }

    private boolean impact(Shell s,int index) {
        if (!inside(Math.round(s.x),Math.round(s.y))) return true;
        int at=cell(s.x,s.y);
        int tile=map.land[at];
        if (tile==BRICK || tile==STEEL) {
            if (tile!=STEEL || fortify==0 || !onWall(at)) map.hit(at,s.dir,s.power);
            spark(s.x,s.y);
            return true;
        }
        if (tile==CORE) {
            if (assault() && s.friendly) {
                for (int i=0;i<3;i++) if (at==FORTS[i]) {
                    if (i==2&&(forts[0]+forts[1]>0||(s.assist&&mode==TEAM))) {
                        if ((!s.assist||mode==PAIR) && messageTime==0) notice("先击毁左右两座防御塔");
                        break;
                    }
                    if (--forts[i]==0) {
                        map.land[at]=ROAD;
                        effects.add(new Impact(at%W,at/W,400));score+=400;sound=BOOM;
                        if (i==2) clear();
                        else {
                            objective=1-i;
                            notice(forts[0]+forts[1]==0?(mode==PAIR?"总部解锁  ·  全力进攻":"总部解锁  ·  由你发起总攻"):"外塔已破  ·  转向另一侧");
                        }
                    }
                    break;
                }
            }
            if (!s.friendly && mode==GUARD && --armor==0) {
                coreLost=true; lost();
            }
            spark(s.x,s.y);
            return true;
        }
        // 冻结的敌弹不会主动进入碰撞检测。由运动中的友弹检查两种生成顺序。
        int limit=freeze>0&&s.friendly?shells.size():index;
        for (int j=0;j<limit;j++) {
            Shell other=shells.get(j);
            if (other.dir>=0 && other.friendly!=s.friendly && Math.abs(other.x-s.x)<.26f && Math.abs(other.y-s.y)<.26f) {
                if(j>index)shells.remove(j);
                else other.dir=-1;
                spark(s.x,s.y);
                return true;
            }
        }
        if (s.friendly) {
            for (int i=0;i<foes.size();i++) {
                Tank f=foes.get(i);
                if (!near(f,s.x,s.y,f.kind==TITAN?.60f:.46f)) continue;
                if (f.kind==TITAN && s.dir==(f.dir+2)%4) {
                    if (messageTime==0) notice("正面弹开  ·  攻击侧后");
                    spark(s.x,s.y);return true;
                }
                if (f.shield==0 && --f.hp<=0) destroy(i);
                else { f.flash=7; spark(s.x,s.y); }
                return true;
            }
        } else if (ally!=null && near(ally,s.x,s.y,.45f)) {
            if (ally.shield==0 && mode==PAIR) {
                effects.add(new Impact(ally.x,ally.y,0));sound=BOOM;
                if(--lives<=0)lost();
                else{secondPower=Math.max(1,secondPower-1);respawnSecond();notice("2P 增援  ·  剩余 "+lives);}
                return true;
            }
            if (ally.shield==0) {
                if (--ally.hp==0) {
                    effects.add(new Impact(ally.x,ally.y,0));ally=null;repair=240;
                    notice("僚车抢修中  ·  四秒后归队");
                } else {ally.flash=10;ally.shield=45;}
            }
            spark(s.x,s.y);return true;
        } else if (near(player,s.x,s.y,.45f)) {
            if (player.shield==0) {
                effects.add(new Impact(player.x,player.y,0)); sound=BOOM;
                if (--lives<=0) { if (mode==DUEL) defeats++; lost(); }
                else if (mode==DUEL) { defeats++; startRound(); notice("对手得分"); }
                else { power=Math.max(1,power-1); respawn(); slide=0;
                    if(mode==PAIR)notice("1P 增援  ·  剩余 "+lives); }
            } else spark(s.x,s.y);
            return true;
        }
        return false;
    }

    private void spark(float x,float y) {
        effects.add(new Impact(x,y,-1)); sound=Math.max(sound,HIT);
    }

    private void destroy(int i) {
        Tank f=foes.remove(i); kills++;
        int points=f.kind==TITAN?1500:f.kind==RIVAL?500:f.kind==HEAVY?300:f.kind==FAST?200:100;
        if (mode==RUSH) {
            chain=Math.min(chain+1,5); comboTime=240;
            remaining+=60; points*=chain;
        }
        score+=points;
        effects.add(new Impact(f.x,f.y,points)); sound=BOOM;
        if (mode==DUEL) {
            if (++rounds==3) clear();
            else { startRound(); notice("我方得分"); }
        } else if (f.kind==TITAN) {
            if (foes.isEmpty()) clear();else notice("击破一辆  ·  还剩一辆");
        }
        else if (f.bonus && item<0) {
            itemPos=cell(f.x,f.y);
            itemTime=780;
            item=(++drops)%6;
            if (item==TOOL && mode!=GUARD) item=STAR;
        }
    }

    void notice(String text) { message=text; messageTime=95; }

    private void collect(Tank collector) {
        int p=cell(collector.x,collector.y);
        if (mode==FLAGS) {
            for (int i=0;i<3;i++) if ((flags&(1<<i))==0 && p==FLAG_CELLS[i]) {
                flags|=1<<i; score+=350; sound=BONUS;
                notice(flags==7 ? "返回蓝色基地" : "夺旗  +350");
            }
            if (flags==7 && near(player,8,12,1.15f)) { clear(); return; }
        }
        if (item<0 || p!=itemPos) return;
        int type=item; item=-1; score+=100; sound=BONUS;
        switch (type) {
            case STAR:
                if(collector==ally){secondPower=Math.min(3,secondPower+1);notice("2P 火力  Lv."+secondPower);}
                else{power=Math.min(3,power+1);notice((mode==PAIR?"1P ":"")+"火力  Lv."+power);}
                break;
            case SHIELD: collector.shield=540; notice("无敌护盾"); break;
            case CLOCK: freeze=360; notice("敌军冻结"); break;
            case BOMB:
                for (int i=foes.size()-1;i>=0;i--) {
                    Tank t=foes.get(i);
                    if (t.kind!=TITAN || (t.hp-=3)<=0) destroy(i);
                }
                notice("全屏轰炸"); break;
            case HEART: lives=Math.min(6,lives+1); notice("增援到达"); break;
            case TOOL: armor=3; fortify=720; reinforceWall(STEEL); notice("基地加固"); break;
        }
    }

    private boolean onWall(int p) {
        for (int w:WALL) if (w==p) return true;
        return false;
    }

    private void reinforceWall(int material) {
        for (int w:WALL) if (!near(player,w%W,w/W,.9f) && !occupied(null,w%W,w/W)) {
            map.land[w]=material; map.bricks[w]=15;
        }
    }

    private void clear() {
        score+=500; sound=WIN; state=CLEARED; transition=115;
    }

    private void lost() { sound=LOSE; state=LOST; }

    boolean ended() { return state==LOST || state==TIME_UP; }
}
