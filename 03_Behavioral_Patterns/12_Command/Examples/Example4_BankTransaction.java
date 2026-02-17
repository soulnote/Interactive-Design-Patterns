/**
 * Example 4: Bank Transaction Command
 * Demonstrates command pattern for banking operations.
 */

interface Command {
    void execute();
    void undo();
}

class BankAccount {
    private double balance;
    public void deposit(double amount) { balance += amount; System.out.println("Deposited: " + amount); }
    public void withdraw(double amount) { balance -= amount; System.out.println("Withdrew: " + amount); }
    public double getBalance() { return balance; }
}

class DepositCommand implements Command {
    private BankAccount account;
    private double amount;
    public DepositCommand(BankAccount a, double amt) { account = a; amount = amt; }
    public void execute() { account.deposit(amount); }
    public void undo() { account.withdraw(amount); }
}

class WithdrawCommand implements Command {
    private BankAccount account;
    private double amount;
    public WithdrawCommand(BankAccount a, double amt) { account = a; amount = amt; }
    public void execute() { account.withdraw(amount); }
    public void undo() { account.deposit(amount); }
}

public class Example4_BankTransaction {
    public static void main(String[] args) {
        BankAccount account = new BankAccount();
        Command deposit = new DepositCommand(account, 100);
        deposit.execute();
        deposit.undo();
        System.out.println("Balance: " + account.getBalance());
    }
}
