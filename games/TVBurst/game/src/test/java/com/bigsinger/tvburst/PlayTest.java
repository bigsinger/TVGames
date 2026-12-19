package com.bigsinger.tvburst;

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

    @Test public void chainStopsAtCrates(){
        Play g=new Play();g.start(2,2);Arrays.fill(g.b,0);
        g.b[2]=g.b[3]=g.b[16]=g.b[30]=g.b[17]=2;g.bomb[0]=g.bomb[15]=100;
        assertEquals(3,g.blast(0));assertEquals(2,g.b[3]);assertEquals(2,g.b[17]);assertEquals(0,g.bomb[15]);
    }
    @Test public void steelNeedsTwoHitsAndDropsShield(){
        Play p=new Play();p.start(0,12);p.b[1]=Play.STEEL_BOX;
        p.blast(0);assertEquals(Play.DENT,p.b[1]);
        p.blast(0);assertEquals(Play.ARMOR,p.b[1]);p.key(Game.R);p.tick();
        assertTrue(p.guard>0);assertEquals(4,p.life);
        p.guard=0;p.tick();assertTrue(p.trapped>0);for(int j=0;j<3;j++)p.key(Game.A);
        assertEquals(0,p.trapped);assertTrue(p.guard>0);
    }
}
