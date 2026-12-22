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
