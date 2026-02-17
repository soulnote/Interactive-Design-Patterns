/**
 * Example 3: Cross-Platform UI Component Factory
 * Factory Method for creating platform-specific UI components
 */

interface Button {
    void render();
    void onClick();
}

interface Checkbox {
    void render();
    void toggle();
}

class WindowsButton implements Button {
    public void render() { System.out.println("Rendering Windows-style button"); }
    public void onClick() { System.out.println("Windows button clicked"); }
}

class MacButton implements Button {
    public void render() { System.out.println("Rendering Mac-style button"); }
    public void onClick() { System.out.println("Mac button clicked"); }
}

class LinuxButton implements Button {
    public void render() { System.out.println("Rendering Linux-style button"); }
    public void onClick() { System.out.println("Linux button clicked"); }
}

class WindowsCheckbox implements Checkbox {
    public void render() { System.out.println("Rendering Windows-style checkbox"); }
    public void toggle() { System.out.println("Windows checkbox toggled"); }
}

class MacCheckbox implements Checkbox {
    public void render() { System.out.println("Rendering Mac-style checkbox"); }
    public void toggle() { System.out.println("Mac checkbox toggled"); }
}

class LinuxCheckbox implements Checkbox {
    public void render() { System.out.println("Rendering Linux-style checkbox"); }
    public void toggle() { System.out.println("Linux checkbox toggled"); }
}

abstract class UIFactory {
    public abstract Button createButton();
    public abstract Checkbox createCheckbox();
    
    public void renderUI() {
        Button button = createButton();
        Checkbox checkbox = createCheckbox();
        
        button.render();
        checkbox.render();
        
        button.onClick();
        checkbox.toggle();
    }
}

class WindowsUIFactory extends UIFactory {
    public Button createButton() { return new WindowsButton(); }
    public Checkbox createCheckbox() { return new WindowsCheckbox(); }
}

class MacUIFactory extends UIFactory {
    public Button createButton() { return new MacButton(); }
    public Checkbox createCheckbox() { return new MacCheckbox(); }
}

class LinuxUIFactory extends UIFactory {
    public Button createButton() { return new LinuxButton(); }
    public Checkbox createCheckbox() { return new LinuxCheckbox(); }
}

public class UIComponentFactoryExample {
    public static void main(String[] args) {
        String os = System.getProperty("os.name").toLowerCase();
        UIFactory factory;
        
        if (os.contains("win")) {
            factory = new WindowsUIFactory();
        } else if (os.contains("mac")) {
            factory = new MacUIFactory();
        } else {
            factory = new LinuxUIFactory();
        }
        
        System.out.println("Creating UI for: " + os);
        factory.renderUI();
    }
}