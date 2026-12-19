package com.bigsinger.tvfill;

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

    @Test public void clearCross(){
        Play p=new Play();p.start(0,1);p.rack[0]=0;
        for(int i=0;i<8;i++)if(i!=3){p.board[i+24]=1;p.board[i*8+3]=1;}
        p.key(Game.A);p.key(Game.A);assertEquals(2,p.lines);assertArrayEquals(new int[64],p.board);
    }
}
