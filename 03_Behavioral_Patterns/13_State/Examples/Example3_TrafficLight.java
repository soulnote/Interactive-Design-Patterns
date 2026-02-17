/**
 * Example 3: Traffic Light State
 */

interface LightState { void next(TrafficLight tl); }

class RedLight implements LightState {
    public void next(TrafficLight tl) { System.out.println("Red -> Green"); tl.setState(new GreenLight()); }
}

class YellowLight implements LightState {
    public void next(TrafficLight tl) { System.out.println("Yellow -> Red"); tl.setState(new RedLight()); }
}

class GreenLight implements LightState {
    public void next(TrafficLight tl) { System.out.println("Green -> Yellow"); tl.setState(new YellowLight()); }
}

class TrafficLight {
    private LightState state = new RedLight();
    public void setState(LightState s) { state = s; }
    public void change() { state.next(this); }
}

public class Example3_TrafficLight {
    public static void main(String[] args) {
        TrafficLight light = new TrafficLight();
        light.change();
        light.change();
    }
}
