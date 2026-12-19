package com.bigsinger.tvlink;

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

    @Test public void solveWithHintAndFixedTiles(){
        for(int m=0;m<3;m++)for(int s=1;s<=24;s++){
            Play g=new Play();g.start(m,s);
            for(int i=0;i<24;i++){
                assertTrue(g.hint());g.cur=g.h1;g.key(Game.A);g.cur=g.h2;g.key(Game.A);
                for(int z=0;z<16;z++)g.tick();
            }
            assertEquals(1,g.result);
        }
    }
    @Test public void arbitraryLegalChoicesNeverNeedReshuffling(){
        java.util.Random r=new java.util.Random(21);
        for(int seed=1;seed<=300;seed++){
            Play g=new Play();g.start(seed%3,seed);
            int[] original=g.b.clone();
            for(int i=0;i<24;i++){
                int a=0,z=0,n=0;
                for(int x=11;x<=68;x++)for(int y=x+1;y<=68;y++)
                    if(g.link(x,y)&&r.nextInt(++n)==0){a=x;z=y;}
                assertTrue("seed "+seed,n>0);
                g.cur=a;g.key(Game.A);g.cur=z;g.key(Game.A);
                original[a]=original[z]=0;
                for(int k=0;k<16;k++)g.tick();
                assertArrayEquals(original,g.b);
            }
            assertEquals(1,g.result);
        }
    }
    @Test public void perimeter(){
        Play g=new Play();Arrays.fill(g.b,1);
        for(int i=0;i<10;i++)g.b[i]=0;
        assertTrue(g.link(11,18));assertFalse(g.link(21,28));
    }
}
