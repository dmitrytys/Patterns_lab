package model.geom;


public interface TextMeasurer {
    Size measure(String text, int fontSize);
    int ascent(int fontSize);
}