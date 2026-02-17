/**
 * Solution 2: Logger Adapter
 */

interface Logger {
    void log(String message);
}

class LegacyLogger {
    public void writeLog(String level, String msg) {
        System.out.println("[" + level + "] " + msg);
    }
}

class LoggerAdapter implements Logger {
    private LegacyLogger legacy;
    
    public LoggerAdapter() { this.legacy = new LegacyLogger(); }
    
    @Override
    public void log(String message) {
        legacy.writeLog("INFO", message);
    }
}

public class Solution2_LoggerAdapter {
    public static void main(String[] args) {
        Logger logger = new LoggerAdapter();
        logger.log("Application started");
    }
}
