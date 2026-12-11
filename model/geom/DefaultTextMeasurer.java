package model.geom;


public final class DefaultTextMeasurer implements TextMeasurer {
    private static final double AVG_CHAR_WIDTH = 0.6;
    private static final double ASCENT_RATIO = 0.8;
    private static final double LINE_HEIGHT_RATIO = 1.2;

    @Override public Size measure(String text, int fontSize) {
        int width = (int) Math.ceil(fontSize * AVG_CHAR_WIDTH * text.length());
        int height = (int) Math.ceil(fontSize * LINE_HEIGHT_RATIO);
        return new Size(Math.max(1, width), Math.max(1, height));
    }

    @Override public int ascent(int fontSize) {
        return (int) Math.ceil(fontSize * ASCENT_RATIO);
    }
}