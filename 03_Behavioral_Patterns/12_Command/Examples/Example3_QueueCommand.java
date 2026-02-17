/**
 * Example 3: Command Queue
 * Demonstrates command pattern with queue execution.
 */

interface Command {
    void execute();
}

class Task implements Command {
    private String name;
    public Task(String n) { name = n; }
    public void execute() { System.out.println("Executing: " + name); }
}

class CommandQueue {
    private java.util.Queue<Command> queue = new java.util.LinkedList<>();
    public void addCommand(Command c) { queue.add(c); }
    public void executeAll() {
        while (!queue.isEmpty()) {
            queue.poll().execute();
        }
    }
}

public class Example3_QueueCommand {
    public static void main(String[] args) {
        CommandQueue queue = new CommandQueue();
        queue.addCommand(new Task("Task 1"));
        queue.addCommand(new Task("Task 2"));
        queue.addCommand(new Task("Task 3"));
        queue.executeAll();
    }
}
