package com.bigsinger.tvtower;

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

    static final String[] PATH={"112222222211110033000000111122222222","11221111001122223333332211112211","111122333322111111112222","1122221100112222333322111111","11112233332211112222110000112222","2211001111112222332233003333221122111111","221122112222110000112222","1122332211110000112222112222","221100111111222233222211","111122111122223333221111","112222111122333322111111","1111112233222233332211111111"};
    static final String[] JOURNAL={"1122222222331111110033000000111122222222","112211110011222233333322111122333333000002222211111111","1111223333221111111100330011332211222222","11222211001122223333223311111111","11112233332211112222330033112211110000112222","221100111111222233223300023333221122111111","22112211222231110000112222","11223322111100001122221100222222","22110011111122223322223333001100333322001111223322111111","111122111122223333223333001100330013221122332211111111","112222111122333322330211111111","11111122332222333300110033112233222211111111"};
    @Test public void completeStory(){
        for(int m:new int[]{0,1,2}){
            Play g=new Play();g.start(m,7);
            for(String path:(m==1?JOURNAL:PATH)){
                g.selection=0;
                if(g.gold>=g.price()){
                    g.key(Game.L);
                    if(g.level<=(m==1?3:m==0?6:9))g.key(Game.D);
                    g.key(Game.A);
                }
                for(char c:path.toCharArray()){
                g.key(c-'0');
                if(g.enemy>=0){assertTrue("floor "+g.level+" hp "+g.hp,g.cost(g.enemy)<g.hp);g.key(Game.A);}
            }
            }
            if(m==1)assertEquals(12,g.pages);
            assertEquals(3,g.cores);assertEquals(1,g.result);
        }
    }
    @Test public void directRouteCannotIgnoreEconomy(){
        Play g=new Play();g.start(0,7);
        for(String path:PATH)for(char c:path.toCharArray()){
            g.key(c-'0');if(g.enemy>=0)g.key(Game.A);
        }
        assertTrue(g.level<12);assertEquals(0,g.result);
    }
    @Test public void roundTripAndForge() throws Exception {
        Play g=new Play();g.start(0,7);
        for(char c:PATH[0].toCharArray()){g.key(c-'0');if(g.enemy>=0)g.key(Game.A);}
        assertEquals(2,g.level);int gold=g.gold,def=g.def;
        g.key(Game.L);g.key(Game.D);g.key(Game.A);
        assertEquals(def+2,g.def);g.key(Game.D);
        assertEquals(1,g.level);assertEquals('.',g.cells[85]);
        g=(Play)Game.read(g.snapshot(),Play.class);g.restored();g.key(Game.A);
        assertEquals(2,g.level);g.key(Game.A);assertEquals(gold,g.gold);assertEquals(def,g.def);
    }
    @Test public void rewind(){
        Play g=new Play();g.start(0,3);
        g.key(PATH[0].charAt(0)-'0');g.key(Game.A);assertEquals(100,g.player);
    }
}
