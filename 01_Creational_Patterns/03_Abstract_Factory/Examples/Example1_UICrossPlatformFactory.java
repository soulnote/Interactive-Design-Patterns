/**
 * Example 1: Cross-Platform UI Component Factory
 * 
 * Real-world scenario: Building a cross-platform application that needs
 * native-looking UI components on Windows, MacOS, and Linux.
 * 
 * This example demonstrates:
 * - Abstract Factory pattern for creating UI component families
 * - Platform-specific implementations
 * - Consistent look and feel across components
 */

import java.util.*;

// ==================== ABSTRACT PRODUCTS ====================

/**
 * Abstract Button product
 */
interface Button {
    void render();
    void addClickListener(Runnable listener);
    String getLabel();
}

/**
 * Abstract TextField product
 */
interface TextField {
    void render();
    String getText();
    void setText(String text);
    boolean isEditable();
}

/**
 * Abstract Checkbox product
 */
interface Checkbox {
    void render();
    boolean isChecked();
    void setChecked(boolean checked);
}

/**
 * Abstract Dropdown product
 */
interface Dropdown {
    void render();
    void addItem(String item);
    String getSelectedItem();
    List<String> getItems();
}

// ==================== WINDOWS FACTORY & PRODUCTS ====================

class WindowsButton implements Button {
    private String label;
    private List<Runnable> listeners = new ArrayList<>();
    
    public WindowsButton(String label) { this.label = label; }
    
    @Override
    public void render() {
        System.out.println("┌─────────────────────────┐");
        System.out.println("│    [" + label + "]     │");
        System.out.println("└─────────────────────────┘");
    }
    
    @Override
    public void addClickListener(Runnable listener) {
        listeners.add(listener);
    }
    
    @Override
    public String getLabel() { return label; }
}

class WindowsTextField implements TextField {
    private String text = "";
    private boolean editable = true;
    
    @Override
    public void render() {
        System.out.println("┌─────────────────────────┐");
        System.out.println("│ " + text + " │");
        System.out.println("└─────────────────────────┘");
    }
    
    @Override
    public String getText() { return text; }
    
    @Override
    public void setText(String text) { this.text = text; }
    
    @Override
    public boolean isEditable() { return editable; }
}

class WindowsCheckbox implements Checkbox {
    private boolean checked = false;
    private String label;
    
    public WindowsCheckbox(String label) { this.label = label; }
    
    @Override
    public void render() {
        String status = checked ? "[X]" : "[ ]";
        System.out.println(status + " " + label);
    }
    
    @Override
    public boolean isChecked() { return checked; }
    
    @Override
    public void setChecked(boolean checked) { this.checked = checked; }
}

class WindowsDropdown implements Dropdown {
    private List<String> items = new ArrayList<>();
    private int selectedIndex = -1;
    
    @Override
    public void render() {
        System.out.println("┌─────────────────────────┐");
        System.out.println("│ ▼ Select...            │");
        for (int i = 0; i < items.size(); i++) {
            String marker = (i == selectedIndex) ? "▶" : " ";
            System.out.println("│ " + marker + " " + items.get(i));
        }
        System.out.println("└─────────────────────────┘");
    }
    
    @Override
    public void addItem(String item) { items.add(item); }
    
    @Override
    public String getSelectedItem() {
        return selectedIndex >= 0 ? items.get(selectedIndex) : null;
    }
    
    @Override
    public List<String> getItems() { return new ArrayList<>(items); }
}

// ==================== MACOS FACTORY & PRODUCTS ====================

class MacOSButton implements Button {
    private String label;
    private List<Runnable> listeners = new ArrayList<>();
    
    public MacOSButton(String label) { this.label = label; }
    
    @Override
    public void render() {
        System.out.println(" ╭─────────────────────╮ ");
        System.out.println(" │      " + label + "       │ ");
        System.out.println(" ╰─────────────────────╯ ");
    }
    
    @Override
    public void addClickListener(Runnable listener) {
        listeners.add(listener);
    }
    
    @Override
    public String getLabel() { return label; }
}

class MacOSTextField implements TextField {
    private String text = "";
    private boolean editable = true;
    
    @Override
    public void render() {
        System.out.println(" ╭─────────────────────╮ ");
        System.out.println(" │ " + text + "│ ");
        System.out.println(" ╰─────────────────────╯ ");
    }
    
    @Override
    public String getText() { return text; }
    
