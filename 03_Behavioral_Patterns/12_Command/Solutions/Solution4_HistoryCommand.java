/**
 * Solution 4: History Command
 */

interface Command { void execute(); void undo(); }

class CommandHistory {
    private java.util.Stack<Command> history = new java.util.Stack<>();
    public void execute(Command cmd) { cmd.execute(); history.push(cmd); }
    public void undo() { if (!history.isEmpty()) history.pop().undo(); }
}

class Action implements Command {
    private String name;
    public Action(String n) { name = n; }
    public void execute() { System.out.println("Doing: " + name); }
    public void undo() { System.out.println("Undoing: " + name); }
}

public class Solution4_HistoryCommand {
    public static void main(String[] args) {
        CommandHistory history = new CommandHistory();
        history.execute(new Action("Task 1"));
        history.execute(new Action("Task 2"));
        history.undo();
    }
}
