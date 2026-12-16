package system;

import data.FileManager;
import data.UpdateManager;
import gui.MainMenu;

public class Main {
	
	//Wichtige Daten Für Programm
	
	public static String version = "2.3";
	public static String programPath;
	public static String versionsWebsiteURL = "https://raw.githubusercontent.com/Trenied-12/Labyrinth-Game/main/Versions";
	public static String levelDataURL = "https://github.com/Trenied-12/Labyrinth-Game/raw/main/LevelData.zip";
	public static String blockDataURL = "https://github.com/Trenied-12/Labyrinth-Game/raw/main/BlockData.zip";
	
	//Programmier Daten
	
	public static boolean developingGame = false;
	public static boolean mazeSolverActivated = false;
	
	//Allgemeine Einstellungen
	
	public static boolean playSounds = false;
	
	/*
	 * Block Builder Ideen: 
	 * 
	 * 1. Copy Paste Funktion
	 * 2. Move All / Selected Funktion
	 * 
	 * Block Ideen: 
	 * 
	 * 1. Hebel (z.B. der, wenn einmal aktiviert, blöcke verschwinden oder auftauchen lässt)
	 * 2. Blöcke, die Projectile verschießen
	 * 3. Gegner, die zwischen zwei punkten hin und her wandern
	 * 4. Ein Knopf, der ? Sekunden lang, türen öffnet, bevor diese wieder schließen
	 * 5. Ein one way gate, das den spieler nur in eine richtung durch lässt
	 * 
	 */
	
	public static void main(String[] args) {
		
		FileManager fileManager = new FileManager();
		fileManager.readUpdateLog();
		
		fileManager.checkForConfigData();
		
		UpdateManager updateManager = new UpdateManager();
		
		if(updateManager.hasConnection() && !developingGame) {
			
			updateManager.doUpdates();
			
		} else {
    		
    		MainMenu mainMenu = new MainMenu();
    		mainMenu.MenuFrame();
			
		}
		

	}

}