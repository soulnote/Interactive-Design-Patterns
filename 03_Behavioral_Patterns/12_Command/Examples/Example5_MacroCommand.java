/**
 * Example 5: Macro Command
 * Demonstrates command pattern for executing multiple commands.
 */

interface Command {
    void execute();
}

class MacroCommand implements Command {
    private Command[] commands;
    public MacroCommand(Command[] cmds) { commands = cmds; }
    public void execute() {
        for (Command cmd : commands) cmd.execute();
    }
}

class SystemBackup implements Command {
    public void execute() { System.out.println("Backing up system..."); }
}

class SystemUpdate implements Command {
    public void execute() { System.out.println("Updating system..."); }
}

class SystemScan implements Command {
    public void execute() { System.out.println("Scanning for viruses..."); }
}

public class Example5_MacroCommand {
    public static void main(String[] args) {
        Command[] steps = {new SystemBackup(), new SystemUpdate(), new SystemScan()};
        MacroCommand macro = new MacroCommand(steps);
        macro.execute();
    }
}
