package com.bigsinger.tvmerge;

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

    @Test public void mergeOnce(){
        Play g=new Play();g.start(0,3);Arrays.fill(g.cells,0);
        Arrays.fill(g.cells,0,4,2);g.key(Game.L);assertEquals(8,g.score);
        assertEquals(4,g.cells[0]);assertEquals(4,g.cells[1]);
        g.key(Game.A);assertEquals(2,g.cells[3]);assertEquals(0,g.score);
        g.cells[2]=4;g.cells[3]=0;g.slide(Game.L);assertEquals(4,g.cells[1]);
    }
    @Test public void swipesAndBuffer(){
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,2);assertEquals(512<<m,p.goal);
            Arrays.fill(p.cells,0);p.cells[0]=4;
            p.touch(200,150,true);p.touch(400,155,false);p.touch(640,157,false);p.releaseTouch();
            assertEquals(1,p.steps);assertEquals(4,p.cells[3]);
            p.key(Game.D);for(int i=0;i<8;i++)p.tick();assertEquals(2,p.steps);
        }
    }
    @Test public void oldThreeByThreeKeepsUndo(){
        Play p=new Play();p.start(1,90);p.n=3;p.goal=256;
        p.cells=new int[]{2,0,0,0,4,0,0,0,16};p.previous=p.cells.clone();p.steps=1;
        p.restored();assertEquals(4,p.n);assertEquals(1024,p.goal);
        assertEquals(16,p.cells[10]);p.key(Game.A);assertEquals(4,p.cells[5]);
    }
}
