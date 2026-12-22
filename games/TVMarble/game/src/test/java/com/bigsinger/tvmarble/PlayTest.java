package com.bigsinger.tvmarble;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void comboLightsResetAfterScoringWindow(){
        Play g=new Play();g.start(1,7);g.insert();assertEquals(1,g.streak);
        for(int i=0;i<Play.COMBO_WINDOW;i++)g.tick();
        assertEquals(1,g.streak);g.tick();assertEquals(0,g.streak);
    }
    @Test public void collapsingMarblesUseVisiblePositionsAndQueueOnlyOneShot(){
        Play g=new Play();g.start(1,8);
        int old=g.pos(g.aim+2);
        float x=g.pathX[old],y=g.pathY[old];
        // 用异色尾部阻止额外连锁，第一颗尾珠在收拢时应仍可点中。
        g.balls[g.aim+2]=(g.color1+1)%4;
        g.balls[g.aim-1]=(g.color1+2)%4;
        int index=g.aim;
        g.insert();assertEquals(13,g.slide);g.aim=0;
        g.touch(x,y,true);assertEquals(index,g.aim);
        int ammo=g.ammo;g.touch(x,y,true);g.key(Game.A);
        assertTrue(g.pending);assertEquals(ammo,g.ammo);
        for(int i=0;i<13;i++)g.tick();
        assertEquals(ammo-1,g.ammo);assertFalse(g.pending);assertTrue(g.flight>0);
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

    @Test public void cascade(){
        Play p=new Play();p.start(0,1);
        int[] row={1,1,2,2,1,3};System.arraycopy(row,0,p.balls,0,6);
        p.n=6;p.aim=2;p.color1=2;p.insert();assertEquals(1,p.n);
        assertEquals(2,p.chain);assertEquals(3,p.balls[0]);
    }
    @Test public void staticAndFail(){
        Play p=new Play();p.start(1,1);float initial=p.lead;
        for(int i=0;i<500;i++)p.tick();assertEquals(initial,p.lead,0);
        p.mode=2;p.lead=p.limit;p.tick();assertEquals(-1,p.result);
    }
    @Test public void playFiveStages(){
        for(int m=0;m<3;m++){
            Play g=new Play();g.start(m,19);
            for(int i=0;i<200&&g.result==0;i++){
                int at=-1,best=-1;
                for(int j=0;j<g.n;j++)if(g.balls[j]==g.color1){
                    int weight=j+1<g.n&&g.balls[j+1]==g.color1?2:1;
                    if(weight>best){best=weight;at=j;}
                }
                assertTrue(at>=0);
                while(g.aim!=at)g.key(Game.R);
                g.key(Game.A);for(int j=0;j<32;j++)g.tick();
            }
            assertEquals("mode "+m+" level "+g.level+" "+g.note,1,g.result);
        }
    }
    @Test public void holdFollowsChamber(){
        Play g=new Play();g.start(1,7);g.n=6;g.aim=0;g.color1=3;
        int[] row={1,1,3,1,2,3};System.arraycopy(row,0,g.balls,0,6);
        g.hold(Game.L);assertEquals(5,g.aim);
        g.hold(Game.R);assertEquals(2,g.aim);
        g.hold(Game.U);assertEquals(1,g.sign);
    }
}
