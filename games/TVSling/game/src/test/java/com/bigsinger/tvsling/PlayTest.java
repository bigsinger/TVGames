package com.bigsinger.tvsling;

import com.bigsinger.arcade.Game;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlayTest {
    @Test public void allFifteenFortresses(){
        int[][] proof={
            {28,8,99,31,8,99},{58,8,99,16,2,99},{55,10,99,13,12,99},{52,6,99,22,16,99},{25,18,99,52,16,99,43,12,99},
            {34,2,16},{58,8,52},{64,4,52,28,14,16},{40,18,34},{37,20,16,25,16,16},
            {16,2,48,40,8,58},{28,20,58,19,20,43},{25,14,33,43,10,58,25,18,58},{43,10,48,22,16,28},{22,14,28,31,18,33,37,14,58}};
        for(int j=0;j<proof.length;j++){
            int l=j%5+1;
            Play g=new Play();g.level=l;g.start(j/5,78);
            int[] moves=proof[j];
            for(int i=0;i<moves.length;i+=3){
                g.angle=moves[i];g.speed=14.3f+(moves[i+1]-7)*.35f;g.key(Game.A);
                for(int k=0;k<360&&g.result==0&&g.level==l;k++){
                    if(k==moves[i+2])g.key(Game.A);
                    g.tick();if(g.wait==0&&g.transition==0&&g.shots.isEmpty())break;
                }
            }
            assertTrue(g.result==1||g.level>l);
        }
    }
    @Test public void predictedContactMatchesActualWindAndRadius(){
        for(int m=0;m<3;m++)for(int level=1;level<=5;level++){
            Play g=new Play();g.level=level;g.start(m,6);
            int contact=g.preview(null);
            assertTrue(contact>0);g.key(Game.A);
            float previous=g.shots.get(0).vy;
            for(int i=1;i<=contact;i++){
                g.tick();
                Play.Piece b=g.shots.get(0);
                if(i<contact)assertEquals(previous+.36f,b.vy,.0001f);
                else assertTrue(g.blast>0||b.vy<0);
                previous=b.vy;
            }
        }
    }
    @Test public void settlingAllowsAimNotEarlyShotsAndBlastHasTwoRanges(){
        Play g=new Play();g.start(2,17);
        g.wait=4;int ammo=g.ammo;float angle=g.angle;
        g.key(Game.R);g.key(Game.A);
        assertEquals(angle+1,g.angle,0);assertTrue(g.shots.isEmpty());assertEquals(ammo,g.ammo);
        Play.Piece core=new Play.Piece(0,0,42,42,2,1);
        assertEquals(2,g.blastDamage(core,64));
        assertEquals(0,g.blastDamage(core,65));
        core.type=0;assertEquals(1,g.blastDamage(core,83));assertEquals(0,g.blastDamage(core,84));
        g.transition=5;g.touch(240,100,true);assertEquals(angle+1,g.angle,0);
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

    @Test public void contactHasOneImpulseAndCorrectNormal(){
        Play g=new Play();g.start(0,3);
        Play.Piece shot=new Play.Piece(110,90,20,20,3,1),wall=new Play.Piece(126,90,16,80,1,3);
        shot.vx=11;shot.vy=2;g.collide(shot,wall);assertTrue(shot.vx<0&&shot.vy>0);
        g.collide(shot,wall);assertEquals(2,wall.hp);
        shot.x=126;shot.y=42;shot.vy=9;g.collide(shot,wall);assertTrue(shot.vy<0);assertEquals(2,wall.hp);
    }
    @Test public void gravityAndSplitter(){
        Play g=new Play();g.start(1,3);
        g.key(Game.A);g.tick();g.key(Game.A);g.key(Game.A);assertEquals(3,g.shots.size());
        for(int i=0;i<180;i++)g.tick();assertTrue(g.shots.isEmpty());
    }
    @Test public void towersStartStable(){
        for(int l=1;l<=5;l++){
            Play g=new Play();g.level=l;g.start(0,4);int count=g.blocks.size();
            for(int i=0;i<100;i++)g.tick();assertEquals(count,g.blocks.size());
        }
    }
}
