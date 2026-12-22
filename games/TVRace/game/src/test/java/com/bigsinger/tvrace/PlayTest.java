package com.bigsinger.tvrace;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void collisionDoesNotShiftTheRemainingTrafficRelativeToTheCourse(){
        for(int mode=0;mode<3;mode++){
            Play p=new Play();p.start(mode,14);p.speed=.72f;p.road[0]=4;
            float distance=p.road[4]-p.road[0];
            p.tick();assertEquals(2,p.life);
            assertEquals(distance,p.road[4]-p.road[0],.001f);
            assertEquals(1,p.approaching());assertTrue(p.cue(1).contains("星标"));
        }
    }
    @Test public void approachCueExcludesPastVehiclesAndTrafficAfterTheFinish(){
        Play p=new Play();p.start(2,14);p.road[0]=-9;p.used[1]=true;
        assertEquals(2,p.approaching());p.meters=1880;assertEquals(-1,p.approaching());
        p.road[3]=25;p.tracks[3]=-1;assertEquals(3,p.approaching());
        assertEquals("左道来车  25 米",p.cue(3));
    }

    @Test public void keepLaneWarningUntilTheRearHasCleared(){
        Play p=new Play();p.start(1,1);p.road[0]=-1;
        assertEquals(0,p.approaching());assertTrue(p.cue(0).contains("勿切入"));
        p.road[0]=-8;assertEquals(1,p.approaching());
    }
    @Test public void cruiseAndFollowTheDisplayedTargetWithoutRapidInput(){
        for(int seed=1;seed<=20;seed++){
            Play p=new Play();p.start(1,seed);
            for(int frame=0;frame<12000&&p.result==0;frame++){
                int i=p.approaching();
                if(i>=0&&frame%12==0){
                    int wanted=p.gold[i]?p.tracks[i]:p.tracks[i]==0?1:0;
                    if(p.lane!=wanted)p.key(p.lane<wanted?Game.R:Game.L);
                }
                p.tick();
            }
            assertEquals(1,p.result);assertEquals(6,p.meet);assertEquals(3,p.life);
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
