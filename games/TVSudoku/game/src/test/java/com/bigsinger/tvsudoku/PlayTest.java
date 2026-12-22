package com.bigsinger.tvsudoku;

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

    int count(int[] grid){
        int best=-1,options=0,size=10;
        for(int i=0;i<81;i++)if(grid[i]==0){
            int mask=Play.mask(grid,i),n=Integer.bitCount(mask);
            if(n<size){best=i;options=mask;size=n;}
        }
        if(best<0)return 1;
        int n=0;
        for(int d=1;d<=9&&n<2;d++)if((options&(1<<d))!=0){
            grid[best]=d;n+=count(grid);grid[best]=0;
        }
        return n;
    }
    @Test public void allUnique(){
        for(String puzzle:Play.PUZZLES){
            int[] g=new int[81];
            for(int i=0;i<81;i++)g[i]=puzzle.charAt(i)-48;
            assertEquals(1,count(g));
        }
    }

    @Test public void cancelAndRepeatedValuesDoNotCostEdits() throws Exception {
        Play p=new Play();p.start(1,5);
        int ix=p.cursor;
        p.key(Game.A);p.key(Game.U);assertEquals(9,p.pick);
        p.key(Game.D);assertEquals("取消",p.confirm);
        p=(Play)Game.read(p.snapshot(),Play.class);
        p.key(Game.A);assertFalse(p.panel);assertEquals(0,p.edits);
        p.key(Game.A);p.touch(680,425,true);assertEquals(0,p.edits);
        p.key(Game.A);p.key(Game.A);assertEquals(1,p.edits);
        p.key(Game.A);p.key(Game.A);assertEquals(1,p.edits);
        p.key(Game.A);p.touch(680,475,true);assertEquals(1,p.grid[ix]);
        p.key(Game.A);p.touch(680,425,true);assertEquals(0,p.grid[ix]);assertEquals(2,p.edits);
    }
}
