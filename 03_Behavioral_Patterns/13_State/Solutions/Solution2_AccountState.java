/**
 * Solution 2: Account State
 */

interface AccountState { void withdraw(Account a); }

class Active implements AccountState {
    public void withdraw(Account a) { System.out.println("Withdrawing..."); }
}

class Account {
    private AccountState state = new Active();
    public void setState(AccountState s) { state = s; }
    public void withdraw() { state.withdraw(this); }
}

public class Solution2_AccountState {
    public static void main(String[] args) {
        Account acc = new Account();
        acc.withdraw();
    }
}
