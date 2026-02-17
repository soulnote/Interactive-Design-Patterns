/**
 * Solution 2: Car Builder
 */

class Car {
    private String make, model, color, engine;
    private int year, seats;
    private boolean sunroof, leather;
    
    private Car(Builder b) {
        this.make = b.make; this.model = b.model; this.color = b.color;
        this.engine = b.engine; this.year = b.year; this.seats = b.seats;
        this.sunroof = b.sunroof; this.leather = b.leather;
    }
    
    @Override
    public String toString() {
        return year + " " + color + " " + make + " " + model + 
            " (" + engine + ", " + seats + " seats)" +
            (sunroof ? ", Sunroof" : "") + (leather ? ", Leather" : "");
    }
    
    static class Builder {
        private String make = "", model = "", color = "white", engine = "v6";
        private int year = 2024, seats = 5;
        private boolean sunroof, leather;
        
        public Builder make(String m) { make = m; return this; }
        public Builder model(String m) { model = m; return this; }
        public Builder color(String c) { color = c; return this; }
        public Builder engine(String e) { engine = e; return this; }
        public Builder year(int y) { year = y; return this; }
        public Builder seats(int s) { seats = s; return this; }
        public Builder sunroof(boolean s) { sunroof = s; return this; }
        public Builder leather(boolean l) { leather = l; return this; }
        
        public Car build() {
            if (make.isEmpty() || model.isEmpty()) 
                throw new IllegalStateException("Make and model required");
            return new Car(this);
        }
    }
}

public class Solution2_CarBuilder {
    public static void main(String[] args) {
        Car car = new Car.Builder()
            .make("Tesla")
            .model("Model S")
            .color("Black")
            .engine("Electric")
            .year(2024)
            .seats(5)
            .sunroof(true)
            .leather(true)
            .build();
        
        System.out.println(car);
    }
}
