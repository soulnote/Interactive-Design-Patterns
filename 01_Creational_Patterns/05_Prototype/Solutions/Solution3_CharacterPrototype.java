/**
 * Solution 3: Game Character Prototype
 */

class GameCharacter implements Cloneable {
    private String name, type;
    private int health, attack, defense;
    
    public GameCharacter(String name, String type, int h, int a, int d) {
        this.name = name; this.type = type; health = h; attack = a; defense = d;
    }
    
    public GameCharacter clone() {
        return new GameCharacter(name, type, health, attack, defense);
    }
    
    public void setName(String n) { name = n; }
    public String getName() { return name; }
    public int getHealth() { return health; }
}

class CharacterRegistry {
    private static java.util.Map<String, GameCharacter> chars = new java.util.HashMap<>();
    static {
        chars.put("warrior", new GameCharacter("", "warrior", 100, 20, 15));
        chars.put("mage", new GameCharacter("", "mage", 60, 30, 5));
        chars.put("archer", new GameCharacter("", "archer", 80, 25, 10));
    }
    
    public static GameCharacter getCharacter(String type) {
        return chars.get(type).clone();
    }
}

public class Solution3_CharacterPrototype {
    public static void main(String[] args) {
        GameCharacter c1 = CharacterRegistry.getCharacter("warrior");
        c1.setName("Conan");
        
        GameCharacter c2 = CharacterRegistry.getCharacter("warrior");
        c2.setName("Arthur");
        
        System.out.println(c1.getName() + ": " + c1.getHealth());
        System.out.println(c2.getName() + ": " + c2.getHealth());
    }
}
