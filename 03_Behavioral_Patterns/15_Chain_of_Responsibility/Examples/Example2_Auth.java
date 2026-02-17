/**
 * Example 2: Authentication Chain
 */

interface AuthHandler {
    void setNext(AuthHandler h);
    void handle(String user);
}

abstract class Auth implements AuthHandler {
    protected AuthHandler next;
    public void setNext(AuthHandler h) { next = h; }
    public void handle(String user) {
        if (next != null) next.handle(user);
    }
}

class CheckPassword extends Auth {
    public void handle(String user) {
        System.out.println("Checking password...");
        super.handle(user);
    }
}

class CheckRole extends Auth {
    public void handle(String user) {
        System.out.println("Checking role...");
        super.handle(user);
    }
}

public class Example2_Auth {
    public static void main(String[] args) {
        AuthHandler chain = new CheckPassword();
        chain.setNext(new CheckRole());
        chain.handle("admin");
    }
}
