/**
 * Solution 3: Print Command
 */

interface Command { void execute(); }

class Printer { public void print(String doc) { System.out.println("Printing: " + doc); } }

class PrintCommand implements Command {
    private Printer printer; private String doc;
    public PrintCommand(Printer p, String d) { printer = p; doc = d; }
    public void execute() { printer.print(doc); }
}

public class Solution3_PrintCommand {
    public static void main(String[] args) {
        Printer printer = new Printer();
        Command cmd = new PrintCommand(printer, "Report.pdf");
        cmd.execute();
    }
}
