/**
 * Solution 1: Email Facade
 */

class SMTP { void connect() { } void send(String to, String msg) { } }
class SpamFilter { boolean isSpam(String msg) { return false; } }
class Logger { void log(String msg) { } }

class EmailFacade {
    private SMTP smtp;
    private SpamFilter filter;
    private Logger logger;
    
    public EmailFacade() {
        this.smtp = new SMTP();
        this.filter = new SpamFilter();
        this.logger = new Logger();
    }
    
    public void sendEmail(String to, String message) {
        if (!filter.isSpam(message)) {
            smtp.connect();
            smtp.send(to, message);
            logger.log("Email sent to " + to);
        }
    }
}

public class Solution1_EmailFacade {
    public static void main(String[] args) {
        EmailFacade email = new EmailFacade();
        email.sendEmail("test@example.com", "Hello");
    }
}
