/**
 * Solution 3: Approval Chain
 */
interface Approver {
    void setNext(Approver a);
    void approve(int amount);
}
abstract class ApproveChain implements Approver {
    protected Approver next;
    public void setNext(Approver a) { next = a; }
    public void approve(int amount) {
        if (next != null) next.approve(amount);
    }
}
class Manager extends ApproveChain {
    public void approve(int amount) { System.out.println("Manager approved"); super.approve(amount); }
}
public class Solution3_Approval {
    public static void main(String[] args) { new Manager().approve(100); }
}
