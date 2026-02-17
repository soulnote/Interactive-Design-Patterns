/**
 * Solution 3: Game Character Factory System
 */

import java.util.*;

enum Race {
    HUMAN(0, 0, 0, 0), ELF(0, 2, -1, 1), DWARF(2, -1, 0, 1), ORC(3, -2, 1, -1);
    
    private final int strBonus, dexBonus, intBonus, conBonus;
    
    Race(int str, int dex, int intel, int con) {
        this.strBonus = str; this.dexBonus = dex; this.intBonus = intel; this.conBonus = con;
    }
    
    public int getStrBonus() { return strBonus; }
    public int getDexBonus() { return dexBonus; }
    public int getIntBonus() { return intBonus; }
    public int getConBonus() { return conBonus; }
}

interface Character {
    void attack(Character target);
    void defend();
    void useAbility();
    void levelUp();
    String getName();
    int getLevel();
    int getHealth();
    boolean isAlive();
}

abstract class BaseCharacter implements Character {
    protected String name;
    protected Race race;
    protected int level = 1;
    protected int health, maxHealth;
    protected int strength, dexterity, intelligence, constitution;
    protected List<String> abilities = new ArrayList<>();
    
    public BaseCharacter(String name, Race race) {
        this.name = name;
        this.race = race;
        initializeStats();
    }
    
    protected abstract void initializeStats();
    
    public void levelUp() {
        level++;
        maxHealth += 10 + constitution;
        health = maxHealth;
        System.out.println(name + " leveled up to " + level + "!");
    }
    
    public String getName() { return name; }
    public int getLevel() { return level; }
    public int getHealth() { return health; }
    public boolean isAlive() { return health > 0; }
    
    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        if (!isAlive()) {
            System.out.println(name + " has been defeated!");
        }
    }
}

class Warrior extends BaseCharacter {
    public Warrior(String name, Race race) {
        super(name, race);
        abilities.addAll(Arrays.asList("Shield Bash", "Berserker Rage", "Taunt"));
    }
    
    protected void initializeStats() {
        strength = 15 + race.getStrBonus();
        dexterity = 10 + race.getDexBonus();
        intelligence = 8 + race.getIntBonus();
        constitution = 14 + race.getConBonus();
        maxHealth = health = 100 + constitution * 5;
    }
    
    public void attack(Character target) {
        int damage = strength * 2 + level;
        System.out.println(name + " attacks with sword for " + damage + " damage!");
        if (target instanceof BaseCharacter) {
            ((BaseCharacter) target).takeDamage(damage);
        }
    }
    
    public void defend() {
        System.out.println(name + " raises shield, reducing incoming damage!");
    }
    
    public void useAbility() {
        System.out.println(name + " uses " + abilities.get(0) + "!");
    }
}

class Mage extends BaseCharacter {
    private int mana;
    
    public Mage(String name, Race race) {
        super(name, race);
        abilities.addAll(Arrays.asList("Fireball", "Ice Shard", "Lightning Bolt"));
    }
    
    protected void initializeStats() {
        strength = 6 + race.getStrBonus();
        dexterity = 8 + race.getDexBonus();
        intelligence = 16 + race.getIntBonus();
        constitution = 10 + race.getConBonus();
        maxHealth = health = 60 + constitution * 3;
        mana = intelligence * 5;
    }
    
    public void attack(Character target) {
        if (mana >= 10) {
            int damage = intelligence * 3 + level;
            mana -= 10;
            System.out.println(name + " casts spell for " + damage + " damage! Mana: " + mana);
            if (target instanceof BaseCharacter) {
                ((BaseCharacter) target).takeDamage(damage);
            }
        } else {
            System.out.println(name + " is out of mana!");
        }
    }
    
    public void defend() {
        System.out.println(name + " casts protective ward!");
    }
    
    public void useAbility() {
        System.out.println(name + " uses " + abilities.get(0) + "!");
    }
}

class Archer extends BaseCharacter {
    private int arrows = 30;
    
    public Archer(String name, Race race) {
        super(name, race);
        abilities.addAll(Arrays.asList("Multi-shot", "Piercing Arrow", "Eagle Eye"));
    }
    
