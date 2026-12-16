package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import data.FileManager;
import system.PlaySound;

import javax.swing.BorderFactory;
import javax.swing.Timer;

/*
 * 
 * TODO
 * 
 * 2. Sound Design
 * 3. Ersten Richtige Level Schreiben
 * 
 */

public class Game {
	
    public static boolean errorLoadingGame = false;
    
    public static boolean officalGame = true;
    
    JFrame gameFrame;
    JPanel gamePanel;
    String gameBuild;

    int playerX; // X-Position des Spielers
    int playerY; // Y-Position des Spielers

    int xGameOffset = 0;
    int yGameOffset = 0;

    int cellSize = 150;
    int playerSize = (int) (cellSize / 2.5);
    
    String currentLevel;
    int coins = 0;
    int minCoins = 0;
    int keyAmount = 0;
    
    JPanel infoPanel;
    JLabel infoLabel;
    
    private Point teleporter1;
    private Point teleporter2;
    
    private Point oneWayExit;
    
    boolean tpMove = false;
    
    boolean blockMoveInput = false;
    
	private Timer iceSlideTimer;

	BlockBuilder blockBuilder = new BlockBuilder(); 
	
	String gameBuildCopy;
	char[] blockBelow;
	
    int[] boxX; 
    int[] boxY;

    int woodenBoxAmount = 0;
    
    char lastMoveDirection = 'f';
	
	private Map<Point, Character> originalBlocks = new HashMap<>();
	
	JDialog menuDialog;
	
	PlaySound player = new PlaySound();
	
	int spikeType = 0;
	boolean spikeExtracting = true;
	Thread spikeAnimation;
	int spikeAnimationSpeed = 50;
	int spikeExtractingDelay = 1500;
    Point[] spikePositions;
    volatile boolean spikeAnimationRunning = true;
	
