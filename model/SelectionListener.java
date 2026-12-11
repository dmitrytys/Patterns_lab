package model;

import model.event.SelectionEvent;

public interface SelectionListener {
    void onSelectionChanged(SelectionEvent event);
}