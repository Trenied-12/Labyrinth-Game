package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import data.FileManager;
import system.Main;
import system.MazeGenerator;
import system.PlaySound;

public class MazeGame {
    
    JFrame gameFrame;
    JDialog menuDialog;
    JPanel gamePanel;
	PlaySound player = new PlaySound();
	
	JPanel infoPanel1;
	
    int playerX; // X-Position des Spielers
    int playerY; // Y-Position des Spielers

    int xGameOffset = 0;
    int yGameOffset = 0;

    int cellSize = 100;
    int playerSize = (int) (cellSize / 2.5);

    boolean hasCoin = false;
    boolean usedCoinSearch = false;
    
    int playerStepSize = 10; // Niedrige Zahl -> Schnellerer Spieler  || ACHTUNG: CellSize muss GLATT hier durch teilbar sein
    int playerMoveDelay = 1;
    boolean playerMoving = false;

    char lastMoveDirection = 'f';

    JLabel infoLabel;
    
    BlockBuilder blockBuilder = new BlockBuilder(); 
    
    MazeGenerator mzg = new MazeGenerator();
    FileManager fm = new FileManager();
    
    char mazeData[][];
    char mazeDataStartCopy[][];
    int mazeSize;
    
    public static boolean generateEmptyField = false;
    public static boolean mazeGenerationComplete = false;
    
    public boolean giveBarrierHint = false;
    public int hintCounter = 0;
    
    public int maxHints = 3;
    
    Point exitLocation = new Point(0, 0);
    Point coinLocation = new Point(0, 0);
    
    public boolean mazeSolverActive = Main.mazeSolverActivated;
    
