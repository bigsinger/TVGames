package com.bigsinger.tvgames;

import org.junit.Test;
import static org.junit.Assert.*;

public class ShelfTest {
    @Test public void gridIncludesPartialRowsAndMoreThanOneScreen() {
        for(int size=1;size<90;size++)for(int i=0;i<size;i++){
            Shelf shelf=new Shelf(size,i);
            shelf.gridRow(-1);
            assertTrue(shelf.selected>=0&&shelf.selected<size);
            assertEquals(i%5,shelf.selected%5);
            assertTrue(shelf.gridFirst()<=shelf.selected&&shelf.selected<shelf.gridFirst()+35);
            shelf.gridRow(1);
            assertEquals(i,shelf.selected);
        }
    }
    @Test public void circularNavigationVisitsEveryGameOnce() {
        for (int count : new int[]{1, 2, 3, 4, 7, 36}) {
            Shelf shelf = new Shelf(count, 0);
            assertEquals((count + 2) / 3, shelf.pages());
            for (int i = 0; i < count; i++) {
                assertEquals(i, shelf.selected);
                assertTrue(shelf.first() <= i && i < shelf.first() + shelf.visible());
                assertTrue(shelf.first() + shelf.visible() <= count);
                shelf.move(1);
            }
            assertEquals(0, shelf.selected);
            shelf.move(-1);
            assertEquals(count - 1, shelf.selected);
        }
    }

    @Test public void pageKeepsColumnAndClampsIncompletePage() {
        Shelf shelf = new Shelf(8, 2);
        shelf.page(1);
        assertEquals(5, shelf.selected);
        shelf.page(1);
        assertEquals(7, shelf.selected);
        assertEquals(2, shelf.visible());
        shelf.page(1);
        assertEquals(1, shelf.selected);
        shelf.page(-1);
        assertEquals(7, shelf.selected);
    }

    @Test public void singlePageAndChangedSizeStayNavigable() {
        Shelf shelf = new Shelf(3, 19);
        assertEquals(2, shelf.selected);
        shelf.page(1);
        assertEquals(0, shelf.selected);
        shelf.page(-1);
        assertEquals(2, shelf.selected);
    }
}
