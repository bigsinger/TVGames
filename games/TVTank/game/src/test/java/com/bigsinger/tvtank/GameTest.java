package com.bigsinger.tvtank;

import java.io.*;
import java.util.Arrays;
import java.util.Random;
import static com.bigsinger.tvtank.Game.*;
import static com.bigsinger.tvtank.Battlefield.*;

/** 通过 JUnit 运行的纯 Java 规则回归，不依赖 Android 设备。 */
public final class GameTest {
    static void check(boolean ok,String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    static Game empty(int mode) {
        Game g=new Game(mode,1,123);
        g.foes.clear();
        g.item=-1;
        g.spawnWait=1000;
        g.player.shield=0;
        return g;
    }

    static void reachability() {
        for(int m=0;m<MODE_COUNT;m++) for(int stage=1;stage<=160;stage++) {
            Battlefield b=new Battlefield(m,stage);
            boolean[] seen=new boolean[W*H];
            seen[W*12+5]=true;
            for(int loop=0;loop<W*H;loop++) {
                boolean change=false;
                for(int p=0;p<W*H;p++) if(seen[p]) for(int d=0;d<4;d++) {
                    int x=p%W+DX[d],y=p/W+DY[d],i=y*W+x;
                    if(inside(x,y) && !seen[i] && (b.land[i]==BRICK || !b.blocks(i))) {
                        change=true;seen[i]=true;
                    }
                }
                if (!change) break;
            }
            check(seen[1] && seen[15] && ((m==TEAM||m==PAIR)?seen[W+8]:seen[8]),"出生点阻断 "+m+" "+stage);
            if (m==FLAGS) for (int p:FLAG_CELLS) check(seen[p],"旗帜阻断 "+stage);
        }
    }

    static void shoot(Game g,int kind) {
        g.foes.clear();
        g.foes.add(new Tank(kind,(int)g.player.x,11,1));
        g.foes.get(0).cooldown=100;
        g.player.cooldown=0;
        g.step(-1,true);
        for(int i=0;i<3;i++) g.step(-1,false);
    }

    static void outcomes() {
        Game g=empty(GUARD);
        g.quota=1;
        shoot(g,SCOUT);
        check(g.state==CLEARED && g.score==600,"守卫过关");
        for(int i=0;i<120;i++) g.step(-1,false);
        check(g.level==2 && g.state==ACTIVE && g.kills==0,"切换地图");
        g=empty(GUARD);
        g.map.land[HOME-W]=ROAD;
        for(int i=0;i<3;i++) {
            Tank enemy=new Tank(SCOUT,8,11,1);
            g.fire(enemy); g.step(-1,false); g.step(-1,false); g.step(-1,false);
        }
        check(g.coreLost && g.ended(),"失守");
        g=empty(FLAGS);
        for(int p:FLAG_CELLS) {g.player.x=p%W; g.player.y=p/W; g.step(-1,false);}
        check(g.flags==7 && g.state==ACTIVE,"夺旗待返回");
        g.player.x=7; g.player.y=12; g.step(-1,false);
        check(g.state==CLEARED,"夺旗过关");
        g=empty(DUEL);
        for(int i=0;i<3;i++) shoot(g,RIVAL);
        check(g.rounds==3 && g.state==CLEARED,"对决三胜");
        g=new Game(BOSS,1,33);
        check(g.foes.size()==2&&g.foes.get(1).kind==TITAN,"双车出生");
        g.player.shield=9000;
        for(int i=0;i<2800;i++)g.step(-1,true);
        check(g.state==ACTIVE&&g.foes.size()>0,"原地连射不能过关");
        for(Tank f:g.foes)check(f.kind==TITAN,"不能出现护卫");
        g=empty(BOSS);g.freeze=500;
        g.foes.add(new Tank(TITAN,8,11,1));g.foes.add(new Tank(TITAN,5,11,1));
        for(int i=0;i<80;i++)g.step(-1,true);
        check(g.foes.get(0).hp==1,"正面挡炮");
        g.foes.get(0).dir=1;
        for(int i=0;i<40;i++)g.step(-1,true);
        check(g.state==ACTIVE&&g.foes.size()==1,"第一辆不能结算");
        g.player.x=5;g.foes.get(0).dir=0;
        for(int i=0;i<40;i++)g.step(-1,true);
        check(g.state==CLEARED&&g.score==3500,"侧后击破两车");
        g=empty(TEAM);g.freeze=4400;
        for(int i=0;i<1750;i++)g.step(-1,false);
        check(g.ally!=null&&g.ally.travel>0&&g.forts[0]+g.forts[1]<6,"队友会拆塔");
        check(g.forts[2]==4,"僚车不能代打总部");
        g.player.x=8;
        for(int i=0;i<1900&&g.state==ACTIVE;i++)g.step(-1,true);
        check(g.state==CLEARED,"联手破阵");
        g=empty(RUSH); shoot(g,SCOUT); shoot(g,SCOUT);
        check(g.score==300 && g.remaining>5400 && g.chain==2,"连击奖励");
        g.remaining=1; g.step(-1,false);
        check(g.state==TIME_UP,"时间结算");
        g=empty(DUEL);
        for(int i=0;i<3;i++) {
            g.player.shield=0;
            g.fire(new Tank(RIVAL,8,11,1));
            for(int j=0;j<5;j++) g.step(-1,false);
        }
        check(g.state==LOST && g.defeats==3,"对决三负");
    }

    static void powerups() {
        Game g=empty(GUARD);
        for(int i=0;i<6;i++) {
            g.item=i; g.itemPos=cell(g.player.x,g.player.y); g.itemTime=60;
            if (i==BOMB) g.foes.add(new Tank(SCOUT,1,0,1));
            g.step(-1,false);
        }
        check(g.power==2 && g.player.shield>0 && g.freeze>0 && g.kills==1 &&
                g.lives==4 && g.fortify>0 && g.map.land[WALL[0]]==STEEL,"道具效果");
        for(int i=0;i<720;i++) g.step(-1,false);
        check(g.fortify==0 && g.map.land[WALL[0]]==BRICK,"加固到期");
        g.map.hit(WALL[0],0,1);
        check(g.map.bricks[WALL[0]]==3,"半砖");
        g.map.hit(WALL[0],0,1);
        check(g.map.land[WALL[0]]==ROAD,"破砖");
    }

    static byte[] serialize(Profile p) throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ObjectOutputStream out=new ObjectOutputStream(bytes)) { out.writeObject(p); }
        return bytes.toByteArray();
    }

    static void fireSettings() throws Exception {
        Profile phone=new Profile();
        phone.open(false);
        phone.step(-1,false);
        check(phone.automatic() && phone.game().shells.size()==1,"无按键的首局也会自动开火");
        Profile noPreference=(Profile)new ObjectInputStream(new ByteArrayInputStream(serialize(phone))).readObject();
        check(noPreference.automatic(),"未设置开火偏好的快照默认连发");
        for (int mode=0;mode<MODE_COUNT;mode++) {
            Profile p=new Profile(); p.selected=mode; p.open(false);
            check(p.automatic(),"各模式默认自动开火");
            Game reference=new Game(mode,p.speed,p.game().id);
            for (int i=0;i<300;i++) {
                int direction=i<60?-1:(i/40)%4;
                p.step(direction,i%2==0 && i>60);
                reference.step(direction,true,-1,true);
                check(p.game().shells.size()==reference.shells.size() &&
                        p.game().player.cooldown==reference.player.cooldown &&
                        p.game().score==reference.score,"自动和长按射速一致");
                if (i==0) check(p.game().player.cooldown>0,"静止也会自动开火");
            }
            p.toggleFire();
            p.menu();
            Profile loaded=(Profile)new ObjectInputStream(new ByteArrayInputStream(serialize(p))).readObject();
            loaded.selected=(mode+1)%MODE_COUNT;
            loaded.open(false);
            loaded.step(0,false);
            check(!loaded.automatic() && loaded.game().player.cooldown==0,"跨模式与重启保留手动设置");
            for (Shell s:loaded.game().shells)
                check(!s.friendly || s.assist,"手动模式未按开火时只有队友能发射友军炮弹");
            loaded.step(0,true);
            check(loaded.game().player.cooldown>0,"关闭自动后仍能手动开火");
            loaded.toggleFire();
            Profile saved=(Profile)new ObjectInputStream(new ByteArrayInputStream(serialize(loaded))).readObject();
            check(saved.automatic(),"重启保留自动设置");
        }
    }

    static void scores() throws Exception {
        Profile p=new Profile(); p.open(false);
        p.game().score=100; p.update(); p.update();
        p.game().score=500; p.update();
        check(p.total==500 && p.top[1]==null,"同局去重");
        p.menu(); p.selected=FLAGS; p.open(false);
        p.game().score=700; p.menu(); p.selected=GUARD; p.open(false);
        check(p.total==1200 && p.game().score==500 && p.top[0].mode==FLAGS,"跨模式");
        p.game().score=800; p.update(); p.open(true);
        check(p.total==1500 && p.game().score==0 && p.top[0].score==800 && p.top[2]==null,"重开");
        for(int m=0;m<MODE_COUNT;m++) {
            p.selected=m; p.open(true);
            for(int i=0;i<132;i++) p.game().step(i<25?0:1,i%8==0);
            p.update();
            Profile restored=(Profile)new ObjectInputStream(new ByteArrayInputStream(serialize(p))).readObject();
            for(int i=0;i<700;i++) {
                p.game().step(i/80%4,i%6==0); restored.game().step(i/80%4,i%6==0);
            }
            restored.update();p.update();
            check(Arrays.equals(serialize(p),serialize(restored)),"快照前后模拟结果 "+m);
        }
    }

    @org.junit.Test public void cooperativeReinforcements() {
        for (int seed=1;seed<=40;seed++) {
            Game g=new Game(TEAM,1,seed);
            check(g.foes.size()==4 && g.ally!=null,"协同开局四敌");
            for (Tank foe:g.foes) check(g.free(foe,foe.x,foe.y),"出生不重叠");
            g.spawnWait=1;
            g.step(-1,false);
            check(g.spawned==4 && g.spawnWait==1,"首关上限");
            g.foes.clear();
            g.step(-1,false);
            check(g.spawned==5 && g.foes.size()==1 && g.spawnWait==157,"补员间隔");
            check(g.foes.get(0).x!=8,"总部不可出车");
            g.state=CLEARED; g.level=2; g.transition=1;
            g.step(-1,false);
            g.spawnWait=1; g.step(-1,false);
            check(g.foes.size()==5,"第三关增至五敌");
            g.spawnWait=1; g.level=1000; g.step(-1,false);
            check(g.foes.size()==5,"高关仍限五辆");
        }
        for (int mode:new int[]{GUARD,FLAGS,RUSH}) {
            Game g=new Game(mode,1,8);
            check(g.foes.size()==3 && g.spawnWait==210,"其他模式出生不变");
        }
    }

    private static void bombard(Game g,int target){
        Shell shell=new Shell(g.ally,0,1);
        shell.x=FORTS[target]%W;shell.y=FORTS[target]/W+.1f;shell.dir=0;
        g.shells.add(shell);g.step(-1,false,-1,false);
    }
    @org.junit.Test public void localPair(){
        Game g=empty(PAIR);
        for(int i=0;i<65;i++)g.step(-1,false,-1,false);
        check(g.ally.travel==0&&g.shells.isEmpty(),"真人席位不能由电脑代打");
        g.item=STAR;g.itemPos=cell(g.ally.x,g.ally.y);g.itemTime=90;
        g.step(-1,false,-1,false);
        check(g.power==1&&g.secondPower==2,"2P 独立升级");
        g.step(0,true,0,true);
        check(g.shells.size()==2&&g.shells.get(0).assist!=g.shells.get(1).assist,"两人独立发射");
        check(g.ally.travel>0&&g.player.travel>0,"两人可以同时移动");
        g.shells.clear();g.ally.shield=0;
        Shell hit=new Shell(new Tank(SCOUT,11,11,1),0,1);
        hit.x=g.ally.x;hit.y=g.ally.y;g.shells.add(hit);g.step(-1,false,-1,false);
        check(g.lives==4&&g.ally.shield>0&&g.secondPower==1,"2P 消耗共享生命，单独复活");
        bombard(g,2);check(g.forts[2]==4,"总部封锁");
        for(int i=0;i<3;i++){bombard(g,0);bombard(g,1);}
        for(int i=0;i<4;i++)bombard(g,2);
        check(g.state==CLEARED,"2P 也能拆塔攻下总部");
        for(int i=0;i<125;i++)g.step(-1,false,-1,false);
        check(g.level==2&&g.lives==5&&g.ally!=null,"共同前往下一关");
    }
    static void stress() {
        Random r=new Random(321);
        for(int speed=0;speed<3;speed++) for(int m=0;m<MODE_COUNT;m++) {
            Game g=new Game(m,speed,r.nextLong());
            g.level=10000;
            for(int kind=SCOUT;kind<=TITAN;kind++)
                check(g.enemySpeed(new Tank(kind,1,1,1))<=CAPS[speed],"限速");
            for(int i=0;i<20000;i++) {
                if(g.ended()) g=new Game(m,speed,r.nextLong());
                g.step((i/45)%4,r.nextInt(3)==0,(i/32)%4,i%2==0);
                if(m==PAIR)check(g.ally!=null&&inside(Math.round(g.ally.x),Math.round(g.ally.y)),"2P 越界");
                check(inside(Math.round(g.player.x),Math.round(g.player.y)),"玩家越界");
                check(g.foes.size()<=5 && g.shells.size()<=30,"对象数量");
                for(Tank t:g.foes) {
                    check(inside(Math.round(t.x),Math.round(t.y)) && !g.map.blocks(cell(t.x,t.y)),"敌人越界");
                }
            }
        }
    }

    @org.junit.Test
    public void regression() throws Exception { main(new String[0]); }

    public static void main(String[] args) throws Exception {
        Profile legacy=new Profile();
        legacy.slots=new Game[5];legacy.total=7200;legacy.slots[BOSS]=new Game(BOSS,1,72);
        legacy.slots[BOSS].twins=false;legacy.slots[BOSS].foes.remove(1);
        legacy.slots[BOSS].foes.add(new Tank(SCOUT,1,0,1));
        Profile migrated=(Profile)new ObjectInputStream(new ByteArrayInputStream(serialize(legacy))).readObject();
        check(migrated.slots.length==MODE_COUNT&&migrated.total==7200&&migrated.slots[BOSS].foes.get(1).kind==TITAN,"旧档迁移");
        reachability(); outcomes(); powerups(); fireSettings(); scores(); stress();
        System.out.println("OK: 1120 maps, objectives, pickups, auto/manual fire, snapshots, scores, 420000 simulation steps");
    }

    @org.junit.Test public void iceCannotRenewMomentumAfterRelease(){
        Game g=empty(FLAGS);Arrays.fill(g.map.land,ICE);
        g.step(1,false);float x=g.player.x;
        for(int i=0;i<60;i++)g.step(-1,false);
        check(g.slide==0&&Math.abs(g.player.x-x-.5175f)<.001f,"冰面松手只滑九帧");
    }
    @org.junit.Test public void frozenShellCanBeInterceptedRegardlessOfOrder(){
        for(int i=0;i<2;i++){
            Game g=empty(GUARD);g.freeze=90;
            Shell friend=new Shell(g.player,0,1),enemy=new Shell(new Tank(SCOUT,5,11,1),0,1);
            g.shells.add(i==0?friend:enemy);g.shells.add(i==0?enemy:friend);
            for(int j=0;j<3;j++)g.step(-1,false);
            check(g.shells.isEmpty()&&g.lives==3&&g.effects.size()==1,"冻结炮弹相消");
        }
    }
}
