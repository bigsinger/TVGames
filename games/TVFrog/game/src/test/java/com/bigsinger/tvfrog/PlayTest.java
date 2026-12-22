package com.bigsinger.tvfrog;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void predictedWaterLandingLeavesTimeForTheNextJump(){
        int green=0,unsafe=0;
        for(int mode=0;mode<3;mode++)for(int r=1;r<8;r++){
            Play g=new Play();g.start(mode,1);if(!g.water(r))continue;
            for(int frame=0;frame<410;frame+=17)for(int x=20;x<=780;x+=19){
                g.x=x;g.t=frame;g.row=r+1;g.jump=g.cool=0;
                if(!g.landing(r)){
                    if(g.safe(x,r)&&(x+8*g.speed(r)>780||x+8*g.speed(r)<20))unsafe++;
                    continue;
                }
                green++;g.key(Game.U);
                for(int j=0;j<8;j++)g.tick();
                assertEquals(4,g.hearts);assertEquals(0,g.jump);
                assertEquals(r,g.row);assertTrue(g.x>=20&&g.x<=780);
            }
        }
        assertTrue(green>100);assertTrue(unsafe>0);
    }
    @Test public void arrowsForFlowersRespectPreviousVisitsAndJumpLock(){
        Play g=new Play();g.start(1,23);g.x=400;g.row=1;
        assertTrue(g.landing(0));g.jump=1;assertFalse(g.landing(0));
        g.jump=0;g.flower[1]=true;assertFalse(g.landing(0));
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

    @Test public void driftAndTraffic(){
        Play g=new Play();g.start(1,1);g.row=2;g.x=g.offset(2);float old=g.x;g.tick();
        assertTrue(g.x>old);assertEquals(4,g.hearts);g.row=7;g.x=360+g.offset(7)+(g.offset(7)>0?-180:180);g.tick();assertEquals(3,g.hearts);
        for(int j=0;j<3;j++){g.cool=0;g.row=1;g.x=160+240*j;g.key(Game.A);}
        assertEquals(1,g.result);assertEquals("到达 3 次",g.detail);
    }
}
