package com.bigsinger.tvplane;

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

    @Test public void shieldAndFire(){
        Play g=new Play();g.start(0,1);g.tick();
        assertEquals(1,g.shots.size());
        g.key(Game.A);g.hurt();assertEquals(5,g.hp);
        for(int i=0;i<121;i++)g.tick();
        g.key(Game.A);g.hurt();assertEquals(4,g.hp);
        assertTrue(g.energy<480);
    }
    @Test public void campaignRequiresThreeBosses(){
        Play g=new Play();g.start(2,11);
        for(int i=0;i<3;i++){g.spawn();assertTrue(g.boss);g.destroy(0);}
        assertEquals(1,g.result);
    }
}
