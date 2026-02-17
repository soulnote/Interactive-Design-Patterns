/**
 * Solution 4: Branch Component
 */

interface TreePart {
    void show();
}

class Leaf implements TreePart {
    private String name;
    public Leaf(String n) { name = n; }
    public void show() { System.out.println("Leaf: " + name); }
}

class Branch implements TreePart {
    private String name;
    private java.util.List<TreePart> parts = new java.util.ArrayList<>();
    public Branch(String n) { name = n; }
    public void add(TreePart p) { parts.add(p); }
    public void show() {
        System.out.println("Branch: " + name);
        for (TreePart p : parts) p.show();
    }
}

public class Solution4_BranchComponent {
    public static void main(String[] args) {
        Branch tree = new Branch("Main");
        tree.add(new Leaf("Leaf1"));
        tree.add(new Leaf("Leaf2"));
        tree.show();
    }
}
