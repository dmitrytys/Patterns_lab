package controller;

import model.Drawing;


public interface EditorListener {
    void documentChanged(Drawing document);
    void statusChanged(EditorStatus status);
}