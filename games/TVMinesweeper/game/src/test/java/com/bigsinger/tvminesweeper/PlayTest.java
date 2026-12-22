package com.bigsinger.tvminesweeper;

import com.bigsinger.arcade.Game;
import com.bigsinger.tvminesweeper.game.Cell;
import com.bigsinger.tvminesweeper.game.GameEngine;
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
    @Test public void placingAndLiftingAFlagHaveSeparateCues(){
        Play p=new Play();p.start(0,1);p.key(Game.A);
        p.key(Game.A);
        for(int i=0;i<22;i++)p.tick();
        assertEquals(1,p.mine.getFlagCount());assertEquals(2,p.sound);
        p.key(Game.A);
        for(int i=0;i<22;i++)p.tick();
        assertEquals(0,p.mine.getFlagCount());assertEquals(0,p.sound);
        p.key(Game.A);p.key(Game.A);
        assertTrue(p.opened>0);assertEquals(5,p.sound);
    }

    @Test public void rescueOpeningsGiveRoomToPlayAndUsuallyOfferADeduction(){
        int useful=0, total=0;
        for(int seed=1;seed<=12;seed++)for(int y=0;y<9;y++)for(int x=0;x<9;x++){
            Play p=new Play();p.start(4,seed);
            int mines=p.mine.getMineCount();
            p.x=x;p.y=y;p.key(Game.A);p.key(Game.A);
            assertEquals(0,p.result);assertTrue(p.opened>=4 && p.opened<=24);
            assertEquals(mines,p.mine.getMineCount());assertEquals(0,p.mine.getFlagCount());
            assertEquals(0,p.mine.getCell(y,x).getAdjacentMines());
            boolean forced=false;
            for(int r=0;r<9;r++)for(int c=0;c<9;c++){
                Cell cell=p.mine.getCell(r,c);
                if(Math.abs(r-y)<=1 && Math.abs(c-x)<=1)assertTrue(cell.isOpened());
                if(cell.isOpened() && cell.getAdjacentMines()>0
                        && p.around(r,c,false)==cell.getAdjacentMines())forced=true;
            }
            if(p.opened>=12 && forced)useful++;
            total++;
        }
        assertTrue("首翻后有明确插旗位置的布局过少", useful>=total*9/10);
    }

    @Test public void rescueKeepsPreplacedFlagsAndSeedAcrossFirstOpen() throws Exception {
        Play p=new Play();p.start(4,37);p.act(false);p.key(Game.L);
        for(int i=0;i<80;i++)p.tick();
        Play q=(Play)Game.read(p.snapshot(),Play.class);q.restored();
        p.act(true);q.act(true);
        assertEquals(p.saved,q.saved);assertEquals(80,q.elapsed);
        assertEquals(1,q.mine.getFlagCount());assertTrue(q.mine.getCell(4,4).isFlagged());
        assertFalse(q.mine.getCell(4,4).isMine());
        Play after=(Play)Game.read(q.snapshot(),Play.class);after.restored();
        assertEquals(q.saved,after.mine.serialize());
        assertEquals(q.opened,after.opened);
    }

    @Test public void savedRescueBeforeUpgradeStillUsesTheOrdinarySeed() throws Exception {
        Play old=new Play();old.start(4,1);old.limitedRescueOpening=false;
        Play resumed=(Play)Game.read(old.snapshot(),Play.class);resumed.restored();
        Play ordinary=new Play();ordinary.start(0,1);ordinary.key(Game.A);
        ordinary.act(true);resumed.act(true);
        assertEquals(ordinary.saved,resumed.saved);
        assertTrue(resumed.opened>=GameEngine.RESCUE_GOAL);
        assertEquals(1,resumed.result);assertEquals(0,ordinary.result);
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
