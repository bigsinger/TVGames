package com.bigsinger.controls;

import org.junit.Test;
import static org.junit.Assert.*;
import static com.bigsinger.controls.ThumbInput.*;

public class ThumbInputTest {
    private final ThumbInput input=new ThumbInput();

    @Test public void eitherHandCanLeadOrLiftFirst(){
        for(boolean okFirst:new boolean[]{true,false})for(boolean okUpFirst:new boolean[]{true,false}){
            if(okFirst)assertEquals(OK,input.press(7,input.right(),Y));
            assertEquals(0,input.press(19,input.left()-70,Y));
            if(!okFirst)assertEquals(OK,input.press(7,input.right(),Y));
            assertTrue(input.pressing());
            assertEquals(OUTSIDE,input.move(7,input.left(),Y-66));
            assertEquals(2,input.move(19,input.left()+90,Y));
            assertEquals(CONSUMED,input.press(3,input.left(),Y+82));
            assertEquals(CONSUMED,input.press(5,input.right(),Y-12));
            assertEquals(OUTSIDE,input.release(5));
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

    @Test public void dragCanTurnAndStopWithoutDiagonalChatter(){
        float x=input.left();
        assertEquals(CONSUMED,input.press(1,x,Y));
        assertEquals(CONSUMED,input.move(1,x+15,Y+4));
        assertEquals(1,input.move(1,x,Y-80));
        assertEquals(CONSUMED,input.move(1,x+66,Y-65));
        assertEquals(2,input.move(1,x+80,Y-61));
        assertEquals(3,input.move(1,x+3,Y+157));
        assertEquals(IDLE,input.move(1,x-3,Y+1));
        assertEquals(0,input.move(1,x-90,Y));
        input.pressOk(9);input.clear();
        assertEquals(OUTSIDE,input.move(1,x-80,Y));
        assertEquals(OUTSIDE,input.release(9));
        assertFalse(input.active());assertEquals(IDLE,input.direction());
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
            assertEquals(0,input.press(5,input.left()-90,Y));input.release(5);
            assertEquals(OK,input.press(6,input.right()+90,Y+52));input.release(6);
        }
    }
}
