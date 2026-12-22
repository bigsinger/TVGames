package com.bigsinger.tvgem;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void touchSelectionSoundsLikeOkAndDragDoesNotRepeat(){
        Play g=new Play();g.start(0,21);
        g.key(Game.A);int selected=g.sound;
        g.key(Game.A);int released=g.sound;
        g.sound=-1;g.touch(g.x(g.cur),g.y(g.cur),true);
        assertTrue(g.picked);assertEquals(selected,g.sound);
        g.sound=-1;g.touch(g.x(g.cur),g.y(g.cur),false);
        assertTrue(g.picked);assertEquals(-1,g.sound);
        g.touch(g.x(g.cur),g.y(g.cur),true);
        assertFalse(g.picked);assertEquals(released,g.sound);
        g.touch(g.x(g.cur),g.y(g.cur),true);
        g.touch(g.x(g.cur+1),g.y(g.cur),true);
        assertEquals(1,g.sound);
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

    @Test public void playableAndCascade(){
        for(int seed=1;seed<=32;seed++){
            Play g=new Play();g.start(seed%3,seed);
            for(int i=0;i<15&&g.result==0;i++){
                assertFalse(g.matches(false));assertTrue(g.hint());g.cur=g.h;int old=g.total;g.exchange(g.j);
                for(int z=0;z<2000&&g.drop+g.wait>0;z++)g.tick();
                assertTrue(g.total-old>=3);
            }
        }
    }
    @Test public void invalidSwapComesBack(){
        Play p=new Play();p.start(0,555);
        int[] before=p.b.clone();
        for(int i=0;i<64;i++)for(int k=2;k<4;k++){
            int z=p.next(i,k);if(z==i||p.b[z]==p.b[i])continue;
            p.swap(i,z);boolean good=p.matches(false);p.swap(i,z);if(good)continue;
            p.cur=i;p.key(Game.A);p.key(k);assertTrue(p.travel>0);
            for(int q=0;q<10;q++)p.tick();
            assertEquals(0,p.travel);assertEquals(25,p.moves);assertArrayEquals(before,p.b);return;
        }
        fail();
    }

    @Test public void hintPrefersIceAndDoesNotChangeTheBoardOrPendingEffects(){
        int boardsWithDifferentMoves=0;
        for(int seed=1;seed<=32;seed++){
            Play p=new Play();p.start(1,seed);
            int[] before=p.b.clone();
            p.mark[9]=true;boolean[] pending=p.mark.clone();
            assertTrue(p.hint());int a=p.h,z=p.j;
            assertArrayEquals(before,p.b);assertArrayEquals(pending,p.mark);
            p.swap(a,z);assertTrue(p.matches(true));int best=p.hintValue();p.swap(a,z);
            boolean worse=false;
            for(int i=0;i<64;i++)for(int k=2;k<4;k++){
                int other=p.next(i,k);
                p.swap(i,other);
                if(p.matches(true)){
                    assertTrue(p.hintValue()<=best);
                    if(p.hintValue()<best)worse=true;
                }
                p.swap(i,other);
            }
            if(worse)boardsWithDifferentMoves++;
        }
        assertTrue(boardsWithDifferentMoves>0);
    }
    @Test public void lastSwapCountsButClockCannotBeExtended(){
        Play p=new Play();p.start(2,76);p.t=5399;p.score=2990;p.cur=p.h;
        p.key(Game.A);p.key(p.j==p.h+1?Game.R:Game.D);
        for(int i=0;i<600&&p.result==0;i++)p.tick();
        assertEquals(1,p.result);
        Play q=new Play();q.start(2,12);q.t=5400;q.travel=1;q.tick();
        q.key(Game.A);assertFalse(q.picked);
        q.touch(q.x(q.h),q.y(q.h),true);assertFalse(q.picked);
        q.tick();assertEquals(-1,q.result);
    }
}
