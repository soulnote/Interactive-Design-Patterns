/**
 * Solution 5: Sensor Monitoring System
 */

import java.util.*;

interface SensorObserver {
    void onUpdate(double value);
}

class TemperatureSensor {
    private List<SensorObserver> observers = new ArrayList<>();
    private double currentTemp;
    
    public void addObserver(SensorObserver o) { observers.add(o); }
    public void setTemperature(double t) {
        currentTemp = t;
        for (SensorObserver o : observers) o.onUpdate(t);
    }
}

class Alarm implements SensorObserver {
    @Override
    public void onUpdate(double value) {
        if (value > 80) System.out.println("ALARM: High temperature!");
    }
}

class Logger implements SensorObserver {
    @Override
    public void onUpdate(double value) {
        System.out.println("Logged: " + value + "°C");
    }
}

public class Solution5_SensorSystem {
    public static void main(String[] args) {
        TemperatureSensor sensor = new TemperatureSensor();
        sensor.addObserver(new Alarm());
        sensor.addObserver(new Logger());
        
        sensor.setTemperature(75);
        sensor.setTemperature(85);
    }
}
