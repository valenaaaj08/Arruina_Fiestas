package music;

public class BackgroundMusic {
    private static final MusicPlayer bgPlayer = new MusicPlayer();
    private static final String BG_PATH = "src/musicAudio/ME LLAMA - MOMO (Beret) - Momo (mp3cut.net).wav";
    private static int currentVolume = 5;

    public static void init() {
        bgPlayer.preload(BG_PATH);
        bgPlayer.setVolumeLevel(currentVolume);
    }

    public static void playLoop() {
        bgPlayer.play(BG_PATH, true);
    }

    public static void pause() {
        bgPlayer.pause();
    }

    public static void resume() {
        bgPlayer.resume();
    }

    public static void stop() {
        bgPlayer.stop();
    }

    public static void setVolumeLevel(int level) {
        currentVolume = Math.max(1, Math.min(10, level));
        try {
            MusicPlayer.applyGlobalVolumeAsync(currentVolume);
        } catch (Exception ignored) {}
    }

    public static int getCurrentVolume() {
        return currentVolume;
    }

    public static boolean isPlaying() {
        return bgPlayer.isRunning();
    }
}