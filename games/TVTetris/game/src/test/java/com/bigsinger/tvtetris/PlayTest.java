package com.bigsinger.tvtetris;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void touchTurnsOnceWithoutTakingOverHorizontalMovement() throws Exception {
        for(int mode=0;mode<5;mode++){
            Play g=new Play();g.start(mode,11);
            g=(Play)Game.read(g.snapshot(),Play.class);
            assertTrue(g.pauseOnOk());assertEquals("旋转",g.touchLabel());
            g.held=Game.R;
            g.key(g.touchKey());
            assertEquals(1,g.rotation);assertEquals(1,g.sound);
            g.hold(g.held);assertEquals(4,g.x);assertEquals(1,g.rotation);
        }
    }
    @Test public void landingDoesNotPlayOverClear(){
        Play p=new Play();p.start(0,13);
        p.hard();assertEquals(2,p.sound);
        int[] cues={2,4,5,9,8};
        for(int n=1;n<=4;n++){
            Play g=new Play();g.start(0,n);g.type=0;g.rotation=1;
            int column=g.x+g.shape(0,1)[0][0];
            for(int i=20-n;i<20;i++)for(int j=0;j<10;j++)if(j!=column)g.board[10*i+j]=1;
            g.hard();assertEquals(n,g.lines);assertEquals(cues[n],g.sound);
        }
    }
    @Test public void resumeAndReplay() throws Exception {
        for(int m=0;m<5;m++){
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

    @Test public void sevenPuzzles(){
        Play g=new Play();g.start(4,17);
        for(int j=0;j<7;j++){
            g.x=g.targetX;g.rotation=g.targetRot;g.hard();
            assertEquals((j+1)*500,g.score);
        }
        assertEquals(1,g.result);
    }
    @Test public void timeAndSpeed(){
        Play g=new Play();g.start(2,7);g.lines=300;assertEquals(36,g.interval());
        g.t=7199;g.tick();assertEquals(1,g.result);
    }

    @Test public void predictedRowsMatchActualLockWithoutWritingTheBoard(){
        Play p=new Play();p.start(Play.CHILL,7);p.type=0;p.rotation=1;
        int gap=p.x+p.shape(0,1)[0][0];
        for(int i=160;i<200;i++)if(i%10!=gap)p.board[i]=1;
        int[] before=p.board.clone();
        assertEquals(15<<16,p.previewRows(p.ghost()));assertArrayEquals(before,p.board);
        p.key(Game.L);assertEquals(0,p.previewRows(p.ghost()));
        p.key(Game.R);p.hard();assertEquals(4,p.lines);
    }
    @Test public void puzzleDoesNotCarryDoubleDownAcrossBlueprints(){
        Play p=new Play();p.start(4,15);p.x=p.targetX;p.rotation=p.targetRot;
        p.key(Game.D);p.key(Game.D);assertEquals(2,p.level);
        p.key(Game.D);assertEquals(1,p.placed);assertEquals(1,p.y);
    }
    @Test public void duelLastRowIsNotADropAndOppositeSeatIsInert(){
        Play p=new Play();p.start(Play.DUEL,15);
        p.touch(125,563,true);assertEquals(1,p.rotation);assertEquals(0,p.placed);
        p.secondTouch(120,606,true);p.touch(455,400,true);
        assertEquals(0,p.rival.placed);assertFalse(p.swapped);
        p.secondTouch(658,604,true);assertEquals(1,p.rival.placed);
    }
}
