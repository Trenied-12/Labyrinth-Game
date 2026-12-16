package system;

import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import data.FileManager;
import gui.MazeGame;

public class MazeGenerator {

    FileManager fm = new FileManager();
    private int SIZE = fm.levelAbsolved() / 2;
    public char[][] mazeData = new char[SIZE][SIZE];
    public char moveDirection;
    public char prevMoveDirection;
    public int startPosX;
    public int startPosY;
    public int maxDistance = 4;
    public int cX = 0;
    public int cY = 0;
    public int turns = SIZE * 10;
    public int levelLoadingProgress = 0;
    public int lastPointX = 0;
    public int lastPointY = 0;
    public boolean lastTurn = false;

    // Ladebalken JFrame und JProgressBar
    JFrame frame;
    JProgressBar progressBar;

    public MazeGenerator() {
        // Ladebalken-Frame initialisieren
        frame = new JFrame("Maze Generation Progress");
        progressBar = new JProgressBar(0, turns);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);

        frame.setLayout(new BorderLayout());
        frame.add(progressBar, BorderLayout.CENTER);
        frame.setSize(400, 100);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setAlwaysOnTop(true);
    }
    
    public char[][] generateMaze() {
        // JFrame anzeigen
        SwingUtilities.invokeLater(() -> frame.setVisible(true));

        // Thread für die Maze-Generierung starten
        Thread mazeGenerationThread = new Thread(() -> {
            initializeDefaultContent();
            setSpawnPoint();
            setNextMoveDirection();

            for (int i = 0; i < turns; i++) {
                if (i == turns - 1) {
                    lastTurn = true;
                }

                generateRandomPath();
                setNextMoveDirection();
                levelLoadingProgress++;

                // Ladebalken updaten
                updateProgressBar(levelLoadingProgress);

                try {
                    Thread.sleep(0);  // Simuliere Arbeitslast, um GUI zu aktualisieren
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            
            refactorMaze();
            
            // JFrame schließen
            SwingUtilities.invokeLater(() -> frame.dispose());
            MazeGame.mazeGenerationComplete = true;
        });
        
        mazeGenerationThread.start();
        return mazeData;
    }
    
    public void saveArrayToFileForRobot(char[][] array) {
    	
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("C:\\Users\\jonas\\Desktop\\mazeGameData.txt"))) {
            for (char[] row : array) {
                writer.write(new String(row));
                writer.newLine();
            }
        } catch (IOException e) {
			e.printStackTrace();
		}
    }

    // Methode, um den Fortschritt der JProgressBar zu aktualisieren
    private void updateProgressBar(int progress) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(progress);
        });
    }
	
	public boolean spawnBlock(int propability) {
	    Random random = new Random();
	    int randomNumber = random.nextInt(100);
	    return randomNumber < propability;
	}
	
	public boolean mazeContains(char block) {
		
		for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if(mazeData[x][y]==block) {
                	return true;
                }
            }
        }
		
		return false;
	}
	
	private void refactorMaze() {

		mazeData[startPosX][startPosY] = '+';
		
		if(!mazeContains('c')) {
		    mazeData[lastPointX][lastPointY] = 'c';
		}
		
		int farthestX = 1;
	    int farthestY = 1;
	    int maxDistance = -1;
	    
	    for (int y = 0; y < SIZE; y++) {
	        for (int x = 0; x < SIZE; x++) {
	            if (mazeData[x][y] == '.') {
	                int distance = Math.abs(x - startPosX) + Math.abs(y - startPosY);
	                if (distance > maxDistance) {
	                    maxDistance = distance;
	                    farthestX = x;
	                    farthestY = y;
	                }
	            }
	        }
	    }
	    
	    mazeData[farthestX][farthestY] = 'o';
	    
		printMaze();
		
		for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if(mazeData[x][y]==' ' && spawnBlock(10)) {
                	mazeData[x][y] = '#';
                }
                
                if(SIZE > 9) {                
                	if(mazeData[x][y] == ' ' && spawnBlock((SIZE/2))) {
                	mazeData[x][y] = '!';
                	}
                }
                
                if(SIZE > 7) {
                    if(mazeData[x][y] == ' ' && spawnBlock(10)) {
                    	mazeData[x][y] = 'b';
                    }
                }
            }
        }
		
        saveArrayToFileForRobot(mazeData);
		
		for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if(mazeData[x][y]=='.') {
                	mazeData[x][y] = ' ';
                }
            }
        }
		
		if(MazeGame.generateEmptyField) {
	    	
	    	for (int y = 0; y < SIZE; y++) {
	            for (int x = 0; x < SIZE; x++) {
	            	mazeData[y][x] = ' ';
	            }
	        }
	    	
	        for (int x = 0; x < SIZE; x++) {
	        	if(x % 2 == 0) {
		        	mazeData[0][x] = '#';           // Obere Reihe (Wand)
		            mazeData[SIZE - 1][x] = '#';  // Untere Reihe (Wand)
	        	} else {
		        	mazeData[0][x] = 'b';           // Obere Reihe (Wand)
		            mazeData[SIZE - 1][x] = 'b';  // Untere Reihe (Wand)
	        	}
	        }
	        
	        for (int y = 0; y < SIZE; y++) {
	        	if(y % 2 == 0) {
		        	mazeData[y][0] = '#';           // Linke Spalte (Wand)
		            mazeData[y][SIZE - 1] = '#';   // Rechte Spalte (Wand)
	        	} else {
		        	mazeData[y][0] = 'b';           // Linke Spalte (Wand)
		            mazeData[y][SIZE - 1] = 'b';   // Rechte Spalte (Wand)
	        	}
	        }
	    	
	    	mazeData[SIZE/2][SIZE/2] = '+';
			
		}
		
	}

	public void setNextMoveDirection() {
		
		char tempMoveDirection = moveDirection;
		prevMoveDirection = moveDirection;
		
		Random random = new Random();
		
		int runs = 0;
		
		while(moveDirection == 0 || moveDirection == tempMoveDirection) {
			int moveDir = random.nextInt(4) + 1;
			runs++;
			
			if(runs>maxDistance*5) {
				cX = startPosX;
				cY = startPosY;
				break;
			}
			
			switch(moveDir) {
			
			case 1: 
				
				if(moveDirection == 'u' || moveDirection == 'd') {
					break;
				}
				
				if(mazeData[cX][cY-1]=='#') {
					break;
				}
				
				if(mazeData[cX][cY-1]=='+') {
					break;
				}
				
				moveDirection = 'u';
				
				break;
				
			case 2: 
				
				if(moveDirection == 'r' || moveDirection == 'l') {
					break;
				}
				
				if(mazeData[cX+1][cY]=='#') {
					break;
				}				
				
				if(mazeData[cX+1][cY]=='+') {
					break;
				}
				
				moveDirection = 'r';
				
				break;
				
			case 3: 
				
				if(moveDirection == 'd'|| moveDirection == 'u') {
					break;
				}
				
				if(mazeData[cX][cY+1]=='#') {
					break;
				}
				
				if(mazeData[cX][cY+1]=='+') {
					break;
				}
				
				moveDirection = 'd';
				
				break;
				
			case 4: 
				
				if(moveDirection == 'l'|| moveDirection == 'r') {
					break;
				}
				
				if(mazeData[cX-1][cY]=='#') {
					break;
				}
				
				if(mazeData[cX-1][cY]=='+') {
					break;
				}
				
				moveDirection = 'l';
				
				break;
			}
			
		}
		
	}
	
    public int getFreeBlocks() {
        int freeBlocks = 0;
        
        int x = cX;
        int y = cY;
        
        switch (moveDirection) {
            case 'd':
                while (mazeData[x][y+1] == ' ' || mazeData[x][y+1] == '.') {
                    y++;
                    freeBlocks++;
                }
                break;
                
            case 'u':
                while ((mazeData[x][y-1] == ' ' || mazeData[x][y-1] == '.')) {
                    y--;
                    freeBlocks++;
                }
                break;
                
            case 'r':
                while ((mazeData[x+1][y] == ' ' || mazeData[x+1][y] == '.')) {
                    x++;
                    freeBlocks++;
                }
                break;
                
            case 'l':
                while ((mazeData[x-1][y] == ' ' || mazeData[x-1][y] == '.')) {
                    x--;
                    freeBlocks++;
                }
                break;
        }
        
        return freeBlocks;
    }
	
	public void generateRandomPath() {
		
		Random random = new Random();
		int freeBlocks = getFreeBlocks();
		int runs = 0;
		if(freeBlocks > maxDistance) {
			freeBlocks = maxDistance;
		}
		
		try {
		
			int targetDistance = random.nextInt(freeBlocks) + 1;
			
			int x = cX;
			int y = cY;
			
			switch(moveDirection) {
			
			case 'u': 
				
				while(mazeData[cX][cY-targetDistance-1] == '.' || mazeData[cX][cY-targetDistance-1] == '+') {
					targetDistance = random.nextInt(freeBlocks) + 1;
					runs++;
					
					if(runs > maxDistance*5) {
						moveDirection = prevMoveDirection;
						return;
					}
				}
				
				for(int i = 0; i < targetDistance; i ++) {
					
					mazeData[x][y-1] = '.';
					y--;
				}
				
				if(lastTurn) {
					
					if(mazeData[x][y-1]=='#') {
						if(mazeData[x][y] != '.') {
							mazeData[x][y] = 'c';
						}
					} else {
						mazeData[x][y-1] = 'c';
					}
					
				} else {
					mazeData[x][y-1] = '#';
				}
				cX = x;
				cY = y;
				lastPointX = x;
				lastPointY = y;
				
				break;
				
			case 'r': 
				
				while(mazeData[cX+targetDistance+1][cY] == '.' || mazeData[cX+targetDistance+1][cY] == '+') {
					targetDistance = random.nextInt(freeBlocks) + 1;
					runs++;
					
					if(runs > maxDistance*5) {
						moveDirection = prevMoveDirection;
						return;
					}
				}
				
				for(int i = 0; i < targetDistance; i ++) {
					
					mazeData[x+1][y] = '.';
					x++;
				}
	
				if(lastTurn) {
					
					if(mazeData[x+1][y]=='#') {
						if(mazeData[x][y] != '.') {
							mazeData[x][y] = 'c';
						}
					} else {
						mazeData[x+1][y] = 'c';
					}
					
				} else {
					mazeData[x+1][y] = '#';
				}
				cX = x;
				cY = y;
				lastPointX = x;
				lastPointY = y;
				
				break;
				
			case 'd': 
				
				while(mazeData[cX][cY+targetDistance+1] == '.' || mazeData[cX][cY+targetDistance+1] == '+') {
					targetDistance = random.nextInt(freeBlocks) + 1;
					runs++;
					
					if(runs > maxDistance*5) {
						moveDirection = prevMoveDirection;
						return;
					}
				}
				
				for(int i = 0; i < targetDistance; i ++) {
					
					mazeData[x][y+1] = '.';
					y++;
				}
	
				if(lastTurn) {
					
					if(mazeData[x][y+1]=='#') {
						if(mazeData[x][y] != '.') {
							mazeData[x][y] = 'c';
						}
					} else {
						mazeData[x][y-1] = 'c';
					}
					
				} else {
					mazeData[x][y+1] = '#';
				}
				cX = x;
				cY = y;
				lastPointX = x;
				lastPointY = y;
				
				break;
				
			case 'l': 
				
				while(mazeData[cX-targetDistance-1][cY] == '.' || mazeData[cX-targetDistance-1][cY] == '+') {
					targetDistance = random.nextInt(freeBlocks) + 1;
					runs++;
					
					if(runs > maxDistance*5) {
						moveDirection = prevMoveDirection;
						return;
					}
				}
				
				for(int i = 0; i < targetDistance; i ++) {
					
					mazeData[x-1][y] = '.';
					x--;
				}
				
				if(lastTurn) {
					
					if(mazeData[x-1][y]=='#') {
						if(mazeData[x][y] != '.') {
							mazeData[x][y] = 'c';
						}
					} else {
						mazeData[x-1][y] = 'c';
					}
					
				} else {
					mazeData[x-1][y] = '#';
				}
				
				cX = x;
				cY = y;
				lastPointX = x;
				lastPointY = y;
				
				break;
				
			}
		
		} catch (IllegalArgumentException e) {
			
			printMaze();
			System.out.println(moveDirection + " from " + cX + ", " + cY);
			
		}
	}

	public void printMaze() {
		
		for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                System.out.print(mazeData[y][x]);
            }
            System.out.println();
        }
		
	}
	
	public void setSpawnPoint() {

		int x = SIZE / 2;
		int y = SIZE / 2;
		
        mazeData[x][y] = '+';
        cX = x; 
        cY = y;
        startPosX = x;
        startPosY = y;
		
	}
	
    private void initializeDefaultContent() {
    	
    	for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
            	mazeData[y][x] = ' ';
            }
        }
    	
        for (int x = 0; x < SIZE; x++) {
            mazeData[0][x] = '#';           // Obere Reihe (Wand)
            mazeData[SIZE - 1][x] = '#';  // Untere Reihe (Wand)
        }
        
        for (int y = 0; y < SIZE; y++) {
            mazeData[y][0] = '#';           // Linke Spalte (Wand)
            mazeData[y][SIZE - 1] = '#';   // Rechte Spalte (Wand)
        }
    }
	
}