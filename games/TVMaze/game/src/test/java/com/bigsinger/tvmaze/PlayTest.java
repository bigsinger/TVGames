package com.bigsinger.tvmaze;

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

    @Test public void noLostDew(){
        for(int i=1;i<=150;i++){
            Play g=new Play();g.start(1,i);assertEquals(g.dots+1,g.visit(0));
            g.key(Game.R);for(int j=0;j<44;j++)g.tick();
            assertEquals(4,g.hero);assertTrue(g.power>0);g.bugs[0]=4;g.contact();assertEquals(1,g.caught);
        }
    }
}
