package com.bigsinger.tvrace;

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

    @Test public void steeringAndCap(){
        for(int i=0;i<3;i++){
            Play g=new Play();g.start(i,4);g.key(Game.R);
            for(int t=0;t<18;t++)g.tick();
            assertTrue(g.pos>.2f);g.key(Game.A);assertTrue(g.brake>0);
            for(int t=0;t<6400&&g.result==0;t++){
                if(t%60==0)g.key(Game.U);
                g.inv=10;g.tick();assertTrue(g.speed<=1.31f);
            }
            if(i==0)assertEquals(1,g.result);
        }
    }
}
