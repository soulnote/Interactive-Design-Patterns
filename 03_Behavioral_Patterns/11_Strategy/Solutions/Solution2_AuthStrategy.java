/**
 * Solution 2: Authentication Strategy
 */

interface AuthStrategy {
    boolean authenticate(String user, String cred);
}

class PasswordAuth implements AuthStrategy {
    @Override
    public boolean authenticate(String user, String cred) {
        System.out.println("Authenticating " + user + " with password");
        return true;
    }
}

class OAuthAuth implements AuthStrategy {
    @Override
    public boolean authenticate(String user, String token) {
        System.out.println("Authenticating " + user + " with OAuth token");
        return true;
    }
}

class AuthService {
    private AuthStrategy strategy;
    
    public void setStrategy(AuthStrategy s) { strategy = s; }
    public boolean login(String user, String cred) { return strategy.authenticate(user, cred); }
}

public class Solution2_AuthStrategy {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        auth.setStrategy(new PasswordAuth());
        auth.login("john", "pass123");
        
        auth.setStrategy(new OAuthAuth());
        auth.login("john", "token123");
    }
}
