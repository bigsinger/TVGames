package com.bigsinger.tvlines;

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

    @Test public void crossAndBlock(){
        Play g=new Play();g.start(0,1);Arrays.fill(g.b,0);
        for(int i=-2;i<=2;i++)g.b[40+10*i]=g.b[40+8*i]=2;
        g.clear();assertEquals(9,g.total);g.b[0]=g.b[1]=g.b[9]=1;
        g.pick=0;g.cur=80;g.trace();assertEquals(0,g.num);g.b[9]=0;g.trace();assertEquals(16,g.num);
    }
}
