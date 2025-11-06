package music;

import javax.sound.sampled.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicPlayer {
    private Clip clip;
    private long pausedMicroseconds = 0;
    private FloatControl gainControl;
    private String currentFilepath = null;

    private static final List<MusicPlayer> INSTANCES = Collections.synchronizedList(new ArrayList<>());

    private static final ExecutorService VOLUME_EXEC = Executors.newSingleThreadExecutor(r -> new Thread(r, "MusicPlayer-VolumeExec"));

    public MusicPlayer() {
        INSTANCES.add(this);
    }

    private void unregister() {
        INSTANCES.remove(this);
    }

    public static void applyGlobalVolume(int level1to10) {
        synchronized (INSTANCES) {
            for (MusicPlayer mp : INSTANCES) {
                try {
                    mp.setVolumeLevel(level1to10);
                } catch (Exception ignored) {}
            }
        }
    }

    public static void applyGlobalVolumeAsync(int level1to10) {
        try {
            VOLUME_EXEC.submit(() -> applyGlobalVolume(level1to10));
        } catch (Exception ignored) {}
    }

    public void preload(String filepath) {
        try {
            if (currentFilepath != null && currentFilepath.equals(filepath) && clip != null) return;
            AudioInputStream audioStream = getAudioStream(filepath);
            if (audioStream == null) return;
            if (clip != null) {
                clip.close();
                clip = null;
            }
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            currentFilepath = filepath;
            setupGainControl();
        } catch (Exception e) {
        }
    }

    private AudioInputStream getAudioStream(String filepath) throws Exception {
        java.net.URL resource = getClass().getClassLoader().getResource(filepath);
        if (resource != null) {
            return AudioSystem.getAudioInputStream(resource);
        } else {
            File audioFile = new File(filepath);
            if (!audioFile.exists()) return null;
            return AudioSystem.getAudioInputStream(audioFile);
        }
    }

    private void setupGainControl() {
        try {
            if (clip != null && clip.isOpen()) {
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    try {
                        int global = BackgroundMusic.getCurrentVolume();
                        setVolumeLevel(global);
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
        }
    }

    public void play(String filepath) {
        play(filepath, false);
    }

    public void play(String filepath, boolean loop) {
        try {
            if (currentFilepath == null || !currentFilepath.equals(filepath) || clip == null) {
                preload(filepath);
            }
            if (clip == null) return;
            synchronized (this) {
                clip.stop();
                pausedMicroseconds = 0;
                clip.setMicrosecondPosition(0);
                if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY);
                else clip.loop(0);
                clip.start();
            }
        } catch (Exception e) {
        }
    }

    public void resume() {
        try {
            synchronized (this) {
                if (clip != null) {
                    if (clip.isRunning()) return;
                    clip.setMicrosecondPosition(pausedMicroseconds);
                    clip.start();
                }
            }
        } catch (Exception e) {
        }
    }

    public void pause() {
        synchronized (this) {
            if (clip != null && clip.isRunning()) {
                pausedMicroseconds = clip.getMicrosecondPosition();
                clip.stop();
            }
        }
    }

    public void stop() {
        synchronized (this) {
            if (clip != null) {
                clip.stop();
                clip.setMicrosecondPosition(0);
                pausedMicroseconds = 0;
                try {
                    clip.close();
                } catch (Exception ignored) {}
                clip = null;
                unregister();
            }
        }
    }

    public void setVolumeLevel(int level1to10) {
        synchronized (this) {
            if (gainControl == null) {
                setupGainControl();
            }
            if (gainControl == null) return;
            int level = Math.max(1, Math.min(10, level1to10));
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            float minClamp = Math.max(min, -60f);
            float normalized = (level - 1) / 9f;
            float value = minClamp + normalized * (max - minClamp);
            try {
                gainControl.setValue(value);
            } catch (Exception ignored) {}
        }
    }

    public boolean isRunning() {
        synchronized (this) {
            return clip != null && clip.isRunning();
        }
    }

    public long getMicrosecondPosition() {
        synchronized (this) {
            if (clip == null) return 0;
            return clip.getMicrosecondPosition();
        }
    }
}