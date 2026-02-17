/**
 * Solution 3: Player State
 */

interface PlayerState { void play(MediaPlayer p); }

class Stopped implements PlayerState {
    public void play(MediaPlayer p) { System.out.println("Starting..."); p.setState(new Playing()); }
}

class Playing implements PlayerState {
    public void play(MediaPlayer p) { System.out.println("Pausing..."); p.setState(new Paused()); }
}

class Paused implements PlayerState {
    public void play(MediaPlayer p) { System.out.println("Resuming..."); p.setState(new Playing()); }
}

class MediaPlayer {
    private PlayerState state = new Stopped();
    public void setState(PlayerState s) { state = s; }
    public void play() { state.play(this); }
}

public class Solution3_PlayerState {
    public static void main(String[] args) {
        MediaPlayer player = new MediaPlayer();
        player.play();
    }
}
