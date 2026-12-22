package com.bigsinger.tvbottle;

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

    @Test public void reverseGeneratedRoutesFinishEveryStage(){
        for(int m=0;m<3;m++)for(int seed=1;seed<=80;seed++){
            Play p=new Play();p.start(m,seed);
            for(int level=1;level<=5;level++){
                assertEquals(level,p.level);assertTrue(p.route.length>0);
                int[] route=p.route;
                for(int action:route){
                    int i=action/10,j=action%10;
                    assertTrue(p.legal(i,j));p.cur=i;p.key(Game.A);p.cur=j;p.key(Game.A);
                    for(int t=0;t<24;t++)p.tick();
                }
                assertEquals(p.colors,p.finished());
                for(int t=0;t<81;t++)p.tick();
            }
            assertEquals(1,p.result);
        }
    }
    @Test public void undoAndReset(){
        Play p=new Play();p.start(1,99);
        String fresh=Arrays.deepToString(p.water);
        for(int k:new int[]{p.count,p.count+2}){
            p.cur=p.count+1;p.key(Game.A);p.key(Game.A);
            for(int t=0;t<25;t++)p.tick();
            assertNotEquals(fresh,Arrays.deepToString(p.water));
            p.cur=k;p.key(Game.A);assertEquals(fresh,Arrays.deepToString(p.water));
        }
    }

    @Test public void hintFollowsEquivalentBottlePermutation(){
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,19);
            int a=p.route[0]/10,b=p.route[0]%10;
            int[] row=p.water[a];p.water[a]=p.water[b];p.water[b]=row;
            int h=p.height[a];p.height[a]=p.height[b];p.height[b]=h;
            assertTrue(p.rejoin()>=0);
            int step=p.rejoin();assertTrue(p.legal(step/10,step%10));
        }
    }
    @Test public void resetProtectsProgressAndDoesNotSurvivePause(){
        Play p=new Play();p.start(2,7);
        for(int k=0;k<2;k++){
            p.cur=p.count+1;p.key(Game.A);p.key(Game.A);
            for(int t=0;t<24;t++)p.tick();
        }
        p.cur=p.count+2;p.key(Game.A);
        assertTrue(p.resetWindow>0);assertEquals(2,p.steps);
        p.resetInput();p.key(Game.A);assertEquals(2,p.steps);
        p.key(Game.A);assertEquals(0,p.steps);assertTrue(Arrays.deepEquals(p.initial,p.water));
    }
}
