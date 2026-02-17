/**
 * Solution 5: Game Facade
 */

class GraphicsEngine { void init() { } }
class AudioEngine { void init() { } }
class PhysicsEngine { void init() { } }

class GameFacade {
    private GraphicsEngine graphics;
    private AudioEngine audio;
    private PhysicsEngine physics;
    
    public GameFacade() {
        this.graphics = new GraphicsEngine();
        this.audio = new AudioEngine();
        this.physics = new PhysicsEngine();
    }
    
    public void startGame() {
        graphics.init();
        audio.init();
        physics.init();
    }
}

public class Solution5_GameFacade {
    public static void main(String[] args) {
        GameFacade game = new GameFacade();
        game.startGame();
    }
}
