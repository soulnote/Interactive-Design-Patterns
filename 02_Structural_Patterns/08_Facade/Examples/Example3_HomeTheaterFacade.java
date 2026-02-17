/**
 * Example 3: Home Theater Facade
 * 
 * Simplifies complex home theater operations.
 */

class TV { void on() { } void off() { } }
class SoundSystem { void on() { } void setVolume(int v) { } void off() { } }
class DVDPlayer { void on() { } void play(String movie) { } void off() { } }
class Lights { void dim(int level) { } void on() { } }

class HomeTheaterFacade {
    private TV tv;
    private SoundSystem sound;
    private DVDPlayer dvd;
    private Lights lights;
    
    public HomeTheaterFacade() {
        this.tv = new TV();
        this.sound = new SoundSystem();
        this.dvd = new DVDPlayer();
        this.lights = new Lights();
    }
    
    public void watchMovie(String movie) {
        System.out.println("=== Starting Movie ===");
        lights.dim(10);
        tv.on();
        sound.on();
        sound.setVolume(5);
        dvd.on();
        dvd.play(movie);
    }
    
    public void endMovie() {
        System.out.println("=== Ending Movie ===");
        dvd.off();
        sound.off();
        tv.off();
        lights.on();
    }
}

public class Example3_HomeTheaterFacade {
    public static void main(String[] args) {
        HomeTheaterFacade theater = new HomeTheaterFacade();
        theater.watchMovie("Inception");
        theater.endMovie();
    }
}
