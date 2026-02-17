/**
 * Solution 1: Game State
 */

interface GameState { void play(Game game); }

class Playing implements GameState {
    public void play(Game g) { System.out.println("Playing game"); g.setState(new Paused()); }
}

class Paused implements GameState {
    public void play(Game g) { System.out.println("Resuming game"); g.setState(new Playing()); }
}

class Game {
    private GameState state = new Playing();
    public void setState(GameState s) { state = s; }
    public void play() { state.play(this); }
}

public class Solution1_GameState {
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
