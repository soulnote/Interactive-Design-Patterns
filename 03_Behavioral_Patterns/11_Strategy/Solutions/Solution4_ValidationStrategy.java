/**
 * Solution 4: Validation Strategy
 */

interface ValidationStrategy {
    boolean validate(String input);
}

class EmailValidation implements ValidationStrategy {
    @Override
    public boolean validate(String input) {
        return input.contains("@") && input.contains(".");
    }
}

class PhoneValidation implements ValidationStrategy {
    @Override
    public boolean validate(String input) {
        return input.matches("\\d{10,}");
    }
}

class Validator {
    private ValidationStrategy strategy;
    
    public void setStrategy(ValidationStrategy s) { strategy = s; }
    public boolean validate(String input) { return strategy.validate(input); }
}

public class Solution4_ValidationStrategy {
    public static void main(String[] args) {
        Validator v = new Validator();
        
        v.setStrategy(new EmailValidation());
        System.out.println(v.validate("test@email.com"));
        
        v.setStrategy(new PhoneValidation());
        System.out.println(v.validate("1234567890"));
    }
}
