package com.bigsinger.tvrift;

import com.bigsinger.arcade.Game;
import org.junit.Test;

import static com.bigsinger.tvrift.Play.*;
import static org.junit.Assert.*;

/** 仅使用单次按键跑完战役，模拟普通遥控器。 */
public final class PlayTest {
    private Play game(int mode){Play g=new Play();g.start(mode,27);return g;}
    @Test public void everyModeMovesAndFiresWithoutHoldingAKey(){
        for(int mode=0;mode<3;mode++){
            Play g=game(mode);float x=g.x;
            advance(g,107);
            assertTrue(g.moving && g.x>x && g.face==1 && g.volley>0);
            g.key(L);
            assertFalse(g.moving);assertEquals(1,g.face);
        }
    }
    private void advance(Play g,int n){for(int j=0;j<n;j++)g.tick();}
    @Test public void reverseIsTwoDistinctPresses(){
        Play g=game(0);
        advance(g,96);
        assertTrue(g.x>104&&g.volley>0);
        g.key(L);float x=g.x;
        assertEquals(1,g.face);assertFalse(g.moving);
        g.held=L;advance(g,42);g.held=-1;
        assertEquals(x,g.x,0);assertTrue(g.volley>=6);
        boolean rocket=false;
        for(Bolt b:g.shots)rocket|=b.kind==MISSILE;
        assertTrue(rocket);
        g.key(L);advance(g,5);
        assertEquals(-1,g.face);assertTrue(g.x<x);
        g.key(R);assertFalse(g.moving);assertEquals(-1,g.face);
        g.key(R);assertTrue(g.moving);assertEquals(1,g.face);
        g.key(R);assertTrue(g.moving);
    }

    @Test public void jumpAndDuckLeaveRunIntentIntact(){
        Play g=game(0);advance(g,82);
        g.key(D);float x=g.x;
        advance(g,12);assertEquals(x,g.x,0);assertTrue(g.duck);
        g.key(D);advance(g,1);assertTrue(g.x>x);
        g.key(U);advance(g,16);assertTrue(g.y<FLOOR-100);
        float vy=g.vy;g.key(A);assertEquals(vy,g.vy,0);
        advance(g,49);assertEquals(FLOOR,g.y,0);
        g.key(L);g.key(A);assertFalse(g.moving);assertTrue(g.vy<0);
    }

    @Test public void fallsGiveAReachableRetryAndIdlePlayCannotWin(){
        Play g=game(0);advance(g,720);
        assertTrue(g.x<g.center(8)&&g.hp<HULL);
        assertFalse(g.bridge(g.safe));assertEquals(FLOOR,g.y,0);
        advance(g,15000);assertEquals(-1,g.result);
        Play boss=game(2);advance(boss,30000);assertEquals(-1,boss.result);
    }

    @Test public void signalsRequireRetrievalAndAllowBacktracking(){
        Play g=game(1);
        g.x=g.arena()-40;g.wait=0;
        advance(g,55);assertFalse(g.boss);assertFalse(g.moving);
        g.key(L);assertEquals(-1,g.face);
        for(int i=0;i<280&&g.signals==0;i++){
            if(g.ground&&g.x-g.center(22)<80)g.key(U);
            g.tick();
        }
        assertEquals(1,g.signals);
        assertTrue(g.x<g.arena());
    }

    @Test public void crouchAvoidsHighButNotLow(){
        Play g=game(2);g.wait=g.inv=0;g.key(D);
        g.clock=1;g.attack=HIGH;g.tick();
        assertEquals(HULL,g.hp);
        g.attack=LOW;g.tick();assertEquals(HULL-1,g.hp);
        advance(g,9);assertEquals(HULL-1,g.hp);
    }

    @Test public void pauseAndReloadPreserveFight() throws Exception {
        for(int m=0;m<3;m++){
            Play g=game(m);advance(g,140);g.key(L);g.resetInput();
            Play b=(Play)Game.read(g.snapshot(),Play.class);
            assertEquals(g.visibleState(),b.visibleState());
            for(int j=0;j<390;j++){
                if(j==30||j==157){g.key(U);b.key(U);}
                g.tick();b.tick();
            }
            assertArrayEquals(g.snapshot(),b.snapshot());
        }
    }

