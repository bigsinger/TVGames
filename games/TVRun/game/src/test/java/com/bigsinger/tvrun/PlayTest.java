package com.bigsinger.tvrun;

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

    @Test public void safeAutoRoutes(){
        for(int mode:new int[]{0,2}){
            Play g=new Play();g.start(mode,7);
            for(int i=0;i<3800&&g.result==0;i++){
                for(int k=0;k<6;k++){
                    float d=g.base(k)-g.x;
                    if(d>=68&&d<74&&g.grace>0)g.key(g.hazard(k)==2?Game.D:Game.A);
                }
                g.tick();
            }
            assertEquals("mode "+mode,1,g.result);assertEquals(3,g.hp);
        }
    }
    @Test public void jumpAfterRelease(){
        Play g=new Play();g.start(1,5);g.key(Game.R);g.tick();g.key(Game.A);
        for(int k=0;k<33;k++)g.tick();assertTrue(g.x>244);
    }
    @Test public void infiniteSegmentsKeepObstacles(){
        Play g=new Play();g.start(3,42);
        for(int n=1;n<=1200;n++){
            g.level=n;
            assertTrue(g.base(0)>260&&g.base(5)+75<g.span());
            assertTrue(g.pace()<=5.2f);
        }
    }
    @Test public void allNineStamps(){
        Play g=new Play();g.start(1,1);
        for(int i=0;i<4000&&g.result==0;i++){
            g.held=Game.R;
            for(int k=0;k<6;k++){
                float d=g.base(k)-g.x;
                if(g.grace>0&&(d>=84&&d<89||k%2==0&&d< -100&&d> -312)){
                    g.held=-1;g.key(Game.A);
                }
            }
            g.tick();
        }
        assertEquals("level="+g.level+" sealed="+g.stamps,1,g.result);
    }
}
