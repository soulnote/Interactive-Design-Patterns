/**
 * Solution 3: Travel Template
 */
abstract class Travel { 
    void plan() { step1(); step2(); } 
    abstract void step1();
    void step2() { }
}
class Trip extends Travel { 
    public void step1() { System.out.println("Book"); } 
}
public class Solution3_TravelTemplate { 
    public static void main(String[] args) { new Trip().plan(); }
}
