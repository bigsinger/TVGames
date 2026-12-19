package com.bigsinger.tvmemory;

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

    @Test public void matchAll(){
        Play p=new Play();p.start(1,13);p.preview=0;
        for(int n=0;n<12;n++){
            for(int i=0;i<p.cards.length;i++)if(p.cards[i]==n){p.cursor=i;p.key(Game.A);}
            for(int j=0;j<25;j++)p.tick();
        }
        assertEquals(1,p.result);assertEquals(12,p.pairs);
    }
}