    protected void initializeStats() {
        strength = 10 + race.getStrBonus();
        dexterity = 16 + race.getDexBonus();
        intelligence = 10 + race.getIntBonus();
        constitution = 12 + race.getConBonus();
        maxHealth = health = 80 + constitution * 4;
    }
    
    public void attack(Character target) {
        if (arrows > 0) {
            int damage = dexterity * 2 + level;
            arrows--;
            System.out.println(name + " shoots arrow for " + damage + " damage! Arrows: " + arrows);
            if (target instanceof BaseCharacter) {
                ((BaseCharacter) target).takeDamage(damage);
            }
        } else {
            System.out.println(name + " is out of arrows!");
        }
    }
    
    public void defend() {
        System.out.println(name + " dodges with agility!");
    }
    
    public void useAbility() {
        System.out.println(name + " uses " + abilities.get(0) + "!");
    }
}

class Rogue extends BaseCharacter {
    public Rogue(String name, Race race) {
        super(name, race);
        abilities.addAll(Arrays.asList("Backstab", "Stealth", "Poison Blade"));
    }
    
    protected void initializeStats() {
        strength = 12 + race.getStrBonus();
        dexterity = 15 + race.getDexBonus();
        intelligence = 11 + race.getIntBonus();
        constitution = 10 + race.getConBonus();
        maxHealth = health = 70 + constitution * 4;
    }
    
    public void attack(Character target) {
        int damage = (dexterity + strength) + level;
        System.out.println(name + " strikes from shadows for " + damage + " damage!");
        if (target instanceof BaseCharacter) {
            ((BaseCharacter) target).takeDamage(damage);
        }
    }
    
    public void defend() {
        System.out.println(name + " enters stealth mode!");
    }
    
    public void useAbility() {
        System.out.println(name + " uses " + abilities.get(0) + "!");
    }
}

abstract class CharacterFactory {
    public abstract Character createCharacter(String name, Race race);
    
    public Character createRandomCharacter(String name) {
        Race[] races = Race.values();
        Race randomRace = races[new Random().nextInt(races.length)];
        return createCharacter(name, randomRace);
    }
}

class WarriorFactory extends CharacterFactory {
    public Character createCharacter(String name, Race race) {
        return new Warrior(name, race);
    }
}

class MageFactory extends CharacterFactory {
    public Character createCharacter(String name, Race race) {
        return new Mage(name, race);
    }
}

class ArcherFactory extends CharacterFactory {
    public Character createCharacter(String name, Race race) {
        return new Archer(name, race);
    }
}

class RogueFactory extends CharacterFactory {
    public Character createCharacter(String name, Race race) {
        return new Rogue(name, race);
    }
}

public class Solution3_GameCharacterFactory {
    public static void main(String[] args) {
        CharacterFactory[] factories = {
            new WarriorFactory(), new MageFactory(), new ArcherFactory(), new RogueFactory()
        };
        
        String[] names = {"Aragorn", "Gandalf", "Legolas", "Bilbo"};
        Race[] races = {Race.HUMAN, Race.HUMAN, Race.ELF, Race.DWARF};
        
        List<Character> characters = new ArrayList<>();
        
        for (int i = 0; i < factories.length; i++) {
            Character character = factories[i].createCharacter(names[i], races[i]);
            characters.add(character);
            
            System.out.println("Created: " + character.getName() + " (" + 
                character.getClass().getSimpleName() + ", " + races[i] + ")");
            System.out.println("Health: " + character.getHealth());
            character.useAbility();
            System.out.println();
        }
        
        // Simulate combat
        System.out.println("=== Combat Simulation ===");
        Character warrior = characters.get(0);
        Character mage = characters.get(1);
        
        warrior.attack(mage);
        mage.attack(warrior);
        
        System.out.println(warrior.getName() + " health: " + warrior.getHealth());
        System.out.println(mage.getName() + " health: " + mage.getHealth());
        
        // Level up
        System.out.println("\n=== Level Up ===");
        for (Character character : characters) {
            character.levelUp();
        }
    }
}