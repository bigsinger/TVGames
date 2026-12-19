package com.bigsinger.tvquiz;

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

    @Test public void uniqueChoicesAndFairTurns(){
        for(int s=1;s<=200;s++){
            Play g=new Play();g.start(1,s);
            for(int i=0;i<10;i++){
                for(int j=0;j<4;j++)for(int k=0;k<j;k++)assertTrue(g.options[j]!=g.options[k]);
                if(g.kind==1)assertTrue(g.n>=1);
                assertEquals(g.n,g.options[g.answer]);g.key(g.answer);g.key(Game.A);g.key(Game.A);
            }
            assertArrayEquals(new int[]{5,5},g.wins);assertEquals(1000,g.score);
        }
    }
}