    @Override
    public void setText(String text) { this.text = text; }
    
    @Override
    public boolean isEditable() { return editable; }
}

class MacOSCheckbox implements Checkbox {
    private boolean checked = false;
    private String label;
    
    public MacOSCheckbox(String label) { this.label = label; }
    
    @Override
    public void render() {
        String status = checked ? "☑" : "☐";
        System.out.println(status + " " + label);
    }
    
    @Override
    public boolean isChecked() { return checked; }
    
    @Override
    public void setChecked(boolean checked) { this.checked = checked; }
}

class MacOSDropdown implements Dropdown {
    private List<String> items = new ArrayList<>();
    private int selectedIndex = -1;
    
    @Override
    public void render() {
        System.out.println(" ╭─────────────────────╮ ");
        System.out.println(" │ ▼ Select...         │ ");
        for (int i = 0; i < items.size(); i++) {
            String marker = (i == selectedIndex) ? "▸" : " ";
            System.out.println(" │ " + marker + " " + items.get(i) + "           │ ");
        }
        System.out.println(" ╰─────────────────────╯ ");
    }
    
    @Override
    public void addItem(String item) { items.add(item); }
    
    @Override
    public String getSelectedItem() {
        return selectedIndex >= 0 ? items.get(selectedIndex) : null;
    }
    
    @Override
    public List<String> getItems() { return new ArrayList<>(items); }
}

// ==================== LINUX FACTORY & PRODUCTS ====================

class LinuxButton implements Button {
    private String label;
    private List<Runnable> listeners = new ArrayList<>();
    
    public LinuxButton(String label) { this.label = label; }
    
    @Override
    public void render() {
        System.out.println("+-----------------------+");
        System.out.println("|     " + label + "          |");
        System.out.println("+-----------------------+");
    }
    
    @Override
    public void addClickListener(Runnable listener) {
        listeners.add(listener);
    }
    
    @Override
    public String getLabel() { return label; }
}

class LinuxTextField implements TextField {
    private String text = "";
    private boolean editable = true;
    
    @Override
    public void render() {
        System.out.println("+-----------------------+");
        System.out.println("| " + text + " |");
        System.out.println("+-----------------------+");
    }
    
    @Override
    public String getText() { return text; }
    
    @Override
    public void setText(String text) { this.text = text; }
    
    @Override
    public boolean isEditable() { return editable; }
}

class LinuxCheckbox implements Checkbox {
    private boolean checked = false;
    private String label;
    
    public LinuxCheckbox(String label) { this.label = label; }
    
    @Override
    public void render() {
        String status = checked ? "[*]" : "[ ]";
        System.out.println(status + " " + label);
    }
    
    @Override
    public boolean isChecked() { return checked; }
    
    @Override
    public void setChecked(boolean checked) { this.checked = checked; }
}

class LinuxDropdown implements Dropdown {
    private List<String> items = new ArrayList<>();
    private int selectedIndex = -1;
    
    @Override
    public void render() {
        System.out.println("+-----------------------+");
        System.out.println("| ▼ Select...          |");
        for (int i = 0; i < items.size(); i++) {
            String marker = (i == selectedIndex) ? ">" : " ";
            System.out.println("| " + marker + " " + items.get(i));
        }
        System.out.println("+-----------------------+");
    }
    
    @Override
    public void addItem(String item) { items.add(item); }
    
    @Override
    public String getSelectedItem() {
        return selectedIndex >= 0 ? items.get(selectedIndex) : null;
    }
    
    @Override
    public List<String> getItems() { return new ArrayList<>(items); }
}

// ==================== ABSTRACT FACTORY ====================

interface UIFactory {
    Button createButton(String label);
    TextField createTextField();
    Checkbox createCheckbox(String label);
    Dropdown createDropdown();
}

// ==================== CONCRETE FACTORIES ====================

class WindowsUIFactory implements UIFactory {
    @Override
    public Button createButton(String label) {
        return new WindowsButton(label);
    }
    
    @Override
    public TextField createTextField() {
        return new WindowsTextField();
    }
    
    @Override
    public Checkbox createCheckbox(String label) {
        return new WindowsCheckbox(label);
    }
    
    @Override
    public Dropdown createDropdown() {
        return new WindowsDropdown();
    }
}

class MacOSUIFactory implements UIFactory {
    @Override
    public Button createButton(String label) {
        return new MacOSButton(label);
    }
    
