package com.bigsinger.tvlink;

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

    @Test public void solveWithHintAndGravity(){
        for(int m=0;m<3;m++)for(int s=1;s<=24;s++){
            Play g=new Play();g.start(m,s);
            for(int i=0;i<24;i++){
                assertTrue(g.hint());g.cur=g.h1;g.key(Game.A);g.cur=g.h2;g.key(Game.A);
                for(int z=0;z<16;z++)g.tick();
            }
            assertEquals(1,g.result);
        }
    }
    @Test public void perimeter(){
        Play g=new Play();Arrays.fill(g.b,1);
        for(int i=0;i<10;i++)g.b[i]=0;
        assertTrue(g.link(11,18));assertFalse(g.link(21,28));
    }
}
