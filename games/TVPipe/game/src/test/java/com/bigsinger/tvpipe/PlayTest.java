package com.bigsinger.tvpipe;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void crossPipesDoNotConsumeTheFinalTurn(){
        Play g=new Play();g.start(1,44);g.cur=7;g.b[7]=15;g.budget=1;
        g.key(Game.A);g.touch(g.x(7),g.y(7),true);
        assertEquals(1,g.budget);assertEquals(0,g.result);assertEquals(0,g.spin);
        g.b=g.solution.clone();g.cur=0;
        for(int i=0;i<3;i++)g.b[0]=g.rot(g.b[0]);
        g.flow();assertTrue(g.activeLeaks()>0);g.key(Game.A);
        assertEquals(0,g.budget);assertEquals(36,g.count);assertEquals(0,g.activeLeaks());
        assertEquals(0,g.result);assertTrue(g.delay>0);
    }
    @Test public void onlyCountLeaksOnTheWetSide(){
        Play g=new Play();g.start(0,15);Arrays.fill(g.b,1);
        g.b[0]=1<<Game.R;g.b[1]=3;g.flow();
        assertEquals(2,g.count);assertEquals(1,g.activeLeaks());
        assertEquals(1<<Game.U,g.leaks(1));assertEquals(0,g.leaks(0));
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

    @Test public void allStationsHaveBudget(){
        for(int seed=1;seed<=100;seed++){
            Play g=new Play();g.start(1,seed);
            for(int n=0;n<3;n++){
                for(int i=0;i<36;i++){
                    g.cur=i;for(int j=0;j<3&&g.delay==0&&g.b[i]!=g.solution[i];j++)g.key(Game.A);
                }
                assertEquals(36,g.count);assertTrue(g.budget>=10);
                for(int j=0;j<65;j++)g.tick();
            }
            assertEquals(1,g.result);
        }
    }
}
