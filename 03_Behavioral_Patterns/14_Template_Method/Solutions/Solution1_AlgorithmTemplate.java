/**
 * Solution 1: Algorithm Template
 */
abstract class Algorithm {
    void execute() { step1(); step2(); }
    abstract void step1();
    void step2() { }
}

class MyAlgo extends Algorithm {
    public void step1() { System.out.println("Step 1"); }
}

public class Solution1_AlgorithmTemplate {
    public static void main(String[] args) { new MyAlgo().execute(); }
}
