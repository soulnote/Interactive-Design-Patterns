/**
 * Solution 4: Video Streaming Facade
 */

class VideoDecoder { void decode() { } }
class AudioDecoder { void decode() { } }
class SubtitleRenderer { void render() { } }

class VideoFacade {
    private VideoDecoder video;
    private AudioDecoder audio;
    private SubtitleRenderer subs;
    
    public VideoFacade() {
        this.video = new VideoDecoder();
        this.audio = new AudioDecoder();
        this.subs = new SubtitleRenderer();
    }
    
    public void play(String movie) {
        video.decode();
        audio.decode();
        subs.render();
    }
}

public class Solution4_VideoFacade {
    public static void main(String[] args) {
        VideoFacade player = new VideoFacade();
        player.play("Movie");
    }
}
