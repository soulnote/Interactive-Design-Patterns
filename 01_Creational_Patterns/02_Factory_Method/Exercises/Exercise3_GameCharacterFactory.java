/**
 * Exercise 3: Game Character Factory (Advanced Level)
 * 
 * PROBLEM STATEMENT:
 * Create a game character creation system using Factory Method pattern that:
 * 1. Supports different character classes (Warrior, Mage, Archer, Rogue)
 * 2. Each class has unique abilities, stats, and equipment
 * 3. Characters can be customized with different races and specializations
 * 4. Includes level progression and skill trees
 * 5. Supports character serialization and loading
 * 
 * REQUIREMENTS:
 * - Character interface with combat methods and stat management
 * - Concrete character classes with unique abilities
 * - Abstract CharacterFactory with creation and customization methods
 * - Race and specialization modifiers
 * - Equipment and inventory system
 * - Level progression mechanics
 * - Character persistence (save/load)
 */

import java.util.*;

// TODO: Implement the game character factory system
// 
// Your implementation should include:
// 1. Character interface with attack(), defend(), useAbility(), levelUp() methods
// 2. Warrior, Mage, Archer, Rogue character classes
// 3. Race enum (Human, Elf, Dwarf, Orc) with stat modifiers
// 4. Specialization system for each character class
// 5. Equipment class and inventory management
// 6. Abstract CharacterFactory with createCharacter() method
// 7. Concrete factories for each character class
// 8. Character progression and skill system
// 9. Save/load functionality

public class GameCharacterFactoryExample {
    public static void main(String[] args) {
        // Test cases will be provided here
        // Your implementation should handle these scenarios:
        
        // 1. Create different character classes with various races
        // 2. Demonstrate unique abilities for each class
        // 3. Show character progression and leveling
        // 4. Test equipment and inventory management
        // 5. Demonstrate specialization effects
        // 6. Test character serialization and loading
        // 7. Show combat mechanics between different characters
    }
}

/*
 * EVALUATION CRITERIA:
 * 1. Correct Factory Method implementation (30%)
 * 2. Character class design and abilities (25%)
 * 3. Race and specialization system (20%)
 * 4. Equipment and progression mechanics (15%)
 * 5. Code quality and extensibility (10%)
 * 
 * BONUS POINTS:
 * - Skill tree implementation
 * - Combat system with damage calculation
 * - Character AI for different classes
 * - Multiplayer support considerations
 */