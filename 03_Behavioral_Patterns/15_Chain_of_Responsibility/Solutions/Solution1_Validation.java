/**
 * Solution 1: Validation Chain
 */
interface Validator {
    void setNext(Validator v);
    void validate(String input);
}

abstract class ValChain implements Validator {
    protected Validator next;
    public void setNext(Validator v) { next = v; }
    public void validate(String input) {
        if (next != null) next.validate(input);
    }
}

class CheckNull extends ValChain {
    public void validate(String input) {
        System.out.println("Checking null");
        super.validate(input);
    }
}

public class Solution1_Validation {
    public static void main(String[] args) {
        Validator v = new CheckNull();
        v.validate("test");
    }
}
