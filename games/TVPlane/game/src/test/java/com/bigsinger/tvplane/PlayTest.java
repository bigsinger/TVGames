package com.bigsinger.tvplane;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void lastHitDoesNotGrantProtectionOrReactivatePulse(){
        for(int mode=0;mode<3;mode++){
            Play p=new Play();p.start(mode,11);
            p.hp=1;p.kills=2;p.msg("警报");
            p.shots.add(new Play.Unit(p.x,p.y,0,0,1,0));
            p.tick();
            assertEquals(-1,p.result);
            assertEquals(0,p.hp);
            assertEquals(0,p.shield);
            assertEquals(0,p.notice);
            assertEquals("装甲耗尽",p.detail);
            assertTrue(p.note.contains(mode==2?"击破 2 艘旗舰":"击落 2 架"));
            p.key(Game.A);
            assertEquals(0,p.shield);
            assertEquals(480,p.energy);
        }
    }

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
    @Test public void pulseClearsHostilesWithoutCuttingHitProtection(){
        Play g=new Play();g.start(0,9);g.hurt();
        int protectedFrames=g.shield;
        for(int type=0;type<4;type++)g.shots.add(new Play.Unit(100,100,0,0,type,0));
        g.key(Game.A);
        assertEquals(protectedFrames,g.shield);
        assertEquals(0,g.energy);assertEquals(3,g.shots.size());
        for(Play.Unit b:g.shots)assertNotEquals(1,b.type);
    }
    @Test public void warningMatchesAlternatingBossVolley(){
        Play g=new Play();g.start(2,4);g.spawn();
        Play.Unit e=g.enemies.get(0);e.y=105;
        for(int volley=2;volley<=5;volley++){
            e.age=42*volley-19;assertEquals(0,g.bossWarning(e));
            e.age++;int warning=g.bossWarning(e);assertTrue(warning>0);
            e.age+=18;g.shots.clear();g.fire(e);
            assertEquals(2*warning+1,g.shots.size());
            assertEquals(0,g.bossWarning(e));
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
