/**
 * Solution 1: Student Prototype
 */

class Student implements Cloneable {
    private String name, id, course;
    private int[] grades;
    
    public Student(String name, String id, String course, int[] grades) {
        this.name = name; this.id = id; this.course = course; this.grades = grades;
    }
    
    public Student clone() {
        return new Student(name, id, course, grades.clone());
    }
    
    public void setName(String n) { name = n; }
    public String getName() { return name; }
    public String getId() { return id; }
    public String getCourse() { return course; }
    public int[] getGrades() { return grades; }
}

class StudentRegistry {
    private static java.util.Map<String, Student> registry = new java.util.HashMap<>();
    
    static {
        registry.put("default", new Student("John", "001", "CS", new int[]{85, 90, 78}));
    }
    
    public static Student getStudent(String type) {
        return registry.get(type).clone();
    }
    
    public static void register(String type, Student s) { registry.put(type, s); }
}

public class Solution1_StudentPrototype {
    public static void main(String[] args) {
        Student s1 = StudentRegistry.getStudent("default");
        s1.setName("Jane");
        
        Student s2 = StudentRegistry.getStudent("default");
        
        System.out.println(s1.getName());
        System.out.println(s2.getName());
    }
}
