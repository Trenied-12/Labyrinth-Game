package gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import javax.swing.SwingUtilities;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import system.PlaySound;

import javax.swing.BorderFactory;

public class LevelEditor {
	
	BlockBuilder blockBuilder = new BlockBuilder(); 
	
    JFrame gameFrame;
    JPanel gamePanel;
    String gameBuild;
    String resetGameBuildCopy;
    JDialog blockSelection;

    String lastGameBuild;
    
    String[] gameBuildSaves = new String[99];
    int highestSave = 0;
    int currentBuildSave = -1;
    
    JDialog menuDialog;
    
    int xOffset = 0;
    int yOffset = 0;

    int xGameOffset = 0;
    int yGameOffset = 0;

    int cellSize = 150;
    int playerSize = (int) (cellSize / 2.5);
    
    int cameraX = 0; 
    int cameraY = 0;
    
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    
    boolean gridActive = true;
    
    char selectedAction = 0;
    static int actionButtonSize = 110;
    static int lTV = actionButtonSize / 20;
    int actionButtonDistanceX = 17;
    int actionButtonDistanceY = 17;
    private JButton lastClickedButton;
    
    JPanel blockContainer;
    int panelY = 0;
    int scrollSensitivity = 15;
    
    int lastCellX = 0;
    int lastCellY = 0;
    
    BufferedImage wallBlockImage;
    
    BufferedImage iceBlockImage;
    BufferedImage exitBlockImage;
    BufferedImage keyBlockImage;
    BufferedImage coinBlockImage;
    BufferedImage groundBlockImage;
    BufferedImage blueTPBlockImage;
    BufferedImage yellowTPBlockImage;
    BufferedImage yellowTPExitBlockImage;
    BufferedImage woodBoxBlockImage;
    BufferedImage fenceVerticalImage;
    BufferedImage fenceHorizontalImage;
    BufferedImage bridgeEndLeftHorizontal;
    BufferedImage bridgeEndRightHorizontal;
    BufferedImage bridgeConnectionHorizontal;
    BufferedImage bridgeVertical;
    BufferedImage playerFront;
    
    BufferedImage cornerLeftDown;
    BufferedImage cornerLeftUp;
    BufferedImage cornerRightDown;
    BufferedImage cornerRightUp;

    BufferedImage groundToPathDown;
    BufferedImage groundToPathRight;
    BufferedImage groundToPathUp;
    BufferedImage groundToPathLeft;

    BufferedImage pathTCornerDown;
    BufferedImage pathTCornerRight;
    BufferedImage pathTCornerLeft;
    BufferedImage pathTCornerUp;
    
    BufferedImage pathCross;
    
    BufferedImage pathHorizontal;
    BufferedImage pathVertical;

    BufferedImage waterBlock;

    BufferedImage spikeType1;
    BufferedImage spikeType2;
    BufferedImage spikeType3;
    BufferedImage spikeType4;
    
    public String blockResourcePath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\";
    public String gameBuildPath;
    
    public String currentLevel;
	
    public int lastLeftClickX = 0;
    public int lastLeftClickY = 0;
    public boolean doFillOnNextClick = false;
    JPopupMenu popupMenu;
    
    PlaySound player = new PlaySound();
    
