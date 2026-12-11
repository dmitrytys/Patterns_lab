package controller;

import java.util.Objects;


public final class EditorStatus {
    private final EditorMode mode;
    private final String activeToolId;
    private final boolean canUndo;
    private final boolean canRedo;
    private final boolean hasSelection;

    public EditorStatus(EditorMode mode, String activeToolId,
                        boolean canUndo, boolean canRedo, boolean hasSelection) {
        this.mode = mode;
        this.activeToolId = activeToolId;
        this.canUndo = canUndo;
        this.canRedo = canRedo;
        this.hasSelection = hasSelection;
    }

    public EditorMode mode() { return mode; }
    public String activeToolId() { return activeToolId; }
    public boolean canUndo() { return canUndo; }
    public boolean canRedo() { return canRedo; }
    public boolean hasSelection() { return hasSelection; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EditorStatus)) return false;
        EditorStatus s = (EditorStatus) o;
        return canUndo == s.canUndo && canRedo == s.canRedo && hasSelection == s.hasSelection
            && mode == s.mode && Objects.equals(activeToolId, s.activeToolId);
    }
    @Override public int hashCode() {
        return Objects.hash(mode, activeToolId, canUndo, canRedo, hasSelection);
    }
}