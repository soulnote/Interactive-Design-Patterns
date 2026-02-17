/**
 * Example 3: Organization Hierarchy Composite
 */

interface Employee {
    void showDetails();
}

class Developer implements Employee {
    private String name;
    public Developer(String n) { name = n; }
    public void showDetails() { System.out.println("Developer: " + name); }
}

class Manager implements Employee {
    private String name;
    private java.util.List<Employee> reports = new java.util.ArrayList<>();
    public Manager(String n) { name = n; }
    public void add(Employee e) { reports.add(e); }
    public void showDetails() {
        System.out.println("Manager: " + name);
        for (Employee e : reports) e.showDetails();
    }
}

public class Example3_EmployeeComponent {
    public static void main(String[] args) {
        Manager ceo = new Manager("John");
        Manager vp = new Manager("Sarah");
        vp.add(new Developer("Mike"));
        vp.add(new Developer("Emma"));
        ceo.add(vp);
        ceo.add(new Developer("Tom"));
        ceo.showDetails();
    }
}
