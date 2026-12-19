package com.bigsinger.controls;

import org.junit.Test;
import static org.junit.Assert.*;

public class ControllerTest {
    @Test public void oneSourcePerSeatAndRejoin(){
        LocalPlayers pair=new LocalPlayers();
        assertTrue(pair.join(17));assertFalse(pair.join(17));assertEquals(1,pair.count());
        assertTrue(pair.join(41));assertTrue(pair.ready());assertFalse(pair.join(42));
        assertEquals(1,pair.seat(17));assertEquals(2,pair.seat(41));
        assertFalse(pair.lost(42));assertTrue(pair.lost(17));assertEquals(0,pair.count());
        assertTrue(pair.join(LocalPlayers.TOUCH));assertTrue(pair.join(-1));
        assertEquals(2,pair.seat(-1));assertTrue(pair.ready());
    }

    @Test public void sameButtonOnTwoPadsIsNotARepeat(){
        PadButtons b=new PadButtons();
        assertEquals(0,b.repeat(19,4,true,0));
        assertEquals(0,b.repeat(20,4,true,1));
        assertEquals(2,b.repeat(20,4,true,2));
        b.repeat(19,4,false,0);
        assertEquals(0,b.repeat(19,4,true,3));
        b.remove(19);b.remove(20);
        assertEquals(1,b.repeat(21,4,true,1)); // 切页面时仍按住，不产生新点击
        b.clear();
        assertEquals(0,b.repeat(2,0,true,0));
        assertEquals(0,b.repeat(3,0,true,1));
        assertEquals(1,b.repeat(4,1,true,1));
    }

    @Test public void independentAxesAndDigitalPriority(){
        PadDirections a=new PadDirections(),b=new PadDirections();
        a.motion(-.38f,0,0,0,0);assertEquals(-1,a.current());
        a.motion(-.71f,0,0,0,0);b.motion(1,0,0,0,0);
        assertEquals(0,a.current());assertEquals(2,b.current());
        a.motion(-.38f,0,0,0,0);assertEquals(0,a.current());
        a.motion(-.67f,.73f,0,0,0);assertEquals(0,a.current());
        a.motion(-.52f,.89f,0,0,0);assertEquals(3,a.current());
        a.motion(0,.1f,0,-1,0);assertEquals(1,a.current());
        a.button(2,true);assertEquals(2,a.current());a.button(2,false);assertEquals(1,a.current());
        a.motion(0,.1f,0,0,0);assertEquals(-1,a.current());assertEquals(2,b.current());
        a.button(0,true);a.button(1,true);a.button(1,false);
        assertEquals(0,a.current());a.button(0,false);assertEquals(-1,a.current());
    }
}
