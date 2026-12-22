package com.bigsinger.tvlight;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void sharedMirrorsTrackEveryBeamWithoutChangingThePath(){
        for(int stage=0;stage<15;stage++){
            Play g=new Play();g.start(stage/5,4);g.level=1+stage%5;g.load();
            int[] mask=new int[49];
            for(int j=0;j<=g.mode;j++){
                int before=g.trace(j,null);
                assertEquals(before,g.trace(j,null,mask));
                for(int i=0;i<49;i++)if(g.mirror[i]!=0&&(mask[i]&(1<<j))==0){
                    g.mirror[i]=3-g.mirror[i];
                    assertEquals(before,g.trace(j,null));
                    g.mirror[i]=3-g.mirror[i];
                }
            }
        }
        Play g=new Play();g.start(1,22);Arrays.fill(g.mirror,0);
        g.mirror[7]=1;g.mirror[21]=2;
        int[] mask=new int[49];g.trace(0,null,mask);g.trace(1,null,mask);
        assertEquals(3,mask[21]);assertEquals(3,mask[7]);
    }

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

    @Test public void allChannels(){
        for(int i=0;i<15;i++){
            Play g=new Play();g.start(i/5,100);g.level=i%5+1;g.load();
            assertTrue(g.hits<=g.mode);
            for(int j=0;j<49;j++)g.mirror[j]=Play.SET[i].charAt(j)-48;
            assertEquals(g.mode+1,g.count());
        }
    }
}
