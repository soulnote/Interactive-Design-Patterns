/**
 * Example 2: Weather Station
 */

import java.util.*;

// Subject
class WeatherStation {
    private List<Observer> observers = new ArrayList<>();
    private float temperature, humidity, pressure;
    
    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }
    
    public void setWeather(float temp, float hum, float pres) {
        this.temperature = temp;
        this.humidity = hum;
        this.pressure = pres;
        notifyObservers();
    }
    
    private void notifyObservers() {
        for (Observer o : observers) o.update(temperature, humidity, pressure);
    }
    
    public float getTemperature() { return temperature; }
    public float getHumidity() { return humidity; }
    public float getPressure() { return pressure; }
}

interface Observer {
    void update(float temp, float humidity, float pressure);
}

class DisplayA implements Observer {
    @Override
    public void update(float temp, float humidity, float pressure) {
        System.out.println("Display A: " + temp + "°C, " + humidity + "%, " + pressure + "hPa");
    }
}

class DisplayB implements Observer {
    @Override
    public void update(float temp, float humidity, float pressure) {
        System.out.println("Display B: Temp=" + temp + "°C");
    }
}

public class Example2_WeatherStation {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();
        station.addObserver(new DisplayA());
        station.addObserver(new DisplayB());
        
        station.setWeather(25.5f, 60f, 1013f);
    }
}
