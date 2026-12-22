package com.bigsinger.controls;

import org.junit.Test;
import static org.junit.Assert.*;
import static com.bigsinger.controls.ThumbInput.*;

public class ThumbInputTest {
    private final ThumbInput input=new ThumbInput();

    @Test public void pressAloneNeverChoosesADirection(){
        for(float x:new float[]{8,55,132,210,256})for(float y:new float[]{410,463,540,617,704}){
            assertEquals(CONSUMED,input.press(7,x,y));
            assertEquals(IDLE,input.direction());
            assertEquals(CONSUMED,input.lastMove(7,x+4,y-1));
            assertEquals(IDLE,input.release(7));
            assertFalse(input.active());
        }
    }

    @Test public void directionIsRelativeToAnyTouchDown(){
        for(float x:new float[]{42,132,207})for(float y:new float[]{455,540,645}){
            input.press(1,x,y);
            assertEquals(2,input.move(1,x+28,y-2));
            assertEquals(1,input.move(1,x+1,y-24));
            assertEquals(0,input.move(1,x-23,y+5));
            assertEquals(3,input.move(1,x-3,y+34));
            assertEquals(IDLE,input.move(1,x,y));
            assertEquals(CONSUMED,input.lastMove(1,x-60,y));
            input.release(1);
        }
    }

    @Test public void eitherHandCanLeadOrLiftFirst(){
        for(boolean okFirst:new boolean[]{true,false})for(boolean okUpFirst:new boolean[]{true,false}){
            if(okFirst)assertEquals(OK,input.press(7,input.right(),Y));
            assertEquals(CONSUMED,input.press(19,input.left()-70,Y));
            assertEquals(0,input.move(19,input.left()-105,Y));
            if(!okFirst)assertEquals(OK,input.press(7,input.right(),Y));
            assertTrue(input.pressing());
            assertEquals(OUTSIDE,input.move(7,input.left(),Y-66));
            assertEquals(2,input.move(19,input.right(),Y));
            assertEquals(CONSUMED,input.press(3,input.left(),Y+82));
            assertEquals(CONSUMED,input.press(5,input.right(),Y-12));
            assertEquals(OUTSIDE,input.release(5));
            assertEquals(OUTSIDE,input.lastMove(7,input.left(),Y));
            if(okUpFirst){
                assertEquals(OK,input.release(7));assertEquals(2,input.direction());
                assertEquals(IDLE,input.release(19));
            }else{
                assertEquals(IDLE,input.release(19));assertTrue(input.pressing());
                assertEquals(OK,input.release(7));
            }
            assertFalse(input.active());
        }
    }

    @Test public void hysteresisAvoidsDiagonalChatterAndAccidentalRepeats(){
        float x=input.left();
        assertEquals(CONSUMED,input.press(1,x,Y));
        assertEquals(CONSUMED,input.move(1,x+15,Y+4));
        assertEquals(1,input.move(1,x,Y-80));
        assertEquals(CONSUMED,input.move(1,x+66,Y-65));
        assertEquals(2,input.move(1,x+80,Y-61));
        assertEquals(CONSUMED,input.move(1,x+12,Y));
        assertEquals(3,input.move(1,x+3,Y+157));
        assertEquals(IDLE,input.move(1,x-3,Y+1));
        assertEquals(CONSUMED,input.move(1,x-12,Y));
        assertEquals(0,input.move(1,x-90,Y));
        input.pressOk(9);input.clear();
        assertEquals(OUTSIDE,input.move(1,x-80,Y));
        assertEquals(OUTSIDE,input.lastMove(1,x-80,Y));
        assertEquals(OUTSIDE,input.release(9));
        assertFalse(input.active());assertEquals(IDLE,input.direction());
        assertEquals(0,input.offsetX(),0);assertEquals(0,input.offsetY(),0);
    }

    @Test public void veryShortSwipeUsesLastPointExactlyOnce(){
        input.press(4,77,520);
        assertEquals(2,input.lastMove(4,117,520));
        assertEquals(CONSUMED,input.lastMove(4,123,450));
        assertEquals(IDLE,input.release(4));
        assertEquals(OUTSIDE,input.lastMove(4,77,460));
        input.press(4,132,Y);
        assertEquals(3,input.move(4,132,Y+29));
        assertEquals(CONSUMED,input.lastMove(4,169,Y-90));
        assertEquals(3,input.direction());
    }

    @Test public void handleMovesSmoothlyAndStaysOnBase(){
        input.press(6,155,511);
        assertEquals(155,input.baseX(),0);assertEquals(511,input.baseY(),0);
        input.move(6,165,514);assertEquals(10,input.offsetX(),0);
        input.move(6,179,516);assertEquals(24,input.offsetX(),0);
        assertEquals(3,input.move(6,455,911));
        assertEquals(TRAVEL*.60f,input.offsetX(),.01f);
        assertEquals(TRAVEL*.80f,input.offsetY(),.01f);
        input.release(6);
        assertEquals(input.left(),input.baseX(),0);assertEquals(Y,input.baseY(),0);
        assertEquals(0,input.offsetX(),0);assertEquals(0,input.offsetY(),0);
    }

    @Test public void thumbZonesStayOutsideTheBoard(){
        for(float width:new float[]{1280,1366,1440,1560,1600,1680,1920}){
            float extra=(width-1280)/2;
            input.layout(extra);
            assertEquals(132,input.left()+extra,0);
            assertEquals(110,1280+extra-input.right(),0);
            for(float y=0;y<=720;y+=12){
                assertEquals(OUTSIDE,input.press(3,CENTER-input.fieldWidth()/2,y));
                assertEquals(OUTSIDE,input.press(3,CENTER+input.fieldWidth()/2,y));
            }
            assertEquals(OUTSIDE,input.press(5,input.left(),401));
            assertEquals(CONSUMED,input.press(5,input.left()-90,Y));
            assertEquals(2,input.move(5,input.left()-55,Y));input.release(5);
            assertEquals(OK,input.press(6,input.right()+90,Y+52));input.release(6);
        }
    }
}
