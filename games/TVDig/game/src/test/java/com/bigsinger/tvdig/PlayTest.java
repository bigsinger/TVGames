package com.bigsinger.tvdig;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void undoTrailSurvivesSaveAndDoesNotDuplicateGems() throws Exception {
        Play g=new Play();g.start(0,8);char[] initial=g.b.clone();
        for(int i=0;i<10;i++)g.key(Game.R);
        assertEquals(1,g.gem);assertEquals(100,g.score);assertEquals(10,g.undoCount());
        Play q=(Play)Game.read(g.snapshot(),Play.class);
        for(int i=0;i<10;i++)q.key(Game.A);
        assertEquals(0,q.gem);assertEquals(0,q.score);assertEquals(0,q.hero);
        assertArrayEquals(initial,q.b);
        for(int i=0;i<10;i++)q.key(Game.R);assertEquals(100,q.score);
        for(int i=0;i<6;i++)q.key(Game.L);assertEquals(12,q.undoCount());
        q.load();assertEquals(0,q.undoCount());
    }
    @Test public void warningMarksTheImpactCellAndNotTheSupportCell(){
        Play g=new Play();g.start(0,4);g.hero=27;g.b[0]='O';g.b[13]=' ';g.b[26]='.';
        assertFalse(g.danger(13));assertTrue(g.danger(26));
        g.b[13]='.';assertFalse(g.danger(26));g.key(Game.L);assertFalse(g.hurt);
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

    @Test public void throughAllMines(){
        String[] routes={"2222222222230000000000322222222222300000000000322222222300000000322222223000000003222222222222",
            "222222230000032222222230000000003222222222300000003222222223000000000003222222222222",
            "2222222222300000000032222222223000000000032222222222300000000032222222223000000000322222222222",
            "22222223000003222222222230000000003222222230000000322222223000000322222222",
            "2222222300000322222222223000000003222223000000322222223000000322222222",
            "22222222230000000003222222230000000322222222222230000000000322222300003222222222",
            "2222222222223000000000000322222222222230000000032222300003222300000003222222222222",
            "22222222222300000000032222300000322222222300000000322222230000032222222222",
            "222222222230000000003222222222300000032222222230000000003222300322222222",
            "22222222222230000000000032222230000322223000032222300322222222",
            "22222222223000000003222222222300000000322223000000322222300322222222",
            "222222223000003222300322223000032230000003222222222222"};
        for(int i=0;i<12;i++){
            Play g=new Play();g.start(i/4,14);g.level=1+i%4;g.load();
            for(char k:routes[i].toCharArray())g.key(k-48);
            assertEquals(7,g.gem);assertEquals(116,g.hero);assertFalse(g.hurt);
        }
    }
    @Test public void impact(){Play g=new Play();g.start(0,4);g.hero=27;g.b[0]='O';g.b[13]=' ';g.b[26]='.';g.key(0);assertTrue(g.hurt);}
}
