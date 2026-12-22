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

    @Test public void pickOneMoveMergeBlockAndUndo(){
        Play p=new Play();p.start(0,3);Arrays.fill(p.cells,0);
        Arrays.fill(p.cells,4,8,2);p.cells[10]=8;
        int[] before=p.cells.clone();
        p.key(Game.L);p.key(Game.R);
        assertArrayEquals(before,p.cells);assertEquals(5,p.cursor);assertFalse(p.selected);
        p.key(Game.A);p.key(Game.R);assertTrue(p.selected);
        assertEquals(4,p.score);assertEquals(1,p.steps);assertEquals(6,p.cursor);
        assertEquals(2,p.cells[4]);assertEquals(4,p.cells[6]);assertEquals(2,p.cells[7]);
        int[] merged=p.cells.clone();
        for(int i=0;i<6;i++)p.tick();
        p.key(Game.D);assertArrayEquals(merged,p.cells);assertTrue(p.blocked>0);
        assertEquals(1,p.steps);p.key(Game.A);
        while(p.cursor%4>0)p.key(Game.L);
        while(p.cursor>=4)p.key(Game.U);
        if(p.cells[0]!=0)p.key(Game.R);
        p.key(Game.A);assertArrayEquals(before,p.cells);
        assertFalse(p.selected);assertEquals(0,p.score);assertEquals(5,p.cursor);
    }
    @Test public void touchBufferAndResume() throws Exception {
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,2);assertEquals(512<<m,p.goal);
            Arrays.fill(p.cells,0);p.cells[0]=p.cells[15]=4;
            p.touch(200,150,true);p.touch(400,155,false);p.touch(640,157,false);p.releaseTouch();
            assertEquals(1,p.steps);assertEquals(4,p.cells[1]);
            p.key(Game.D);for(int i=0;i<12;i++)p.tick();
            assertEquals(2,p.steps);assertEquals(4,p.cells[5]);
            assertEquals(8,Arrays.stream(p.cells).sum());
            Play q=(Play)Game.read(p.snapshot(),Play.class);q.restored();
            assertTrue(q.selected);assertEquals(5,q.cursor);
            q.touch(320,260,true);q.releaseTouch();assertFalse(q.selected);
            q.touch(320,260,true);q.releaseTouch();assertTrue(q.selected);
            q.touch(430,260,true);q.releaseTouch();assertEquals(4,q.cells[6]);
            q.touch(605,605,true);q.releaseTouch();assertArrayEquals(p.cells,q.cells);
        }
    }
    @Test public void targetsAndBoundaries(){
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,9);Arrays.fill(p.cells,0);
            p.cells[3]=p.cells[4]=p.cells[7]=p.goal/2;p.cursor=3;
            p.key(Game.A);p.key(Game.R);assertEquals(0,p.steps);
            p.key(Game.D);assertEquals(1,p.result);assertEquals(p.goal,p.score);
        }
    }
    @Test public void oldThreeByThreeKeepsUndo(){
        Play p=new Play();p.start(1,90);p.n=3;p.goal=256;p.single=false;
        p.cells=new int[]{2,0,0,0,4,0,0,0,16};p.previous=p.cells.clone();p.steps=1;
        p.restored();assertEquals(4,p.n);assertEquals(1024,p.goal);
        assertEquals(16,p.cells[10]);assertEquals(0,p.cursor);
        assertEquals(24,Arrays.stream(p.cells).sum());p.undo();assertEquals(4,p.cells[5]);
        assertEquals(0,p.steps);
    }

    @Test public void redoReplaysTheSameSpawnAcrossSaveAndUndo() throws Exception {
        for(int seed=1;seed<=50;seed++){
            Play p=new Play();p.start(seed%3,seed);
            int[] initial=p.cells.clone();
            p.key(Game.A);assertEquals(1,p.partners());p.key(Game.R);
            int[] after=p.cells.clone();assertTrue(p.partners()>=2);
            p=(Play)Game.read(p.snapshot(),Play.class);p.restored();
            p.undo();assertArrayEquals(initial,p.cells);
            p.key(Game.A);p.key(Game.R);assertArrayEquals(after,p.cells);
            assertEquals(1,p.steps);assertEquals(4,p.score);
        }
    }
}
