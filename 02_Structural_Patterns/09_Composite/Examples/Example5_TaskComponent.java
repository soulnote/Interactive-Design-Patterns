/**
 * Example 5: Task Composite
 * Demonstrates task hierarchy.
 */

interface Task {
    void execute();
    int getHours();
}

class SimpleTask implements Task {
    private String name;
    private int hours;
    public SimpleTask(String n, int h) { name = n; hours = h; }
    public void execute() { System.out.println("Doing: " + name); }
    public int getHours() { return hours; }
}

class TaskGroup implements Task {
    private String name;
    private java.util.List<Task> tasks = new java.util.ArrayList<>();
    public TaskGroup(String n) { name = n; }
    public void add(Task t) { tasks.add(t); }
    public void execute() {
        System.out.println("Group: " + name);
        for (Task t : tasks) t.execute();
    }
    public int getHours() {
        int total = 0;
        for (Task t : tasks) total += t.getHours();
        return total;
    }
}

public class Example5_TaskComponent {
    public static void main(String[] args) {
        TaskGroup project = new TaskGroup("Project");
        project.add(new SimpleTask("Design", 10));
        TaskGroup dev = new TaskGroup("Development");
        dev.add(new SimpleTask("Frontend", 20));
        dev.add(new SimpleTask("Backend", 30));
        project.add(dev);
        project.execute();
        System.out.println("Total hours: " + project.getHours());
    }
}