    public void startGame() {
        gamePanel.setFocusable(true);
        
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });

        updateCameraPosition();
        
        if(containsBlock('s')) {

        	spikeAnimation = new Thread(() -> {
        	    while (spikeAnimationRunning) {
        	        if (spikeType == 4) {
        	            spikeExtracting = false;
        	        } else if (spikeType == 1) {
        	            spikeExtracting = true;
        	            try {
        	                Thread.sleep(spikeExtractingDelay);
        	            } catch (InterruptedException e) {
        	                e.printStackTrace();
        	            }
        	        }

        	        if (spikeExtracting) {
        	            spikeType++;
        	        } else {
        	            spikeType--;
        	        }

        	        gamePanel.repaint();

        	        if (spikeType > 1) {
        	            for (int i = 0; i < spikePositions.length; i++) {
        	                if (spikePositions[i].x == playerX && spikePositions[i].y == playerY) {
        	                    spikeAnimationRunning = false;
        	                    player.playSound("damageTaken.wav");
        	                    Game game = new Game();
        	                    game.buildGame(currentLevel);
        	                    gameFrame.dispose();
        	                    return;
        	                }
        	            }
        	        }

        	        try {
        	            Thread.sleep(spikeAnimationSpeed);
        	        } catch (InterruptedException e) {
        	            e.printStackTrace();
        	        }
        	    }
        	});
        	
        	spikeAnimation.start(); // Startet den Thread
        	
        }
        
        gameFrame.setVisible(true);
    }
    
    @SuppressWarnings("serial")
    public void buildGame(String level) {
        Cursor invisibleCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), new Point(0, 0), "InvisibleCursor");
        
        currentLevel = level;
        
		blockBuilder.loadBlockData();
		
        gameFrame = new JFrame();
        gameFrame.setTitle("Labyrinth Game (Level: " + level + ")");
        gameFrame.setResizable(false);
        gameFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        gameFrame.setUndecorated(true);
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setLayout(null);
        gameFrame.setCursor(invisibleCursor);
        
        GameManager gameManager = new GameManager();
        gameBuild = gameManager.loadLevelData(level);
        
        gameBuildCopy = gameBuild;
        
        for (int i = 0; i < gameBuild.length(); i++) {
            if (gameBuild.charAt(i) == 'c') {
                minCoins++;
            }
            if (gameBuild.charAt(i) == 'w') {
            	woodenBoxAmount ++;
            }
        }
        
    	blockBelow = new char[woodenBoxAmount];
    	
        boxX = new int[woodenBoxAmount];
        boxY = new int[woodenBoxAmount];

        updateBoxPositions();
        getSpikePositions();

        if (errorLoadingGame) {
            System.exit(0);
        } else {
            findPlayerStartPosition();

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int width = (int) screenSize.getWidth();
            int height = (int) screenSize.getHeight();

            xGameOffset = (playerX * cellSize) - (width / 2);
            yGameOffset = (playerY * cellSize) - (height / 2);

            gamePanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    drawLabyrinth(g);
                }
            };
            
            Border raisedbevel = BorderFactory.createRaisedBevelBorder();
            
            infoPanel = new JPanel();
            infoPanel.setBackground(Color.LIGHT_GRAY);
            infoPanel.setBounds(width - 360, 10, 340, 80);
            infoPanel.setLayout(new BorderLayout());
            infoPanel.setBorder(raisedbevel);
            
            infoLabel = new JLabel();
            infoLabel.setForeground(Color.black);
            infoLabel.setFont(new Font("Arial", Font.BOLD, 30));
            infoLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            infoPanel.add(infoLabel, BorderLayout.WEST);
            gameFrame.add(infoPanel);
            
            gamePanel.setBounds(-xGameOffset, -yGameOffset, 25000, 25000);
            gameFrame.add(gamePanel);

            updateInfoLabel(); // Erste Aktualisierung des Labels
            
            startGame();
        }
    }
    
	private void getSpikePositions() {
		
	    int spikeCounter = 0;

	    if (gameBuild == null || gameBuild.isEmpty()) {
	        return;
	    }

	    String[] lines = gameBuild.split("\\*");
	    
	    int maxSpikes = 0;
	    for (String line : lines) {
	        for (char c : line.toCharArray()) {
	            if (c == 's') {
	                maxSpikes++;
	            }
	        }
	    }
	    
	    spikePositions = new Point[maxSpikes];

	    for (int row = 0; row < lines.length; row++) {
	        for (int col = 0; col < lines[row].length(); col++) {
	            if (lines[row].charAt(col) == 's') {
	                spikePositions[spikeCounter] = new Point(col, row); // Speichere die Position der Spikes
	                spikeCounter++;
	            }
	        }
	    }
	}

	private void drawLabyrinth(Graphics g) {
    	
        if (gameBuild == null || gameBuild.isEmpty()) {
            return;
        }
        
        String[] lines = gameBuild.split("\\*");
        
        teleporter1 = null;
        teleporter2 = null;
        
        int mazeHeight = lines.length * cellSize;
        int mazeWidth = lines[0].length() * cellSize;
        
        for(int i = 0; i < lines.length; i ++) {
        	
        	if(lines[i].length() * cellSize > mazeWidth) {
        		mazeWidth = lines[i].length() * cellSize;
        	}
        	
        }
        
    	blockBuilder.drawBackground(g, cellSize, mazeWidth, mazeHeight);
        
        int boxCounter = 0;
        
        for (int row = 0; row < lines.length; row++) {
            for (int col = 0; col < lines[row].length(); col++) {
                char cell = lines[row].charAt(col);
                int x = col * cellSize;
                int y = row * cellSize;
                
                int lTV = cellSize / 20;
                
                ((Graphics2D) g).setStroke(new BasicStroke(lTV));
            	
                switch (cell) {
                
	                case '#': // Wandblock
	                    blockBuilder.drawWall(g, x, y, cellSize);
	                    break;
	
	                case 'o': // Exitblock
	                    blockBuilder.drawExit(g, x, y, cellSize);
	                    break;
	
	                case 'w': { // Wooden Box
	                    char currentUnderground = gameBuildCopy.split("\\*")[boxY[boxCounter]].charAt(boxX[boxCounter]);
	                    
	                    boolean isActivated1 = isOnVerticalPressurePlate(playerX, playerY);
	                    boolean isActivated2 = isOnPressurePlate(playerX, playerY);
	                    boolean isActivated3 = isOnHorizontalPressurePlate(playerX, playerY);
	
	                    boolean result = isActivated1 || isActivated2 || isActivated3;
	                    
	                    blockBuilder.drawWoodbox(g, x, y, cellSize, currentUnderground, lTV, result);
	                    
	                    boxCounter++;
	                    break;
	                }
	
	                case '1': // Schlüsselblock
	                    blockBuilder.drawKey(g, x, y, cellSize);
	                    break;
	
	                case '2': // Schlossblock
	                    blockBuilder.drawLock(g, x, y, cellSize, lTV);
	                    break;
	
	                case '0': // Fake Wall
	                    blockBuilder.drawFakeWall(g, x, y, cellSize);
	                    break;
	
	                case 'c': // Coin
	                    blockBuilder.drawCoin(g, x, y, cellSize);
	                    break;
	
	                case '!': // Trap
	                    blockBuilder.drawTrap(g, x, y, cellSize, lTV);
	                    break;
	
	                case ' ': case '+': // Ground Block
	                    blockBuilder.drawGround(g, x, y, cellSize);
	                    break;
	
	                case 't': // Beide Wege Teleport
	                    blockBuilder.drawTeleporter(g, x, y, cellSize);
	                    if (teleporter1 == null) {
	                        teleporter1 = new Point(col, row);
	                    } else {
	                        teleporter2 = new Point(col, row);
	                    }
	                    break;
	
	                case 'e': // Einweg Teleporter
	                    blockBuilder.drawOneWayTeleporterEntry(g, x, y, cellSize);
	                    break;
	
	                case 'l': // Einweg Teleportziel
	                    blockBuilder.drawOneWayTeleporterExit(g, x, y, cellSize);
	                    oneWayExit = new Point(col, row);
	                    break;
	
	                case '<': // Brücke Ende Links
	                    blockBuilder.drawBridgeEndLeftHorizontal(g, x, y, cellSize);
	                    break;
	
	                case '=': // Brücke Connection
	                    blockBuilder.drawBridgeConnectionHorizontal(g, x, y, cellSize);
	                    break;
	
	                case '>': // Brücke Ende Rechts
	                    blockBuilder.drawBridgeEndRightHorizontal(g, x, y, cellSize);
	                    break;
	
	                case 'H': // Brücke Vertical
	                    blockBuilder.drawBridgeVertical(g, x, y, cellSize);
	                    break;
	
	                case 'i': // Ice Block
	                    blockBuilder.drawIce(g, x, y, cellSize);
	                    break;
	
	                case 'd': // Druckplatte
	                    blockBuilder.drawPressurePlate(g, x, y, cellSize, isOnPressurePlate(playerX, playerY));
	                    break;
	
	                case 'q': // Vertical Aktivierende Druckplatte
	                    blockBuilder.drawVerticalPressurePlate(g, x, y, cellSize, isOnVerticalPressurePlate(playerX, playerY));
	                    break;
	
	                case '_': // Horizontal Aktivierende Druckplatte
	                    blockBuilder.drawHorizontalPressurePlate(g, x, y, cellSize, isOnHorizontalPressurePlate(playerX, playerY));
	                    break;
	
	                case 'x': // Box zerstörende Druckplatte
	                    blockBuilder.drawDestroyPressurePlate(g, x, y, cellSize, isOnDestroyPressurePlate(playerX, playerY));
	                    break;
	
	                case '|': { // Fence, durch Druckplatte geöffnet (vertikal)
	                    boolean isActivated1 = isOnVerticalPressurePlate(playerX, playerY);
	                    boolean isActivated2 = isOnPressurePlate(playerX, playerY);
	                    boolean result = isActivated1 || isActivated2;
	                    
	                    blockBuilder.drawFenceVertical(g, x, y, cellSize, result);
	                    break;
	                }
	
	                case '-': { // Fence, durch Druckplatte geöffnet (horizontal)
	                    boolean isActivated1 = isOnHorizontalPressurePlate(playerX, playerY);
	                    boolean isActivated2 = isOnPressurePlate(playerX, playerY);
	                    boolean result = isActivated1 || isActivated2;
	                    
	                    blockBuilder.drawFenceHorizontal(g, x, y, cellSize, result);
	                    break;
	                }
	
	                case 'b': // Barriere
	                    if (isPlayerNear(row, col)) {
	                        blockBuilder.drawBarrier(g, x, y, cellSize);
	                    } else {
	                        blockBuilder.drawGround(g, x, y, cellSize);
	                    }
	                    break;
	
	                case '[': // Corner Left Down
	                    blockBuilder.drawCornerLeftDown(g, x, y, cellSize);
	                    break;
	
	                case ']': // Corner Right Down
	                    blockBuilder.drawCornerRightDown(g, x, y, cellSize);
	                    break;
	
	                case '{': // Corner Left Up
	                    blockBuilder.drawCornerLeftUp(g, x, y, cellSize);
	                    break;
	
	                case '}': // Corner Right Up
	                    blockBuilder.drawCornerRightUp(g, x, y, cellSize);
	                    break;
	
	                case 'D': // Ground to Path Down
	                    blockBuilder.drawGroundToPathDown(g, x, y, cellSize);
	                    break;
	
	                case 'R': // Ground to Path Right
	                    blockBuilder.drawGroundToPathRight(g, x, y, cellSize);
	                    break;
	
	                case 'U': // Ground to Path Up
	                    blockBuilder.drawGroundToPathUp(g, x, y, cellSize);
	                    break;
	
	                case 'L': // Ground to Path Left
	                    blockBuilder.drawGroundToPathLeft(g, x, y, cellSize);
	                    break;
	
	                case 'T': // Path T-Corner Down
	                    blockBuilder.drawPathTCornerDown(g, x, y, cellSize);
	                    break;
	
	                case 'Y': // Path T-Corner Right
	                    blockBuilder.drawPathTCornerRight(g, x, y, cellSize);
	                    break;
	
	                case 'F': // Path T-Corner Left
	                    blockBuilder.drawPathTCornerLeft(g, x, y, cellSize);
	                    break;
	
	                case 'P': // Path T-Corner Up
	                    blockBuilder.drawPathTCornerUp(g, x, y, cellSize);
	                    break;
	
	                case 'X': // Path Cross
	                    blockBuilder.drawPathCross(g, x, y, cellSize);
	                    break;
	
	                case 'h': // Horizontal Path
	                    blockBuilder.drawPathHorizontal(g, x, y, cellSize);
	                    break;
	
	                case 'I': // Vertical Path
	                    blockBuilder.drawPathVertical(g, x, y, cellSize);
	                    break;
	
	                case 'W': // Water Block
	                    blockBuilder.drawWaterBlock(g, x, y, cellSize);
	                    break;
	                    
	                case 's': 
	                	
	                	blockBuilder.drawSpike(g, x, y, cellSize, spikeType);
	                	
	                	break;
	                    
	                case '.': //Void
	                	
	                	break;
	                    
	                default:
	                	
	                	System.err.println("Unexpected Block: " + cell);
	                	
	                    break;
            }
                
            }
        }
        
        blockBuilder.drawPlayer(g, playerX, playerY, cellSize, lastMoveDirection);
        infoPanel.repaint();

    }

    
    private boolean isOnVerticalPressurePlate(int x, int y) {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return false;
        }

        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return false;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
        
        if (cell == 'q') {
            return true;
        }
        
        for (int i = 0; i < woodenBoxAmount; i++) {
            if (blockBelow[i] == 'q') {
                return true;
            }
        }
        
        return false;
    }

    private boolean isOnHorizontalPressurePlate(int x, int y) {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return false;
        }

        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return false;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
        
        if (cell == '_') {
            return true;
        }
        
        for (int i = 0; i < woodenBoxAmount; i++) {
            if (blockBelow[i] == '_') {
                return true;
            }
        }
        
        return false;
    }

	private boolean isPlayerNear(int blockRow, int blockCol) {
        return (playerX == blockCol && playerY == blockRow - 1)
                || (playerX == blockCol && playerY == blockRow + 1)
                || (playerX == blockCol - 1 && playerY == blockRow)
                || (playerX == blockCol + 1 && playerY == blockRow);
    }
    
    public void updateBoxPositions() {
    	
        String[] lines = gameBuild.split("\\*");
        
        int boxCounter = 0;
        
        for (int row = 0; row < lines.length; row++) {
            for (int col = 0; col < lines[row].length(); col++) {
                char cell = lines[row].charAt(col);
                
                if(cell == 'w') {
                	blockBelow[boxCounter] = gameBuildCopy.split("\\*")[row].charAt(col);
                	boxX[boxCounter] = col;
                	boxY[boxCounter] = row;
                	boxCounter++;
                }
                
            }
        }
    	
    }

    private void handleKeyPress(KeyEvent e) {
        int keyCode = e.getKeyCode();
		
        if(keyCode == KeyEvent.VK_ESCAPE) {
        	
        	showMenu();
        	
        }
        
    	if(!blockMoveInput) {
    		
	        int nextPlayerX = playerX;
	        int nextPlayerY = playerY;
	        
	        int boxNextX = -1;
	        int boxNextY = -1;
	        
	        char moveDirection;
	        
	        switch (keyCode) {
	            case KeyEvent.VK_DOWN:
	                nextPlayerY++;
	                moveDirection = 'd';
	                lastMoveDirection = 'f';
	                break;
	            case KeyEvent.VK_UP:
	                nextPlayerY--;
	                moveDirection = 'u';
	                lastMoveDirection = 'b';
	                break;
	            case KeyEvent.VK_RIGHT:
	                nextPlayerX++;
	                moveDirection = 'r';
	                lastMoveDirection = 'r';
	                break;
	            case KeyEvent.VK_LEFT:
	                nextPlayerX--;
	                moveDirection = 'l';
	                lastMoveDirection = 'l';
	                break;
	            default:
	            	
	            	return;
	        }

	        // Check for Ice sliding
	        if(isIce(nextPlayerX, nextPlayerY)) {
	        	doIceSlide(nextPlayerX, nextPlayerY, moveDirection);
	        } else {
	            char nextCell = getCell(nextPlayerX, nextPlayerY);

	            if (nextCell == 'w') {
	                switch (moveDirection) {
	                    case 'd':
	                        boxNextY = nextPlayerY + 1;
	                        boxNextX = nextPlayerX;
	                        break;
	                    case 'u':
	                        boxNextY = nextPlayerY - 1;
	                        boxNextX = nextPlayerX;
	                        break;
	                    case 'r':
	                        boxNextX = nextPlayerX + 1;
	                        boxNextY = nextPlayerY;
	                        break;
	                    case 'l':
	                        boxNextX = nextPlayerX - 1;
	                        boxNextY = nextPlayerY;
	                        break;
	                }

	                if (canMoveBox(boxNextX, boxNextY)) {
	                    moveBox(nextPlayerX, nextPlayerY, boxNextX, boxNextY);
	                    movePlayer(nextPlayerX, nextPlayerY);
	                } else {
	                    return;
	                }
	            } else if (!isCollision(nextPlayerX, nextPlayerY)) {
	            	if(!tpMove) {
	            		movePlayer(nextPlayerX, nextPlayerY);
	            	}
	            }
	        }

	        tpMove = false;
    	}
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
        
        JButton restartButton = new JButton("Restart");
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
                Game game = new Game();
                game.buildGame(currentLevel);
            	menuDialog.dispose();
                gameFrame.dispose();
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
    
    private boolean canMoveBox(int x, int y) {
        if (isOutOfBounds(x, y)) {
            return false;
        }

        char cell = getCell(x, y);
        
        if(cell == '|') {
        	
        	boolean isActivated1 = isOnVerticalPressurePlate(playerX, playerY);
        	boolean isActivated2 = isOnPressurePlate(playerX, playerY);
        	
        	boolean result = false;
        	
        	if(isActivated1 == true || isActivated2 == true) {
        		result = true;
        	}
        	
        	if(result) {
        		return true;
        	} else {
        		return false;
        	}
        }
        
        if(cell == '-') {
        	
        	boolean isActivated1 = isOnHorizontalPressurePlate(playerX, playerY);
        	boolean isActivated2 = isOnPressurePlate(playerX, playerY);
        	
        	boolean result = false;
        	
        	if(isActivated1 == true || isActivated2 == true) {
        		result = true;
        	}
        	
        	if(result) {
        		return true;
        	} else {
        		return false;
        	}
        }
        
        return 	cell == ' ' || cell == '+' || cell == 'v' || cell == 'l' || 
        		cell == 'D' || cell == 'L' || cell == 'R' || cell == 'U' || 
        		cell == 'h' || cell == 'X' || cell == 'T' || cell == 'F' || 
        		cell == 'Y' || cell == 'P' || cell == 'I' || cell == 'd' || 
        		cell == '[' || cell == ']' || cell == '{' || cell == '}' ||  
        		cell == '0' || cell == 'q' || cell == '_';
    }

    private void moveBox(int oldX, int oldY, int newX, int newY) {
        originalBlocks.put(new Point(newX, newY), getCell(newX, newY));
        
        if (originalBlocks.containsKey(new Point(oldX, oldY))) {
            setCell(oldX, oldY, originalBlocks.get(new Point(oldX, oldY)));
            originalBlocks.remove(new Point(oldX, oldY));
        } else {
            setCell(oldX, oldY, ' ');
        }

        setCell(newX, newY, 'w');
        
        updateBoxPositions();
        
        gamePanel.repaint();
    }
    
    private void movePlayer(int x, int y) {
        playerX = x;
        playerY = y;
        updateCameraPosition(); //TODO Erst, wenn spieler fast bildschirm verlässt, kamera updaten
        gamePanel.repaint();
    }

    private char getCell(int x, int y) {
        if (isOutOfBounds(x, y)) {
            return '#'; // Treat out of bounds as wall
        }
        return gameBuild.split("\\*")[y].charAt(x);
    }

    private void setCell(int x, int y, char value) {
        String[] lines = gameBuild.split("\\*");
        StringBuilder sb = new StringBuilder(lines[y]);
        sb.setCharAt(x, value);
        lines[y] = sb.toString();
        gameBuild = String.join("*", lines);
    }

    private boolean isOutOfBounds(int x, int y) {
        String[] lines = gameBuild.split("\\*");
        return y < 0 || y >= lines.length || x < 0 || x >= lines[y].length();
    }
	
	public void doIceSlide(int startX, int startY, char direction) {
	    int[] currentX = { startX };
	    int[] currentY = { startY };

	    iceSlideTimer = new Timer(75, e -> {
	        if (isIce(currentX[0], currentY[0])) {
	            switch (direction) {
	                case 'u':
	                    currentY[0]--;
	                    break;
	                case 'd':
	                    currentY[0]++;
	                    break;
	                case 'l':
	                    currentX[0]--;
	                    break;
	                case 'r':
	                    currentX[0]++;
	                    break;
	            }
	            
	            if (!isCollision(currentX[0], currentY[0])) {
	            	if(!tpMove) {
		                playerX = currentX[0];
		                playerY = currentY[0];
		                updateCameraPosition();
		                gamePanel.repaint();
	            	}
	    	        tpMove = false;
	            } else {
	                iceSlideTimer.stop();
	                blockMoveInput = false;
	            }
	        } else {
	            iceSlideTimer.stop();
	            blockMoveInput = false;
	        }
	    });
	    blockMoveInput = true;
	    iceSlideTimer.start();
	}
	
	public boolean isIce(int x, int y) {
		
		if (gameBuild == null || gameBuild.isEmpty()) {
            return true;
        }

        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return true;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
		
        if(cell == 'i') {
        	return true;
        }
        
        return false;
	}
	
	public boolean isOnPressurePlate(int x, int y) {
		
        if (gameBuild == null || gameBuild.isEmpty()) {
            return true;
        }

        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return true;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
		
        if (cell == 'd') {
        	return true;
        }
        
        for(int i = 0; i < woodenBoxAmount; i ++) {
    		
            if (blockBelow[i] == 'd') {
            	return true;
            }
        	
        }
        
        return false;
        
	}
	
	public boolean isOnDestroyPressurePlate(int x, int y) {
		
        if (gameBuild == null || gameBuild.isEmpty()) {
            return true;
        }

        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return true;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
		
        if (cell == 'x') {
        	return true;
        }
        
        return false;
        
	}

    private boolean isCollision(int x, int y) {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return true;
        }
        
        if (y < 0 || y >= gameBuild.split("\\*").length || x < 0 || x >= gameBuild.split("\\*")[y].length()) {
            return true;
        }

        char cell = gameBuild.split("\\*")[y].charAt(x);
        
        if(cell == 'q' || cell == '_' || cell == 'd') {
            player.playSound("pressurePlate.wav");
        }
        
        if (cell == 'o') {
        	if(coins < minCoins) {
        		return true;
        	} else {

                player.playSound("levelFinished.wav");
                
		        playerX = x;
		        playerY = y;
		
		        updateCameraPosition();
		        gamePanel.repaint();
		        
		        if(officalGame) {
			        FileManager fileManager = new FileManager();
			        int curLevelVal = Integer.valueOf(currentLevel) + 1;
			        if(fileManager.lastLevel() < curLevelVal) {
				        fileManager.saveData(String.valueOf(curLevelVal));
			        }
			        
			        Game game = new Game();
	                game.buildGame(String.valueOf(Integer.valueOf(currentLevel)+1));
		        } else {
		        	
		        	LevelEditor lvlEditor = new LevelEditor();
		        	lvlEditor.buildGame(currentLevel);
		        }

                gameFrame.dispose();
        	}
        }
        
        if (cell == '.') {
        	return true;
        }
        
        if (cell == 'c') {
            player.playSound("coin.wav");
            removeBlock(x, y, " ");
            coins++;
            updateInfoLabel(); // Update Label
        }

        if (cell == '1') {
            player.playSound("keyPickUp.wav");
            removeBlock(x, y, " ");
            keyAmount ++;
            updateInfoLabel(); // Update Label
        }

        if (cell == '2') {
            if (keyAmount > 0) {
                player.playSound("doorUnlocked.wav");
                removeBlock(x, y, " ");
                keyAmount --;
                updateInfoLabel(); // Update Label
                return false;
            } else {
                return true;
            }
        }

        if (cell == '!') {
            player.playSound("damageTaken.wav");
            Game game = new Game();
            game.buildGame(currentLevel);
            gameFrame.dispose();
        }
        
        if (cell == 't') {
            player.playSound("teleport.wav");
        	tpMove = true;
        	teleportPlayer(x, y);
            return false;
        }
        
        if (cell == 'e') {
            player.playSound("teleport.wav");
            tpMove = true;
            teleportPlayer(x, y);
            return false;
        }
        
        if(cell == 'b') {
        	return true;
        }
        
        if(cell == 'x') {
        		
        	boolean boxRemoved = false;
        	
        	for(int i = 0; i < woodenBoxAmount; i ++) {
        			
        		if(blockBelow[i] == 'd' || blockBelow[i] == 'q' ||blockBelow[i] == '_') {
        		
        		removeBlock(boxX[i], boxY[i], String.valueOf(blockBelow[i]));
        		
            	boxX[i] = 0;
            	boxY[i] = 0;
            	blockBelow[i] = 0;
            	boxRemoved = true;
            	
        		}
        	}
        	
        	if(boxRemoved) {
                player.playSound("woodenBoxBreak.wav");
        	}
        	
    		gameBuildCopy = gameBuild;
    		
    		updateBoxPositions();
    		
            return false;
        	
        }
        
        if(cell == '-') {
        	
        	boolean isActivated1 = isOnHorizontalPressurePlate(playerX, playerY);
        	boolean isActivated2 = isOnPressurePlate(playerX, playerY);
        	
        	boolean result = false;
        	
        	if(isActivated1 == true || isActivated2 == true) {
        		result = true;
        	}
        	
        	if(result) {
        		return false;
        	} else {
        		return true;
        	}
        	
        }
        
        if(cell == '|') {
        	
        	boolean isActivated1 = isOnVerticalPressurePlate(playerX, playerY);
        	boolean isActivated2 = isOnPressurePlate(playerX, playerY);
        	
        	boolean result = false;
        	
        	if(isActivated1 == true || isActivated2 == true) {
        		result = true;
        	}
        	
        	if(result) {
        		return false;
        	} else {
        		return true;
        	}
        	
        }
        
        return (cell == '#');
    }
    
    private void teleportPlayer(int x, int y) {
        	
        	char targetCell = gameBuild.split("\\*")[y].charAt(x);

            if (targetCell == 'e') {
            	
            	playerX = oneWayExit.x;
            	playerY = oneWayExit.y;
            	
            } else {
        	
	            if (x == teleporter1.x && y == teleporter1.y) {
	                playerX = teleporter2.x;
	                playerY = teleporter2.y;
	            } else if (x == teleporter2.x && y == teleporter2.y) {
	                playerX = teleporter1.x;
	                playerY = teleporter1.y;
	            }
            
            }
        	
            updateCameraPosition();
            gamePanel.repaint();
    }

    public void removeBlock(int x, int y, String newBlock) {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return;
        }

        String[] lines = gameBuild.split("\\*");

        if (y >= 0 && y < lines.length && x >= 0 && x < lines[y].length()) {
            StringBuilder sb = new StringBuilder(lines[y]);
            sb.setCharAt(x, newBlock.charAt(0));
            lines[y] = sb.toString();
            gameBuild = String.join("*", lines);
        }
    }

    private void findPlayerStartPosition() {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return;
        }

        String[] lines = gameBuild.split("\\*");

        for (int row = 0; row < lines.length; row++) {
            for (int col = 0; col < lines[row].length(); col++) {
                if (lines[row].charAt(col) == '+') {
                    playerX = col;
                    playerY = row;
                    return;
                }
            }
        }
    }
    
    private boolean containsBlock(char block) {
        if (gameBuild == null || gameBuild.isEmpty()) {
            return false;
        }

        String[] lines = gameBuild.split("\\*");

        for (int row = 0; row < lines.length; row++) {
            for (int col = 0; col < lines[row].length(); col++) {
                if (lines[row].charAt(col) == block) {
                    return true;
                }
            }
        }

        return false;
    }
    
    private void updateCameraPosition() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();

        // Deadzone: Ein Bereich, in dem sich die Kamera nicht bewegt, zentriert auf dem Bildschirm
        int deadZoneWidth = screenWidth / 5;  // Kleinere Deadzone, damit sich die Kamera schneller bewegt
        int deadZoneHeight = screenHeight / 5;

        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        // Spielerposition relativ zur Bildschirmmitte
        int playerScreenX = playerX * cellSize - xGameOffset;
        int playerScreenY = playerY * cellSize - yGameOffset;

        // Bewege die Kamera nur, wenn der Spieler die Deadzone verlässt
        if (playerScreenX < centerX - deadZoneWidth) {
            xGameOffset = playerX * cellSize - (centerX - deadZoneWidth);
        } else if (playerScreenX > centerX + deadZoneWidth - playerSize) {
            xGameOffset = playerX * cellSize - (centerX + deadZoneWidth - playerSize);
        }

        if (playerScreenY < centerY - deadZoneHeight) {
            yGameOffset = playerY * cellSize - (centerY - deadZoneHeight);
        } else if (playerScreenY > centerY + deadZoneHeight - playerSize) {
            yGameOffset = playerY * cellSize - (centerY + deadZoneHeight - playerSize);
        }

        // Berechnung der Größe des Labyrinths
        String[] lines = gameBuild.split("\\*");
        int mazeHeight = lines.length * cellSize;
        int mazeWidth = lines[0].length() * cellSize;
        
        for(int i = 0; i < lines.length; i ++) {
        	
        	if(lines[i].length() * cellSize > mazeWidth) {
        		mazeWidth = lines[i].length() * cellSize;
        	}
        	
        }

        // Grenzen der Kamera (damit sie nicht über die Labyrinthgrenzen hinaus geht)
        xGameOffset = Math.max(0, Math.min(xGameOffset, mazeWidth - screenWidth));
        yGameOffset = Math.max(0, Math.min(yGameOffset, mazeHeight - screenHeight));

        // Setzt die Position des Panels basierend auf dem berechneten Offset
        gamePanel.setLocation(-xGameOffset, -yGameOffset);
    }

    private void updateInfoLabel() {
        infoLabel.setText("  Coins: " + coins + " / " + minCoins + " | Keys: " + keyAmount);
    }
}