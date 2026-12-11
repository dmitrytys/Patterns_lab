package model.command;


public interface Command {
    void execute();
    void undo();
    default void redo() { execute(); }
    default String description() { return getClass().getSimpleName(); }
}