package com.bigsinger.tvboard;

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

    @Test public void reversi(){
        Play g=new Play();g.start(1,1);assertEquals(1,g.flips(19,1,false));
        g.key(Game.A);assertEquals(4,g.stones(1));
    }
    @Test public void tactical(){
        Play p=new Play();p.start(2,9);
        for(int i=0;i<4;i++)p.board[4*13+i]=1;
        assertEquals(56,p.best(2));
    }
    @Test public void fullMatches(){
        for(int mode=3;mode<=5;mode++){
            Play p=new Play();p.start(mode,1);
            for(int i=0;i<170&&p.winner<0;i++)p.play(p.best(p.turn));
            assertTrue(p.winner>=0);int[] b=p.board.clone();
            p.key(Game.L);p.key(Game.R);assertArrayEquals(b,p.board);
        }
    }
}
