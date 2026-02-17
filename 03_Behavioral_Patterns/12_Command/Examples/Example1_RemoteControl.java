/**
 * Example 1: Remote Control Command
 * Demonstrates basic command pattern with remote control.
 */

interface Command {
    void execute();
    void undo();
}

class Light {
    public void on() { System.out.println("Light is ON"); }
    public void off() { System.out.println("Light is OFF"); }
}

class LightOnCommand implements Command {
    private Light light;
    public LightOnCommand(Light l) { light = l; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class LightOffCommand implements Command {
    private Light light;
    public LightOffCommand(Light l) { light = l; }
    public void execute() { light.off(); }
    public void undo() { light.on(); }
}

class RemoteControl {
    private Command command;
    public void setCommand(Command c) { command = c; }
    public void pressButton() { command.execute(); }
    public void pressUndo() { command.undo(); }
}

public class Example1_RemoteControl {
    public static void main(String[] args) {
        Light light = new Light();
        Command onCmd = new LightOnCommand(light);
        Command offCmd = new LightOffCommand(light);
        
        RemoteControl remote = new RemoteControl();
        remote.setCommand(onCmd);
        remote.pressButton();
        remote.pressUndo();
        
        remote.setCommand(offCmd);
        remote.pressButton();
        remote.pressUndo();
    }
}
