package com.bigsinger.tvsling;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void allFifteenFortresses(){
        int[][] proof={{36,0},{20,13},{26,13,30,10},{44,12,26,0},{42,13,22,7},
                {32,0},{34,0},{30,5},{60,6},{52,8},
                {22,2},{16,13,8,9},{18,13,8,12},{18,13,22,13},{18,13,14,13,20,13}};
        for(int j=0;j<proof.length;j++){
            int l=j%5+1;
            Play g=new Play();g.level=l;g.start(j/5,78);
            int[] moves=proof[j];
            for(int i=0;i<moves.length;i+=2){
                g.angle=moves[i];g.speed=14.3f+(moves[i+1]-7)*.35f;g.key(Game.A);
                for(int k=0;k<202&&g.result==0&&g.level==l;k++){
                    if(k==33)g.key(Game.A);
                    g.tick();
                }
            }
            assertTrue(g.result==1||g.level>l);
        }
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

    @Test public void gravityAndSplitter(){
        Play g=new Play();g.start(1,3);
        g.key(Game.A);g.tick();g.key(Game.A);g.key(Game.A);assertEquals(3,g.shots.size());
        for(int i=0;i<180;i++)g.tick();assertTrue(g.shots.isEmpty());
    }
    @Test public void towersStartStable(){
        for(int l=1;l<=5;l++){
            Play g=new Play();g.level=l;g.start(0,4);int count=g.blocks.size();
            for(int i=0;i<100;i++)g.tick();assertEquals(count,g.blocks.size());
        }
    }
}
