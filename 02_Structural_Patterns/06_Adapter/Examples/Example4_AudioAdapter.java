/**
 * Example 4: Audio Adapter
 * 
 * Demonstrates adapting different audio formats to a common player interface.
 */

// Target interface
interface AudioPlayer {
    void play(String filename);
    void pause();
    void stop();
}

// Adaptee - legacy MP3 player
class LegacyMP3Player {
    public void loadSong(String file) {
        System.out.println("MP3 Player: Loading " + file);
    }
    
    public void playMP3() {
        System.out.println("MP3 Player: Playing...");
    }
    
    public void pauseMP3() {
        System.out.println("MP3 Player: Paused");
    }
    
    public void stopMP3() {
        System.out.println("MP3 Player: Stopped");
    }
}

// Adapter
class AudioPlayerAdapter implements AudioPlayer {
    private LegacyMP3Player mp3Player;
    
    public AudioPlayerAdapter() {
        this.mp3Player = new LegacyMP3Player();
    }
    
    @Override
    public void play(String filename) {
        mp3Player.loadSong(filename);
        mp3Player.playMP3();
    }
    
    @Override
    public void pause() {
        mp3Player.pauseMP3();
    }
    
    @Override
    public void stop() {
        mp3Player.stopMP3();
    }
}

public class Example4_AudioAdapter {
    public static void main(String[] args) {
        AudioPlayer player = new AudioPlayerAdapter();
        
        System.out.println("=== Playing Audio ===");
        player.play("song.mp3");
        
        System.out.println("\n=== Pausing ===");
        player.pause();
        
        System.out.println("\n=== Stopping ===");
        player.stop();
    }
}
