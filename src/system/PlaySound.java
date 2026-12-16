package system;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;

public class PlaySound {

	public void playSound(String soundFileName) {
		
		if(Main.playSounds) {
		
	        try {
	            InputStream audioSrc = getClass().getResourceAsStream("/" + soundFileName);
	            if (audioSrc == null) {
	                System.err.println("Could not find the audio file: " + soundFileName);
	                return;
	            }
	            
	            InputStream bufferedIn = new java.io.BufferedInputStream(audioSrc);
	            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
	            
	            Clip clip = AudioSystem.getClip();
	            clip.open(audioStream);
	            clip.start();
	            
	            
	        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
	            e.printStackTrace();
	        }
        
		}
    }
}