/**
 * Solution 4: Notification Adapter
 */

interface Notification {
    void send(String to, String message);
}

class SMSService {
    public void sendSMS(String phone, String msg) {
        System.out.println("SMS to " + phone + ": " + msg);
    }
}

class EmailService {
    public void sendEmail(String email, String subject, String body) {
        System.out.println("Email to " + email + ": " + subject);
    }
}

class NotificationAdapter implements Notification {
    private SMSService sms;
    private EmailService email;
    
    public NotificationAdapter() {
        this.sms = new SMSService();
        this.email = new EmailService();
    }
    
    @Override
    public void send(String to, String message) {
        if (to.contains("@")) {
            email.sendEmail(to, "Notification", message);
        } else {
            sms.sendSMS(to, message);
        }
    }
}

public class Solution4_NotificationAdapter {
    public static void main(String[] args) {
        Notification notification = new NotificationAdapter();
        notification.send("+1234567890", "Hello via SMS");
        notification.send("user@email.com", "Hello via Email");
    }
}
