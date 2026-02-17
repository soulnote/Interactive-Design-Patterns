/**
 * Example 2: Bank Facade
 * 
 * Simplifies complex banking operations.
 */

class Account { void checkBalance() { } }
class Loan { void apply() { } void approve() { } }
class CreditCard { void issue() { } void activate() { } }

class BankFacade {
    private Account account;
    private Loan loan;
    private CreditCard card;
    
    public BankFacade() {
        this.account = new Account();
        this.loan = new Loan();
        this.card = new CreditCard();
    }
    
    public void openAccount() {
        System.out.println("Opening account...");
        account.checkBalance();
        System.out.println("Account opened");
    }
    
    public void applyForLoan() {
        System.out.println("Processing loan...");
        loan.apply();
        loan.approve();
    }
    
    public void getCreditCard() {
        System.out.println("Issuing card...");
        card.issue();
        card.activate();
    }
}

public class Example2_BankFacade {
    public static void main(String[] args) {
        BankFacade bank = new BankFacade();
        bank.openAccount();
        bank.applyForLoan();
        bank.getCreditCard();
    }
}
