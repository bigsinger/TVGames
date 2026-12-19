package com.bigsinger.tvgem;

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

    @Test public void playableAndCascade(){
        for(int seed=1;seed<=32;seed++){
            Play g=new Play();g.start(seed%3,seed);
            for(int i=0;i<15&&g.result==0;i++){
                assertFalse(g.matches(false));assertTrue(g.hint());g.cur=g.h;int old=g.total;g.exchange(g.j);
                for(int z=0;z<2000&&g.drop+g.wait>0;z++)g.tick();
                assertTrue(g.total-old>=3);
            }
        }
    }
    @Test public void invalidSwapComesBack(){
        Play p=new Play();p.start(0,555);
        int[] before=p.b.clone();
        for(int i=0;i<64;i++)for(int k=2;k<4;k++){
            int z=p.next(i,k);if(z==i||p.b[z]==p.b[i])continue;
            p.swap(i,z);boolean good=p.matches(false);p.swap(i,z);if(good)continue;
            p.cur=i;p.key(Game.A);p.key(k);assertTrue(p.travel>0);
            for(int q=0;q<10;q++)p.tick();
            assertEquals(0,p.travel);assertEquals(25,p.moves);assertArrayEquals(before,p.b);return;
        }
        fail();
    }
}
