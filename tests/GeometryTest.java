package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import model.geom.Point;
import model.shapes.Ellipse;
import model.shapes.Freehand;
import model.shapes.Line;
import model.shapes.Polygon;

class GeometryTest {

    @Test void lineHitTestIsPrecise() {
        Line l = new Line(new Point(0, 0), new Point(10, 10));
        assertTrue(l.contains(new Point(5, 5)));
        assertFalse(l.contains(new Point(2, 8))); // в bbox, но далеко от отрезка
    }

    @Test void polygonHitTest() {
        Polygon square = new Polygon(Arrays.asList(
            new Point(0, 0), new Point(10, 0), new Point(10, 10), new Point(0, 10)));
        assertTrue(square.contains(new Point(5, 5)));
        assertFalse(square.contains(new Point(15, 5)));
        Polygon triangle = new Polygon(Arrays.asList(
            new Point(0, 0), new Point(10, 0), new Point(0, 10)));
        assertFalse(triangle.contains(new Point(9, 9))); // в bbox, но вне треугольника
    }

    @Test void ellipseHitTest() {
        Ellipse e = Ellipse.between(new Point(0, 0), new Point(100, 60));
        assertTrue(e.contains(new Point(50, 30)));
        assertTrue(e.contains(new Point(50, 0)));
        assertFalse(e.contains(new Point(0, 0))); // угол bbox вне эллипса
    }

    @Test void freehandHitTest() {
        Freehand f = new Freehand(Arrays.asList(
            new Point(0, 0), new Point(10, 0), new Point(10, 10)));
        assertTrue(f.contains(new Point(10, 5)));
        assertFalse(f.contains(new Point(5, 5)));
    }
}