package com.bigsinger.tvboard;

import com.bigsinger.arcade.Game;
import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void legalOpenings(){
        for(boolean east:new boolean[]{false,true}){
            Royal r=new Royal(east);int[] a=r.open(),list=new int[256];
            int n=r.moves(a,1,list),total=0;
            assertEquals(east?44:20,n);
            for(int j=0;j<n;j++){
                int[] b=r.moved(a,list[j]/128,list[j]%128,2);
                assertFalse(r.check(b,1));total+=r.moves(b,-1,new int[256]);
            }
            assertEquals(east?1920:400,total);
        }
    }
    @Test public void castlingAndEnPassantAndPromotion(){
        Royal r=new Royal(false);int[] a=r.open();
        a[61]=a[62]=0;
        assertTrue(r.legal(a,60,62,1));assertEquals(3,r.moved(a,60,62,2)[61]);
        a[53]=-3;assertFalse(r.legal(a,60,62,1));
        a=r.open();a=r.moved(a,52,36,2);a=r.moved(a,8,16,2);a=r.moved(a,36,28,2);a=r.moved(a,11,27,2);
        assertTrue(r.legal(a,28,19,1));assertEquals(0,r.moved(a,28,19,2)[27]);
        a[8]=6;a[0]=0;assertEquals(5,r.moved(a,8,0,5)[0]);
    }
    @Test public void captureSoundsDistinguishInvalidMovesAndGiveCheckPriority(){
        Play x=new Play();x.start(3,3);x.key(Game.A);
        x.royalMove(64,19,Royal.Q);assertEquals(2,x.sound); // 炮无炮架
        x.royalMove(64,1,Royal.Q);assertEquals(3,x.sound);  // 隔炮吃马
        Play p=new Play();p.start(0,3);p.key(Game.A);
        p.royalMove(52,36,Royal.Q);assertEquals(5,p.sound);
        p.royalMove(11,27,Royal.Q);p.royalMove(36,27,Royal.Q);assertEquals(3,p.sound);
        p.royalMove(6,21,Royal.Q);p.royalMove(61,25,Royal.Q);p.royalMove(10,18,Royal.Q);
        p.royalMove(25,18,Royal.Q);assertEquals("将军",p.note);assertEquals(8,p.sound);
    }
    @Test public void enPassantAndGoCaptureSoundEvenOnEmptyDestinations(){
        Play p=new Play();p.start(0,3);p.key(Game.A);
        p.royalMove(52,36,Royal.Q);p.royalMove(8,16,Royal.Q);
        p.royalMove(36,28,Royal.Q);p.royalMove(11,27,Royal.Q);
        p.royalMove(28,19,Royal.Q);assertEquals(0,p.board[27]);assertEquals(3,p.sound);
        Play go=new Play();go.start(4,3);go.key(Game.A);
        go.place(1);go.place(0);assertEquals(5,go.sound);
        go.place(9);assertEquals(0,go.board[0]);assertEquals(3,go.sound);
    }
    @Test public void mateAndPin(){
        Play p=new Play();p.start(0,2026);p.key(4);
        p.royalMove(53,45,2);p.royalMove(12,28,2);p.royalMove(54,38,2);p.royalMove(3,39,2);
        assertEquals(2,p.winner);p.key(0);assertEquals(3,p.review);p.key(4);assertEquals(-1,p.result);
        Royal x=new Royal(true);int[] b=x.open();
        b[40]=0;b[31]=b[58]=0;assertTrue(x.check(b,1));b[40]=3;assertFalse(x.legal(b,40,41,1));
        b[73]=6;assertFalse(x.legal(b,82,65,1));assertTrue(x.legal(b,64,1,1));
    }
    @Test public void koSelfCaptureAndArea(){
        Territory g=new Territory();int[] b=new int[81];
        for(int i:new int[]{10,18,20,28})b[i]=2;
        assertNull(g.place(b,19,1,null));b[19]=1;
        int[] after=g.place(b,20,1,null);assertNull(after);
        b[19]=2;b[10]=b[18]=b[28]=1;b[20]=0;b[11]=b[21]=b[29]=2;
        after=g.place(b,20,1,null);assertNotNull(after);assertEquals(0,after[19]);
        assertNull(g.place(after,19,2,b));
        Arrays.fill(b,1);b[10]=0;assertEquals(81,g.score(b));
    }
    @Test public void starAndFlight(){
        int n=0;for(boolean v:Star.VALID)if(v)n++;assertEquals(121,n);
        int[] b=Star.open();b[210]=1;b[212]=2;b[216]=1;assertTrue(Star.reach(b,210)[218]);
        b[124]=1;assertFalse(Star.reach(b,124)[126]);assertFalse(Star.reach(b,124)[100]);
        assertEquals(0,Flight.advance(-1,6));assertEquals(28,Flight.advance(11,5));assertEquals(53,Flight.advance(54,5));
        b=Flight.open();b[0]=26;b[4]=1;assertEquals(-1,Flight.move(b,0,1)[4]);
    }
    @Test public void everyDifficultyCanPlayAndRestore() throws Exception {
        for(int m=0;m<7;m++)for(int d=0;d<5;d++){
            Play p=new Play();p.start(m,17);p.difficulty=d;p.key(4);p.key(4);
            if(m==0||m==3){p.key(1);p.key(4);}
            if(m==6||m==5&&p.skip==0)p.key(4);
            Play q=(Play)Game.read(p.snapshot(),Play.class);q.restored();
            for(int i=0;i<220;i++){p.tick();q.tick();}
            assertArrayEquals(p.snapshot(),q.snapshot());
            assertTrue("mode "+m,p.count>=2||m==5);
        }
    }
    @Test public void chineseScoresSurviveReopen() throws Exception {
        Play g=new Play();g.start(3,3);g.key(Game.A);
        g.royalMove(70,67,2);g.royalMove(7,24,2);
        Play restored=(Play)Game.read(g.snapshot(),Play.class);restored.restored();
        assertEquals("炮二平五",restored.notation(1));
        assertEquals("马８进７",restored.notation(2));
        restored.cursor=8;restored.key(Game.R);assertTrue(restored.reading);
        restored.key(Game.A);assertFalse(restored.reading);assertEquals(2,restored.count);
    }
    @Test public void chineseFilesAndAmbiguity(){
        int[] b=new int[90];b[40]=b[58]=3;b[4]=-1;
        Royal r=new Royal(true);
        assertEquals("前车进四",Notation.move(b,r.moved(b,40,4,2)));
        assertEquals("后车平六",Notation.move(b,r.moved(b,58,57,2)));
        b[31]=b[40]=b[58]=6;
        assertEquals("中兵平四",Notation.move(b,r.moved(b,40,41,2)));
        b[1]=-3;assertEquals("车２进６",Notation.move(b,r.moved(b,1,55,2)));
    }
    @Test public void takeoffRetriesAreLimitedAndPersist() throws Exception {
        boolean found=false;
        for(int seed=1;seed<=128&&!found;seed++){
            Play g=new Play();g.start(5,seed);g.key(Game.A);
            g.key(Game.A);if(g.attempts!=1)continue;
            Play q=(Play)Game.read(g.snapshot(),Play.class);q.restored();
            for(int i=0;i<27;i++)q.tick();
            assertEquals(1,q.turn);assertEquals(0,q.roll);
            q.key(Game.A);if(q.attempts!=2)continue;
            for(int i=0;i<27;i++)q.tick();
            q.key(Game.A);assertEquals(0,q.attempts);
            if(q.skip==0)continue;
            for(int i=0;i<42;i++)q.tick();
            assertEquals(2,q.turn);found=true;
        }
        assertTrue(found);
    }

    @Test public void passRequiresConfirmationAndGapsDoNotChooseDifficulty(){
        Play p=new Play();p.start(4,4);p.touch(321,217,true);assertTrue(p.choosing);
        p.key(Game.A);p.touch(740,78,true);assertTrue(p.passFocus);assertEquals(0,p.passes);
        p.key(Game.D);assertFalse(p.passFocus);
        p.touch(740,78,true);p.touch(740,78,true);assertEquals(1,p.passes);assertEquals(2,p.turn);
    }
    @Test public void flightCycleSkipsFinishedAndGrounded(){
        Play p=new Play();p.start(5,11);p.key(Game.A);
        p.roll=3;p.board[0]=5;p.board[1]=56;p.board[3]=11;
        p.key(Game.R);assertEquals(3,p.cursor);
        p.key(Game.L);assertEquals(0,p.cursor);
    }
    @Test public void othelloCyclesAllMovesInBothOrders(){
        Play p=new Play();p.start(1,7);p.key(Game.A);
        for(int k:new int[]{Game.D,Game.R}){
            boolean[] seen=new boolean[64];
            for(int j=0;j<4;j++){p.key(k);assertTrue(p.flips(p.cursor,1,false)>0);
                assertFalse(seen[p.cursor]);seen[p.cursor]=true;}
            assertEquals(19,p.cursor);
        }
    }
    @Test public void fiveTakesImmediateWinBeforeBlocking(){
        Play p=new Play();p.start(2,9);p.key(Game.A);
        for(int i=0;i<4;i++){p.board[i]=2;p.board[13+i]=1;}
        for(p.difficulty=0;p.difficulty<5;p.difficulty++)assertEquals(4,p.five());
    }
}
