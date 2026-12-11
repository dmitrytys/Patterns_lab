package model;

import model.event.DrawingEvent;


public interface DrawingListener {
    void onDrawingEvent(DrawingEvent event);
}