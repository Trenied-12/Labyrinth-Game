package data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileManager {

    private final String UPDATE_DATA_FILE = "C:\\ProgramData\\LabyrinthGame\\updateData.txt";

    public int lastLevel() {
        String configFilePathString = "C:\\ProgramData\\LabyrinthGame\\config.txt";
        String lastSavedLevel = "";

        try {
            File configFile = new File(configFilePathString);
            FileReader fr = new FileReader(configFile);
            BufferedReader br = new BufferedReader(fr);

            String line;
            while ((line = br.readLine()) != null) {
                lastSavedLevel = line;
            }

            br.close();

        } catch (IOException e) {
            System.err.println("Fehler beim Lesen des Levels: " + e.getMessage());
            e.printStackTrace();
        }
        
        try {
        	
            return Integer.valueOf(lastSavedLevel);
        	
        } catch(NumberFormatException e) {
        	
            return 1;
            
        }
    }
    
    public int levelAbsolved() {
        String configFilePathString = "C:\\ProgramData\\LabyrinthGame\\mazeGame.txt";
        String lastLevelAbsolved = "";

        try {
            File configFile = new File(configFilePathString);
            FileReader fr = new FileReader(configFile);
            BufferedReader br = new BufferedReader(fr);

            String line;
            while ((line = br.readLine()) != null) {
            	lastLevelAbsolved = line;
            }

            br.close();

        } catch (IOException e) {
            System.err.println("Fehler beim Lesen des Levels: " + e.getMessage());
            e.printStackTrace();
        }
        
        try {
        	
            return Integer.valueOf(lastLevelAbsolved);
        	
        } catch(NumberFormatException e) {
        	
            return 5;
            
        }
    }

    public void saveData(String levelData) {
        String configFilePathString = "C:\\ProgramData\\LabyrinthGame\\config.txt";

        try {
            File configFile = new File(configFilePathString);
            FileWriter fw = new FileWriter(configFile);
            BufferedWriter bw = new BufferedWriter(fw);

            bw.write(levelData);

            bw.close();

            System.out.println("Level erfolgreich gespeichert.");

        } catch (IOException e) {
            System.err.println("Fehler beim Speichern des Levels: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void saveMazeGameData(int levelData) {
        String configFilePathString = "C:\\ProgramData\\LabyrinthGame\\mazeGame.txt";
        
        if(levelData<8) {
        	levelData = 8;
        }
        
        try {
            File configFile = new File(configFilePathString);
            FileWriter fw = new FileWriter(configFile);
            BufferedWriter bw = new BufferedWriter(fw);
            
            bw.write(String.valueOf(levelData));
            
            bw.close();
            
            System.out.println("Level erfolgreich gespeichert.");

        } catch (IOException e) {
            System.err.println("Fehler beim Speichern des Levels: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void checkForConfigData() {
        String folderPathString = "C:\\ProgramData\\LabyrinthGame";
        String configFilePathString = "C:\\ProgramData\\LabyrinthGame\\config.txt";
        String mazeGameFilePathString = "C:\\ProgramData\\LabyrinthGame\\mazeGame.txt";
        String updateDataFilePathString = UPDATE_DATA_FILE;

        try {
            Path folderPath = Paths.get(folderPathString);
            Path configFilePath = Paths.get(configFilePathString);
            Path mazeGameFilePath = Paths.get(mazeGameFilePathString);
            Path updateDataFilePath = Paths.get(updateDataFilePathString);

            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            if (!Files.exists(configFilePath)) {
                Files.createFile(configFilePath);
                saveData("1");
            }
            
            if (!Files.exists(mazeGameFilePath)) {
                Files.createFile(mazeGameFilePath);
                saveMazeGameData(8);
            }

            if (!Files.exists(updateDataFilePath)) {
                Files.createFile(updateDataFilePath);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUpdateData() {
        try {
            
            Path jarPath;
			try {

	            Path updateDataFilePath = Paths.get(UPDATE_DATA_FILE);
				
				jarPath = Paths.get(FileManager.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toAbsolutePath();
			
	            String currentDirectory = jarPath.toString();
	            
	            Files.write(updateDataFilePath, List.of(currentDirectory));
	            
			} catch (URISyntaxException e) {
				e.printStackTrace();
			}
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void readUpdateLog() {
        try {
            Path updateDataFilePath = Paths.get(UPDATE_DATA_FILE);
            
            if (Files.exists(updateDataFilePath)) {
            	
            	try {
            		  Thread.sleep(1000);
            		} catch (InterruptedException e) {
            		  Thread.currentThread().interrupt();
            		}
            	
                List<String> lines = Files.readAllLines(updateDataFilePath);
                
                for (String line : lines) {
                    Path filePath = Paths.get(line);
                    
                    if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                        System.out.println("File exists at path: " + filePath.toString());
                        
                        try {
                            Files.delete(filePath);
                            System.out.println("Datei erfolgreich gelöscht: " + filePath);
                        } catch (IOException e) {
                            System.err.println("Fehler beim Löschen der Datei " + filePath + ": " + e.getMessage());
                        }
                        
                    } else {
                        System.out.println("File does not exist at path: " + filePath.toString());
                    }
                }
                
                clearUpdateLog();
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void clearUpdateLog() {
        try {
            Path updateDataFilePath = Paths.get(UPDATE_DATA_FILE);
            
            if (Files.exists(updateDataFilePath)) {
                Files.write(updateDataFilePath, new byte[0]);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
