package com.bigsinger.tvbubble;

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

    @Test public void removeUnsupported(){
        Play p=new Play();p.start(0,1);Arrays.fill(p.cell,0);p.cell[0]=p.cell[1]=p.current=1;
        p.cell[15]=2;p.cell[14]=4;p.resolve(2);assertEquals(0,p.cell[15]);assertEquals(4,p.burst);
    }
    @Test public void ricochet(){
        Play g=new Play();g.start(0,6);g.a=1.25f;g.key(Game.A);
        for(int j=0;j<240;j++)g.tick();assertFalse(g.firing);assertEquals(0,g.result);
    }
}
