package com.bigsinger.tvsnake;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void illegalFirstDirectionKeepsTheOrchardWaiting(){
        Play p=new Play();p.start(3,4);p.key(Game.L);
        for(int i=0;i<90;i++)p.tick();
        assertTrue(p.ready);assertEquals(0,p.turns);
    }
    @Test public void guardIgnoresRepeatAndOffersActualExitsAfterReload() throws Exception {
        Play p=new Play();p.start(0,3);p.key(Game.R);
        int start=p.body[0];p.wall[start-Play.COL]=true;
        p.key(Game.U);p.move();
        assertTrue(p.ready);assertEquals(0,p.shield);
        p=(Play)Game.read(p.snapshot(),Play.class);p.restored();
        assertEquals((1<<Game.R)|(1<<Game.D),p.escapeMask());
        p.key(Game.U);p.key(Game.L);p.key(Game.A);
        for(int i=0;i<80;i++)p.tick();
        assertTrue(p.ready);assertEquals(start,p.body[0]);
        p.key(Game.D);p.move();
        assertEquals(start+Play.COL,p.body[0]);assertEquals(0,p.result);
        assertFalse(p.ready);assertEquals(-1,p.danger);
    }

    @Test public void escapeArrowCanCrossTheWrappedEdge(){
        Play p=new Play();p.start(1,10);
        for(int i=0;i<p.length;i++)p.body[i]=8*Play.COL+i;
        p.ready=true;p.danger=Game.U;p.dir=Game.U;p.shield=0;
        assertTrue((p.escapeMask()&(1<<Game.L))!=0);
        p.key(Game.L);p.move();assertEquals(9*Play.COL-1,p.body[0]);
        assertEquals(0,p.result);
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

    @Test public void turnAndSpeed(){
        Play p=new Play();p.start(0,1);p.key(Game.L);assertEquals(0,p.queued);
        p.key(Game.U);p.key(Game.L);p.move();p.move();assertEquals(Game.L,p.dir);
        p.ate=150;assertEquals(8,p.pace());
    }
    @Test public void solve(){
        Play p=new Play();p.start(4,3);
        for(String path:new String[]{"ddddddrrrrrruuuuuu","ddddddrrrrrruuuurrrrrrr","ddddddrrrrrruuuurrrrrrrruuuuuuuu"})
            for(char c:path.toCharArray())p.key("lurd".indexOf(c));
        assertEquals(1,p.result);
    }
    @Test public void simultaneousStartAndGuard(){
        for(int seed=1;seed<=96;seed++){
            Play g=new Play();g.start(3,seed);
            for(int t=0;t<300;t++)g.tick();
            assertEquals(0,g.turns);
            g.key(Game.R);
            for(int t=0;t<220;t++)g.tick();
            assertEquals(0,g.result);assertTrue(g.ate>0&&g.enemy>0);
            for(int t=0;t<90;t++)g.tick();
            assertTrue(g.ready);assertEquals(0,g.result);
        }
    }

    @Test public void invalidPuzzleTurnKeepsPositionAndBudgetAfterRestore()throws Exception{
        Play g=new Play();g.start(4,10);
        for(char c:"ddddddrrrrrruuuuuurru".toCharArray())g.key("lurd".indexOf(c));
        assertEquals(2,g.level);assertEquals(20,g.budget);assertEquals(110,g.score);
        Play p=(Play)Game.read(g.snapshot(),Play.class);p.restored();
        for(int j=0;j<3;j++)p.key(Game.R);
        assertEquals(0,p.result);assertEquals(20,p.budget);assertEquals(3,p.turns);
        assertArrayEquals(g.body,p.body);assertEquals(g.dir,p.dir);
        assertTrue(p.note.contains("栅栏"));
        p.key(Game.A);assertEquals(2,p.level);assertEquals(23,p.budget);assertEquals(110,p.score);
    }
    @Test public void puzzleDetourAdvisesWithoutRemovingStepLimit(){
        Play p=new Play();p.start(4,3);
        assertEquals(18,p.minimumSteps());
        p.key(Game.D);p.key(Game.L);assertTrue(p.note.contains("不足"));
        p.budget=1;p.key(Game.D);assertEquals(-1,p.result);
        Play q=new Play();q.start(2,4);q.ready=false;q.shield=0;
        q.move();q.move();q.move();assertEquals(-1,q.result);
    }
}
