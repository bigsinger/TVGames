package com.bigsinger.tvsokoban;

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

    static String[] proof={"2222121033000001","00002222223330","12102222330000","100000222333000","23232332101000300103311211033","22323332321111330301130","1210000103312222223323010030122230","011132211003001023221030010232210022233233211","23332212110022332233211130330301210000301","111122233221100030033301","11122300010322233221211000","0300122223211300110","0112222333300022211000301221100","22223300002233300011122233221100330","1000023012221222300000301","0330000222221210301121000002222210","2233330112100003030122122223333011101003001222","2222211221003330300012222103013001112233230030113221100","011110031112223232210","222201111000022330000","301010033232112102002330003301","1121223001002333311122233230","111222330023300111001303010232332303001","10000030001322110003011221221102330011","03302100301210301223231122222211000","01101101233320101122333011122332211203300112233233321","32221000223332101123000000221103"};
    @Test public void allMapsSolvable(){
        for(int i=0;i<proof.length;i++){
            Play p=new Play();p.start(i<9?1:i<18?2:3,1);p.level=i%9+1;p.room(i);
            for(char c:proof[i].toCharArray())p.key(c-'0');
            assertTrue("map "+i,p.score>0);
        }
    }
    @Test public void undoRestoresAllRooms(){
        for(int i=0;i<proof.length;i++){
            Play p=new Play();p.start(0,1);p.level=i%9+1;p.room(i);
            boolean[] initial=p.boxes.clone();int who=p.player;
            for(int j=0;j<proof[i].length()-1;j++)p.key(proof[i].charAt(j)-'0');
            while(!p.history.isEmpty())p.key(Game.A);
            assertArrayEquals(initial,p.boxes);assertEquals(who,p.player);assertEquals(0,p.pushes);
        }
    }
}