    public void buildGame(char[][] labMazeData) {
        mazeGenerationComplete = false;
    	
        mazeData = labMazeData;
        mazeDataStartCopy = labMazeData;
        mazeSize = mazeData.length;
        
        Cursor invisibleCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), new Point(0, 0), "InvisibleCursor");
        
        
        blockBuilder.loadBlockData();
        
        gameFrame = new JFrame();
        gameFrame.setTitle("Maze Game");
        gameFrame.setResizable(false);
        gameFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        gameFrame.setUndecorated(true);
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setLayout(null);
        gameFrame.setCursor(invisibleCursor);
        
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawMaze(g);
            }
        };
        gamePanel.setLocation(0, 0);
        gamePanel.setSize(mazeSize * cellSize, mazeSize * cellSize);
        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        Border raisedbevel = BorderFactory.createRaisedBevelBorder();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        
        infoPanel1 = new JPanel();
        infoPanel1.setBackground(Color.LIGHT_GRAY);
        infoPanel1.setBounds(width - 360, 10, 340, 80);
        infoPanel1.setLayout(new BorderLayout());
        infoPanel1.setBorder(raisedbevel);
        
        infoLabel = new JLabel("  Maze level " + (fm.levelAbsolved() - 7) + " | Hints: " + (maxHints - hintCounter));
        infoLabel.setForeground(Color.black);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 25));
        infoLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        infoPanel1.add(infoLabel, BorderLayout.WEST);

        gameFrame.add(infoPanel1);
        gameFrame.add(gamePanel);
        
        updateCameraPosition();
        
        gameFrame.setVisible(true);
        
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (!mazeGenerationComplete) {
                    
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                
                System.out.println("Done");
                getPlayerStartPosition();
                gamePanel.repaint();
                updateCameraPosition();
                
                if(mazeSolverActive) {
                	
                	String pathToJar = "C:\\Users\\jonas\\Desktop\\MazeSolver.jar";
                	
                    ProcessBuilder processBuilder = new ProcessBuilder("java", "-jar", pathToJar);

                    try {
                        Process process = processBuilder.start();
                        System.out.println("MazeSolver.jar gestartet.");
                        
                        int exitCode = process.waitFor();
                        System.out.println("MazeSolver.jar beendet mit Exit-Code: " + exitCode);
                        
                    } catch (IOException | InterruptedException e) {
                        e.printStackTrace();
                        System.err.println("Fehler beim Starten von MazeSolver.jar");
                    }
                }
            }
        });
        
        if(fm.levelAbsolved() == 8) {
        	
            JDialog gameInfoDialog = new JDialog(gameFrame, "Maze Game Info", true);
            gameInfoDialog.setLayout(new BorderLayout());
            
            JPanel infoPanel = new JPanel();
            infoPanel.setLayout(new BorderLayout());
            JTextArea infoText = new JTextArea();
            infoText.setEditable(false);
            infoText.setWrapStyleWord(true);
            infoText.setLineWrap(true);
            
            infoText.setText("In this game mode, the goal is to complete as many mazes as possible, which will get bigger and more complicated over time.\n"
                    + "To move on to the next maze, the player must collect the coin and bring it to the exit. But be careful: there isn't always a guaranteed path from the coin to the exit!\n"
                    + "In case you need a hint (which shows the target/coin position and makes barrier blocks appear), you can press 'Enter'. However, keep in mind that this is only available 3 times per maze and comes with further costs.");
            
            JScrollPane scrollPane = new JScrollPane(infoText);
            infoPanel.add(scrollPane, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel();
            JButton okButton = new JButton("OK");
            okButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    gameInfoDialog.dispose();
                }
            });
            buttonPanel.add(okButton);
            
            gameInfoDialog.add(infoPanel, BorderLayout.CENTER);
            gameInfoDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            gameInfoDialog.setSize(500, 200);
            gameInfoDialog.setLocationRelativeTo(gameFrame);
            
            gameInfoDialog.setVisible(true);
        	
        }
        
        thread.start();
    }
    
    private void getPlayerStartPosition() {
        
        for (int y = 0; y < mazeSize; y++) {
            for (int x = 0; x < mazeSize; x++) {
                
                if(mazeData[y][x] == '+') {
                    playerX = x * cellSize;
                    playerY = y * cellSize;
                    mazeData[y][x] = ' ';
                    return;
                }
                
            }
        }
        
    }

    protected void drawMaze(Graphics g) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();

        // Berechne den sichtbaren Bereich (Viewport)
        int startX = Math.max(0, xGameOffset / cellSize); // Erste sichtbare Zelle auf der X-Achse
        int endX = Math.min(mazeSize, (xGameOffset + screenWidth) / cellSize + 1); // Letzte sichtbare Zelle auf der X-Achse
        int startY = Math.max(0, yGameOffset / cellSize); // Erste sichtbare Zelle auf der Y-Achse
        int endY = Math.min(mazeSize, (yGameOffset + screenHeight) / cellSize + 1); // Letzte sichtbare Zelle auf der Y-Achse

        // Zeichne nur die Blöcke im sichtbaren Bereich
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                int xPos = x * cellSize;
                int yPos = y * cellSize;

                char currentBlock = mazeData[y][x];

                int lTV = cellSize / 20;
                ((Graphics2D) g).setStroke(new BasicStroke(lTV));

                switch(currentBlock) {
                    case '#':
                        blockBuilder.drawWall(g, xPos, yPos, cellSize);
                        break;
                    case ' ':
                        blockBuilder.drawGround(g, xPos, yPos, cellSize);
                        break;
                    case 'o':
                        blockBuilder.drawExit(g, xPos, yPos, cellSize);
                        
                        break;
                    case 'c':
                        blockBuilder.drawCoin(g, xPos, yPos, cellSize);
                        break;
                    case '!':
                        blockBuilder.drawTrap(g, xPos, yPos, cellSize, lTV);
                        break;
                    case 'b': 
                    	
                    	if(!giveBarrierHint) {
                    	
	                    	if ((xPos == playerX - cellSize && yPos == playerY) || 
	                    		    (xPos == playerX + cellSize && yPos == playerY) || 
	                    		    (xPos == playerX && yPos == playerY - cellSize) || 
	                    		    (xPos == playerX && yPos == playerY + cellSize)) {
	                    		    
	                    		    blockBuilder.drawBarrier(g, xPos, yPos, cellSize);
	                    		    
	                    		} else {
	                                blockBuilder.drawGround(g, xPos, yPos, cellSize);
	                    		}
                    	
                    	} else {
                    		
                    		blockBuilder.drawBarrier(g, xPos, yPos, cellSize);
                    		
                    	}
                    	
                    	break;
                     
                    default:
                        break;
                }
            }
        }
        
        if(giveBarrierHint && hintCounter == 1) {
        	
        	getHintLocations();
        	
            g.setColor(Color.green);
            g.drawLine((int) (exitLocation.x + cellSize * 0.5), (int) (exitLocation.y + cellSize * 0.5), (int) (playerX + cellSize * 0.5), (int) (playerY + cellSize * 0.5));
            
            if(!usedCoinSearch && !hasCoin) {
	            g.setColor(Color.yellow);
	            g.drawLine((int) (coinLocation.x + cellSize * 0.5), (int) (coinLocation.y + cellSize * 0.5), (int) (playerX + cellSize * 0.5), (int) (playerY + cellSize * 0.5));
	            usedCoinSearch = true;
            }
        	
        }
        
        // Zeichne den Spieler nur, wenn das Labyrinth vollständig generiert wurde
        if(mazeGenerationComplete) {
            blockBuilder.drawSmoothPlayer(g, playerX, playerY, cellSize, lastMoveDirection);
        }
        
        // Prüfe auf unsichtbare Kill-Blöcke in alle Richtungen
        if (!playerMoving) {
            drawWarningIfInvisible(g, 'n', playerX, playerY);
            drawWarningIfInvisible(g, 'e', playerX, playerY);
            drawWarningIfInvisible(g, 's', playerX, playerY);
            drawWarningIfInvisible(g, 'w', playerX, playerY);
        }
        infoPanel1.repaint();
    }

    private void getHintLocations() {
    	
    	for(int x = 0; x < mazeData.length; x ++) {
    		for(int y = 0; y < mazeData.length; y ++) {
        		
    			if(mazeData[x][y] == 'c') {
                    coinLocation.x = y * cellSize;
                    coinLocation.y = x * cellSize;
    			}
    			
    			if(mazeData[x][y] == 'o') {
                    exitLocation.x = y * cellSize;
                    exitLocation.y = x * cellSize;
    			}
        		
        	}
    	}
		
	}

	// Hilfsfunktion, um Warnzeichen zu zeichnen, falls der Kill-Block nicht sichtbar ist
    private void drawWarningIfInvisible(Graphics g, char direction, int warnX, int warnY) {
        int gridX = playerX / cellSize;
        int gridY = playerY / cellSize;

        // Berechne den Offset für den sichtbaren Bereich
        int screenWidth = (int) Toolkit.getDefaultToolkit().getScreenSize().getWidth();
        int screenHeight = (int) Toolkit.getDefaultToolkit().getScreenSize().getHeight();

        int visibleWidth = screenWidth / cellSize;
        int visibleHeight = screenHeight / cellSize;

        switch (direction) {
            case 'n':
                while (gridY >= 0 && mazeData[gridY][gridX] == ' ' || mazeData[gridY][gridX] == 'c') {
                    gridY--;
                }
                if (gridY >= 0 && mazeData[gridY][gridX] == '!') {
                    // Berechne die Position des Kill-Blocks
                    int blockY = gridY * cellSize;
                    // Prüfe, ob der Kill-Block außerhalb des sichtbaren Bereichs liegt
                    if (blockY < yGameOffset || blockY > (yGameOffset + visibleHeight * cellSize)) {
                        blockBuilder.drawWarningSign(g, warnX + (int) (cellSize * 0.125), warnY - cellSize * 2 + (int) (cellSize * 0.125), (int) (cellSize * 0.75));
                    }
                }
                break;

            case 'e':
                while (gridX < mazeSize && mazeData[gridY][gridX] == ' ' || mazeData[gridY][gridX] == 'c') {
                    gridX++;
                }
                if (gridX < mazeSize && mazeData[gridY][gridX] == '!') {
                    int blockX = gridX * cellSize;
                    if (blockX < xGameOffset || blockX > (xGameOffset + visibleWidth * cellSize)) {
                        blockBuilder.drawWarningSign(g, warnX + cellSize * 2 + (int) (cellSize * 0.125), warnY + (int) (cellSize * 0.125), (int) (cellSize * 0.75));
                    }
                }
                break;

            case 's':
                while (gridY < mazeSize && mazeData[gridY][gridX] == ' ' || mazeData[gridY][gridX] == 'c') {
                    gridY++;
                }
                if (gridY < mazeSize && mazeData[gridY][gridX] == '!') {
                    int blockY = gridY * cellSize;
                    if (blockY < yGameOffset || blockY > (yGameOffset + visibleHeight * cellSize)) {
                        blockBuilder.drawWarningSign(g, warnX + (int) (cellSize * 0.125), warnY + cellSize * 2 + (int) (cellSize * 0.125), (int) (cellSize * 0.75));
                    }
                }
                break;

            case 'w':
                while (gridX >= 0 && mazeData[gridY][gridX] == ' ' || mazeData[gridY][gridX] == 'c') {
                    gridX--;
                }
                if (gridX >= 0 && mazeData[gridY][gridX] == '!') {
                    int blockX = gridX * cellSize;
                    if (blockX < xGameOffset || blockX > (xGameOffset + visibleWidth * cellSize)) {
                        blockBuilder.drawWarningSign(g, warnX - cellSize * 2 + (int) (cellSize * 0.125), warnY + (int) (cellSize * 0.125), (int) (cellSize * 0.75));
                    }
                }
                break;
        }
    }

	public int getFreeBlocks() {
        int freeBlocks = 0;
        
        int x = playerX / cellSize;
        int y = playerY / cellSize;
        
        // Je nach lastMoveDirection die Bewegung bestimmen
        switch (lastMoveDirection) {
            case 'f': // Nach unten (forward)
                while (y + 1 < mazeSize && (mazeData[y + 1][x] == ' ' || mazeData[y + 1][x] == '+' || mazeData[y + 1][x] == 'c')) {
                    y++;  // Bewege den Spieler nach unten
                    freeBlocks++;  // Zähle die freien Blöcke
                }
                break;
                
            case 'b': // Nach oben (backward)
                while (y - 1 >= 0 && (mazeData[y - 1][x] == ' ' || mazeData[y - 1][x] == '+' || mazeData[y - 1][x] == 'c')) {
                    y--;  // Bewege den Spieler nach oben
                    freeBlocks++;  // Zähle die freien Blöcke
                }
                break;
                
            case 'r': // Nach rechts
                while (x + 1 < mazeSize && (mazeData[y][x + 1] == ' ' || mazeData[y][x + 1] == '+' || mazeData[y][x + 1] == 'c')) {
                    x++;  // Bewege den Spieler nach rechts
                    freeBlocks++;  // Zähle die freien Blöcke
                }
                break;
                
            case 'l': // Nach links
                while (x - 1 >= 0 && (mazeData[y][x - 1] == ' ' || mazeData[y][x - 1] == '+' || mazeData[y][x - 1] == 'c')) {
                    x--;  // Bewege den Spieler nach links
                    freeBlocks++;  // Zähle die freien Blöcke
                }
                break;
        }
        
        return freeBlocks;  // Anzahl der freien Blöcke zurückgeben
    }

    public void handleKeyPress(KeyEvent e) {

        int targetPos;
        int stepSize = cellSize / playerStepSize;  // Schrittgröße festlegen
        
        if(!playerMoving) {
        
	        switch(e.getKeyCode()) {
	        
	        case KeyEvent.VK_UP: 
	        	giveBarrierHint = false;
	            lastMoveDirection = 'b';
	            targetPos = getFreeBlocks() * cellSize;
                collisionDetection();
	            
	            Thread threadUp = new Thread(new Runnable() {
	                @Override
	                public void run() {
                        playerMoving = true;
	                    for (int i = 0; i < targetPos; i += stepSize) {
	                        playerY -= stepSize; 
	                        updateCameraPosition();
	                        collisionDetection();
	                        gamePanel.repaint();
	                        
	                        try {
	                            Thread.sleep(playerMoveDelay); // Anpassbare Geschwindigkeit
	                        } catch (InterruptedException e) {
	                            e.printStackTrace();
	                        }
	                    }
	                    playerMoving = false;
                        gamePanel.repaint();
	                }
	            });
	            threadUp.start();
	            break;
	            
	        case KeyEvent.VK_DOWN: 
	        	giveBarrierHint = false;
	            lastMoveDirection = 'f';
	            targetPos = getFreeBlocks() * cellSize;
                collisionDetection();
	            
	            Thread threadDown = new Thread(new Runnable() {
	                @Override
	                public void run() {
                        playerMoving = true;
	                    for (int i = 0; i < targetPos; i += stepSize) {
	                        playerY += stepSize;
	                        updateCameraPosition();
	                        collisionDetection();
	                        gamePanel.repaint();
	                        
	                        try {
	                            Thread.sleep(playerMoveDelay);
	                        } catch (InterruptedException e) {
	                            e.printStackTrace();
	                        }
	                    }
	                    playerMoving = false;
                        gamePanel.repaint();
	                }
	            });
	            threadDown.start();
	            break;
	            
	        case KeyEvent.VK_LEFT: 
	        	giveBarrierHint = false;
	            lastMoveDirection = 'l';
	            targetPos = getFreeBlocks() * cellSize;
                collisionDetection();
	            
	            Thread threadLeft = new Thread(new Runnable() {
	                @Override
	                public void run() {
                        playerMoving = true;
	                    for (int i = 0; i < targetPos; i += stepSize) {
	                        playerX -= stepSize;
	                        updateCameraPosition();
	                        collisionDetection();
	                        gamePanel.repaint();
	                        
	                        try {
	                            Thread.sleep(playerMoveDelay);
	                        } catch (InterruptedException e) {
	                            e.printStackTrace();
	                        }
	                    }
	                    playerMoving = false;
                        gamePanel.repaint();
	                }
	            });
	            threadLeft.start();
	            break;
	            
	        case KeyEvent.VK_RIGHT: 
	        	giveBarrierHint = false;
	            lastMoveDirection = 'r';
	            targetPos = getFreeBlocks() * cellSize;
                collisionDetection();
	            
	            Thread threadRight = new Thread(new Runnable() {
	                @Override
	                public void run() {
                        playerMoving = true;
	                    for (int i = 0; i < targetPos; i += stepSize) {
	                        playerX += stepSize;
	                        updateCameraPosition();
	                        collisionDetection();
	                        gamePanel.repaint();
	                        
	                        try {
	                            Thread.sleep(playerMoveDelay);
	                        } catch (InterruptedException e) {
	                            e.printStackTrace();
	                        }
	                    }
	                    playerMoving = false;
                        gamePanel.repaint();
	                }
	            });
	            threadRight.start();
	            break;
	            
	        case KeyEvent.VK_ESCAPE: 

	        	showMenu();
				
				break;
				
	        case KeyEvent.VK_ENTER: 
	        	
	        	if(hintCounter < maxHints && !giveBarrierHint) {
	        		hintCounter ++;
	        		giveBarrierHint = true;
                    gamePanel.repaint();
                    infoLabel.setText("  Maze level " + (fm.levelAbsolved() - 7) + " | Hints: " + (maxHints - hintCounter));
	        	}
	        	
	        	break;
	            
	        default:
	            return;
	        
	        }
        
        }
        
    }
    
    public Point getPlayerLocationOnScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();
        
        // Berechne die relativen X- und Y-Koordinaten des Spielers im sichtbaren Bereich (Bildschirm).
        int playerScreenX = playerX - xGameOffset;
        int playerScreenY = playerY - yGameOffset;
        
        // Beschränke die Koordinaten auf den sichtbaren Bereich
        playerScreenX = Math.max(0, Math.min(playerScreenX, screenWidth - playerSize));
        playerScreenY = Math.max(0, Math.min(playerScreenY, screenHeight - playerSize));
        
        return new Point(playerScreenX, playerScreenY);
    }
    
    public void showMenu() {
    	
        int buttonWidth = 500;
        int buttonHeight = 65;
        int buttonGridYLoc = 300;
        int buttonYDistance = 75;
    	
    	menuDialog = new JDialog(gameFrame, "", true);
        menuDialog.setSize(gameFrame.getSize());
        menuDialog.setLocationRelativeTo(gameFrame);
        menuDialog.setLayout(null);
        menuDialog.setUndecorated(true);
        menuDialog.setBackground(new Color(0, 0, 0, 0));
        menuDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(null);
        menuPanel.setBackground(new Color(0, 0, 0, 100));
        menuPanel.setBounds(0, 0, 1920, 1080);
        
        CompoundBorder compBorder = new CompoundBorder(
                new LineBorder(Color.BLACK, 2, false),
                new EmptyBorder(10, 20, 10, 20)
        );
        
        MouseAdapter hoverAnimation = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                ((JButton) e.getSource()).setBackground(Color.LIGHT_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
            	((JButton) e.getSource()).setBackground(Color.CYAN);
            }
        };
        
        JButton continueButton = new JButton("Continue");
        continueButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 1 + (buttonHeight / 2), buttonWidth, buttonHeight);
        continueButton.setFont(new Font("Arial", Font.BOLD, 35));
        continueButton.setBackground(Color.cyan);
        continueButton.setForeground(Color.BLACK);
        continueButton.setFocusable(false);
        continueButton.setBorder(compBorder);
        continueButton.setFocusPainted(false);
        continueButton.addMouseListener(hoverAnimation);
        continueButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	menuDialog.dispose();
            }

        });
        menuPanel.add(continueButton);
        
        JButton restartButton = new JButton("Regenerate");
        restartButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 2 + (buttonHeight / 2), buttonWidth, buttonHeight);
        restartButton.setFont(new Font("Arial", Font.BOLD, 35));
        restartButton.setBackground(Color.cyan);
        restartButton.setForeground(Color.BLACK);
        restartButton.setFocusable(false);
        restartButton.setBorder(compBorder);
        restartButton.setFocusPainted(false);
        restartButton.addMouseListener(hoverAnimation);
        restartButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");

            	menuDialog.dispose();
                gameFrame.dispose();
	        	
                int result = -1;
            	
            	if(usedCoinSearch) {
            		
            		result -= 1;
            		
            	}
            	
            	fm.saveMazeGameData(fm.levelAbsolved()+result);
                
	        	MazeGame mazeGame = new MazeGame();
				mazeGame.buildGame(mzg.generateMaze());
            }

        });
        menuPanel.add(restartButton);
        
        JButton mainMenuButton = new JButton("Menu");
        mainMenuButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 3 + (buttonHeight / 2), buttonWidth, buttonHeight);
        mainMenuButton.setFont(new Font("Arial", Font.BOLD, 35));
        mainMenuButton.setBackground(Color.cyan);
        mainMenuButton.setForeground(Color.BLACK);
        mainMenuButton.setFocusable(false);
        mainMenuButton.setBorder(compBorder);
        mainMenuButton.setFocusPainted(false);
        mainMenuButton.addMouseListener(hoverAnimation);
        mainMenuButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	
        		MainMenu mainMenu = new MainMenu();
        		mainMenu.MenuFrame();
            	
            	menuDialog.dispose();
                gameFrame.dispose();
            }

        });
        menuPanel.add(mainMenuButton);
        
        JButton exitButton = new JButton("Exit");
        exitButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 4 + (buttonHeight / 2), buttonWidth, buttonHeight);
        exitButton.setFont(new Font("Arial", Font.BOLD, 35));
        exitButton.setBackground(Color.cyan);
        exitButton.setForeground(Color.BLACK);
        exitButton.setFocusable(false);
        exitButton.setBorder(compBorder);
        exitButton.setFocusPainted(false);
        exitButton.addMouseListener(hoverAnimation);
        exitButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
            	
        		System.exit(0);
            }

        });
        menuPanel.add(exitButton);
        
        
        menuDialog.add(menuPanel);
        menuDialog.setVisible(true);
        
    }
    
    private void updateCameraPosition() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();

        // Deadzone: Der Bereich, in dem sich die Kamera nicht bewegt, zentriert auf dem Bildschirm
        int deadZoneWidth = screenWidth / 5;
        int deadZoneHeight = screenHeight / 5;

        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        // Spielerposition relativ zur Bildschirmmitte
        int playerScreenX = playerX - xGameOffset;
        int playerScreenY = playerY - yGameOffset;

        // Bewege die Kamera nur, wenn der Spieler die Deadzone verlässt
        if (playerScreenX < centerX - deadZoneWidth) {
            xGameOffset = playerX - (centerX - deadZoneWidth);
        } else if (playerScreenX > centerX + deadZoneWidth - playerSize) {
            xGameOffset = playerX - (centerX + deadZoneWidth - playerSize);
        }

        if (playerScreenY < centerY - deadZoneHeight) {
            yGameOffset = playerY - (centerY - deadZoneHeight);
        } else if (playerScreenY > centerY + deadZoneHeight - playerSize) {
            yGameOffset = playerY - (centerY + deadZoneHeight - playerSize);
        }

        // Grenzen der Kamera
        xGameOffset = Math.max(0, Math.min(xGameOffset, mazeSize * cellSize - screenWidth));
        yGameOffset = Math.max(0, Math.min(yGameOffset, mazeSize * cellSize - screenHeight));

        // Setzt die Position des Panels basierend auf dem berechneten Offset
        gamePanel.setLocation(-xGameOffset, -yGameOffset);
    }
    
    public void collisionDetection() {
        // Spieler steht genau auf einer Zelle (kein Bruchteil von einem Block)
        if (playerX % cellSize == 0 && playerY % cellSize == 0) {
            // Berechne die Position in der Maze
            int gridX = playerX / cellSize;
            int gridY = playerY / cellSize;

            // Hol den nächsten Block in der Bewegungsrichtung
            char nextBlock = getNextBlock(gridX, gridY, lastMoveDirection);

            // Überprüfe den nächsten Block auf spezielle Kollisionen
            switch (nextBlock) {
                case 'o': // Ziel erreicht
                	
                	int result = 0;
                	
                	if(hasCoin) {
                		
                		result += 1;
                		
                	}
                	
                	if(usedCoinSearch) {
                		
                		result -= 1;
                		
                	}
                	
                    player.playSound("levelFinished.wav");
                	fm.saveMazeGameData(fm.levelAbsolved() + result);
                	
                	gameFrame.dispose();

                	MazeGame mazeGame = new MazeGame();
    				mazeGame.buildGame(mzg.generateMaze());
    				
                    break;
                    
                case 'c':

                    player.playSound("coin.wav");
                	mazeData[getNextBlockPos(gridX, gridY, lastMoveDirection)[0]][getNextBlockPos(gridX, gridY, lastMoveDirection)[1]] = ' ';
                	hasCoin = true;
                	
                    break;
                    
                case '!':

                    player.playSound("damageTaken.wav");
                	gameFrame.dispose();
                	
                	result = -1;
                	
                	if(usedCoinSearch) {
                		
                		result -= 1;
                		
                	}
                	
                	fm.saveMazeGameData(fm.levelAbsolved()+result);
                	
                	MazeGame mazeGame1 = new MazeGame();
    				mazeGame1.buildGame(mzg.generateMaze());
                	
                    break;

                default:
                    // Keine spezielle Kollision
                    break;
            }
        }
    }

    public char getNextBlock(int gridX, int gridY, char moveDirection) {
        switch (moveDirection) {
            case 'f': // Nach unten
                return mazeData[gridY + 1][gridX]; // Y-Koordinate erhöht sich
            case 'b': // Nach oben
                return mazeData[gridY - 1][gridX]; // Y-Koordinate verringert sich
            case 'l': // Nach links
                return mazeData[gridY][gridX - 1]; // X-Koordinate verringert sich
            case 'r': // Nach rechts
                return mazeData[gridY][gridX + 1]; // X-Koordinate erhöht sich
            default:
                return ' '; // Standardblock, falls etwas schiefgeht
        }
    }
    
    public int[] getNextBlockPos(int gridX, int gridY, char moveDirection) {
    	int[] pos = {0, 0};
    	
        switch (moveDirection) {
            case 'f': // Nach unten
            	pos[0] = gridY + 1;
            	pos[1] = gridX;
                return pos;
            case 'b': // Nach oben
            	pos[0] = gridY - 1;
            	pos[1] = gridX;
                return pos;
            case 'l': // Nach links
            	pos[0] = gridY;
            	pos[1] = gridX - 1;
                return pos;
            case 'r': // Nach rechts
            	pos[0] = gridY;
            	pos[1] = gridX + 1;
                return pos;
        }
        
		return pos;
    }
}
