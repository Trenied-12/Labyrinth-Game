package gui;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import javax.swing.JOptionPane;

public class GameManager {
	
    public String loadLevelData(String level) {
        String levelDataPath = "C:\\ProgramData\\LabyrinthGame\\LevelData\\level-" + level + ".txt";
        StringBuilder levelData = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(levelDataPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                levelData.append(line).append('*');
            }
        } catch (IOException e) {
        	
        	levelDataPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\" + level + ".txt";

            try (BufferedReader br = new BufferedReader(new FileReader(levelDataPath))) {
                String line;
                while ((line = br.readLine()) != null) {
                    levelData.append(line).append('*');
                }
            } catch (IOException e1) {
            	
        		Game.errorLoadingGame = true;
                JOptionPane.showMessageDialog(null,
                        "The requested level could not be found: Level " + level + ".txt",
                        "Error Loading Level",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        return levelData.toString();
    }
    
    public String loadCreateLevelData(String levelName) {
    	
        String levelDataPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\" + levelName + ".txt";
        
        StringBuilder levelData = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(levelDataPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                levelData.append(line).append('*');
            }
        } catch (IOException e) {
        	
    		Game.errorLoadingGame = true;
            JOptionPane.showMessageDialog(null,
                    "The requested level could not be found: Level " + levelName,
                    "Error Loading Level",
                    JOptionPane.ERROR_MESSAGE);
        }

        return levelData.toString();
    	
    }
}
