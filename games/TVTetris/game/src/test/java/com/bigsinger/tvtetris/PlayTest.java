package com.bigsinger.tvtetris;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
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
}
