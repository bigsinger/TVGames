package com.bigsinger.tvplane;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void touchAndShieldAreIndependent(){
        Play p=new Play();p.start(0,1);
        float x=p.x;
        p.touch(700,p.y+48,true);
        assertTrue(p.x>x);
        p.key(Game.A);p.tick();
        assertTrue(p.shield>0&&p.x>x+8);
        p.releaseTouch();x=p.x;
        for(int i=0;i<10;i++)p.tick();
        assertEquals(x,p.x,0);
        p.touch(20,130,true);p.resetInput();
        assertFalse(p.drag);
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

    @Test public void shieldAndFire(){
        Play g=new Play();g.start(0,1);g.tick();
        assertEquals(2,g.shots.size());
        assertTrue(g.shots.get(0).x<g.x&&g.shots.get(1).x>g.x);
        g.key(Game.A);g.hurt();assertEquals(5,g.hp);
        assertEquals(75,g.shield);
        for(int i=0;i<76;i++)g.tick();
        g.key(Game.A);g.hurt();assertEquals(4,g.hp);
        assertTrue(g.energy<480);
    }
    @Test public void campaignRequiresThreeBosses(){
        Play g=new Play();g.start(2,11);
        for(int i=0;i<3;i++){g.spawn();assertTrue(g.boss);g.destroy(0);}
        assertEquals(1,g.result);
    }
    @Test public void interceptThreeFlagships(){
        Play g=new Play();g.start(2,7);
        for(int t=0;t<10000&&g.result==0;t++){
            if(t%6==0&&!g.enemies.isEmpty()){
                Play.Unit e=g.enemies.get(0);
                float expected=400+263*Game.sinf((e.age+38)*.014f);
                g.held=-1;
                if(g.energy>=480&&e.age>90)g.key(Game.A);
                else if(Math.abs(expected-g.x)>10)g.key(expected<g.x?Game.L:Game.R);
            }
            g.tick();
        }
        assertEquals("killed "+g.kills+" hp "+g.hp,1,g.result);
    }
}
