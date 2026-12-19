package com.bigsinger.tvfish;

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

    @Test public void threeDepths(){
        Play g=new Play();g.start(1,13);
        for(int i=0;i<3;i++){
            g.key(Game.A);for(int j=0;j<15+i*33;j++)g.tick();g.key(Game.A);
            for(int j=0;j<330&&g.phase==2;j++)g.tick();
            assertEquals(3,g.phase);g.key(Game.A);
            for(int j=0;j<800&&g.phase==4;j++){if(g.tension<50)g.key(Game.A);g.tick();}
            assertEquals(i,g.kind);assertEquals(5,g.phase);
        }
        for(int i=0;i<100;i++)g.tick();assertEquals(1,g.result);
    }
}
