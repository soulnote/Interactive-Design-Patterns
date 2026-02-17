/**
 * Solution 2: Organization Component
 */

interface Person {
    void show();
}

class Worker implements Person {
    private String name;
    public Worker(String n) { name = n; }
    public void show() { System.out.println("Worker: " + name); }
}

class Department implements Person {
    private String name;
    private java.util.List<Person> people = new java.util.ArrayList<>();
    public Department(String n) { name = n; }
    public void add(Person p) { people.add(p); }
    public void show() {
        System.out.println("Department: " + name);
        for (Person p : people) p.show();
    }
}

public class Solution2_OrganizationComponent {
    public static void main(String[] args) {
        Department dept = new Department("Engineering");
        dept.add(new Worker("Alice"));
        dept.add(new Worker("Bob"));
        dept.show();
    }
}
