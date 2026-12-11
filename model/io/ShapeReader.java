package model.io;

import java.util.Map;

import model.shapes.Shape;


public interface ShapeReader {
    Shape read(String type, Map<String, String> props);
}