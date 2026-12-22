package com.bigsinger.tvpong;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void assistMatchesFirstContactEvenAfterARebound(){
        for(float vertical:new float[]{-6.3f,-2.7f,3.1f,6.7f}){
            Play p=new Play();p.start(0,23);p.moving=true;p.x=377;p.vx=-5.4f;
            p.y=vertical<0?81:585;p.vy=vertical;
            float meet=p.arrivalY();p.left=Game.clip(meet,106,560);
            for(int n=0;n<80&&p.hits==0;n++)p.tick();
            assertEquals(1,p.hits);assertEquals(meet,p.y,.001f);
        }
    }
    @Test public void serveGuideReflectsInsideTheTableOnEitherSide(){
        Play p=new Play();p.start(3,4);p.left=106;p.key(Game.L);p.tick();
        assertTrue(p.serveY(8)>p.serveY(5));
        p.serve=2;p.right=560;p.secondKey(Game.R);p.tick();
        assertTrue(p.serveY(8)<p.serveY(5));
        for(int i=1;i<=8;i++)assertTrue(p.serveY(i)>=60&&p.serveY(i)<=606);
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

    @Test public void anglesAndScore(){
        Play g=new Play();g.start(0,1);g.key(Game.A);g.y=390;g.strike(320,1);
        assertTrue(g.vy>0);g.y=260;g.strike(320,-1);assertTrue(g.vy<0&&g.vx<0);
        for(int i=0;i<5;i++)g.point(true);assertEquals(1,g.result);
    }
    @Test public void rivalCanMisreadRepeatedCenterShots(){
        for(int m=0;m<3;m++){
            Play p=new Play();p.start(m,11);p.slope=0;
            for(int i=0;i<6;i++){
                p.moving=false;p.left=320;p.key(Game.A);
                for(int j=0;j<200&&p.moving&&p.vx>0;j++)p.tick();
            }
            if(m==2)assertEquals(0,p.a);else assertTrue(p.a>0);
        }
    }

    @Test public void independentBatsAndServing() throws Exception {
        Play p=new Play();p.start(3,817);
        p.held=Game.U;p.secondHeld=Game.D;p.tick();
        assertEquals(312,p.left,0);assertEquals(328,p.right,0);
        Play q=(Play)Game.read(p.snapshot(),Play.class);
        assertEquals(-1,q.held);assertEquals(-1,q.secondHeld);
        q.secondKey(Game.A);assertFalse(q.moving);q.key(Game.A);
        assertTrue(q.moving);assertTrue(q.vx>0);
        for(int i=0;i<60;i++)q.tick();
        assertEquals(328,q.right,0);
        q.point(true);assertEquals(0,q.server());q.point(false);assertEquals(1,q.server());
        q.key(Game.A);assertFalse(q.moving);q.secondKey(Game.A);assertTrue(q.vx<0);
        for(int i=0;i<6;i++)q.point(false);
        assertEquals(1,q.result);assertTrue(q.note.contains("2P"));assertEquals(7,q.b);
    }
}
