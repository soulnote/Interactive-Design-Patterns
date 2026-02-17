/**
 * Example 2: Notification Builder
 */

import java.util.*;

// Product
class Notification {
    private String title;
    private String message;
    private String sender;
    private List<String> recipients;
    private Priority priority;
    private Date scheduledTime;
    private Map<String, Object> metadata;
    
    private Notification(Builder builder) {
        this.title = builder.title;
        this.message = builder.message;
        this.sender = builder.sender;
        this.recipients = builder.recipients;
        this.priority = builder.priority;
        this.scheduledTime = builder.scheduledTime;
        this.metadata = builder.metadata;
    }
    
    // Getters
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getSender() { return sender; }
    public List<String> getRecipients() { return recipients; }
    public Priority getPriority() { return priority; }
    public Date getScheduledTime() { return scheduledTime; }
    public Map<String, Object> getMetadata() { return metadata; }
    
    @Override
    public String toString() {
        return "Notification{" +
            "title='" + title + '\'' +
            ", message='" + message + '\'' +
            ", sender='" + sender + '\'' +
            ", recipients=" + recipients +
            ", priority=" + priority +
            ", scheduledTime=" + scheduledTime +
            '}';
    }
    
    // Builder
    static class Builder {
        private String title = "";
        private String message = "";
        private String sender = "";
        private List<String> recipients = new ArrayList<>();
        private Priority priority = Priority.NORMAL;
        private Date scheduledTime = null;
        private Map<String, Object> metadata = new HashMap<>();
        
        public Builder title(String title) { this.title = title; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder sender(String sender) { this.sender = sender; return this; }
        public Builder addRecipient(String recipient) { this.recipients.add(recipient); return this; }
        public Builder priority(Priority priority) { this.priority = priority; return this; }
        public Builder scheduledTime(Date time) { this.scheduledTime = time; return this; }
        public Builder addMetadata(String key, Object value) { this.metadata.put(key, value); return this; }
        
        public Notification build() {
            if (title.isEmpty() || message.isEmpty()) {
                throw new IllegalStateException("Title and message are required");
            }
            return new Notification(this);
        }
    }
}

enum Priority { LOW, NORMAL, HIGH, URGENT }

// Director
class NotificationDirector {
    public Notification createWelcomeNotification(String email) {
        return new Notification.Builder()
            .title("Welcome!")
            .message("Welcome to our platform, " + email)
            .sender("system@company.com")
            .priority(Priority.NORMAL)
            .addMetadata("type", "welcome")
            .build();
    }
    
    public Notification createAlertNotification(String message) {
        return new Notification.Builder()
            .title("Alert")
            .message(message)
            .sender("alerts@company.com")
            .priority(Priority.URGENT)
            .addMetadata("type", "alert")
            .build();
    }
}

// Main
public class Example2_NotificationBuilder {
    public static void main(String[] args) {
        // Using builder directly
        Notification n1 = new Notification.Builder()
            .title("Hello")
            .message("World")
            .sender("test@test.com")
            .addRecipient("user1@test.com")
            .addRecipient("user2@test.com")
            .priority(Priority.HIGH)
            .build();
        
        System.out.println(n1);
        
        // Using director
        NotificationDirector director = new NotificationDirector();
        Notification n2 = director.createWelcomeNotification("john@example.com");
        System.out.println(n2);
    }
}
