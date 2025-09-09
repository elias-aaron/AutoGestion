/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import java.io.File;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
/**
 *
 * @author samsung
 */
public class SoundPlayer {
   private static Clip clip;
    private static String soundFilePath = null;
    
    // Initialize with the correct path we found
    static {
        initialize();
    }
    
    public static void initialize() {
        // Use the path we found during debugging
        soundFilePath = "C:\\Users\\samsung\\Documents\\NetBeansProjects\\AutoGestion\\src\\resources\\sounds\\notification.wav";
        
        // Verify the file exists
        File soundFile = new File(soundFilePath);
        if (soundFile.exists()) {

        } else {

        }
    }
    
    public static void playNotificationSound() {
        try {
            // Stop any currently playing sound
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
            
            // Try to play from the known file path
            File soundFile = new File(soundFilePath);
            if (soundFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                clip = AudioSystem.getClip();
                clip.open(audioStream);
                
                // Set volume (50% by default)
                setVolume(0.5f);
                
                // Play the sound
                clip.start();

            } else {
                // Fallback to system beep

                playBeepSound();
            }
            
        } catch (Exception e) {

            // Fallback to system beep
            playBeepSound();
        }
    }
    
    public static void playBeepSound() {
        try {
            java.awt.Toolkit.getDefaultToolkit().beep();
        } catch (Exception e) {

        }
    }
    
    public static void setVolume(float volume) {
        // volume should be between 0.0 and 1.0
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(volume) / Math.log(10) * 20);
            gainControl.setValue(dB);
        }
    }
    
    public static void stopSound() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }
    
    // Method to change volume (0.0 to 1.0)
    public static void changeVolume(float volume) {
        if (volume < 0.0f) volume = 0.0f;
        if (volume > 1.0f) volume = 1.0f;
        setVolume(volume);
    }
}