	public void buildGame(String level) {
		
		gameBuildPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\" + level + ".txt";
		
		blockBuilder.loadBlockData();
		loadBlockData();
		
		gameFrame = new JFrame();
        gameFrame.setTitle("Labyrinth Game (Level: " + level + ")");
        gameFrame.setResizable(false);
        gameFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        gameFrame.setUndecorated(true);
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setLayout(null);
        
        GameManager gameManager = new GameManager();
        gameBuild = gameManager.loadCreateLevelData(level);
        resetGameBuildCopy = gameBuild;
        lastGameBuild = gameBuild;
        saveGameBuildSaves();
        currentLevel = level;
        
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawLabyrinth(g);
                blockPreview((Graphics2D) g, lastCellX, lastCellY);
                fillPreview((Graphics2D) g, lastCellX, lastCellY);
            }
        };
        
        gamePanel.setBounds(-xGameOffset, -yGameOffset, 25000, 25000);
        gameFrame.add(gamePanel);
        startGame();
        
        popupMenu = new JPopupMenu();

        // Add menu items to the popup menu
        JMenuItem fillItem = new JMenuItem("Fill");
        fillItem.setFont(new Font("Arial", Font.BOLD, 15));
        
        JMenuItem removeItem = new JMenuItem("Remove");
        removeItem.setFont(new Font("Arial", Font.BOLD, 15));
        
        JMenuItem cancelItem = new JMenuItem("Cancel");
        cancelItem.setFont(new Font("Arial", Font.BOLD, 15));

        popupMenu.add(fillItem);
        popupMenu.add(removeItem);
        popupMenu.add(cancelItem);
        
        fillItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	if(selectedAction != 0) {
	            	int x1 = Math.min(lastLeftClickX, lastCellX);
	                int x2 = Math.max(lastLeftClickX, lastCellX);
	                int y1 = Math.min(lastLeftClickY, lastCellY);
	                int y2 = Math.max(lastLeftClickY, lastCellY);
	
	                for (int y = y1; y <= y2; y++) {
	                    for (int x = x1; x <= x2; x++) {
	                        setCell(x, y, selectedAction);
	                    }
	                }
	                
	                if(lastGameBuild != gameBuild) {
	                	saveGameBuildSaves();
			        	saveLevel();
			        	lastGameBuild = gameBuild;
		        	}
	                gamePanel.repaint();
            	}
            }
        });
        
        removeItem.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
				
            	int x1 = Math.min(lastLeftClickX, lastCellX);
                int x2 = Math.max(lastLeftClickX, lastCellX);
                int y1 = Math.min(lastLeftClickY, lastCellY);
                int y2 = Math.max(lastLeftClickY, lastCellY);

                for (int y = y1; y <= y2; y++) {
                    for (int x = x1; x <= x2; x++) {
                        setCell(x, y, '.');
                    }
                }
                
                if(lastGameBuild != gameBuild) {
                	saveGameBuildSaves();
		        	saveLevel();
		        	lastGameBuild = gameBuild;
	        	}
                gamePanel.repaint();
				
			}
        	
        });
        
        gameFrame.setVisible(true);
        
        createBlockSelection();
        
	}
	
	public void createBlockSelection() {
        
        blockSelection = new JDialog(gameFrame, "", false);
        blockSelection.setBounds(1520, 0, 400, 1080);
        blockSelection.setLayout(null);
        blockSelection.setUndecorated(true);
        blockSelection.setBackground(Color.DARK_GRAY);
        blockSelection.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        blockSelection.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        blockContainer = new JPanel();
        blockContainer.setLayout(null);
        blockContainer.setBackground(Color.DARK_GRAY);
        blockContainer.setBounds(0, 0, 400, 5000);
        blockContainer.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        blockContainer.addMouseWheelListener(new MouseWheelListener() {

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				
				int notches = e.getWheelRotation();

				if (notches < 0) {
					
				    if (blockContainer.getY() < 0) {
				        blockContainer.setLocation(blockContainer.getX(), blockContainer.getY() + scrollSensitivity);
				    }
				} else {
				    // Scrolling down
					
					if (blockContainer.getY() > -5000) {
					
					    if (blockContainer.getY() > -(blockContainer.getHeight() - blockSelection.getHeight())) {
					        blockContainer.setLocation(blockContainer.getX(), blockContainer.getY() - scrollSensitivity);
					    }
				    
					}
				}
				
			}
        	
        });
        
        // Zeile 1: Basisblöcke (Start, Ziel, Hindernisse)
        createBlockButton(blockContainer, '+', 1, 1, playerFront, 
            "Player Spawnpoint: Starting point for the Player character.");
        createBlockButton(blockContainer, 'o', 1, 2, exitBlockImage, 
            "Exit: Goal block to reach and complete the level.");
        createBlockButton(blockContainer, 'c', 1, 3, coinBlockImage, 
            "Coin Block: Collect all coins to finish the level.");

        // Zeile 2: Terrainblöcke (Boden, Wand, Eis)
        createBlockButton(blockContainer, ' ', 2, 1, groundBlockImage, 
            "Ground Block: Basic walkable terrain for the Player.");
        createBlockButton(blockContainer, '#', 2, 2, wallBlockImage, 
            "Wall Block: Impassable solid barrier.");
        createBlockButton(blockContainer, 'i', 2, 3, iceBlockImage, 
            "Ice Block: Causes the Player to slide uncontrollably until stopped by another block.");

        // Zeile 3: Teleporter (2-Wege und 1-Wege)
        createBlockButton(blockContainer, 't', 3, 1, blueTPBlockImage, 
            "Two-way Teleporter: Moves the Player between two teleporter pads.");
        createBlockButton(blockContainer, 'e', 3, 2, yellowTPBlockImage, 
            "One-way Teleporter (entrance): Teleports the Player to another location.");
        createBlockButton(blockContainer, 'l', 3, 3, yellowTPExitBlockImage, 
            "One-way Teleporter (exit): Receives the Player teleported by an entrance.");

        // Zeile 4: Interaktive Blöcke (Kisten, Zäune)
        createBlockButton(blockContainer, 'w', 4, 1, woodBoxBlockImage, 
            "Wooden Box: Movable block that can activate Pressure Plates.");
        createBlockButton(blockContainer, '|', 4, 2, fenceVerticalImage, 
            "Vertical Fence: Opens when triggered by Pressure Plates.");
        createBlockButton(blockContainer, '-', 4, 3, fenceHorizontalImage, 
            "Horizontal Fence: Opens when triggered by Pressure Plates.");

        // Zeile 5: Brücken (Verbindungen und Enden)
        createBlockButton(blockContainer, '<', 5, 1, bridgeEndLeftHorizontal, 
            "Bridge End (Left): End piece of a horizontal bridge.");
        createBlockButton(blockContainer, '>', 5, 2, bridgeEndRightHorizontal, 
            "Bridge End (Right): End piece of a horizontal bridge.");
        createBlockButton(blockContainer, '=', 5, 3, bridgeConnectionHorizontal, 
            "Bridge Middle: Connects two bridge sections horizontally.");

        // Zeile 6: Vertikale Brücke
        createBlockButton(blockContainer, 'H', 6, 1, bridgeVertical, 
            "Vertical Bridge: Connects two bridge sections vertically.");

        // Zeile 7: Schlüssel und Schlösser
        createBlockButton(blockContainer, '1', 7, 1, keyBlockImage, 
            "Key: Collect to unlock corresponding locks.");
        createBlockButton(blockContainer, '2', 7, 2, createLockImage(), 
            "Lock: Requires a Key to open.");

        // Zeile 8: Fallen und Barrieren
        createBlockButton(blockContainer, '!', 8, 1, createTrapImage(), 
            "Trap: Fatal obstacle that instantly defeats the Player on contact.");
        createBlockButton(blockContainer, 'b', 8, 2, createBarrierImage(), 
            "Barrier: Appears when the Player approaches closely.");
        createBlockButton(blockContainer, 's', 8, 3, spikeType4, 
            "Spike: Fatal obstacle that instantly defeats the Player on contact.");
        

        // Zeile 9: Druckplatten
        createBlockButton(blockContainer, 'd', 9, 1, createPressurePlateImage(), 
            "Pressure Plate: Triggers fences when stepped on.");
        createBlockButton(blockContainer, 'q', 9, 2, createVerticalPressurePlateImage(), 
            "Vertical Pressure Plate: Activates vertical fences.");
        createBlockButton(blockContainer, '_', 9, 3, createHorizontalPressurePlateImage(), 
            "Horizontal Pressure Plate: Activates horizontal fences.");

        // Zeile 10: Spezielle Druckplatte
        createBlockButton(blockContainer, 'x', 10, 1, createDestroyPressurePlateImage(), 
            "<html>Destroy Pressure Plate: Destroys wooden boxes, that stand on pressure Plates.<br>Invisible until activated.</html>");

        // Zeile 11: Void und Fake Blöcke
        createBlockButton(blockContainer, '.', 11, 1, createVoidImage(), 
            "Void Block: Prevents movement.");
        createBlockButton(blockContainer, 'v', 11, 2, createFakeVoidImage(), 
            "Fake Void Block: Allows stepping as if non-existent.");
        createBlockButton(blockContainer, '0', 11, 3, createFakeWallImage(), 
                "Fake Wall: Allows passage as if non-existent.");

        // Zeile 12: Ecken (links und rechts unten)
        createBlockButton(blockContainer, '[', 12, 1, cornerLeftDown, 
            "Corner Left Down: A corner piece that connects the left and bottom edges.");
        createBlockButton(blockContainer, ']', 12, 2, cornerRightDown, 
            "Corner Right Down: A corner piece that connects the right and bottom edges.");

        // Zeile 13: Ecken und Pfadübergänge (links und oben)
        createBlockButton(blockContainer, '{', 12, 3, cornerLeftUp, 
            "Corner Left Up: A corner piece that connects the left and top edges.");
        createBlockButton(blockContainer, '}', 13, 1, cornerRightUp, 
            "Corner Right Up: A corner piece that connects the right and top edges.");
        createBlockButton(blockContainer, 'D', 13, 2, groundToPathDown, 
            "Ground to Path Down: Transition block from ground to downward path.");
        createBlockButton(blockContainer, 'R', 13, 3, groundToPathRight, 
            "Ground to Path Right: Transition block from ground to rightward path.");

        // Zeile 14: Weitere Pfadübergänge
        createBlockButton(blockContainer, 'U', 14, 1, groundToPathUp, 
            "Ground to Path Up: Transition block from ground to upward path.");
        createBlockButton(blockContainer, 'L', 14, 2, groundToPathLeft, 
            "Ground to Path Left: Transition block from ground to leftward path.");

        // Zeile 15: T-Kreuzungen
        createBlockButton(blockContainer, 'T', 14, 3, pathTCornerDown, 
            "Path T-Corner Down: Path corner that leads downwards with T-shape.");
        createBlockButton(blockContainer, 'Y', 15, 1, pathTCornerRight, 
            "Path T-Corner Right: Path corner that leads rightwards with T-shape.");
        createBlockButton(blockContainer, 'F', 15, 2, pathTCornerLeft, 
            "Path T-Corner Left: Path corner that leads leftwards with T-shape.");
        createBlockButton(blockContainer, 'P', 15, 3, pathTCornerUp, 
            "Path T-Corner Up: Path corner that leads upwards with T-shape.");

        // Zeile 16: Kreuzungen und gerade Wege
        createBlockButton(blockContainer, 'X', 16, 1, pathCross, 
            "Path Cross: Intersection block that connects paths in four directions.");
        createBlockButton(blockContainer, 'h', 16, 2, pathHorizontal, 
            "Horizontal Path: Straight path that extends horizontally.");
        createBlockButton(blockContainer, 'I', 16, 3, pathVertical, 
            "Vertical Path: Straight path that extends vertically.");

        // Zeile 17: Wasser
        createBlockButton(blockContainer, 'W', 17, 1, waterBlock, 
            "Water Block: -"); // TODO

        
        blockSelection.add(blockContainer);
        
        blockSelection.setVisible(true);
		
	}
	
    private JButton createBlockButton(JPanel container, char action, int row, int cell, BufferedImage iconImage, String blockDescription) {
        row--;
        cell--;

        JButton button = new JButton();
        button.setBackground(Color.LIGHT_GRAY);
        button.setToolTipText(blockDescription);
        button.setFocusable(false);
        button.setBounds((cell+1) * actionButtonDistanceX + cell * actionButtonSize, (row * actionButtonDistanceY) + (row * actionButtonSize) + actionButtonDistanceY, actionButtonSize, actionButtonSize);
        button.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        if(iconImage != null) {
        ImageIcon icon = new ImageIcon(iconImage);
        button.setIcon(icon);
        }
        
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	
            	if(selectedAction != action) {
            		
                    if (lastClickedButton != null) {
                        lastClickedButton.setBorder(null);
                    }
                    
                    button.setBorder(BorderFactory.createLineBorder(Color.green, 5));
                    lastClickedButton = button;
                    selectedAction = action;
            	} else {
            		
            		if (lastClickedButton != null) {
                        lastClickedButton.setBorder(null);
                		lastClickedButton = null;
                    }
            		
            		selectedAction = 0;
            	}
            }
        });

        container.add(button);

        return button;
    }
    
    private BufferedImage createFakeWallImage() {
        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        g.drawImage(wallBlockImage, 0, 0, actionButtonSize, actionButtonSize, null);
        
        g.setStroke(new BasicStroke(3));
        
        g.setColor(Color.green);
        g.drawOval(actionButtonSize / 4, actionButtonSize / 4, actionButtonSize / 2, actionButtonSize / 2);
        
        g.setStroke(new BasicStroke(1));
        
        g.dispose();

        return image;
    }
    
    private static BufferedImage createFakeVoidImage() {
        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        g.setColor(Color.white);
        g.fillRect(0, 0, actionButtonSize, actionButtonSize);
        
        g.setStroke(new BasicStroke(3));
        
        g.setColor(Color.green);
        g.drawOval(actionButtonSize / 4, actionButtonSize / 4, actionButtonSize / 2, actionButtonSize / 2);
        
        g.setStroke(new BasicStroke(1));
        
        g.dispose();

        return image;
    }
    
    private static BufferedImage createVoidImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        g.setColor(Color.white);
    	g.fillRect(0, 0, actionButtonSize, actionButtonSize);

        g.dispose();

        return image;
    }
    
    private static BufferedImage createLockImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        g.setColor(Color.YELLOW);
    	g.fill3DRect(0, 0, actionButtonSize, actionButtonSize, true);

    	g.setColor(new Color(255, 215, 0)); // Gold
    	g.drawRect(0 + lTV / 2, 0 + lTV / 2, actionButtonSize - lTV, actionButtonSize - lTV);

    	g.setColor(Color.DARK_GRAY);
    	g.fillOval(actionButtonSize / 4, (int) (actionButtonSize / 8), actionButtonSize / 2, actionButtonSize / 2);
    	g.fillRoundRect((int) (actionButtonSize / 2.59), (int) (actionButtonSize / 2.75), actionButtonSize / 4, actionButtonSize / 2, 15, 15);

        g.dispose();

        return image;
    }
    
    private static BufferedImage createTrapImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	g.setColor(new Color(139, 0, 0));
    	g.fill3DRect(x, y, cellSize, cellSize, true);
    	g.setColor(Color.red);
    	g.drawLine(x + lTV, y + lTV, x + cellSize - lTV, y + cellSize - lTV);
    	g.drawLine(x + cellSize - lTV, y + lTV, x + lTV, y + cellSize - lTV);
    	g.drawRect(x + lTV / 2, y + lTV / 2, cellSize - lTV, cellSize - lTV);

        g.dispose();

        return image;
    }
    
    private static BufferedImage createDestroyPressurePlateImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	int offset = cellSize / 20;
    		
        g.setColor(Color.BLACK);
        g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    		
        g.setColor(Color.red);
        g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);

        g.dispose();

        return image;
    }
    
    private static BufferedImage createPressurePlateImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	int offset = cellSize / 20;
    		
    	g.setColor(Color.BLACK);
    	g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    	
        g.setColor(Color.gray);
        g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);

        g.dispose();

        return image;
    }
    
    private static BufferedImage createVerticalPressurePlateImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	int offset = cellSize / 20;
    		
    	g.setColor(Color.BLACK);
    	g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    	
        g.setColor(Color.gray);
        g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);

        g.setColor(Color.BLACK);
        int midX = x + cellSize / 2;
        g.drawLine(midX, y + offset * 2, midX, y + cellSize - offset * 2);
        
        g.dispose();

        return image;
    }
    
    private static BufferedImage createHorizontalPressurePlateImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	int offset = cellSize / 20;
    		
    	g.setColor(Color.BLACK);
    	g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    	
        g.setColor(Color.gray);
        g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
        
        g.setColor(Color.BLACK);
        int midY = y + cellSize / 2;
        g.drawLine(x + offset * 2, midY, x + cellSize - offset * 2, midY);
        
        g.dispose();

        return image;
    }
    
    private static BufferedImage createBarrierImage() {

        BufferedImage image = new BufferedImage(actionButtonSize, actionButtonSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int x = 0;
        int y = 0;
        int cellSize = actionButtonSize;

    	g.setColor(new Color(139, 0, 0));
    	g.fill3DRect(x, y, cellSize, cellSize, true);
        
        g.dispose();

        return image;
    }
	
	private void updateCameraPosition() {

	    xGameOffset = cameraX;
	    yGameOffset = cameraY;

	    gamePanel.setBounds(-xGameOffset, -yGameOffset, 25000, 25000);
        blockSelection.setBounds(1520, 0, 400, 1080);
	}
	
	private void drawLabyrinth(Graphics g) {
	    if (gameBuild == null || gameBuild.isEmpty()) {
	        return;
	    }
	    
	    String[] lines = gameBuild.split("\\*");
	    
	    for (int row = 0; row < lines.length; row++) {
	        for (int col = 0; col < lines[row].length(); col++) {
	            
	            char cell = lines[row].charAt(col);
	            int x = col * cellSize;
	            int y = row * cellSize;
	            
	            int lTV = cellSize / 20;
	            
	            ((Graphics2D) g).setStroke(new BasicStroke(lTV));
	            
	            // Existing block cases
	            if (cell == '#') { // Wall Block
	                blockBuilder.drawWall(g, x, y, cellSize);
	                
	            } else if (cell == 'o') { // Exit Block
	                blockBuilder.drawExit(g, x, y, cellSize);
	                
	            } else if (cell == 'w') { // Wooden Box
	                blockBuilder.drawWoodbox(g, x, y, cellSize, ' ', lTV, false);
	                
	            } else if (cell == '1') { // Key Block
	                blockBuilder.drawKey(g, x, y, cellSize);
	                
	            } else if (cell == '2') { // Lock Block
	                blockBuilder.drawLock(g, x, y, cellSize, lTV);
	                
	            } else if (cell == '0') { // Fake Wall
	                g.drawImage(wallBlockImage, x, y, cellSize, cellSize, null);
	                ((Graphics2D) g).setStroke(new BasicStroke(3));
	                g.setColor(Color.green);
	                g.drawOval(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2);
	                ((Graphics2D) g).setStroke(new BasicStroke(1));
	                
	            } else if (cell == 'c') { // Coin
	                blockBuilder.drawCoin(g, x, y, cellSize);
	                
	            } else if (cell == '!') { // Trap
	                blockBuilder.drawTrap(g, x, y, cellSize, lTV);
	                
	            } else if (cell == ' ') { // Ground Block
	                blockBuilder.drawGround(g, x, y, cellSize);
	                
	            } else if (cell == 't') { // Two-way Teleporter
	                blockBuilder.drawTeleporter(g, x, y, cellSize);
	                
	            } else if (cell == 'e') { // One-way Teleporter (entrance)
	                blockBuilder.drawOneWayTeleporterEntry(g, x, y, cellSize);
	                
	            } else if (cell == 'l') { // One-way Teleporter (exit)
	                blockBuilder.drawOneWayTeleporterExit(g, x, y, cellSize);
	                
	            } else if (cell == '<') { // Bridge End Left
	                blockBuilder.drawBridgeEndLeftHorizontal(g, x, y, cellSize);
	                
	            } else if (cell == '=') { // Bridge Connection
	                blockBuilder.drawBridgeConnectionHorizontal(g, x, y, cellSize);
	                
	            } else if (cell == '>') { // Bridge End Right
	                blockBuilder.drawBridgeEndRightHorizontal(g, x, y, cellSize);
	                
	            } else if (cell == 'H') { // Vertical Bridge
	                blockBuilder.drawBridgeVertical(g, x, y, cellSize);
	                
	            } else if (cell == 'i') { // Ice Block
	                blockBuilder.drawIce(g, x, y, cellSize);
	                
	            } else if (cell == 'd') { // Pressure Plate
	                blockBuilder.drawPressurePlate(g, x, y, cellSize, false);
	                
	            } else if (cell == 'q') { // Vertical Activating Pressure Plate
	                blockBuilder.drawVerticalPressurePlate(g, x, y, cellSize, false);
	                
	            } else if (cell == '_') { // Horizontal Activating Pressure Plate
	                blockBuilder.drawHorizontalPressurePlate(g, x, y, cellSize, false);
	                
	            } else if (cell == 'x') { // Destroy Pressure Plate
	                blockBuilder.drawDestroyPressurePlate(g, x, y, cellSize, true);
	                
	            } else if (cell == '|') { // Fence (activated by pressure plate)
	                blockBuilder.drawFenceVertical(g, x, y, cellSize, false);
	                
	            } else if (cell == '-') { // Fence (activated by pressure plate)
	                blockBuilder.drawFenceHorizontal(g, x, y, cellSize, false);
	                
	            } else if (cell == 'b') { // Barrier
	                blockBuilder.drawBarrier(g, x, y, cellSize);
	                
	            } else if (cell == '+') { // Player Spawn
	                blockBuilder.drawGround(g, x, y, cellSize);
	                blockBuilder.drawPlayer(g, x / cellSize, y / cellSize, cellSize, 'f');
	                
	            } else if (cell == 'v') { // Fake Void
	                ((Graphics2D) g).setStroke(new BasicStroke(3));
	                g.setColor(Color.green);
	                g.drawOval(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2);
	                ((Graphics2D) g).setStroke(new BasicStroke(1));
	                
	            // New block cases
	            } else if (cell == '[') { // Corner Left Down
	                blockBuilder.drawCornerLeftDown(g, x, y, cellSize);
	                
	            } else if (cell == ']') { // Corner Right Down
	                blockBuilder.drawCornerRightDown(g, x, y, cellSize);
	                
	            } else if (cell == '{') { // Corner Left Up
	                blockBuilder.drawCornerLeftUp(g, x, y, cellSize);
	                
	            } else if (cell == '}') { // Corner Right Up
	                blockBuilder.drawCornerRightUp(g, x, y, cellSize);
	                
	            } else if (cell == 'D') { // Ground to Path Down
	                blockBuilder.drawGroundToPathDown(g, x, y, cellSize);
	                
	            } else if (cell == 'R') { // Ground to Path Right
	                blockBuilder.drawGroundToPathRight(g, x, y, cellSize);
	                
	            } else if (cell == 'U') { // Ground to Path Up
	                blockBuilder.drawGroundToPathUp(g, x, y, cellSize);
	                
	            } else if (cell == 'L') { // Ground to Path Left
	                blockBuilder.drawGroundToPathLeft(g, x, y, cellSize);
	                
	            } else if (cell == 'T') { // Path T-Corner Down
	                blockBuilder.drawPathTCornerDown(g, x, y, cellSize);
	                
	            } else if (cell == 'Y') { // Path T-Corner Right
	                blockBuilder.drawPathTCornerRight(g, x, y, cellSize);
	                
	            } else if (cell == 'F') { // Path T-Corner Left
	                blockBuilder.drawPathTCornerLeft(g, x, y, cellSize);
	                
	            } else if (cell == 'P') { // Path T-Corner Up
	                blockBuilder.drawPathTCornerUp(g, x, y, cellSize);
	                
	            } else if (cell == 'X') { // Path Cross
	                blockBuilder.drawPathCross(g, x, y, cellSize);
	                
	            } else if (cell == 'h') { // Horizontal Path
	                blockBuilder.drawPathHorizontal(g, x, y, cellSize);
	                
	            } else if (cell == 'I') { // Vertical Path
	                blockBuilder.drawPathVertical(g, x, y, cellSize);
	                
	            } else if (cell == 'W') { // Water Block
	                blockBuilder.drawWaterBlock(g, x, y, cellSize);
	                
	            } else if (cell == 's') {
	            	blockBuilder.drawSpike(g, x, y, cellSize, 4);
	            }
	        }
	    }
	}
	
    private void setCell(int x, int y, char value) {
        String[] lines = gameBuild.split("\\*");
        
        if (y >= lines.length) {
            int numLinesToAdd = y - lines.length + 1;
            for (int i = 0; i < numLinesToAdd; i++) {
                lines = addEmptyLine(lines);
            }
            gameBuild = String.join("*", lines);
        }
        
        StringBuilder sb = new StringBuilder(lines[y]);
        
        while (x >= sb.length()) {
            sb.append('.');
        }

        sb.setCharAt(x, value);
        lines[y] = sb.toString();
        gameBuild = String.join("*", lines);
    }

    private String[] addEmptyLine(String[] lines) {
        String[] newLines = Arrays.copyOf(lines, lines.length + 1);
        newLines[newLines.length - 1] = "";
        return newLines;
    }
    
	public void fillPreview(Graphics2D g, int x, int y) {

    	int x1 = lastLeftClickX;
    	int x2 = x;
    	int y1 = lastLeftClickY;
    	int y2 = y;
		
        if(doFillOnNextClick) {
        	
        	if(x2 >= x1) {
            	x2++;
        	} else {
        		x1 ++;
        	}
        	
        	if(y2 >= y1) {
        		y2++;
        	} else {
        		y1 ++;
        	}
        	
        	x1 = x1 * cellSize;
        	x2 = x2 * cellSize;
        	y1 = y1 * cellSize;
        	y2 = y2 * cellSize;
        	
        	g.setColor(Color.green);
        	
        	g.drawLine(x1, y1, x2, y1);
        	g.drawLine(x2, y1, x2, y2);
        	g.drawLine(x2, y2, x1, y2);
        	g.drawLine(x1, y2, x1, y1);
        	
        }
		
	}
    
	public boolean fieldSaved = false;
	
    public void startGame() {
        gamePanel.setFocusable(true);
        
        gamePanel.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				if (SwingUtilities.isRightMouseButton(e)) {
			    	
			    	if(doFillOnNextClick) {
			    		doFillOnNextClick = false;
			    		if(lastLeftClickX == lastCellX && lastLeftClickY == lastCellY) {
					    	lastLeftClickX = lastCellX;
					    	lastLeftClickY = lastCellY;
			    		} else {
			    			popupMenu.show(e.getComponent(), e.getX(), e.getY());
			    		}
			    	} else {
			    		doFillOnNextClick = true;
				    	lastLeftClickX = lastCellX;
				    	lastLeftClickY = lastCellY;
			    	}
			    	
			    }
                
			}

			@Override
			public void mousePressed(MouseEvent e) {
				
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				
				if (SwingUtilities.isLeftMouseButton(e)) {
			        if(selectedAction != 0) {
			        	setCell(lastCellX, lastCellY, selectedAction);
			        	gamePanel.repaint();
			        	if(lastGameBuild != gameBuild) {
			        		System.out.println("saved in mouseReleased");
			        		saveGameBuildSaves();
				        	saveLevel();
				        	lastGameBuild = gameBuild;
			        	}
			        }
			    }
				
				if(SwingUtilities.isRightMouseButton(e)) {
			    	gamePanel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
				}
				
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				
				
			}
        	
        	
        	
        });
        
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        gamePanel.addMouseWheelListener(new MouseWheelListener() {

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				
				//TODO
				
				int notches = e.getWheelRotation();
			    if (notches > 0) {
			    	
			    	if(cellSize > 2) {
			    		cellSize = cellSize - 2;
			    		
			    		cameraX -= lastCellX * 2 + 1;
			    		cameraY -= lastCellY * 2 + 1;
			    		
			    		if (cameraX < 0) cameraX = 0;
			    		if (cameraY < 0) cameraY = 0;
			    		
			    		updateCameraPosition();
			    		
			    	}
			    	
			    } else {
			    	cellSize = cellSize + 2;

		    		cameraX += lastCellX * 2 + 1;
		    		cameraY += lastCellY * 2 + 1;
		    		
		    		if (cameraX < 0) cameraX = 0;
		    		if (cameraY < 0) cameraY = 0;
		    		
		    		updateCameraPosition();
			    }
			    
    	        gamePanel.repaint();
			}
        	
        });
        
        gamePanel.addMouseMotionListener(new MouseMotionListener() {

        	@Override
        	public void mouseDragged(MouseEvent e) {
        		
        		if (SwingUtilities.isLeftMouseButton(e)) {
        			
        			if(selectedAction != 0) {
			            setCell(lastCellX, lastCellY, selectedAction);
			            System.out.println("Saved in mouseDragged");
			            gamePanel.repaint();
			        }
        	        
        	    } else if(SwingUtilities.isRightMouseButton(e)) {

			    	gamePanel.setCursor(new Cursor(Cursor.MOVE_CURSOR));
			    	
	        	    int currentMouseX = e.getXOnScreen();
	        	    int currentMouseY = e.getYOnScreen();
	
	        	    if (lastMouseX != -1 && lastMouseY != -1) {
	        	        int deltaX = currentMouseX - lastMouseX;
	        	        int deltaY = currentMouseY - lastMouseY;
	        	        
	        	        cameraX -= deltaX;
	        	        cameraY -= deltaY;
	        	        
	        	        if (cameraX < 0) cameraX = 0;
	        	        if (cameraY < 0) cameraY = 0;
	        	        
	        	        updateCameraPosition();
	        	        gamePanel.repaint();
	        	    }
	        	    
	        	    lastMouseX = currentMouseX;
	        	    lastMouseY = currentMouseY;
	        	    
	        		}
        		
        		lastMouseX = e.getXOnScreen();
	            lastMouseY = e.getYOnScreen();
				
                lastCellX = (lastMouseX + xGameOffset) / cellSize;
                lastCellY = (lastMouseY + yGameOffset) / cellSize;
        	}

			@Override
			public void mouseMoved(MouseEvent e) {
				
	            lastMouseX = e.getXOnScreen();
	            lastMouseY = e.getYOnScreen();
				
                lastCellX = (lastMouseX + xGameOffset) / cellSize;
                lastCellY = (lastMouseY + yGameOffset) / cellSize;
	            
                gamePanel.repaint();
			}
        	
        });
        
        gameFrame.setVisible(true);
    }
    
    public void loadBlockData() {
        
        String blockResourcePath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\";
    	
        try {

        	spikeType1 = ImageIO.read(new File(blockResourcePath + "spike_01.png"));
        	spikeType2 = ImageIO.read(new File(blockResourcePath + "spike_02.png"));
        	spikeType3 = ImageIO.read(new File(blockResourcePath + "spike_03.png"));
        	spikeType4 = ImageIO.read(new File(blockResourcePath + "spike_04.png"));
        	
            iceBlockImage = ImageIO.read(new File(blockResourcePath + "iceBlock.png"));
            wallBlockImage = ImageIO.read(new File(blockResourcePath + "wall.png"));
            exitBlockImage = ImageIO.read(new File(blockResourcePath + "exit.png"));
            keyBlockImage = ImageIO.read(new File(blockResourcePath + "key.png"));
            coinBlockImage = ImageIO.read(new File(blockResourcePath + "coin.png"));
            groundBlockImage = ImageIO.read(new File(blockResourcePath + "ground.png"));
            blueTPBlockImage = ImageIO.read(new File(blockResourcePath + "blueTP.png"));
            yellowTPBlockImage = ImageIO.read(new File(blockResourcePath + "yellowTP.png"));
            yellowTPExitBlockImage = ImageIO.read(new File(blockResourcePath + "yellowTPExit.png"));
            woodBoxBlockImage = ImageIO.read(new File(blockResourcePath + "woodbox.png"));
            
            fenceVerticalImage = ImageIO.read(new File(blockResourcePath + "fenceVertical.png"));
            fenceHorizontalImage = ImageIO.read(new File(blockResourcePath + "fenceHorizontal.png"));

            bridgeEndLeftHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeEndLeftHorizontal.png"));
            bridgeEndRightHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeEndRightHorizontal.png"));
            bridgeConnectionHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeConnectionHorizontal.png"));
            bridgeVertical = ImageIO.read(new File(blockResourcePath + "bridgeVertical.png"));
            
            playerFront = ImageIO.read(new File(blockResourcePath + "playerFront.png"));
            
        	cornerLeftDown = ImageIO.read(new File(blockResourcePath + "corner-left-down.png"));
        	cornerLeftUp = ImageIO.read(new File(blockResourcePath + "corner-left-up.png"));
        	cornerRightDown = ImageIO.read(new File(blockResourcePath + "corner-right-down.png"));
        	cornerRightUp = ImageIO.read(new File(blockResourcePath + "corner-right-up.png"));
        	
        	groundToPathDown = ImageIO.read(new File(blockResourcePath + "ground-to-Path-Down.png"));
        	groundToPathRight = ImageIO.read(new File(blockResourcePath + "ground-to-Path-Right.png"));
        	groundToPathUp = ImageIO.read(new File(blockResourcePath + "ground-to-Path-Up.png"));
        	groundToPathLeft = ImageIO.read(new File(blockResourcePath + "ground-to-Path-Left.png"));
        	
        	pathTCornerDown = ImageIO.read(new File(blockResourcePath + "path-T-Corner-Down.png"));
        	pathTCornerRight = ImageIO.read(new File(blockResourcePath + "path-T-Corner-Right.png"));
        	pathTCornerLeft = ImageIO.read(new File(blockResourcePath + "path-T-Corner-Left.png"));
        	pathTCornerUp = ImageIO.read(new File(blockResourcePath + "path-T-Corner-Up.png"));
        	
        	pathCross = ImageIO.read(new File(blockResourcePath + "path-Cross.png"));
        	
        	pathHorizontal = ImageIO.read(new File(blockResourcePath + "pathHorizontal.png"));
        	pathVertical = ImageIO.read(new File(blockResourcePath + "pathVertical.png"));
        	
        	waterBlock = ImageIO.read(new File(blockResourcePath + "waterBlock.png"));
            
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(0);
        }
    }
    
    public void saveGameBuildSaves() {
        if (highestSave >= gameBuildSaves.length) {
            shiftGameBuildSaves();
            highestSave--;
        }
        
        gameBuildSaves[highestSave] = gameBuild;
        highestSave++;
    }
    
    private void shiftGameBuildSaves() {
        for (int i = 1; i < gameBuildSaves.length; i++) {
            gameBuildSaves[i - 1] = gameBuildSaves[i];
        }
        
        gameBuildSaves[gameBuildSaves.length - 1] = null;
    }
    
    public void blockPreview(Graphics2D g, int x, int y) {
		
    	if(selectedAction != 0) {
    		
    		Image previewImage = null;
    		
        	switch(selectedAction) {
        	
        	case 's': 
        		previewImage = spikeType4;
        		break;
        		
        	
        	case '0':
        		previewImage = createFakeWallImage();
        		break;
        	
        	case '+':
            	
        		previewImage = playerFront;
        		
        		break;
        	
        	case 'o':
            	
        		previewImage = exitBlockImage;
        	
    			break;
    	
        	case '#':
        		
        		previewImage = wallBlockImage;
        		
    			break;
    	
        	case ' ':
            	
        		previewImage = groundBlockImage;
        	
    			break;
    	
        	case 'i':
            	
        		previewImage = iceBlockImage;
        	
    			break;
    	
        	case '1':
            	
        		previewImage = keyBlockImage;
        	
    			break;
    	
        	case 'c':
            	
        		previewImage = coinBlockImage;
        	
    			break;
    	
        	case 't':
            	
        		previewImage = blueTPBlockImage;
        	
    			break;
    	
        	case 'e':
            	
        		previewImage = yellowTPBlockImage;
        	
    			break;
    	
        	case 'l':
            	
        		previewImage = yellowTPExitBlockImage;
        	
    			break;
    	
        	case 'w':
            	
        		previewImage = woodBoxBlockImage;
        	
    			break;
    	
        	case '|':
            	
        		previewImage = fenceVerticalImage;
        	
    			break;
    	
        	case '-':
            	
        		previewImage = fenceHorizontalImage;
        	
    			break;
    	
        	case '<':
            	
        		previewImage = bridgeEndLeftHorizontal;
        	
    			break;
    	
        	case '=':
            	
        		previewImage = bridgeConnectionHorizontal;
        	
    			break;
    	
        	case '>':
            	
        		previewImage = bridgeEndRightHorizontal;
        	
    			break;
    			
        	case 'H':
            	
        		previewImage = bridgeVertical;
            	
    			break;
    			
        	case '2':
            	
        		previewImage = createLockImage();
            	
    			break;
    			
        	case '!':
            	
        		previewImage = createTrapImage();
            	
    			break;
    			
        	case 'x':
            	
        		previewImage = createDestroyPressurePlateImage();
            	
    			break;
    			
        	case 'd':
            	
        		previewImage = createPressurePlateImage();
            	
    			break;
    			
        	case 'q':
            	
        		previewImage = createVerticalPressurePlateImage();
            	
    			break;
    			
        	case '_':
            	
        		previewImage =createHorizontalPressurePlateImage();
        		
    			break;
    			
        	case 'b':
            	
        		previewImage = createBarrierImage();
        		
    			break;
    		
        	case '.':
        	
        		previewImage = createVoidImage();
        	
        		break;
        		
        	case 'v':
            	
        		previewImage = createFakeVoidImage();
        	
        		break;
        		
        	case '[':
                previewImage = cornerLeftDown;
                break;

            case ']':
                previewImage = cornerRightDown;
                break;

            case '{':
                previewImage = cornerLeftUp;
                break;

            case '}':
                previewImage = cornerRightUp;
                break;

            case 'D':
                previewImage = groundToPathDown;
                break;

            case 'R':
                previewImage = groundToPathRight;
                break;

            case 'U':
                previewImage = groundToPathUp;
                break;

            case 'L':
                previewImage = groundToPathLeft;
                break;

            case 'T':
                previewImage = pathTCornerDown;
                break;

            case 'Y':
                previewImage = pathTCornerRight;
                break;

            case 'F':
                previewImage = pathTCornerLeft;
                break;

            case 'P':
                previewImage = pathTCornerUp;
                break;

            case 'X':
                previewImage = pathCross;
                break;

            case 'h':
                previewImage = pathHorizontal;
                break;

            case 'I':
                previewImage = pathVertical;
                break;

            case 'W':
                previewImage = waterBlock;
                break;
        		
        	default:
            	
        		previewImage = null;
        		
    			break;
        	
        	}
        		
        	if(previewImage!=null) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                g.drawImage(previewImage, x * cellSize, y * cellSize, cellSize, cellSize, null);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
        	}
        }
    	
    }
    
    public void saveLevel() {
    	
    	if(gameBuild != null) {
	        try (FileWriter writer = new FileWriter(gameBuildPath)) {
	            writer.write(gameBuild);
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
    	}
    }
    
    public void loadSave(int value) {
    	
    	int previousBuildSave = currentBuildSave;
    	System.out.println("highestSave = " + highestSave + " | previousBuildSave = " + previousBuildSave + " | newBuildSave = " + (currentBuildSave+value));
    	currentBuildSave += value;
    	
    	if(highestSave + currentBuildSave > -1 && highestSave + currentBuildSave < gameBuildSaves.length) {
    		if(gameBuildSaves[highestSave + currentBuildSave] != null) {
            	gameBuild = gameBuildSaves[highestSave + currentBuildSave];
            	gamePanel.repaint();
            	saveLevel();
            	System.out.println("loading currentBuildSave[" + (highestSave + currentBuildSave) + "] or " + value);
    		} else {
        		currentBuildSave = previousBuildSave;
            	System.err.println("currentBuildSave[" + (highestSave + currentBuildSave) + "] or " + value + " == null reseting to " + currentBuildSave);
    		}
    	} else {
    		currentBuildSave = previousBuildSave;
        	System.err.println((highestSave + currentBuildSave) + " out of Range reseting to " + currentBuildSave);
    	}
    	
    }

    private void handleKeyPress(KeyEvent e) {
        int keyCode = e.getKeyCode();
        
        if (keyCode == KeyEvent.VK_ESCAPE) {
            showMenu();
        }
        
        if (keyCode == KeyEvent.VK_Z && e.isControlDown()) {
            
        	loadSave(-1);
        	
        }
        
        if (keyCode == KeyEvent.VK_Y && e.isControlDown()) {

        	loadSave(1);
        	
        }
    }
    
   public void showMenu() {
    	
        int buttonWidth = 500;
        int buttonHeight = 65;
        int buttonGridYLoc = 235;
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
        continueButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 1, buttonWidth, buttonHeight);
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
        
        JButton playLevelButton = new JButton("Play Level");
        playLevelButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 2, buttonWidth, buttonHeight);
        playLevelButton.setFont(new Font("Arial", Font.BOLD, 35));
        playLevelButton.setBackground(Color.cyan);
        playLevelButton.setForeground(Color.BLACK);
        playLevelButton.setFocusable(false);
        playLevelButton.setBorder(compBorder);
        playLevelButton.setFocusPainted(false);
        playLevelButton.addMouseListener(hoverAnimation);
        playLevelButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	menuDialog.dispose();
            	gameFrame.dispose();
            	
            	Game.officalGame = false;
            	Game game = new Game();
            	game.buildGame(currentLevel.substring(0, currentLevel.length()));
            }

        });
        menuPanel.add(playLevelButton);
        
        JButton SaveButton = new JButton("Reset Level");
        SaveButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 3, buttonWidth, buttonHeight);
        SaveButton.setFont(new Font("Arial", Font.BOLD, 35));
        SaveButton.setBackground(Color.cyan);
        SaveButton.setForeground(Color.BLACK);
        SaveButton.setFocusable(false);
        SaveButton.setBorder(compBorder);
        SaveButton.setFocusPainted(false);
        SaveButton.addMouseListener(hoverAnimation);
        SaveButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	
            	gameBuild = resetGameBuildCopy;
            	gamePanel.repaint();

            	if(lastGameBuild != gameBuild) {
                	saveGameBuildSaves();
		        	saveLevel();
		        	lastGameBuild = gameBuild;
	        	}
            	menuDialog.dispose();
            }

        });
        menuPanel.add(SaveButton);
        
        JButton settingsButton = new JButton("Options");
        settingsButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 4, buttonWidth, buttonHeight);
        settingsButton.setFont(new Font("Arial", Font.BOLD, 35));
        settingsButton.setBackground(Color.cyan);
        settingsButton.setForeground(Color.BLACK);
        settingsButton.setFocusable(false);
        settingsButton.setBorder(compBorder);
        settingsButton.setFocusPainted(false);
        settingsButton.addMouseListener(hoverAnimation);
        menuPanel.add(settingsButton);
        
        JButton mainMenuButton = new JButton("Menu");
        mainMenuButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 5, buttonWidth, buttonHeight);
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
        exitButton.setBounds((menuPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 6, buttonWidth, buttonHeight);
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
        
        settingsButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
            	
            	menuDialog.dispose();
            	
            	openOptions();
            	
            }

        });
        
        menuDialog.add(menuPanel);
        menuDialog.setVisible(true);
        
    }
   
   public void openOptions() {
       JDialog optionsDialog = new JDialog(menuDialog, "Options", true);
       optionsDialog.setSize(800, 600);
       optionsDialog.setResizable(false);
       optionsDialog.setLocationRelativeTo(menuDialog);
       optionsDialog.setLayout(null);

       JPanel optionsPanel = new JPanel();
       optionsPanel.setLayout(null);
       optionsPanel.setBackground(new Color(0, 0, 0, 100));
       optionsPanel.setBounds(0, 0, 800, 600);

       JLabel textFieldLabel = new JLabel("Level Name:");
       textFieldLabel.setFont(new Font("Arial", Font.BOLD, 20));
       textFieldLabel.setForeground(Color.WHITE);
       textFieldLabel.setBounds(50, 50, 200, 30);
       optionsPanel.add(textFieldLabel);

       JTextField textField = new JTextField();
       textField.setText(currentLevel);
       textField.setFont(new Font("Arial", Font.PLAIN, 20));
       textField.setBackground(Color.WHITE);
       textField.setForeground(Color.BLACK);
       textField.setBounds(250, 50, 400, 30);
       optionsPanel.add(textField);

       JButton saveAndCloseButton = new JButton("Save & Close");
       saveAndCloseButton.setFont(new Font("Arial", Font.BOLD, 20));
       saveAndCloseButton.setBackground(Color.CYAN);
       saveAndCloseButton.setForeground(Color.BLACK);
       saveAndCloseButton.setFocusable(false);
       saveAndCloseButton.setBounds(300, 500, 200, 50);
       saveAndCloseButton.addActionListener(e -> {
           player.playSound("buttonClick.wav");
    	   String input = textField.getText();
           String folderPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\";
           
           String oldFileName = folderPath + currentLevel + ".txt";
           String newFileName = folderPath + input + ".txt";

           File oldFile = new File(oldFileName);
           File newFile = new File(newFileName);

           oldFile.renameTo(newFile);
           
           currentLevel = input;
           gameBuildPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\" + currentLevel + ".txt";
           optionsDialog.dispose();
       });
       optionsPanel.add(saveAndCloseButton);

       optionsDialog.add(optionsPanel);
       optionsDialog.setVisible(true);
   }

}