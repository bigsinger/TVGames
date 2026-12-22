package com.bigsinger.tvminesweeper;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void resumeAndReplay() throws Exception {
        for(int m=0;m<5;m++){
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

    @Test public void flagAndCancel(){
        Play g=new Play();g.start(0,1);g.key(Game.A);g.key(Game.A);g.key(Game.L);
        for(int i=0;i<30;i++)g.tick();assertEquals(0,g.mine.getFlagCount());
        g.key(Game.A);g.key(Game.A);assertTrue(g.mine.getCell(g.y,g.x).isOpened());
    }
    @Test public void dailyAndTimer(){
        Play a=new Play(),b=new Play();a.start(2,1);b.start(2,2);assertEquals(a.saved,b.saved);
        Play p=new Play();p.start(4,44);p.elapsed=5399;p.tick();assertEquals(-1,p.result);
    }

    @Test public void blockedChordsExplainMissingFlagsWithoutChangingCells() {
        Play g=new Play();g.start(3,67);
        assertEquals(g.mine.getOpenedCount(),g.opened);
        for(int r=0;r<g.mine.getRows();r++)for(int c=0;c<g.mine.getCols();c++){
            if(!g.mine.getCell(r,c).isOpened()||g.mine.getCell(r,c).getAdjacentMines()==0)continue;
            g.x=c;g.y=r;
            String before=g.saved;
            g.key(Game.A);g.key(Game.A);
            assertTrue(g.note.contains("面旗"));
            assertEquals(before,g.mine.serialize());
            assertTrue(g.hint().contains("已标"));
            return;
        }
        fail("没有数字格");
    }

    @Test public void flagsProtectTilesAndRescueShowsProgress(){
        Play g=new Play();g.start(4,42);
        g.act(false);g.act(true);
        assertEquals(1,g.mine.getFlagCount());
        assertEquals(0,g.opened);assertTrue(g.note.contains("取消旗帜"));
        g.act(false);g.act(true);
        assertTrue(g.status.contains(" / 50"));
        assertEquals(g.mine.getOpenedCount(),g.opened);
    }

    @Test public void difficultyGapsAreInactive(){
        Play g=new Play();g.start(0,3);
        g.touch(400,205,true);assertTrue(g.choosing);
        g.touch(400,225,true);assertFalse(g.choosing);assertEquals(1,g.difficulty);
    }
}