    private Play quiet(){
        Play g=game(0);g.bots.clear();g.pickups.clear();g.props.clear();
        g.wait=g.inv=0;g.moving=false;g.cool=500;
        return g;
    }
    private Play resume(Play g)throws Exception{
        Play loaded=(Play)Game.read(g.snapshot(),Play.class);
        loaded.restored();return loaded;
    }
    @Test public void rescueAndAirSupportAreSingleUse()throws Exception{
        Play g=quiet();
        g.props.add(new Prop(104,FLOOR,PRISON,4,SALVO));g.tick();
        assertEquals(1,g.rescued);assertEquals(SALVO,g.gun);assertEquals(440,g.score);
        g=resume(g);advance(g,121);
        assertEquals(440,g.score);assertEquals(1,g.rescued);
        g.props.add(new Prop(104,FLOOR,PRISON,4,MED));g.tick();assertEquals(2,g.rescued);
        g.x=g.arena()+38;g.tick();
        assertTrue(g.boss&&g.support>0&&g.plating>0);
        int remaining=g.support;
        g=resume(g);advance(g,remaining);
        assertEquals(0,g.plating);assertEquals(1180,g.score);
        g=resume(g);advance(g,20);assertEquals(1180,g.score);
    }
    @Test public void drumChainDestroysCoverAndDoesNotRepeat()throws Exception{
        Play g=quiet();
        g.props.add(new Prop(235,FLOOR,DRUM,2,0));
        g.props.add(new Prop(319,FLOOR,DRUM,2,0));
        g.props.add(new Prop(374,FLOOR,WALL,6,0));
        g.bots.add(new Bot(453,GUN));
        g.shots.add(new Bolt(220,FLOOR-32,10,0,MISSILE));g.tick();
        assertTrue(g.bots.isEmpty());
        for(Prop p:g.props)assertEquals(0,p.hp);
        assertEquals(220,g.score);assertTrue(g.collapse>0);
        Play saved=resume(g);
        advance(g,90);advance(saved,90);
        assertArrayEquals(g.snapshot(),saved.snapshot());
        assertEquals(220,g.score);assertEquals(HULL,g.hp);
    }
    @Test public void tankAndWalkerKeepSingleKeyControlAndReserveWeapon()throws Exception{
        for(int ride:new int[]{TANK,STRIDER}){
            Play g=quiet();g.gun=LANCE;g.ammo=333;
            g.props.add(new Prop(104,FLOOR,HANGAR,0,ride));g.key(R);g.tick();
            assertEquals(ride,g.ride);assertEquals(3,g.armor);
            assertEquals(ride==TANK?SHELL:TWIN,g.shots.get(0).kind);
            g.key(L);assertFalse(g.moving);g.key(L);assertEquals(-1,g.face);
            g.key(D);assertTrue(g.duck);g.key(U);advance(g,12);
            assertTrue(g.y<FLOOR-65);
            g=resume(g);assertEquals(ride,g.ride);
            advance(g,57);assertEquals(332,g.ammo);
            for(int j=2;j>=0;j--){
                g.inv=0;
                g.shots.add(new Bolt(g.x,g.y-20,1,0,PLASMA));g.tick();
                assertEquals(j,g.armor);assertEquals(HULL,g.hp);
            }
            assertEquals(0,g.ride);assertEquals(LANCE,g.gun);
            g.x=104;g.tick();assertEquals(0,g.ride);
        }
    }
    @Test public void canJumpOverVehicleOrRunOutOfAmmunition(){
        Play g=quiet();g.props.add(new Prop(185,FLOOR,HANGAR,0,TANK));
        g.key(R);g.key(U);advance(g,64);
        assertEquals(0,g.ride);assertFalse(g.props.get(0).taken);
        g.key(L);g.key(L);advance(g,25);
        assertEquals(TANK,g.ride);
        g.fuel=0;g.cool=0;advance(g,2);
        assertEquals(0,g.ride);assertEquals(RIFLE,g.shots.get(g.shots.size()-1).kind);
    }
    @Test public void lanceHitsMultipleBotsOnceAndKnifeDefendsAtCloseRange(){
        Play g=quiet();
        g.bots.add(new Bot(200,GUN));g.bots.add(new Bot(271,GUN));
        g.shots.add(new Bolt(154,FLOOR-30,19,0,BEAM));advance(g,9);
        for(Bot b:g.bots)assertEquals(3,b.hp);
        g.bots.add(new Bot(139,GUN));g.tick();
        assertTrue(g.slash>0);assertEquals(2,g.bots.size());assertEquals(HULL,g.hp);
    }
    @Test public void jumpingCanSilenceTheShoulderGun(){
        Play g=game(2);g.wait=0;g.key(L);
        for(int i=0;i<310&&g.turret>0;i++){
            if(g.ground)g.key(U);
            g.tick();
        }
        assertEquals(0,g.turret);
        for(int i=0;i<900&&g.clearing==0;i++){g.tick();assertNotEquals(BARRAGE,g.attack);}
        assertTrue(g.furious);
    }
    @Test public void armorEnrageAndDoubleStrike(){
        Play g=game(2);g.wait=0;g.key(L);
        int initial=g.bossHp;advance(g,72);
        assertTrue(g.plating>0&&g.plating<11+g.level*2);
        assertEquals(initial,g.bossHp);
        for(int i=0;i<720&&g.attack!=BARRAGE;i++)g.tick();
        assertTrue(g.furious);assertEquals(BARRAGE,g.attack);
        g.inv=g.clock=g.stun=0;g.phase=10;
        g.x=g.secondMark();int hp=g.hp;g.tick();assertEquals(hp-1,g.hp);
    }
    @Test public void legacyProgressRebuildsOnlyMissingEncounters()throws Exception{
        Play g=game(0);advance(g,121);
        g.props=null;g.score=735;float x=g.x;
        Play b=resume(g);
        assertEquals(x,b.x,0);assertEquals(735,b.score);
        assertEquals(g.bots.size(),b.bots.size());assertEquals(7,b.props.size());
        g=game(2);g.props=null;g.plating=g.turret=0;g.bossHp=9;
        b=resume(g);assertTrue(b.props.isEmpty());assertEquals(9,b.bossHp);
        assertEquals(0,b.plating);assertEquals(g.clock,b.clock);
    }

