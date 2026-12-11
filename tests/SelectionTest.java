package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import model.Selection;
import model.event.SelectionEvent;
import model.geom.Point;
import model.shapes.Rectangle;

class SelectionTest {

    @Test void dedupAndDiffEvents() {
        Selection sel = new Selection();
        List<SelectionEvent> events = new ArrayList<>();
        sel.addListener(events::add);
        Rectangle a = Rectangle.between(new Point(0, 0), new Point(5, 5));
        Rectangle b = Rectangle.between(new Point(10, 10), new Point(15, 15));
        sel.add(a);
        sel.add(a);
        sel.add(b);
        assertEquals(2, sel.size());
        assertEquals(2, events.size());
        sel.clear();
        assertEquals(3, events.size());
        assertEquals(2, events.get(2).removed().size());
        assertTrue(sel.isEmpty());
    }

    @Test void retainAndCopy() {
        Rectangle a = Rectangle.between(new Point(0, 0), new Point(5, 5));
        Rectangle b = Rectangle.between(new Point(10, 10), new Point(15, 15));
        Selection sel = new Selection(Arrays.asList(a, b));
        Selection copy = sel.copy();
        sel.retainAll(Collections.singletonList(a));
        assertEquals(1, sel.size());
        assertTrue(sel.contains(a));
        assertEquals(2, copy.size()); 
    }
}