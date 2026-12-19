package com.bigsinger.tvcannon;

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

    @Test public void craterAndHit(){
        Play p=new Play();p.start(0,9);p.x=708;p.y=p.height(1);int old=p.ground[708];
        p.hit();assertEquals(3,p.armor[1]);assertTrue(p.ground[708]>old);
        for(int j=0;j<100;j++)p.tick();assertTrue(p.flying);
    }
}
