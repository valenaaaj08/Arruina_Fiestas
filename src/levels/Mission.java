package levels;


import entities.Player;
import music.BackgroundMusic;
import music.MusicPlayer;

public abstract class Mission {
    protected boolean completed = false;
    private static final String MISSION_MUSIC_PATH = "src/musicAudio/musicMision.wav";
    private final MusicPlayer missionPlayer = new MusicPlayer();

    public Mission() {
        
        missionPlayer.preload(MISSION_MUSIC_PATH);
    }

    public void empezar(Player player) {
        
        BackgroundMusic.pause();
        try {
            missionPlayer.play(MISSION_MUSIC_PATH);
        } catch (Exception e) {
            
        }
        
    }

    public void terminado(Player player) {
        try {
            missionPlayer.stop();
        } catch (Exception e) {
            
        }
        
        BackgroundMusic.resume();
        
    }
    
    public void fallar(Player player) {
        try {
            missionPlayer.stop();
        } catch (Exception e) {
            
        }
        
        BackgroundMusic.resume();
        
    }
    
    
    public void stopMusicOnly() {
        try {
            missionPlayer.stop();
        } catch (Exception e) {
            
        }
    }


    public void pauseMusic() {
        try {
            missionPlayer.pause();
        } catch (Exception ignored) {}
    }

    public void resumeMusic() {
        try {
            missionPlayer.resume();
        } catch (Exception ignored) {}
    }


    public void onPause() {}
    public void onResume() {}

    public boolean isCompleted() {
        return completed;
    }
}