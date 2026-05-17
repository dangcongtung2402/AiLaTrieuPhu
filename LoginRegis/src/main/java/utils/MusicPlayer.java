package utils;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

public class    MusicPlayer {
    private Clip clip;
    private boolean isPlaying = false;
    private boolean isPaused = false;
    private long clipTimePosition = 0;

    // --- Cấu hình âm thanh ---
    private static boolean musicEnabled = true;
    private static boolean sfxEnabled = true;

    public static void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
    }

    public static void setSfxEnabled(boolean enabled) {
        sfxEnabled = enabled;
    }

    public static boolean isMusicEnabled() {
        return musicEnabled;
    }

    public static boolean isSfxEnabled() {
        return sfxEnabled;
    }

    // --- Nhạc nền ---
    public void playBackgroundMusic(String filepath, boolean loop) {
        stop();  // Dừng nếu có nhạc đang phát

        if (!musicEnabled) return;  // Không phát nếu bị tắt

        try {
            URL soundURL = getClass().getResource(filepath);
            if (soundURL == null) {
                System.err.println("Không tìm thấy file âm thanh: " + filepath);
                return;
            }

            AudioInputStream audioInput = AudioSystem.getAudioInputStream(soundURL);
            clip = AudioSystem.getClip();
            clip.open(audioInput);
            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.start();
            }
            isPlaying = true;
            isPaused = false;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Lỗi phát âm thanh: " + e.getMessage());
        }
    }

    // --- Âm thanh hiệu ứng ---
    public static void playSoundEffect(String filepath) {
        if (!sfxEnabled) return;  // Không phát nếu bị tắt

        new Thread(() -> {
            try {
                URL soundURL = MusicPlayer.class.getResource(filepath);
                if (soundURL == null) {
                    System.err.println("Không tìm thấy hiệu ứng: " + filepath);
                    return;
                }

                AudioInputStream audioInput = AudioSystem.getAudioInputStream(soundURL);
                Clip sfxClip = AudioSystem.getClip();
                sfxClip.open(audioInput);
                sfxClip.start();
            } catch (Exception e) {
                System.err.println("Lỗi phát hiệu ứng: " + e.getMessage());
            }
        }).start();
    }

    public void pauseMusic() {
        if (clip != null && isPlaying) {
            clipTimePosition = clip.getMicrosecondPosition();
            clip.stop();
            isPaused = true;
            isPlaying = false;
        }
    }

    public void resumeMusic() {
        if (clip != null && isPaused && musicEnabled) {
            clip.setMicrosecondPosition(clipTimePosition);
            clip.start();
            isPlaying = true;
            isPaused = false;
        }
    }

    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            isPlaying = false;
            isPaused = false;
        }
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public boolean isPaused() {
        return isPaused;
    }
}
