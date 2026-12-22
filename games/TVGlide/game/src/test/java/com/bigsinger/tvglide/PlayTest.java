package com.bigsinger.tvglide;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void finalCrashShowsCauseAndDoesNotGrantProtection(){
        Play g=new Play();g.start(2,33);g.flying=true;
        g.y=170;g.xx[0]=215;g.tick();
        assertEquals(-1,g.result);assertEquals(0,g.guard);assertEquals(0,g.shield);
        assertTrue(g.y<200);assertTrue(g.note.contains("门柱"));
        assertEquals(0,g.score);assertEquals(0,g.pass);
        g=new Play();g.start(2,33);g.flying=true;g.y=603;g.vy=5;g.tick();
        assertTrue(g.note.contains("触底"));assertEquals(0,g.guard);
        g=new Play();g.start(0,33);g.flying=true;g.y=170;g.xx[0]=215;g.tick();
        assertEquals(0,g.result);assertEquals(2,g.shield);assertEquals(82,g.guard);
        assertEquals(g.center(0),g.y,.001f);
    }
    @Test public void collectibleWindowMatchesMovingStarAndProtection(){
        Play g=new Play();g.start(1,1);g.t=43;g.xx[0]=172;
        g.y=g.center(0)+40;assertTrue(g.collectible(0));
        g.guard=1;assertFalse(g.collectible(0));
        g.guard=0;g.y=g.center(0)-42;assertFalse(g.aligned(0));
        g.y=g.center(0);g.xx[0]=204;assertFalse(g.collectible(0));
        g.xx[0]=172;g.got[0]=true;assertFalse(g.collectible(0));
    }
    @Test public void lastStarShowsTheCompletedQuotaInTheWinningFrame(){
        Play g=new Play();g.start(0,19);g.flying=true;
        g.stars=2;g.collected=5;g.level=2;g.xx[0]=174;g.tick();
        assertEquals(1,g.result);assertEquals("星星 3 / 3",g.status);
        assertEquals(6,g.collected);assertEquals(100,g.score);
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

    @Test public void passGatesWithSingleTaps(){
        for(int m=0;m<3;m++){
            Play g=new Play();g.start(m,11);
            for(int i=0;i<9000&&g.result==0;i++){
                int j=0;for(int k=1;k<3;k++)if(g.xx[j]<118||g.xx[k]>=118&&g.xx[k]<g.xx[j])j=k;
                if(!g.flying||g.y>g.center(j)+35&&g.vy>0)g.key(Game.A);
                g.tick();assertTrue(g.speed<=3.75f);
            }
            assertTrue("mode="+m+" pass="+g.pass+" stars="+g.collected,g.collected>=(m==0?6:10));
        }
    }
    @Test public void noPromotionWithoutStars(){
        Play p=new Play();p.start(0,41);p.flying=true;
        for(int k=0;k<7;k++){
            p.xx[0]=118;p.y=p.center(0)+60;p.vy=0;p.tick();
        }
        assertEquals(7,p.pass);assertEquals(0,p.stars);assertEquals(1,p.level);
        p.xx[1]=302;assertTrue(p.stream()>1);
        p.xx[1]=601;p.xx[2]=302;assertTrue(p.stream()<-1);
    }
}
