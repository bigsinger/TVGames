package com.bigsinger.tvtetris;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;

import static com.bigsinger.arcade.Game.*;
import static com.bigsinger.tvtetris.Play.*;
import static org.junit.Assert.*;

public class ModesTest {
    static Play start(int mode){
        Play p=new Play();p.start(mode,621);return p;
    }
    static Play reload(Play p) throws Exception {
        Play q=(Play)Game.read(p.snapshot(),Play.class);
        q.restored();return q;
    }
    static void play(Play p,String keys){
        for(char c:keys.toCharArray()){
            p.key("LURDA".indexOf(c));
            for(int j=0;j<5;j++)p.tick();
        }
    }
    @Test public void targetCourseUsingOnlyDirections() throws Exception {
        String[] solutions={
            "DD", "ULLDD", "UULLDD UURRRDD", "LLLLDD UURRDD",
            "LLDD RRDD", "UUDD LLLDD UUDD", "LLLDD UURRRDD ULDD",
            "UULLDD UURRRDD LLDD UURRRDD RRDD LLDD RRDD"
        };
        for(int seed=1;seed<=12;seed++){
            Play p=new Play();p.start(TARGET,seed);
            for(int stage=1;stage<=solutions.length;stage++){
                assertEquals(stage,p.level);assertTrue(p.stars()>0);
                int targets=p.stars(),before=p.starsHit;
                for(String piece:solutions[stage-1].split(" ")){
                    play(p,piece);p=reload(p);
                }
                assertEquals("stage "+stage,before+targets,p.starsHit);
            }
            assertEquals(1,p.result);assertEquals(0,p.stars());
        }
    }
    @Test public void holdOncePerPiece() throws Exception {
        for(int mode=MARATHON;mode<=DUEL;mode++){
            Play p=start(mode);
            int first=p.type,second=p.queue[0],third=p.queue[1];
            assertFalse(p.pauseOnOk());
            play(p,"LUA");assertEquals(first+1,p.reserve);assertEquals(second,p.type);
            assertEquals(3,p.x);assertEquals(0,p.rotation);
            p=reload(p);p.key(A);assertEquals(second,p.type);assertEquals(first+1,p.reserve);
            if(mode==TARGET)continue;
            play(p,"DD");assertEquals(third,p.type);assertFalse(p.swapped);
            int next=p.queue[0];p.key(A);
            assertEquals(first,p.type);assertEquals(third+1,p.reserve);assertEquals(next,p.queue[0]);
        }
    }
    static void line(Play p){
        p.type=GameEngine.I;p.rotation=0;p.x=3;p.y=0;
        Arrays.fill(p.board,190,200,8);Arrays.fill(p.board,193,197,0);p.hard();
    }
    @Test public void marathonHasFifteenLevelsAndAFinish(){
        Play p=start(MARATHON);
        for(int n=1;n<=150;n++){
            assertEquals(0,p.result);line(p);assertEquals(n,p.lines);
            assertEquals(Math.min(15,1+n/10),p.level);assertTrue(p.interval()>=36);
        }
        assertEquals(1,p.result);
        Play endless=start(0);endless.lines=149;line(endless);assertEquals(0,endless.result);
    }
    @Test public void chillKeepsProgressAndHasNoDropFarming() throws Exception {
        Play p=start(CHILL);
        for(int i=0;i<27;i++)line(p);
        int score=p.score;assertEquals(51,p.interval());
        for(int i=0;i<40&&p.restores==0;i++)p.hard();
        assertEquals(1,p.restores);assertEquals(score,p.score);assertEquals(27,p.lines);
        assertEquals(0,p.result);assertArrayEquals(new int[200],p.board);
        p=reload(p);assertEquals(1,p.restores);
        for(int i=0;i<13;i++)line(p);
        assertEquals(1,p.result);assertEquals(40,p.lines);
    }
    @Test public void specialClearsAndRotations(){
        Play p=start(MARATHON);
        p.award(4,false);p.award(0,false);p.award(4,false);
        assertEquals(800+1200,p.score);p.award(1,false);assertFalse(p.difficult);
        p.type=GameEngine.T;p.rotation=0;p.y=17;p.x=3;
        p.board[173]=p.board[193]=p.board[195]=8;
        assertFalse(p.spin());p.key(U);assertTrue(p.spin());
        int value=p.score;p.hard();assertEquals(value+400,p.score);
    }
    @Test public void duelDoesNotShareInputsAndKeepsOrder() throws Exception {
        Play p=start(DUEL);assertTrue(p.localPair());
        assertEquals(p.type,p.rival.type);
        p.key(L);p.secondKey(R);assertEquals(2,p.x);assertEquals(4,p.rival.x);
        p.secondKey(A);assertEquals(0,p.reserve);assertTrue(p.rival.reserve>0);
        play(p,"DD");assertEquals(p.type,p.rival.type);
        p.secondHeld=R;p=reload(p);
        assertEquals(-1,p.secondHeld);assertEquals(-1,p.rival.held);
        p.secondKey(D);p.secondKey(D);assertEquals(1,p.rival.placed);
        p.key(A);assertEquals(p.type,p.rival.type);
        assertArrayEquals(p.queue,p.rival.queue);
        assertNotSame(p.board,p.rival.board);
        p.secondTouch(650,300,true);
        assertEquals(1,p.rival.rotation);assertEquals(0,p.rotation);
        Play q=reload(p);
        for(int i=0;i<1200;i++){
            if(i%60==0){q.secondKey(U);p.secondKey(U);}
            if(i%130==0){play(q,"RDD");play(p,"RDD");}
            p.tick();q.tick();
        }
        assertArrayEquals(p.snapshot(),q.snapshot());
    }
    @Test public void trailingPlayerGetsTwoMinutes() throws Exception {
        Play p=start(DUEL);p.score=16;p.out=true;p.tick();
        assertEquals(CHASE_FRAMES,p.chase);
        p=reload(p);p.key(L);assertEquals(3,p.x);
        p.rival.hard();p.tick();assertEquals(1,p.result);assertTrue(p.note.contains("2P"));assertEquals(p.rival.score,p.displayScore());
        p=start(DUEL);p.rival.score=200;p.rival.out=true;p.tick();
        // 把块交替移到两边，避免始终堆在中列，计时结束前就已封顶。
        int moved=-1;
        for(int i=0;i<CHASE_FRAMES-1;i++){
            if(moved!=p.placed){
                moved=p.placed;
                for(int j=0;j<4;j++)p.key((moved&1)==0?L:R);
            }
            p.tick();
        }
        assertFalse(p.out);
        assertEquals(0,p.result);p.tick();assertEquals(1,p.result);assertTrue(p.note.contains("2P"));
        p=start(DUEL);p.rival.score=8;p.out=true;p.tick();assertEquals(1,p.result);
        p=start(DUEL);p.out=p.rival.out=true;p.tick();assertTrue(p.note.contains("平局"));
    }
}