    @Override
    public TextField createTextField() {
        return new MacOSTextField();
    }
    
    @Override
    public Checkbox createCheckbox(String label) {
        return new MacOSCheckbox(label);
    }
    
    @Override
    public Dropdown createDropdown() {
        return new MacOSDropdown();
    }
}

class LinuxUIFactory implements UIFactory {
    @Override
    public Button createButton(String label) {
        return new LinuxButton(label);
    }
    
    @Override
    public TextField createTextField() {
        return new LinuxTextField();
    }
    
    @Override
    public Checkbox createCheckbox(String label) {
        return new LinuxCheckbox(label);
    }
    
    @Override
    public Dropdown createDropdown() {
        return new LinuxDropdown();
    }
}

// ==================== CLIENT APPLICATION ====================

class LoginForm {
    private Button submitButton;
    private Button cancelButton;
    private TextField usernameField;
    private TextField passwordField;
    private Checkbox rememberMe;
    private Dropdown languageDropdown;
    
    public LoginForm(UIFactory factory) {
        this.submitButton = factory.createButton("Submit");
        this.cancelButton = factory.createButton("Cancel");
        this.usernameField = factory.createTextField();
        this.passwordField = factory.createTextField();
        this.rememberMe = factory.createCheckbox("Remember me");
        this.languageDropdown = factory.createDropdown();
        
        // Initialize dropdown
        languageDropdown.addItem("English");
        languageDropdown.addItem("Spanish");
        languageDropdown.addItem("French");
    }
    
    public void render() {
        System.out.println("\n=== Login Form ===");
        System.out.println("Username:");
        usernameField.render();
        System.out.println("Password:");
        passwordField.render();
        System.out.println();
        rememberMe.render();
        System.out.println("Language:");
        languageDropdown.render();
        System.out.println();
        submitButton.render();
        cancelButton.render();
    }
}

// ==================== FACTORY PRODUCER ====================

class UIFactoryProducer {
    public static UIFactory createFactory(String osType) {
        switch (osType.toLowerCase()) {
            case "windows": return new WindowsUIFactory();
            case "mac": return new MacOSUIFactory();
            case "linux": return new LinuxUIFactory();
            default: throw new IllegalArgumentException("Unknown OS: " + osType);
        }
    }
}

// ==================== MAIN DEMONSTRATION ====================

public class Example1_UICrossPlatformFactory {
    public static void main(String[] args) {
        String os = System.getProperty("os.name", "windows");
        System.out.println("Current OS: " + os);
        
        // Detect OS and create appropriate factory
        UIFactory factory;
        if (os.contains("Windows")) {
            factory = new WindowsUIFactory();
        } else if (os.contains("Mac")) {
            factory = new MacOSUIFactory();
        } else {
            factory = new LinuxUIFactory();
        }
        
        // Create login form with the factory
        LoginForm loginForm = new LoginForm(factory);
        loginForm.render();
        
        // Demonstrate factory switching
        System.out.println("\n=== Switching to MacOS style ===");
        UIFactory macFactory = new MacOSUIFactory();
        LoginForm macLoginForm = new LoginForm(macFactory);
        macLoginForm.render();
        
        System.out.println("\n=== Switching to Linux style ===");
        UIFactory linuxFactory = new LinuxUIFactory();
        LoginForm linuxLoginForm = new LoginForm(linuxFactory);
        linuxLoginForm.render();
    }
}

/*
 * KEY LEARNING POINTS:
 * 
 * 1. Abstract Factory Pattern:
 *    - UIFactory interface defines creation methods for all UI components
 *    - Each concrete factory (Windows, MacOS, Linux) creates platform-specific components
 *    - All components within a factory are consistent with each other
 * 
 * 2. Product Families:
 *    - Button, TextField, Checkbox, Dropdown form a family of related products
 *    - Products within a family work together seamlessly
 *    - Switching factory = switching entire look and feel
 * 
 * 3. Real-World Application:
 *    - Cross-platform applications (Electron, Java Swing, Qt)
 *    - Theming systems (light/dark mode)
 *    - Component libraries (Material Design, Bootstrap)
 * 
 * 4. Benefits:
 *    - Consistent UI across platform
 *    - Easy to switch between platforms
 *    - Isolates client from concrete implementations
 * 
 * 5. Extensibility:
 *    - Easy to add new platforms (e.g., Mobile factories)
 *    - Easy to add new components (requires updating all factories)
 */