    @Test public void allTwentyFourStagesAreWinnable(){
        for(int mode=0;mode<3;mode++){
            Play g=game(mode);
            for(int frame=0;frame<36000&&g.result==0;frame++){
                int k=decide(g);
                if(k>=0)g.key(k);
                g.tick();
                assertTrue(g.shots.size()<50);
                assertTrue(g.x>=0&&g.x<=g.width());
                if(mode==1&&g.boss)assertEquals(3,g.signals);
            }
            assertEquals(g.visibleState(),1,g.result);
            assertEquals(8,g.level);
            int earned=g.score;advance(g,300);assertEquals(earned,g.score);
        }
    }

    // 根据障碍、来弹和预警做决定，不修改坐标、护甲、攻击或敌人。
    static int decide(Play g) {
       if (g.clearing>0||g.wait>0)return -1;
       if(g.boss){
           if(g.attack==LOW&&g.clock==16)return U;
           if(g.attack==HIGH&&g.clock==20&&!g.duck)return D;
           if(g.attack>=RAIN&&g.clock==37)return g.x<g.arena()+252?R:L;
           if(g.attack>=RAIN&&g.clock==33&&!g.moving)return g.face==1?L:R;
           if(g.clock>=74&&g.duck)return D;
           if(g.face<0&&g.clock>=74)return R;
           if(g.moving&&g.clock>=74&&g.face>0&&g.x>g.arena()+192)return L;
           return -1;
       }
       int i=g.tile(g.x+80);char s=g.site(i);float d=g.center(i)-g.x;
       if(g.ground&&d<=78&&d>55&&(s=='B'||s=='^'||s=='_'||s=='='))return U;
       if(g.ground&&g.y==FLOOR&&!(s=='B'||s=='^'||s=='_'||s=='=')){
           for(Bolt b:g.shots)if(b.hostile()&&b.x>g.x+83&&b.x<g.x+115)return U;
       }
       return -1;
    }

    @Test public void barrageUsesBothLanesAndHonorsBrakeThenTurn(){
        Play g=game(2);g.attack=BARRAGE;g.clock=40;g.x=g.mark=440;
        g.moving=true;g.face=1;
        assertTrue(g.dodgeHint().contains("两次"));
        g.key(L);assertTrue(g.dodgeHint().contains("移出"));
        g.key(L);assertTrue(g.dodgeHint().contains("继续"));
        g.x=364;assertTrue(g.dodgeHint().contains("刹停"));
        g.key(R);assertTrue(g.dodgeHint().contains("已避开"));
        g.x=g.secondMark();assertTrue(g.inStrike(g.x));assertFalse(g.dodgeHint().contains("已避开"));
    }
    @Test public void takeoffSignalsWorkInBothDirectionsAcrossAllZones(){
        Play g=game(0);g.wait=0;
        for(g.level=1;g.level<=8;g.level++)for(int i=0;i<g.map().length();i++){
            if("_^=".indexOf(g.site(i))<0)continue;
            for(int face:new int[]{-1,1}){
                g.face=face;g.x=g.center(i)-face*135;assertTrue(g.terrainHint().contains("准备"));
                g.x=g.center(i)-face*79;assertTrue(g.terrainHint().contains("现在跳"));
            }
        }
    }
}
