package Armory;

import javafx.scene.media.AudioClip;

public class Sound {
    private static final AudioClip errorSound;

    static {
        // Load the sound file during class initialization
        try {
            errorSound = new AudioClip(Sound.class.getResource("src/Armory/sounds/error.wav").toString());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load error sound!");
        }
    }

    public static void playErrorSound() {
        errorSound.play();
    }
}
