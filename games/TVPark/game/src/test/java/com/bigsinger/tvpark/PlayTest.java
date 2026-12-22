package com.bigsinger.tvpark;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void selectingWithOkOrTouchGivesFeedbackWithoutSpendingAMove(){
        Play g=new Play();g.start(0,21);
        int c=g.cur;
        g.key(Game.A);assertEquals(0,g.pick);assertEquals(0,g.sound);
        g.sound=-1;g.touch(g.x(c),g.y(c),true);
        assertEquals(-1,g.pick);assertEquals(0,g.sound);
        g.sound=-1;g.touch(g.x(c+1),g.y(c+1),true);
        assertEquals(0,g.pick);assertEquals(0,g.sound);
        assertTrue(g.trail.isEmpty());
        g.key(Game.R);assertEquals(5,g.sound);assertEquals(1,g.trail.length());
        g.key(Game.R);assertEquals(2,g.sound);assertEquals(1,g.trail.length());
    }
    @Test public void highlightedMovesAgreeWithVehicleBoundsAcrossAllLots(){
        for(int i=0;i<15;i++){
            Play g=new Play();g.start(i/5,22);g.level=i%5+1;g.load();
            for(int j=0;j<g.car.length;j++)for(int d=-1;d<=1;d+=2){
                int old=g.car[j],z=g.destination(j,d);
                g.pick=j;g.key((g.axis[j]==1?0:1)+(d>0?2:0));
                if(z<0)assertEquals(old,g.car[j]);
                else{
                    assertEquals(j,g.at(z));assertEquals(old+g.axis[j]*d,g.car[j]);
                    g.undo();assertEquals(old,g.car[j]);
                }
            }
        }
    }
    @Test public void touchUndoIsLimitedToTheVisibleBar(){
        Play g=new Play();g.start(0,1);g.key(Game.A);g.key(Game.R);
        assertEquals(13,g.car[0]);g.touch(50,605,true);g.touch(400,630,true);
        assertEquals(13,g.car[0]);g.touch(400,602,true);assertEquals(12,g.car[0]);
        assertEquals(-1,g.pick);assertTrue(g.trail.isEmpty());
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

    @Test public void driveAll(){
        int[][] answer={{1,-2,1,1,-9,1},{2,4,4,1,1,1,8,1},{-3,4,4,4,-6,-6,1,-9,1,1},{1,3,3,4,6,6,-11,1,1,1},{2,3,-6,10,10,10,3,1,1,1,1},{12,-1,-10,-2,-2,6,-10,-10,1,1,1,1},{1,1,1,-5,-5,12,-5,-11,-8,-8,-9,4,4,1},{-2,7,7,9,11,-5,-5,-5,-10,-11,1,1,1,1},{-5,-8,7,-8,-8,5,4,-8,10,10,4,4,1,1,1},{2,3,-4,8,-4,1,1,1,4,4,-3,-2,-8,-2,1},{-4,6,7,-2,-8,-8,1,-9,-10,6,-12,-5,-12,-5,6,1,1},{-2,-2,-2,8,8,6,9,9,6,1,7,-4,-4,-12,-11,-12,-2,1,1},{-11,1,1,9,9,9,-1,-1,5,-3,-4,11,-3,-3,-3,-5,-11,1,1,1,1},{4,5,9,9,-8,1,-11,-11,-2,-11,-1,8,8,8,1,1,-9,-4,-9,-5,1,1},{-5,-6,-2,9,-4,-3,11,1,-12,-12,8,-12,3,4,4,4,1,-9,-9,-7,1,-12,1}};
        for(int i=0;i<15;i++){
            Play g=new Play();g.start(i/5,2);g.level=i%5+1;g.load();
            int a=answer[i][0];int[] old=g.car.clone();g.slide(Math.abs(a)-1,Integer.signum(a));g.undo();assertArrayEquals(old,g.car);
            for(int k:answer[i])g.slide(Math.abs(k)-1,Integer.signum(k));
            assertEquals(16,g.car[0]);assertEquals(g.trail.length(),Play.BEST[i]);
        }
    }
}
