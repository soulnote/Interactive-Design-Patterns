/**
 * Solution 3: House Builder
 */

class House {
    private String type, foundation, structure, roof;
    private int rooms, bathrooms;
    private boolean garage, pool;
    
    private House(Builder b) {
        this.type = b.type; this.foundation = b.foundation;
        this.structure = b.structure; this.roof = b.roof;
        this.rooms = b.rooms; this.bathrooms = b.bathrooms;
        this.garage = b.garage; this.pool = b.pool;
    }
    
    @Override
    public String toString() {
        return type + " House: " + foundation + ", " + structure + ", " + roof +
            ", " + rooms + " rooms, " + bathrooms + " baths" +
            (garage ? ", Garage" : "") + (pool ? ", Pool" : "");
    }
    
    static class Builder {
        private String type = "single", foundation = "concrete", 
            structure = "brick", roof = "tile";
        private int rooms = 3, bathrooms = 2;
        private boolean garage, pool;
        
        public Builder type(String t) { type = t; return this; }
        public Builder foundation(String f) { foundation = f; return this; }
        public Builder structure(String s) { structure = s; return this; }
        public Builder roof(String r) { roof = r; return this; }
        public Builder rooms(int r) { rooms = r; return this; }
        public Builder bathrooms(int b) { bathrooms = b; return this; }
        public Builder garage(boolean g) { garage = g; return this; }
        public Builder pool(boolean p) { pool = p; return this; }
        
        public House build() { return new House(this); }
    }
}

public class Solution3_HouseBuilder {
    public static void main(String[] args) {
        House house = new House.Builder()
            .type("villa")
            .foundation("reinforced concrete")
            .structure("wood")
            .roof("shingles")
            .rooms(5)
            .bathrooms(3)
            .garage(true)
            .pool(true)
            .build();
        
        System.out.println(house);
    }
}
