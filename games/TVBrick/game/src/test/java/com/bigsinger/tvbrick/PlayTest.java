package com.bigsinger.tvbrick;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void widePaddleStaysInPlayAndAimReflectsAtSideWalls(){
        Play g=new Play();g.start(0,2);g.move(0);g.aim=-1;
        assertTrue(g.previewX(180)>g.previewX(72));
        g.loot.add(new Play.Ball(g.bar,561,0,2));g.tick();
        assertTrue(g.wide>0);assertTrue(g.bar-g.width()/2f>=10);
        g.move(800);g.aim=1;
        assertTrue(g.previewX(180)<g.previewX(106));
        assertTrue(g.bar+g.width()/2f<=790);
    }
    @Test public void landingMatchesRealWallBounceInAllModes() throws Exception {
        for(int mode=0;mode<5;mode++)for(int side:new int[]{-1,1}){
            Play g=new Play();g.start(mode,42);
            Play.Ball b=new Play.Ball(400+side*378,460,.8f*side,.6f);g.balls.add(b);
            byte[] before=g.snapshot();Play.Landing hit=g.landing();
            assertNotNull(hit);assertFalse(hit.ready);assertArrayEquals(before,g.snapshot());
            g.move(hit.x);assertTrue(g.landing().ready);
            for(int n=1;n<hit.frames;n++)g.tick();
            assertTrue(b.w>0);g.tick();
            assertTrue(b.w<0);assertEquals(0f,b.v,.00001f);
        }
    }
    @Test public void landingChoosesFirstArrivalAndAccountsForExpiringWidth(){
        Play g=new Play();g.start(2,42);
        g.balls.add(new Play.Ball(490,530,0,1));
        g.balls.add(new Play.Ball(200,540,.9f,.43f));
        g.wide=7;Play.Landing hit=g.landing();
        assertEquals(490f,hit.x,0f);assertEquals(7,hit.frames);assertFalse(hit.ready);
        g.wide=8;assertTrue(g.landing().ready);
    }
    @Test public void landingHidesWhileRisingInsideBricksOrPastThePaddle(){
        Play g=new Play();g.start(0,42);
        g.balls.add(new Play.Ball(300,450,0,-1));
        g.balls.add(new Play.Ball(300,190,0,1));
        g.balls.add(new Play.Ball(300,574.5f,0,1));
        g.balls.add(new Play.Ball(300,611,0,1));
        assertNull(g.landing());assertTrue(g.visibleState().contains("landing=none"));
    }
    @Test public void coreCooldownPreventsDoubleDamageButBothBallsBounce(){
        Play g=new Play();g.start(4,2);
        for(int i=0;i<2;i++){
            Play.Ball b=new Play.Ball(g.boss(),105,0,-1);
            g.travel(b);assertTrue(b.w>0);
        }
        assertEquals(11,g.core);assertEquals(150,g.score);
    }
    @Test public void twelfthReturnStillPlaysAndLossFreezesScore(){
        Play g=new Play();g.start(3,4);g.contacts=1;
        Play.Ball b=new Play.Ball(g.bar,562,0,1);g.balls.add(b);g.tick();
        assertEquals(0,g.contacts);assertEquals(0,g.result);assertTrue(b.w<0);
        b.y=562;b.w=1;g.loot.add(new Play.Ball(g.bar,560,0,2));g.tick();
        assertEquals(-1,g.result);assertEquals(0,g.contacts);assertEquals(0,g.score);
    }

    @Test public void clearedFieldIsSafeFromAnotherReturnInTheSameFrame(){
        Play g=new Play();g.start(3,6);g.level=5;g.contacts=0;
        Arrays.fill(g.bricks,0);g.bricks[0]=1;g.remaining=1;
        g.balls.add(new Play.Ball(g.bar,562,0,1));
        g.balls.add(new Play.Ball(48,119,0,-1));
        g.tick();assertEquals(1,g.result);assertEquals(25,g.score);
        assertEquals(0,g.remaining);assertEquals(0,g.contacts);
    }

    @Test public void resumeAndReplay() throws Exception {
        for(int m=0;m<new Play().modes.length;m++){
            Play p=new Play();p.start(m,19);
            for(int i=0;i<180;i++)p.tick();
            Play q=(Play)Game.read(p.snapshot(),Play.class);
            assertEquals(-1,q.held);
            for(int i=0;i<640 && p.result==0;i++){
                if(i%19==0){int k=(i/19*7+m)%5;p.key(k);q.key(k);}
                p.tick();q.tick();
            }
            assertArrayEquals(p.snapshot(),q.snapshot());
        }
    }

    @Test public void lastBallOnly(){
        Play g=new Play();g.start(2,31);g.key(Game.A);
        assertEquals(3,g.balls.size());
        g.balls.get(0).y=690;g.tick();assertEquals(3,g.life);
        for(Play.Ball b:g.balls)b.y=690;
        g.tick();assertEquals(2,g.life);
    }
    @Test public void edgeAndBlast(){
        Play g=new Play();g.start(1,12);
        Play.Ball b=new Play.Ball(452,561,0,1);g.travel(b);
        assertTrue(b.v>0&&b.w<0);
        int old=g.remaining;g.smash(2,false);assertTrue(g.remaining<old-1);
        g.level=1000;assertTrue(g.speed()<=6.35f);
        g.held=Game.L;float oldBar=g.bar;g.tick();assertEquals(12f,oldBar-g.bar,.01f);
    }
}
