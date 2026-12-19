package com.bigsinger.tvsnake;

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

    @Test public void turnAndSpeed(){
        Play p=new Play();p.start(0,1);p.key(Game.L);assertEquals(0,p.queued);
        p.key(Game.U);p.key(Game.L);p.move();p.move();assertEquals(Game.L,p.dir);
        p.ate=150;assertEquals(8,p.pace());
    }
    @Test public void solve(){
        Play p=new Play();p.start(4,3);
        for(String path:new String[]{"ddddddrrrrrruuuuuu","ddddddrrrrrruuuurrrrrrr","ddddddrrrrrruuuurrrrrrrruuuuuuuu"})
            for(char c:path.toCharArray())p.key("lurd".indexOf(c));
        assertEquals(1,p.result);
    }
    @Test public void simultaneousStartAndGuard(){
        for(int seed=1;seed<=96;seed++){
            Play g=new Play();g.start(3,seed);
            for(int t=0;t<300;t++)g.tick();
            assertEquals(0,g.turns);
            g.key(Game.R);
            for(int t=0;t<220;t++)g.tick();
            assertEquals(0,g.result);assertTrue(g.ate>0&&g.enemy>0);
            for(int t=0;t<90;t++)g.tick();
            assertTrue(g.ready);assertEquals(0,g.result);
        }
    }
}
