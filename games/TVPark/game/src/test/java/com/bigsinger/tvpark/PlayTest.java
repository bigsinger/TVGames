package com.bigsinger.tvpark;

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

    @Test public void driveAll(){
        int[][] answer={{1,-2,1,1,-9,1},{2,4,4,1,1,1,8,1},{-3,4,4,4,-6,-6,1,-9,1,1},{1,3,3,4,6,6,-11,1,1,1},{2,3,-6,10,10,10,3,1,1,1,1},{12,-1,-10,-2,-2,6,-10,-10,1,1,1,1},{1,1,1,-5,-5,12,-5,-11,-8,-8,-9,4,4,1},{-2,7,7,9,11,-5,-5,-5,-10,-11,1,1,1,1},{-5,-8,7,-8,-8,5,4,-8,10,10,4,4,1,1,1},{2,3,-4,8,-4,1,1,1,4,4,-3,-2,-8,-2,1},{-4,6,7,-2,-8,-8,1,-9,-10,6,-12,-5,-12,-5,6,1,1},{-2,-2,-2,8,8,6,9,9,6,1,7,-4,-4,-12,-11,-12,-2,1,1},{-11,1,1,9,9,9,-1,-1,5,-3,-4,11,-3,-3,-3,-5,-11,1,1,1,1},{4,5,9,9,-8,1,-11,-11,-2,-11,-1,8,8,8,1,1,-9,-4,-9,-5,1,1},{-5,-6,-2,9,-4,-3,11,1,-12,-12,8,-12,3,4,4,4,1,-9,-9,-7,1,-12,1}};
        for(int i=0;i<15;i++){
            Play g=new Play();g.start(i/5,2);g.level=i%5+1;g.load();
            int a=answer[i][0];int[] old=g.car.clone();g.slide(Math.abs(a)-1,Integer.signum(a));g.undo();assertArrayEquals(old,g.car);
            for(int k:answer[i])g.slide(Math.abs(k)-1,Integer.signum(k));
            assertEquals(16,g.car[0]);assertEquals(g.trail.length(),Play.BEST[i]);
        }
    }
}
