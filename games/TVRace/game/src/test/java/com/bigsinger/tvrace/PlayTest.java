package com.bigsinger.tvrace;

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

    @Test public void steeringAndCap(){
        for(int i=0;i<3;i++){
            Play g=new Play();g.start(i,4);g.key(Game.R);
            for(int t=0;t<18;t++)g.tick();
            assertTrue(g.pos>.2f);g.key(Game.A);assertTrue(g.brake>0);
            for(int t=0;t<6400&&g.result==0;t++){
                g.held=Game.U;if(t%60==0)g.key(Game.U);
                g.inv=10;g.tick();assertTrue(g.speed<=1.31f);
            }
            if(i==0)assertEquals(1,g.result);
        }
    }
    @Test public void cruiseThrottleDriftAndBrake(){
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,1);
            for(int i=0;i<50;i++)p.tick();
            float cruise=p.speed;
            assertTrue(p.meters>15&&cruise>.5f);
            p.key(Game.U);for(int i=0;i<20;i++)p.tick();
            assertTrue(p.speed>cruise+.2f);
            p.key(Game.L);assertEquals(0,p.sound);assertTrue(p.drift>0);
            for(int i=0;i<43;i++)p.tick();
            assertEquals(cruise,p.speed,.001);
            p.key(Game.D);for(int i=0;i<20;i++)p.tick();assertEquals(0,p.speed,0);
            for(int i=0;i<25;i++)p.tick();assertTrue(p.speed>.3f);
        }
    }
    @Test public void allSixMarkedCarsCanBeMetWithoutDamage(){
        for(int seed=1;seed<=20;seed++){
            Play p=new Play();p.start(1,seed);
            for(int frame=0;frame<8000&&p.result==0;frame++){
                int i=0;
                for(int j=1;j<5;j++)if(p.road[i]<-9||p.road[j]>=-9&&p.road[j]<p.road[i])i=j;
                int wanted=p.gold[i]?p.tracks[i]:p.tracks[i]==0?1:0;
                p.held=p.lane<wanted?Game.R:p.lane>wanted?Game.L:Game.U;
                if(p.held!=Game.U)p.key(p.held);
                p.tick();
            }
            assertEquals(6,p.meet);assertEquals(1,p.result);assertEquals(3,p.life);
        }
    }
}
