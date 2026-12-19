package com.bigsinger.tvmarble;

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

    @Test public void cascade(){
        Play p=new Play();p.start(0,1);
        int[] row={1,1,2,2,1,3};System.arraycopy(row,0,p.balls,0,6);
        p.n=6;p.aim=2;p.color1=2;p.insert();assertEquals(1,p.n);
        assertEquals(2,p.chain);assertEquals(3,p.balls[0]);
    }
    @Test public void staticAndFail(){
        Play p=new Play();p.start(1,1);float initial=p.lead;
        for(int i=0;i<500;i++)p.tick();assertEquals(initial,p.lead,0);
        p.mode=2;p.lead=p.limit;p.tick();assertEquals(-1,p.result);
    }
}
