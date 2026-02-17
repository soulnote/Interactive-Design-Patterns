/**
 * Solution 2: Builder Template
 */
abstract class Builder {
    void build() { step1(); step2(); }
    abstract void step1();
    void step2() { }
}
class ConcreteBuilder extends Builder {
    public void step1() { System.out.println("Step 1"); }
}
public class Solution2_BuilderTemplate {
    public static void main(String[] args) { new ConcreteBuilder().build(); }
}
