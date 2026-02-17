/**
 * Example 2: Text Editor Command
 * Demonstrates command pattern with text editing and undo.
 */

interface Command {
    void execute();
    void undo();
}

class TextEditor {
    private StringBuilder text = new StringBuilder();
    public void insert(String s) { text.append(s); }
    public void delete(int n) { 
        if (text.length() >= n) text.delete(text.length()-n, text.length()); 
    }
    public String getText() { return text.toString(); }
}

class InsertCommand implements Command {
    private TextEditor editor;
    private String text;
    public InsertCommand(TextEditor e, String t) { editor = e; text = t; }
    public void execute() { editor.insert(text); }
    public void undo() { editor.delete(text.length()); }
}

class DeleteCommand implements Command {
    private TextEditor editor;
    private int count;
    public DeleteCommand(TextEditor e, int n) { editor = e; count = n; }
    public void execute() { editor.delete(count); }
    public void undo() { editor.insert("deleted"); }
}

public class Example2_TextEditor {
    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        Command cmd1 = new InsertCommand(editor, "Hello");
        cmd1.execute();
        System.out.println(editor.getText());
        cmd1.undo();
        System.out.println(editor.getText());
    }
}
