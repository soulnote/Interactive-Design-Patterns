/**
 * Example 5: Authentication Template
 */

abstract class Authenticator {
    void authenticate() {
        validateCredentials();
        verifyUser();
        grantAccess();
    }
    abstract void verifyUser();
    void validateCredentials() { System.out.println("Validating credentials..."); }
    void grantAccess() { System.out.println("Access granted"); }
}

class LoginAuth extends Authenticator {
    public void verifyUser() { System.out.println("Verifying login..."); }
}

public class Example5_Authentication {
    public static void main(String[] args) {
        new LoginAuth().authenticate();
    }
}
