/**
 * Solution 4: ATM State
 */

interface ATMState { void withdraw(ATM atm); }

class HasCard implements ATMState {
    public void withdraw(ATM a) { System.out.println("Withdrawing cash"); }
}

class ATM {
    private ATMState state = new HasCard();
    public void setState(ATMState s) { state = s; }
    public void withdraw() { state.withdraw(this); }
}

public class Solution4_ATMState {
    public static void main(String[] args) {
        ATM atm = new ATM();
        atm.withdraw();
    }
}
