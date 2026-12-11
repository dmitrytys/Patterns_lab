package view.swing;


public enum AppAction {
    NEW("New"),
    OPEN("Open"),
    SAVE_AS("Save as"),
    EXPORT_PNG("Export PNG"),
    QUIT("Quit"),
    UNDO("Undo"),
    REDO("Redo"),
    SELECT_ALL("Select all"),
    CLEAR_SELECTION("Clear selection"),
    DELETE("Delete"),
    ABOUT("About");

    private final String title;

    AppAction(String title) { this.title = title; }

    public String title() { return title; }
}