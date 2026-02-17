/**
 * Example 1: Vending Machine State
 * Demonstrates state pattern with vending machine.
 */

interface State {
    void insertMoney(VendingMachine vm);
    void selectItem(VendingMachine vm);
    void dispense(VendingMachine vm);
}

class NoMoneyState implements State {
    public void insertMoney(VendingMachine vm) { 
        System.out.println("Money inserted"); 
        vm.setState(vm.hasMoneyState); 
    }
    public void selectItem(VendingMachine vm) { System.out.println("Insert money first"); }
    public void dispense(VendingMachine vm) { System.out.println("Insert money first"); }
}

class HasMoneyState implements State {
    public void insertMoney(VendingMachine vm) { System.out.println("Money already inserted"); }
    public void selectItem(VendingMachine vm) { 
        System.out.println("Item selected"); 
        vm.setState(vm.dispenseState); 
    }
    public void dispense(VendingMachine vm) { System.out.println("Select item first"); }
}

class DispenseState implements State {
    public void insertMoney(VendingMachine vm) { System.out.println("Wait for dispense"); }
    public void selectItem(VendingMachine vm) { System.out.println("Already dispensing"); }
    public void dispense(VendingMachine vm) { 
        System.out.println("Dispensing item"); 
        vm.setState(vm.noMoneyState); 
    }
}

class VendingMachine {
    State noMoneyState, hasMoneyState, dispenseState, state;
    public VendingMachine() {
        noMoneyState = new NoMoneyState();
        hasMoneyState = new HasMoneyState();
        dispenseState = new DispenseState();
        state = noMoneyState;
    }
    public void setState(State s) { state = s; }
    public void insertMoney() { state.insertMoney(this); }
    public void selectItem() { state.selectItem(this); }
    public void dispense() { state.dispense(this); }
}

public class Example1_VendingMachine {
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine();
        vm.insertMoney();
        vm.selectItem();
        vm.dispense();
    }
}
