/**
 * Example 3: Build House Template
 */

abstract class HouseBuilder {
    void build() {
        buildFoundation();
        buildWalls();
        buildRoof();
        buildWindows();
    }
    abstract void buildWalls();
    abstract void buildRoof();
    void buildFoundation() { System.out.println("Foundation built"); }
    void buildWindows() { System.out.println("Windows installed"); }
}

class WoodHouse extends HouseBuilder {
    public void buildWalls() { System.out.println("Wood walls built"); }
    public void buildRoof() { System.out.println("Wood roof built"); }
}

public class Example3_BuildHouse {
    public static void main(String[] args) {
        new WoodHouse().build();
    }
}
