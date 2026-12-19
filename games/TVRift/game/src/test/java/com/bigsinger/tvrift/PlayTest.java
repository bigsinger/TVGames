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
           if(g.attack==RAIN&&g.clock==37)return g.x<g.arena()+252?R:L;
           if(g.attack==RAIN&&g.clock==33&&!g.moving)return g.face==1?L:R;
           if(g.clock>=74&&g.duck)return D;
           if(g.face<0&&g.clock>=74)return R;
           if(g.moving&&g.clock>=74&&g.face>0&&g.x>g.arena()+192)return L;
           return -1;
       }
       int i=g.tile(g.x+80);char s=g.site(i);float d=g.center(i)-g.x;
       if(g.ground&&d<=78&&d>55&&(s=='B'||s=='^'||s=='_'||s=='='))return U;
       if(g.ground&&g.y==FLOOR&&!(s=='B'||s=='^'||s=='_'||s=='=')){
           for(Bolt b:g.shots)if(b.kind>=PLASMA&&b.x>g.x+83&&b.x<g.x+115)return U;
       }
       return -1;
    }
}
