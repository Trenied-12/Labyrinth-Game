package gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class BlockBuilder {
    
    // BufferedImages für alle Blocktypen
    private BufferedImage iceBlockImage;
    private BufferedImage wallBlockImage;
    private BufferedImage exitBlockImage;
    private BufferedImage keyBlockImage;
    private BufferedImage coinBlockImage;
    private BufferedImage groundBlockImage;
    private BufferedImage blueTPBlockImage;
    private BufferedImage yellowTPBlockImage;
    private BufferedImage yellowTPExitBlockImage;
    private BufferedImage woodBoxBlockImage;
    private BufferedImage fenceVerticalImage;
    private BufferedImage activatedFenceVerticalImage;
    private BufferedImage fenceHorizontalImage;
    private BufferedImage activatedFenceHorizontalImage;
    private BufferedImage bridgeEndLeftHorizontal;
    private BufferedImage bridgeEndRightHorizontal;
    private BufferedImage bridgeConnectionHorizontal;
    private BufferedImage bridgeVertical;
    private BufferedImage warningSign;
    private BufferedImage gameBackground;
    
    private BufferedImage cornerLeftDown;
    private BufferedImage cornerLeftUp;
    private BufferedImage cornerRightDown;
    private BufferedImage cornerRightUp;

    private BufferedImage groundToPathDown;
    private BufferedImage groundToPathRight;
    private BufferedImage groundToPathUp;
    private BufferedImage groundToPathLeft;

    private BufferedImage pathTCornerDown;
    private BufferedImage pathTCornerRight;
    private BufferedImage pathTCornerLeft;
    private BufferedImage pathTCornerUp;
    
    private BufferedImage pathCross;
    
    private BufferedImage pathHorizontal;
    private BufferedImage pathVertical;

    private BufferedImage waterBlock;

    private BufferedImage playerLeft;
    private BufferedImage playerRight;
    private BufferedImage playerFront;
    private BufferedImage playerBack;

    private BufferedImage spikeType1;
    private BufferedImage spikeType2;
    private BufferedImage spikeType3;
    private BufferedImage spikeType4;
    
    public String blockResourcePath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\";
    
    public void loadBlockData() {
        try {
        	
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

        	spikeType1 = ImageIO.read(new File(blockResourcePath + "spike_01.png"));
        	spikeType2 = ImageIO.read(new File(blockResourcePath + "spike_02.png"));
        	spikeType3 = ImageIO.read(new File(blockResourcePath + "spike_03.png"));
        	spikeType4 = ImageIO.read(new File(blockResourcePath + "spike_04.png"));
            
            fenceVerticalImage = ImageIO.read(new File(blockResourcePath + "fenceVertical.png"));
            activatedFenceVerticalImage = ImageIO.read(new File(blockResourcePath + "activatedFenceVertical.png"));
            fenceHorizontalImage = ImageIO.read(new File(blockResourcePath + "fenceHorizontal.png"));
            activatedFenceHorizontalImage = ImageIO.read(new File(blockResourcePath + "activatedFenceHorizontal.png"));

            bridgeEndLeftHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeEndLeftHorizontal.png"));
            bridgeEndRightHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeEndRightHorizontal.png"));
            bridgeConnectionHorizontal = ImageIO.read(new File(blockResourcePath + "bridgeConnectionHorizontal.png"));
            bridgeVertical = ImageIO.read(new File(blockResourcePath + "bridgeVertical.png"));
            
            warningSign = ImageIO.read(new File(blockResourcePath + "warningSign.png"));

            gameBackground = ImageIO.read(new File(blockResourcePath + "gameBackground.png"));
            
            playerLeft = ImageIO.read(new File(blockResourcePath + "playerLeft.png"));
            playerRight = ImageIO.read(new File(blockResourcePath + "playerRight.png"));
            playerFront = ImageIO.read(new File(blockResourcePath + "playerFront.png"));
            playerBack = ImageIO.read(new File(blockResourcePath + "playerBack.png"));
            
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
    
    public void drawSpike(Graphics g, int x, int y, int cellSize, int type) {
    	drawGround(g, x, y, cellSize);
    	
    	switch(type) {
    	
    	case 1: 
    		g.drawImage(spikeType1, x, y, cellSize, cellSize, null);
    		break;
    		
    	case 2: 
    		g.drawImage(spikeType2, x, y, cellSize, cellSize, null);
    		break;
    		
    	case 3: 
    		g.drawImage(spikeType3, x, y, cellSize, cellSize, null);
    		break;
    		
    	case 4: 
    		g.drawImage(spikeType4, x, y, cellSize, cellSize, null);
    		break;
    		
    	}
    	
    }
    
    public void drawCornerLeftDown(Graphics g, int x, int y, int cellSize) {
    	g.drawImage(cornerLeftDown, x, y, cellSize, cellSize, null);
    }
    
    public void drawCornerLeftUp(Graphics g, int x, int y, int cellSize) {
        g.drawImage(cornerLeftUp, x, y, cellSize, cellSize, null);
    }

    public void drawCornerRightDown(Graphics g, int x, int y, int cellSize) {
        g.drawImage(cornerRightDown, x, y, cellSize, cellSize, null);
    }

    public void drawCornerRightUp(Graphics g, int x, int y, int cellSize) {
        g.drawImage(cornerRightUp, x, y, cellSize, cellSize, null);
    }

    public void drawGroundToPathDown(Graphics g, int x, int y, int cellSize) {
        g.drawImage(groundToPathDown, x, y, cellSize, cellSize, null);
    }

    public void drawGroundToPathRight(Graphics g, int x, int y, int cellSize) {
        g.drawImage(groundToPathRight, x, y, cellSize, cellSize, null);
    }

    public void drawGroundToPathUp(Graphics g, int x, int y, int cellSize) {
        g.drawImage(groundToPathUp, x, y, cellSize, cellSize, null);
    }

    public void drawGroundToPathLeft(Graphics g, int x, int y, int cellSize) {
        g.drawImage(groundToPathLeft, x, y, cellSize, cellSize, null);
    }

    public void drawPathTCornerDown(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathTCornerDown, x, y, cellSize, cellSize, null);
    }

    public void drawPathTCornerRight(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathTCornerRight, x, y, cellSize, cellSize, null);
    }

    public void drawPathTCornerLeft(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathTCornerLeft, x, y, cellSize, cellSize, null);
    }

    public void drawPathTCornerUp(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathTCornerUp, x, y, cellSize, cellSize, null);
    }

    public void drawPathCross(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathCross, x, y, cellSize, cellSize, null);
    }

    public void drawPathHorizontal(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathHorizontal, x, y, cellSize, cellSize, null);
    }

    public void drawPathVertical(Graphics g, int x, int y, int cellSize) {
        g.drawImage(pathVertical, x, y, cellSize, cellSize, null);
    }

    public void drawWaterBlock(Graphics g, int x, int y, int cellSize) {
        g.drawImage(waterBlock, x, y, cellSize, cellSize, null);
    }

    
    public void drawBackground(Graphics g, int cellSize, int width, int height) {
    	
    	int drawAmountForWidth = width * cellSize / gameBackground.getWidth() + 1;
    	int drawAmountForHeight = width * cellSize / gameBackground.getWidth() + 1;
    	
    	
    	for(int y = 0; y < drawAmountForHeight; y ++) {
        	for(int x = 0; x < drawAmountForWidth; x ++) {
            	g.drawImage(gameBackground, x * gameBackground.getWidth(), y * gameBackground.getHeight(), gameBackground.getWidth(), gameBackground.getHeight(), null);
        	}
    	}
    	
    }
    
    public void drawPlayer(Graphics g, int x, int y, int cellSize, char moveDirection) {
    	
    	if(moveDirection == 'l') {
    		
    		g.drawImage(playerLeft, (x * cellSize), 
    				(y * cellSize), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'r') {

    		g.drawImage(playerRight, (x * cellSize), 
    				(y * cellSize), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'f') {

    		g.drawImage(playerFront, (x * cellSize), 
    				(y * cellSize), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'b') {

    		g.drawImage(playerBack, (x * cellSize), 
    				(y * cellSize), cellSize, cellSize, null);
    		
    	}
    	
    }
    
    public void drawWarningSign(Graphics g, int x, int y, int cellSize) {
    	
    	g.drawImage(warningSign, x, y, cellSize, cellSize, null);
    	
    }
    
    public void drawSmoothPlayer(Graphics g, int x, int y, int cellSize, char moveDirection) {
    	
    	if(moveDirection == 'l') {
    		
    		g.drawImage(playerLeft, (x), 
    				(y), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'r') {

    		g.drawImage(playerRight, (x), 
    				(y), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'f') {

    		g.drawImage(playerFront, (x), 
    				(y), cellSize, cellSize, null);
    		
    	} else if (moveDirection == 'b') {

    		g.drawImage(playerBack, (x), 
    				(y), cellSize, cellSize, null);
    		
    	}
    	
    }
    
    public void drawBridgeVertical(Graphics g, int x, int y, int cellSize) {
    	
    	g.drawImage(bridgeVertical, x, y, cellSize, cellSize, null);
        
    }
    
    public void drawBridgeEndLeftHorizontal(Graphics g, int x, int y, int cellSize) {
        	
    	g.drawImage(bridgeEndLeftHorizontal, x, y, cellSize, cellSize, null);
        
    }
    
    public void drawBridgeEndRightHorizontal(Graphics g, int x, int y, int cellSize) {
    	
    	g.drawImage(bridgeEndRightHorizontal, x, y, cellSize, cellSize, null);
        
    }
    
    public void drawBridgeConnectionHorizontal(Graphics g, int x, int y, int cellSize) {
    	
    	g.drawImage(bridgeConnectionHorizontal, x, y, cellSize, cellSize, null);
        
    }
    
    public void drawFenceHorizontal(Graphics g, int x, int y, int cellSize, boolean isActivated) {
    	drawGround(g, x, y, cellSize);
        	
    	if(isActivated) {
    		g.drawImage(activatedFenceHorizontalImage, x, y, cellSize, cellSize, null);
    	} else {
    		g.drawImage(fenceHorizontalImage, x, y, cellSize, cellSize, null);
    	}
        
    }
    
    public void drawFenceVertical(Graphics g, int x, int y, int cellSize, boolean isActivated) {
    	drawGround(g, x, y, cellSize);
        if (fenceVerticalImage != null && activatedFenceVerticalImage != null) {
        	
        	if(isActivated) {
                g.drawImage(activatedFenceVerticalImage, x, y, cellSize, cellSize, null);
        	} else {
                g.drawImage(fenceVerticalImage, x, y, cellSize, cellSize, null);
        	}
            
        }
        
    }
    
    public void drawWoodbox(Graphics g, int x, int y, int cellSize, char underground, int lTV, boolean isOnPressurePlate) {
    	
    	drawUnderground(g, x, y, cellSize, underground, lTV, isOnPressurePlate);
    	
        if (woodBoxBlockImage != null) {
            g.drawImage(woodBoxBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(new Color(139, 69, 19));
            g.fill3DRect(x, y, cellSize, cellSize, true);
        }
    }
    
    public void drawUnderground(Graphics g, int x, int y, int cellSize, char cell, int lTV, boolean isOnPressurePlate) {
    	
    	if (cell == 'w') { // Woodenbox
        	drawGround(g, x, y, cellSize);
        	
        } else if (cell == '0') { // Fake Wall
        	drawFakeWall(g, x, y, cellSize);
            
        } else if (cell == 'c') {
        	drawGround(g, x, y, cellSize);
        
        } else if (cell == '|') {
        	drawFenceVertical(g, x, y, cellSize, true);
        
        } else if (cell == '-') {
        	drawFenceHorizontal(g, x, y, cellSize, true);
        
        } else if (cell == '1') {
        	drawGround(g, x, y, cellSize);
        
        } else if (cell == '2') {
        	drawGround(g, x, y, cellSize);
        	
        } else if (cell == ' ' || cell == '+') { //Ground Block
        	drawGround(g, x, y, cellSize);
            
        } else if (cell == 'l') { 
        	drawTeleporter(g, x, y, cellSize);
            
        } else if (cell == 'i') { //Ice Block
        	drawIce(g, x, y, cellSize);
           
        } else if (cell == 'd') { //Druckplatte
            drawPressurePlate(g, x, y, cellSize, isOnPressurePlate);
            
        } else if (cell == 'q') { //Druckplatte
            drawVerticalPressurePlate(g, x, y, cellSize, isOnPressurePlate);
            
        } else if (cell == '_') { //Druckplatte
        	drawHorizontalPressurePlate(g, x, y, cellSize, isOnPressurePlate);
        	
        } else if (cell == '[') { // Corner Left Down
            drawCornerLeftDown(g, x, y, cellSize);
            
        } else if (cell == ']') { // Corner Right Down
            drawCornerRightDown(g, x, y, cellSize);
            
        } else if (cell == '{') { // Corner Left Up
            drawCornerLeftUp(g, x, y, cellSize);
            
        } else if (cell == '}') { // Corner Right Up
            drawCornerRightUp(g, x, y, cellSize);
            
        } else if (cell == 'D') { // Ground to Path Down
            drawGroundToPathDown(g, x, y, cellSize);
            
        } else if (cell == 'R') { // Ground to Path Right
            drawGroundToPathRight(g, x, y, cellSize);
            
        } else if (cell == 'U') { // Ground to Path Up
            drawGroundToPathUp(g, x, y, cellSize);
            
        } else if (cell == 'L') { // Ground to Path Left
            drawGroundToPathLeft(g, x, y, cellSize);
            
        } else if (cell == 'T') { // Path T-Corner Down
            drawPathTCornerDown(g, x, y, cellSize);
            
        } else if (cell == 'Y') { // Path T-Corner Right
            drawPathTCornerRight(g, x, y, cellSize);
            
        } else if (cell == 'F') { // Path T-Corner Left
            drawPathTCornerLeft(g, x, y, cellSize);
            
        } else if (cell == 'P') { // Path T-Corner Up
            drawPathTCornerUp(g, x, y, cellSize);
            
        } else if (cell == 'X') { // Path Cross
            drawPathCross(g, x, y, cellSize);
            
        } else if (cell == 'h') { // Horizontal Path
            drawPathHorizontal(g, x, y, cellSize);
            
        } else if (cell == 'I') { // Vertical Path
            drawPathVertical(g, x, y, cellSize);
            
        } else if (cell == 'W') { // Water Block
            drawWaterBlock(g, x, y, cellSize);
        }
    	
    }
    
    public void drawWall(Graphics g, int x, int y, int cellSize) {
        if (wallBlockImage != null) {
            g.drawImage(wallBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(Color.DARK_GRAY);
            g.fill3DRect(x, y, cellSize, cellSize, true);
        }
    }

    public void drawExit(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
        if (exitBlockImage != null) {
            g.drawImage(exitBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(Color.GREEN);
            g.fillOval(x, y, cellSize, cellSize);
        }
    }

    public void drawKey(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
        if (keyBlockImage != null) {
            g.drawImage(keyBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(Color.YELLOW);
            g.fillOval((int) (x + cellSize / 2.5), y + cellSize / 4, cellSize / 2, cellSize / 2);
            g.fillRoundRect(x + cellSize / 8, (int) (y + cellSize / 2.59), cellSize / 2, cellSize / 4, 15, 15);
        }
    }

    public void drawLock(Graphics g, int x, int y, int cellSize, int lTV) {
    	g.setColor(Color.YELLOW);
    	g.fill3DRect(x, y, cellSize, cellSize, true);

    	g.setColor(new Color(255, 215, 0)); // Gold
    	g.drawRect(x + lTV / 2, y + lTV / 2, cellSize - lTV, cellSize - lTV);

    	g.setColor(Color.DARK_GRAY);
    	g.fillOval(x + cellSize / 4, (int) (y + cellSize / 8), cellSize / 2, cellSize / 2);
    	g.fillRoundRect((int) (x + cellSize / 2.59), (int) (y + cellSize / 2.75), cellSize / 4, cellSize / 2, 15, 15);
    }

    public void drawFakeWall(Graphics g, int x, int y, int cellSize) {
        if (wallBlockImage != null) {
            g.drawImage(wallBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(Color.DARK_GRAY);
            g.fillRect(x, y, cellSize, cellSize);
        }
    }

    public void drawCoin(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
        if (coinBlockImage != null) {
            g.drawImage(coinBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(new Color(255, 215, 0)); // Gold
            g.fillOval(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2);
            g.setColor(Color.ORANGE);
            g.drawOval(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2);
        }
    }

    public void drawTrap(Graphics g, int x, int y, int cellSize, int lTV) {
    	g.setColor(new Color(139, 0, 0));
    	g.fill3DRect(x, y, cellSize, cellSize, true);
    	g.setColor(Color.red);
    	g.drawLine(x + lTV, y + lTV, x + cellSize - lTV, y + cellSize - lTV);
    	g.drawLine(x + cellSize - lTV, y + lTV, x + lTV, y + cellSize - lTV);
    	g.drawRect(x + lTV / 2, y + lTV / 2, cellSize - lTV, cellSize - lTV);
    }

    public void drawGround(Graphics g, int x, int y, int cellSize) {
        if (groundBlockImage != null) {
            g.drawImage(groundBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(x, y, cellSize, cellSize);
        }
    }

    public void drawTeleporter(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
    	if(blueTPBlockImage != null) {
            g.drawImage(blueTPBlockImage, x, y, cellSize, cellSize, null);
    	} else {
            g.setColor(Color.blue);
            g.fillRoundRect(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2, cellSize / 2, cellSize / 2);
    	}
    }

    public void drawOneWayTeleporterEntry(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
    	if(yellowTPBlockImage != null) {
            g.drawImage(yellowTPBlockImage, x, y, cellSize, cellSize, null);
    	} else {
        	g.setColor(new Color(0, 100, 0));
        	g.fillRoundRect(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2, cellSize / 2, cellSize / 2);
    	}
    }

    public void drawOneWayTeleporterExit(Graphics g, int x, int y, int cellSize) {
    	drawGround(g, x, y, cellSize);
    	if(yellowTPExitBlockImage != null) {
            g.drawImage(yellowTPExitBlockImage, x, y, cellSize, cellSize, null);
    	} else {
        	g.setColor(new Color(0, 100, 0));
        	g.fillRect(x + cellSize / 4, y + cellSize / 4, cellSize / 2, cellSize / 2);
    	}
    }

    public void drawIce(Graphics g, int x, int y, int cellSize) {
        if (iceBlockImage != null) {
            g.drawImage(iceBlockImage, x, y, cellSize, cellSize, null);
        } else {
            g.setColor(new Color(176, 224, 230));
            g.fillRect(x, y, cellSize, cellSize);
        }
    }
    
    public void drawDestroyPressurePlate(Graphics g, int x, int y, int cellSize, boolean isActivated) {
    	drawGround(g, x, y, cellSize);
    	int offset = cellSize / 20;
    	
    	if(isActivated) {
    		
        	g.setColor(Color.BLACK);
        	g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    		
        	g.setColor(Color.red);
        	g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    		
    	}
    	
    }
    
    public void drawPressurePlate(Graphics g, int x, int y, int cellSize, boolean isActivated) {
    	drawGround(g, x, y, cellSize);
    	int offset = cellSize / 20;
    	
    	g.setColor(Color.BLACK);
    	g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    	
    	if(isActivated) {

        	g.setColor(new Color(255, 69, 0));
        	g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    		
    	} else {
    		
        	g.setColor(Color.gray);
        	g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
    		
    	}
    	
    }
    
    public void drawVerticalPressurePlate(Graphics g, int x, int y, int cellSize, boolean isActivated) {
        drawGround(g, x, y, cellSize);
        int offset = cellSize / 20;

        g.setColor(Color.BLACK);
        g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);

        if (isActivated) {
            g.setColor(new Color(255, 69, 0));
            g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
        } else {
            g.setColor(Color.gray);
            g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
        }

        // Vertikaler Strich in der Mitte der Druckplatte
        g.setColor(Color.BLACK);
        int midX = x + cellSize / 2;
        g.drawLine(midX, y + offset * 2, midX, y + cellSize - offset * 2);
    }

    public void drawHorizontalPressurePlate(Graphics g, int x, int y, int cellSize, boolean isActivated) {
        drawGround(g, x, y, cellSize);
        int offset = cellSize / 20;

        g.setColor(Color.BLACK);
        g.drawRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);

        if (isActivated) {
            g.setColor(new Color(255, 69, 0));
            g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
        } else {
            g.setColor(Color.gray);
            g.fillRoundRect(x + offset, y + offset, cellSize - offset * 2, cellSize - offset * 2, cellSize / 4, cellSize / 4);
        }

        // Horizontaler Strich in der Mitte der Druckplatte
        g.setColor(Color.BLACK);
        int midY = y + cellSize / 2;
        g.drawLine(x + offset * 2, midY, x + cellSize - offset * 2, midY);
    }


    public void drawBarrier(Graphics g, int x, int y, int cellSize) {
    	g.setColor(new Color(139, 0, 0));
    	g.fill3DRect(x, y, cellSize, cellSize, true);
    }
}
