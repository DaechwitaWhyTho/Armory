package Armory;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Sound {
    private static final String SOUND_DIR = "src/Armory/sounds/";
    private static Map<String, String> SOUND_FILES = new HashMap<>();
    private static final Map<String, Media> PRELOADED_MEDIA = new HashMap<>();
    private MediaPlayer mediaPlayer;
    static {
        // Preload sound files
        SOUND_FILES.put("error", "error.mp3");
        SOUND_FILES.put("success", "success.mp3");
        SOUND_FILES.put("login", "login.mp3");
        SOUND_FILES.put("logout", "logout.mp3");
        // SOUND_FILES.put("wow", "wow.mp3");
        // SOUND_FILES.put("like", "like.mp3");
        // SOUND_FILES.put("laugh", "laugh.mp3");
        // SOUND_FILES.put("cry", "cry.mp3");
        // SOUND_FILES.put("angry", "angry.mp3");
        SOUND_FILES.put("loadStock", "loadStock.mp3");
        SOUND_FILES.put("click", "click.mp3");
        SOUND_FILES.put("notification", "notification.mp3");
        SOUND_FILES.put("loadGun", "loadGun.mp3");
        SOUND_FILES.put("cancel", "cancel.mp3");
        SOUND_FILES.put("refresh", "refresh.mp3");

        for (Map.Entry<String, String> entry : SOUND_FILES.entrySet()) {
            String soundKey = entry.getKey();
            String soundFile = entry.getValue();
            try {
                String soundPath = SOUND_DIR + soundFile;
                File file = new File(soundPath);
                if (!file.exists()) {
                    System.err.println("Sound file does not exist: " + soundPath);
                    continue;
                }
                Media media = new Media(file.toURI().toString());
                PRELOADED_MEDIA.put(soundKey, media);
                // System.out.println("Preloaded media: " + soundFile);
            } catch (Exception e) {
                System.err.println("Error preloading sound " + soundFile + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void playSound(String soundKey) {
        stopSound(); // Stop any currently playing sound
        Media media = PRELOADED_MEDIA.get(soundKey);
        if (media == null) {
            System.err.println("Sound file not found for key: " + soundKey);
            return;
        }

        try {
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setOnError(() -> System.err.println("MediaPlayer error: " + mediaPlayer.getError()));
            mediaPlayer.play();
            System.out.println("Playing sound: " + soundKey);
        } catch (Exception e) {
            System.err.println("Error playing sound " + soundKey + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Stop the currently playing sound
    public void stopSound() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
            System.out.println("Stopped current sound");
        }
    }

    // Specific sound methods for different events
    public void playErrorSound() {playSound("error");}
    public void playSuccessSound() {playSound("success");}
    public void playNotificationSound() {playSound("notification");}
    public void playLoginSound() {playSound("login");}
    public void playLogoutSound() {playSound("logout");}
    // public void playWowSound() {playSound("wow");}
    // public void playLikeSound() {playSound("like");}
    // public void playLaughSound() {playSound("laugh");}
    // public void playCrySound() {playSound("cry");}
    // public void playAngrySound() {playSound("angry");}
    public void playLoadStockSound() {playSound("loadStock");}
    public void playClickSound() {playSound("click");}
    public void playLoadGunSound() {playSound("loadGun");}
    public void playCancelSound() {playSound("cancel");}
    public void playRefreshSound() {playSound("refresh");}

}
