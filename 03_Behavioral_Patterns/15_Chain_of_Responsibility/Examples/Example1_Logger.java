/**
 * Example 1: Logger Chain
 */

interface Logger {
    void setNext(Logger logger);
    void log(String msg, int level);
}

abstract class LoggerChain implements Logger {
    protected Logger next;
    public void setNext(Logger l) { next = l; }
    public void log(String msg, int level) {
        if (next != null) next.log(msg, level);
    }
}

class DebugLogger extends LoggerChain {
    public void log(String msg, int level) {
        if (level <= 1) System.out.println("DEBUG: " + msg);
        else super.log(msg, level);
    }
}

class ErrorLogger extends LoggerChain {
    public void log(String msg, int level) {
        if (level <= 3) System.out.println("ERROR: " + msg);
        else super.log(msg, level);
    }
}

public class Example1_Logger {
    public static void main(String[] args) {
        Logger debug = new DebugLogger();
        debug.setNext(new ErrorLogger());
        debug.log("Test", 2);
    }
}
