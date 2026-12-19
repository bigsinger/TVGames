package com.bigsinger.tvpaint;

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

    @Test public void allCanBePainted(){
        String[] path={"32012103232031","02313103123021","303123203202120312","021032102320302121","031032131310320320","020231301320120301","0323103130120123202","03012021301321302","023213102302131032","1203231030123201","03202102023130103131202","13231020230303012301321"};
        Play p=new Play();p.start(1,1);
        for(int j=0;j<12;j++){
            for(char c:path[j].toCharArray()){p.key(c-'0');if(p.level!=j+1||p.result!=0)break;}
            assertTrue(p.level==j+2||p.result==1);
        }
        assertEquals(1,p.result);
    }
}
