/**
 * Solution 4: Vehicle Decorator
 */

interface Vehicle {
    String getDescription();
    double getPrice();
}

class Car implements Vehicle {
    @Override
    public String getDescription() { return "Base Car"; }
    @Override
    public double getPrice() { return 20000; }
}

abstract class VehicleDecorator implements Vehicle {
    protected Vehicle v;
    public VehicleDecorator(Vehicle v) { this.v = v; }
}

class Sunroof extends VehicleDecorator {
    public Sunroof(Vehicle v) { super(v); }
    @Override
    public String getDescription() { return v.getDescription() + ", Sunroof"; }
    @Override
    public double getPrice() { return v.getPrice() + 1500; }
}

public class Solution4_VehicleDecorator {
    public static void main(String[] args) {
        Vehicle car = new Car();
        car = new Sunroof(car);
        System.out.println(car.getDescription() + " = $" + car.getPrice());
    }
}
