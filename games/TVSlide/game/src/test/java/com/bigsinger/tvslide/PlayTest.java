package com.bigsinger.tvslide;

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

    @Test public void legalShuffles(){
        for(int m=0;m<3;m++)for(int seed=1;seed<=12;seed++){
            Play g=new Play();g.start(m,seed);
            for(int j=1;j<=3;j++){
                for(int k:g.proof){g.key(k);if(g.level!=j||g.result!=0)break;}
            }
            assertEquals(1,g.result);
        }
    }
}
