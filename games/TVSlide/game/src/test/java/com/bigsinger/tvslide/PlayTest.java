package com.bigsinger.tvslide;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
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

    @Test public void legalShuffles(){
        for(int m=0;m<3;m++)for(int seed=1;seed<=12;seed++){
            Play g=new Play();g.start(m,seed);
            for(int j=1;j<=3;j++){
                for(int k:g.proof){g.key(k);if(g.level!=j||g.result!=0)break;}
                for(int i=0;i<66;i++)g.tick();
            }
            assertEquals(1,g.result);
        }
    }
    @Test public void firstPuzzleHasAnObviousThreeTapSolution(){
        Play p=new Play();p.start(0,2);
        for(int z:new int[]{4,7,8})p.touch(27+(z%3+.5f)*536/3,52+(z/3+.5f)*536/3,true);
        assertEquals(3,p.steps);assertTrue(p.solved>0);
        for(int i=0;i<70;i++)p.tick();
        assertEquals(2,p.level);
    }

    @Test public void introTracksWrongTurnsAndUndo(){
        Play p=new Play();p.start(0,8);
        assertEquals("试试向右移",p.firstLesson());
        p.key(Game.U);assertEquals("OK 可撤销",p.firstLesson());
        p.key(Game.A);p.key(Game.R);assertEquals("试试向下移",p.firstLesson());
        p.key(Game.D);p.key(Game.R);assertEquals(0,p.distance());
    }
    @Test public void shufflesAvoidNearlySolvedStarts(){
        for(int m=0;m<3;m++)for(int seed=1;seed<=80;seed++){
            Play p=new Play();p.start(m,seed);
            for(int level=1;level<=3;level++){
                p.level=level;p.layout();
                assertTrue("size "+p.n+" level "+level+" seed "+seed,p.distance()>=p.floorSteps());
                assertTrue(p.distance()<=p.proof.length);
                for(int k:p.proof){assertTrue(p.can(k));p.move(k);}
                assertEquals(0,p.distance());
            }
        }
    }
}
