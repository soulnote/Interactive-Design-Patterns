/**
 * Solution 1: Calculator Command
 */

interface Command { void execute(); void undo(); }

class Calculator {
    private int result;
    public void add(int n) { result += n; }
    public void sub(int n) { result -= n; }
    public int getResult() { return result; }
}

class AddCommand implements Command {
    private Calculator calc;
    private int num;
    public AddCommand(Calculator c, int n) { calc = c; num = n; }
    public void execute() { calc.add(num); }
    public void undo() { calc.sub(num); }
}

public class Solution1_CalculatorCommand {
    public static void main(String[] args) {
        Calculator calc = new Calculator();
        Command cmd = new AddCommand(calc, 10);
        cmd.execute();
        System.out.println(calc.getResult());
        cmd.undo();
        System.out.println(calc.getResult());
    }
}
