/**
 * Example 5: Notification System Factory
 * Enum-based Factory Method with validation and configuration
 */

import java.util.*;

interface Notification {
    boolean send(String recipient, String subject, String message);
    String getType();
    boolean isDelivered();
}

class EmailNotification implements Notification {
    private String smtpServer;
    private boolean delivered = false;
    
    public EmailNotification(String smtpServer) { this.smtpServer = smtpServer; }
    
    public boolean send(String recipient, String subject, String message) {
        System.out.printf("Email via %s to %s: %s - %s%n", smtpServer, recipient, subject, message);
        delivered = true;
        return true;
    }
    
    public String getType() { return "EMAIL"; }
    public boolean isDelivered() { return delivered; }
}

class SMSNotification implements Notification {
    private String provider;
    private boolean delivered = false;
    
    public SMSNotification(String provider) { this.provider = provider; }
    
    public boolean send(String recipient, String subject, String message) {
        System.out.printf("SMS via %s to %s: %s%n", provider, recipient, message);
        delivered = true;
        return true;
    }
    
    public String getType() { return "SMS"; }
    public boolean isDelivered() { return delivered; }
}

class PushNotification implements Notification {
    private String platform;
    private boolean delivered = false;
    
    public PushNotification(String platform) { this.platform = platform; }
    
    public boolean send(String recipient, String subject, String message) {
        System.out.printf("Push via %s to %s: %s - %s%n", platform, recipient, subject, message);
        delivered = true;
        return true;
    }
    
    public String getType() { return "PUSH"; }
    public boolean isDelivered() { return delivered; }
}

class SlackNotification implements Notification {
    private String workspace;
    private boolean delivered = false;
    
    public SlackNotification(String workspace) { this.workspace = workspace; }
    
    public boolean send(String recipient, String subject, String message) {
        System.out.printf("Slack in %s to %s: %s%n", workspace, recipient, message);
        delivered = true;
        return true;
    }
    
    public String getType() { return "SLACK"; }
    public boolean isDelivered() { return delivered; }
}

enum NotificationType {
    EMAIL("email") {
        public Notification create(Map<String, String> config) {
            return new EmailNotification(config.getOrDefault("smtp", "smtp.gmail.com"));
        }
        
        public boolean validate(String recipient) {
            return recipient.contains("@");
        }
    },
    
    SMS("sms") {
        public Notification create(Map<String, String> config) {
            return new SMSNotification(config.getOrDefault("provider", "Twilio"));
        }
        
        public boolean validate(String recipient) {
            return recipient.matches("\\+?[0-9]{10,15}");
        }
    },
    
    PUSH("push") {
        public Notification create(Map<String, String> config) {
            return new PushNotification(config.getOrDefault("platform", "FCM"));
        }
        
        public boolean validate(String recipient) {
            return recipient.length() > 10; // Device token validation
        }
    },
    
    SLACK("slack") {
        public Notification create(Map<String, String> config) {
            return new SlackNotification(config.getOrDefault("workspace", "default"));
        }
        
        public boolean validate(String recipient) {
            return recipient.startsWith("@") || recipient.startsWith("#");
        }
    };
    
    private final String typeName;
    
    NotificationType(String typeName) { this.typeName = typeName; }
    
    public abstract Notification create(Map<String, String> config);
    public abstract boolean validate(String recipient);
    
    public String getTypeName() { return typeName; }
    
    public static NotificationType fromString(String type) {
        for (NotificationType nt : values()) {
            if (nt.typeName.equalsIgnoreCase(type)) {
                return nt;
            }
        }
        throw new IllegalArgumentException("Unknown notification type: " + type);
    }
}

class NotificationFactory {
    private final Map<String, String> defaultConfig;
    
    public NotificationFactory() {
        this.defaultConfig = new HashMap<>();
        defaultConfig.put("smtp", "smtp.company.com");
        defaultConfig.put("provider", "CompanySMS");
        defaultConfig.put("platform", "CompanyPush");
        defaultConfig.put("workspace", "company-workspace");
    }
    
    public Notification createNotification(String type, Map<String, String> config) {
        NotificationType notificationType = NotificationType.fromString(type);
        
        Map<String, String> mergedConfig = new HashMap<>(defaultConfig);
        if (config != null) {
            mergedConfig.putAll(config);
        }
        
        return notificationType.create(mergedConfig);
    }
    
    public Notification createNotification(String type) {
        return createNotification(type, null);
    }
    
    public boolean validateRecipient(String type, String recipient) {
        NotificationType notificationType = NotificationType.fromString(type);
        return notificationType.validate(recipient);
    }
    
    public List<String> getSupportedTypes() {
        return Arrays.stream(NotificationType.values())
                    .map(NotificationType::getTypeName)
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}

class NotificationService {
    private final NotificationFactory factory;
    private final List<Notification> sentNotifications;
    
    public NotificationService() {
        this.factory = new NotificationFactory();
        this.sentNotifications = new ArrayList<>();
    }
    
    public boolean sendNotification(String type, String recipient, String subject, String message) {
        return sendNotification(type, recipient, subject, message, null);
    }
    
    public boolean sendNotification(String type, String recipient, String subject, 
                                  String message, Map<String, String> config) {
        try {
            if (!factory.validateRecipient(type, recipient)) {
                System.err.println("Invalid recipient for " + type + ": " + recipient);
                return false;
            }
            
            Notification notification = factory.createNotification(type, config);
            boolean success = notification.send(recipient, subject, message);
            
            if (success) {
                sentNotifications.add(notification);
            }
            
            return success;
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
            return false;
        }
    }
    
    public void printDeliveryReport() {
        System.out.println("\n=== Delivery Report ===");
        Map<String, Long> counts = sentNotifications.stream()
            .collect(HashMap::new, 
                    (map, notif) -> map.merge(notif.getType(), 1L, Long::sum),
                    (map1, map2) -> { map1.putAll(map2); return map1; });
        
        counts.forEach((type, count) -> 
            System.out.println(type + ": " + count + " notifications sent"));
        
        long delivered = sentNotifications.stream()
            .mapToLong(n -> n.isDelivered() ? 1 : 0)
            .sum();
        
        System.out.println("Total delivered: " + delivered + "/" + sentNotifications.size());
    }
}

public class NotificationFactoryExample {
    public static void main(String[] args) {
        NotificationService service = new NotificationService();
        
        System.out.println("Supported types: " + service.factory.getSupportedTypes());
        System.out.println();
        
        // Send various notifications
        service.sendNotification("email", "user@example.com", "Welcome", "Welcome to our service!");
        service.sendNotification("sms", "+1234567890", "", "Your verification code is 123456");
        service.sendNotification("push", "device_token_12345", "New Message", "You have a new message");
        service.sendNotification("slack", "@john.doe", "", "Meeting in 5 minutes");
        service.sendNotification("slack", "#general", "", "System maintenance tonight");
        
        // Custom configuration
        Map<String, String> customConfig = new HashMap<>();
        customConfig.put("smtp", "smtp.custom.com");
        service.sendNotification("email", "admin@company.com", "Alert", "System alert!", customConfig);
        
        // Invalid recipients
        service.sendNotification("email", "invalid-email", "Test", "This should fail");
        service.sendNotification("sms", "invalid-phone", "", "This should fail");
        
        service.printDeliveryReport();
    }
}