package gui;

import javax.swing.*;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import data.FileManager;
import system.Main;
import system.MazeGenerator;
import system.PlaySound;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.file.*;

import javax.imageio.ImageIO;

public class MainMenu {
	
    public static int buttonWidth = 500; 
    public static int buttonHeight = 65;
    
    public static int buttonGridYLoc = 125;
    public static int buttonYDistance = 75;
	
    public int playerX = 150;
    public int playerY = buttonGridYLoc + 3;
    
    JFrame frame;
    JScrollPane scrollPane;
    PlaySound player = new PlaySound();
    
    public void MenuFrame() {
    	
        frame = new JFrame();
        if(!Main.developingGame) {
        	frame.setTitle("Labyrinth Game (Version: " + Main.version + ") ");
        } else {
        	frame.setTitle("Labyrinth Game (Version: " + Main.version + " - Developer Version)");
        }
        frame.setSize(800, 635);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        
        showMenu();
        
        frame.setVisible(true);
    }
    
    public void showMenu() {
    	
        playerX = 150;
        playerY = buttonGridYLoc + 3;
    	
    	ImagePanel panel = new ImagePanel("C:\\ProgramData\\LabyrinthGame\\BlockData\\ground.png", "C:\\ProgramData\\LabyrinthGame\\BlockData\\playerRight.png");
        panel.setBounds(0, 0, 800, 600);
        panel.setLayout(null);
        
        JLabel Title = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        Title.setBounds((panel.getWidth() - buttonWidth) / 2, 25, buttonWidth, buttonHeight);
        Title.setFont(new Font("Arial", Font.BOLD, 45));
        Title.setForeground(Color.cyan);
        panel.add(Title);
        
        JLabel TitleShadow = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        TitleShadow.setBounds((panel.getWidth() - buttonWidth) / 2 - 2, 25 + 2, buttonWidth, buttonHeight);
        TitleShadow.setFont(new Font("Arial", Font.BOLD, 45));
        TitleShadow.setForeground(Color.black);
        panel.add(TitleShadow);
        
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
        
        JButton playDefaultButton = new JButton("Play");
        playDefaultButton.setBounds((panel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 1, buttonWidth, buttonHeight);
        playDefaultButton.setFont(new Font("Arial", Font.BOLD, 35));
        playDefaultButton.setBackground(Color.cyan);
        playDefaultButton.setForeground(Color.BLACK);
        playDefaultButton.setFocusable(false);
        playDefaultButton.setBorder(compBorder);
        playDefaultButton.setFocusPainted(false);
        playDefaultButton.addMouseListener(hoverAnimation);
        panel.add(playDefaultButton);
        
        JButton playCustomButton = new JButton("Maze Game");
        playCustomButton.setBounds((panel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 2, buttonWidth, buttonHeight);
        playCustomButton.setFont(new Font("Arial", Font.BOLD, 35));
        playCustomButton.setBackground(Color.cyan);
        playCustomButton.setForeground(Color.BLACK);
        playCustomButton.setFocusable(false);
        playCustomButton.setBorder(compBorder);
        playCustomButton.setFocusPainted(false);
        playCustomButton.addMouseListener(hoverAnimation);
        playCustomButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				player.playSound("buttonClick.wav");
				
				MazeGame mazeGame = new MazeGame();
				MazeGenerator mzg = new MazeGenerator();
				mazeGame.buildGame(mzg.generateMaze());
				
                frame.dispose();
				
			}
        	
        });
        panel.add(playCustomButton);

        JButton levelBuilderButton = new JButton("Level Builder");
        levelBuilderButton.setBounds((panel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 3, buttonWidth, buttonHeight);
        levelBuilderButton.setFont(new Font("Arial", Font.BOLD, 35));
        levelBuilderButton.setBackground(Color.cyan);
        levelBuilderButton.setForeground(Color.BLACK);
        levelBuilderButton.setFocusable(false);
        levelBuilderButton.setBorder(compBorder);
        levelBuilderButton.setFocusPainted(false);
        levelBuilderButton.addMouseListener(hoverAnimation);
        panel.add(levelBuilderButton);

        JButton settingsButton = new JButton("Options");
        settingsButton.setBounds((panel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 4, buttonWidth, buttonHeight);
        settingsButton.setFont(new Font("Arial", Font.BOLD, 35));
        settingsButton.setBackground(Color.cyan);
        settingsButton.setForeground(Color.BLACK);
        settingsButton.setFocusable(false);
        settingsButton.setBorder(compBorder);
        settingsButton.setFocusPainted(false);
        settingsButton.addMouseListener(hoverAnimation);
        panel.add(settingsButton);
        
        JButton exitButton = new JButton("Exit");
        exitButton.setBounds((panel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 5, buttonWidth, buttonHeight);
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
        
        panel.add(exitButton);
        
        settingsButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
            	
                player.playSound("buttonClick.wav");
                
                playDefaultButton.setVisible(false);
            	playDefaultButton.setEnabled(false);
            	
            	playCustomButton.setVisible(false);
            	playCustomButton.setEnabled(false);
            	
            	levelBuilderButton.setVisible(false);
            	levelBuilderButton.setEnabled(false);
            	
            	settingsButton.setVisible(false);
            	settingsButton.setEnabled(false);
            	
            	exitButton.setVisible(false);
            	exitButton.setEnabled(false);
            	
            	panel.setVisible(false);
            	panel.setEnabled(false);
            	
            	showOptionPage();

            }

        });
        
        levelBuilderButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                player.playSound("buttonClick.wav");
                
            	playDefaultButton.setVisible(false);
            	playDefaultButton.setEnabled(false);

            	playCustomButton.setVisible(false);
            	playCustomButton.setEnabled(false);
            	
            	levelBuilderButton.setVisible(false);
            	levelBuilderButton.setEnabled(false);
            	
            	settingsButton.setVisible(false);
            	settingsButton.setEnabled(false);
            	
            	exitButton.setVisible(false);
            	exitButton.setEnabled(false);
            	
            	panel.setVisible(false);
            	panel.setEnabled(false);
            	
            	showLevelBuilderSelection();

            }

        });
        
        playDefaultButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                player.playSound("buttonClick.wav");
                
            	playDefaultButton.setVisible(false);
            	playDefaultButton.setEnabled(false);

            	playCustomButton.setVisible(false);
            	playCustomButton.setEnabled(false);
            	
            	levelBuilderButton.setVisible(false);
            	levelBuilderButton.setEnabled(false);
            	
            	settingsButton.setVisible(false);
            	settingsButton.setEnabled(false);
            	
            	exitButton.setVisible(false);
            	exitButton.setEnabled(false);
            	
            	panel.setVisible(false);
            	panel.setEnabled(false);
            	
            	showLevelSelection();
            	
            }

        });
    	
        frame.add(panel);
    }
    
    public void showOptionPage() {
    	
    	ImagePanel backgroundPanel = new ImagePanel("C:\\ProgramData\\LabyrinthGame\\BlockData\\ground.png", "C:\\ProgramData\\LabyrinthGame\\BlockData\\playerFront.png");
        backgroundPanel.setBounds(0, 0, 800, 600);
        backgroundPanel.setLayout(null);
        
        JLabel Title = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        Title.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2, 25, buttonWidth, buttonHeight);
        Title.setFont(new Font("Arial", Font.BOLD, 45));
        Title.setForeground(Color.cyan);
        backgroundPanel.add(Title);

        JLabel TitleShadow = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        TitleShadow.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2 - 2, 25 + 2, buttonWidth, buttonHeight);
        TitleShadow.setFont(new Font("Arial", Font.BOLD, 45));
        TitleShadow.setForeground(Color.black);
        backgroundPanel.add(TitleShadow);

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
        
        JButton soundToggle = new JButton("Sounds: " + (Main.playSounds == true ? "On" : "Off"));
        soundToggle.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2, buttonGridYLoc + buttonYDistance * 1, buttonWidth, buttonHeight);
        soundToggle.setFont(new Font("Arial", Font.BOLD, 20));
        soundToggle.setBackground(Color.cyan);
        soundToggle.setForeground(Color.BLACK);
        soundToggle.setFocusable(false);
        soundToggle.setBorder(compBorder);
        soundToggle.setFocusPainted(false);
        soundToggle.addMouseListener(hoverAnimation);
        soundToggle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	
            	Main.playSounds = !Main.playSounds;
            	soundToggle.setText("Sounds: " + (Main.playSounds == true ? "On" : "Off"));
            	
                player.playSound("buttonClick.wav");
            }
        });

        backgroundPanel.add(soundToggle);
        
        JButton backButton = new JButton("< Back");
        backButton.setBounds(50, 515, 110, 40);
        backButton.setFont(new Font("Arial", Font.BOLD, 20));
        backButton.setBackground(Color.cyan);
        backButton.setForeground(Color.BLACK);
        backButton.setFocusable(false);
        backButton.setBorder(compBorder);
        backButton.setFocusPainted(false);
        backButton.addMouseListener(hoverAnimation);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                backgroundPanel.setVisible(false);
                backgroundPanel.setEnabled(false);
                showMenu();
            }
        });
        backgroundPanel.add(backButton);
    	
        frame.add(backgroundPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void showLevelBuilderSelection() {
        playerX = 50;
        playerY = 26;

        String exportIconPath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\exportIcon.png";
        String editIconPath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\editIcon.png";
        String deleteIconPath = "C:\\ProgramData\\LabyrinthGame\\BlockData\\deleteIcon.png";

        ImagePanel backgroundPanel = new ImagePanel("C:\\ProgramData\\LabyrinthGame\\BlockData\\ground.png", "C:\\ProgramData\\LabyrinthGame\\BlockData\\playerFront.png");
        backgroundPanel.setBounds(0, 0, 800, 600);
        backgroundPanel.setLayout(null);

        JLabel Title = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        Title.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2, 25, buttonWidth, buttonHeight);
        Title.setFont(new Font("Arial", Font.BOLD, 45));
        Title.setForeground(Color.cyan);
        backgroundPanel.add(Title);

        JLabel TitleShadow = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        TitleShadow.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2 - 2, 25 + 2, buttonWidth, buttonHeight);
        TitleShadow.setFont(new Font("Arial", Font.BOLD, 45));
        TitleShadow.setForeground(Color.black);
        backgroundPanel.add(TitleShadow);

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

        String[] levels = getCreateLevels();

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(Color.gray);

        if (levels != null) {
            for (int i = 0; i < levels.length; i++) {
                String fileName = levels[i] + ".txt";

                JPanel buttonGroupPanel = new JPanel();
                buttonGroupPanel.setBackground(Color.gray);
                buttonGroupPanel.setLayout(new BoxLayout(buttonGroupPanel, BoxLayout.X_AXIS));
                buttonGroupPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
                buttonGroupPanel.setMaximumSize(new Dimension(buttonWidth + 2 * (buttonWidth / 4 + 10), (int) (buttonHeight / 1.15)));
                
                JButton exportButton = new JButton();
                exportButton.setMaximumSize(new Dimension(75, (int) (buttonHeight / 1.15)));
                exportButton.setBackground(Color.cyan);
                exportButton.setForeground(Color.BLACK);
                exportButton.setFocusable(false);
                exportButton.setBorder(compBorder);
                exportButton.setFocusPainted(false);
                exportButton.setIcon(new ImageIcon(exportIconPath)); 
                exportButton.setAlignmentX(Component.CENTER_ALIGNMENT);

                exportButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {

                        player.playSound("buttonClick.wav");
                        
                    	Path sourcePath = Paths.get("C:\\ProgramData\\LabyrinthGame\\CreateLevel\\" + fileName);
                        Path destinationPath = Paths.get("C:\\Users\\" + System.getProperty("user.name") + "\\Downloads\\" + fileName);
                        
                        try {
                            Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
                            JOptionPane.showMessageDialog(null, "The Level has been successfully exported to the Downloads folder.", "Information", JOptionPane.INFORMATION_MESSAGE);
                        } catch (Exception e1) {
                            JOptionPane.showMessageDialog(null, "The Level could not be exported to the Downloads folder!", "Information", JOptionPane.ERROR_MESSAGE);
                        }
                        
                    }
                });
                exportButton.addMouseListener(hoverAnimation);
                
                // Level-Button
                JButton levelButton = new JButton("Play " + levels[i]);
                levelButton.setMaximumSize(new Dimension(415, (int) (buttonHeight / 1.15)));
                levelButton.setFont(new Font("Arial", Font.BOLD, 25));
                levelButton.setBackground(Color.cyan);
                levelButton.setForeground(Color.BLACK);
                levelButton.setFocusable(false);
                levelButton.setBorder(compBorder);
                levelButton.setFocusPainted(false);
                levelButton.setAlignmentX(Component.CENTER_ALIGNMENT);

                levelButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        player.playSound("buttonClick.wav");
                        Game.officalGame = false;
                        Game game = new Game();
                        game.buildGame(fileName.substring(0, fileName.length() - 4));
                        frame.dispose();
                    }
                });
                levelButton.addMouseListener(hoverAnimation);

                // Edit-Button
                JButton editButton = new JButton();
                editButton.setMaximumSize(new Dimension(75, (int) (buttonHeight / 1.15)));
                editButton.setBackground(Color.cyan);
                editButton.setForeground(Color.BLACK);
                editButton.setFocusable(false);
                editButton.setBorder(compBorder);
                editButton.setFocusPainted(false);
                editButton.setIcon(new ImageIcon(editIconPath));
                editButton.setAlignmentX(Component.CENTER_ALIGNMENT);

                String copy = levels[i];

                editButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        player.playSound("buttonClick.wav");
                        LevelEditor levelEditor = new LevelEditor();
                        levelEditor.buildGame(copy);
                        frame.dispose();
                    }
                });
                editButton.addMouseListener(hoverAnimation);

                // Delete-Button
                JButton deleteButton = new JButton();
                deleteButton.setMaximumSize(new Dimension(75, (int) (buttonHeight / 1.15)));
                deleteButton.setBackground(Color.cyan);
                deleteButton.setForeground(Color.BLACK);
                deleteButton.setFocusable(false);
                deleteButton.setBorder(compBorder);
                deleteButton.setFocusPainted(false);
                deleteButton.setIcon(new ImageIcon(deleteIconPath));
                deleteButton.setAlignmentX(Component.CENTER_ALIGNMENT);

                deleteButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        player.playSound("buttonClick.wav");
                        String folderPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel"; // Der Ordner, in dem die Datei liegt

                        // Dateiobjekt erstellen
                        File fileToDelete = new File(folderPath, fileName);

                        // Überprüfen, ob die Datei existiert und gelöscht werden kann
                        if (fileToDelete.exists()) {
                            try {
                                // Datei löschen
                                if (fileToDelete.delete()) {
                                    System.out.println("Datei " + fileName + " erfolgreich gelöscht.");
                                } else {
                                    System.out.println("Fehler beim Löschen der Datei " + fileName);
                                }
                            } catch (SecurityException e1) {
                                System.err.println("Zugriff verweigert: " + e1.getMessage());
                            }
                        } else {
                            System.out.println("Die Datei " + fileName + " existiert nicht.");
                        }
                        updateLevelPanel(backgroundPanel);
                    }
                });
                deleteButton.addMouseListener(hoverAnimation);

                // Buttons zum Panel hinzufügen
                buttonGroupPanel.add(exportButton);
                buttonGroupPanel.add(Box.createHorizontalStrut(10)); // Platz zwischen den Buttons
                buttonGroupPanel.add(levelButton);
                buttonGroupPanel.add(Box.createHorizontalStrut(10)); // Platz zwischen den Buttons
                buttonGroupPanel.add(editButton);
                buttonGroupPanel.add(Box.createHorizontalStrut(10)); // Platz zwischen den Buttons
                buttonGroupPanel.add(deleteButton);

                // Panel zum buttonPanel hinzufügen
                buttonPanel.add(Box.createVerticalStrut(buttonYDistance / 10));
                buttonPanel.add(buttonGroupPanel);
            }
        }

        if (levels != null) {
            buttonPanel.setPreferredSize(new Dimension(buttonWidth, (int) ((buttonHeight / 1.15) * levels.length) + (levels.length * buttonYDistance)));
        }

        scrollPane = new JScrollPane(buttonPanel);
        scrollPane.setBounds(50, 100, 700, 400);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        backgroundPanel.add(scrollPane);

        JButton backButton = new JButton("< Back");
        backButton.setBounds(50, 515, 110, 40);
        backButton.setFont(new Font("Arial", Font.BOLD, 20));
        backButton.setBackground(Color.cyan);
        backButton.setForeground(Color.BLACK);
        backButton.setFocusable(false);
        backButton.setBorder(compBorder);
        backButton.setFocusPainted(false);
        backButton.addMouseListener(hoverAnimation);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                backgroundPanel.setVisible(false);
                backgroundPanel.setEnabled(false);
                showMenu();
            }
        });

        backgroundPanel.add(backButton);

        JButton createNewLevel = new JButton("Create New Level");
        createNewLevel.setBounds((backgroundPanel.getWidth() - 400) / 2, 515, 400, 40);
        createNewLevel.setFont(new Font("Arial", Font.BOLD, 25));
        createNewLevel.setBackground(Color.cyan);
        createNewLevel.setForeground(Color.BLACK);
        createNewLevel.setFocusable(false);
        createNewLevel.setBorder(compBorder);
        createNewLevel.setFocusPainted(false);
        createNewLevel.addMouseListener(hoverAnimation);
        createNewLevel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                String folderPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel";
                String fileName = "New File.txt";

                File folder = new File(folderPath);
                if (!folder.exists()) {
                    folder.mkdirs();
                }

                int counter = 1;
                File tempFile = new File(folder, fileName);
                while (tempFile.exists()) {
                    fileName = "New File (" + counter + ").txt";
                    tempFile = new File(folder, fileName);
                    counter++;
                }

                File file = new File(folder, fileName);
                try {
                    FileWriter writer = new FileWriter(file);
                    writer.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }

                updateLevelPanel(backgroundPanel);
            }
        });

        backgroundPanel.add(createNewLevel);

        // DropTarget für buttonPanel setzen
        new DropTarget(buttonPanel, new DropTargetListener() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
            }

            @Override
            public void dragOver(DropTargetDragEvent dtde) {
            }

            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
            }

            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    Transferable transferable = dtde.getTransferable();
                    DataFlavor[] flavors = transferable.getTransferDataFlavors();
                    for (DataFlavor flavor : flavors) {
                        if (flavor.isFlavorJavaFileListType()) {
                            List<File> files = (List<File>) transferable.getTransferData(flavor);
                            for (File file : files) {
                                if (file.getName().endsWith(".txt")) {
                                    saveFile(file);
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            private void saveFile(File file) {
                try {
                    String destinationFolderPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel\\";
                    File destination = new File(destinationFolderPath + file.getName());
                    InputStream in = new FileInputStream(file);
                    OutputStream out = new FileOutputStream(destination);

                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }

                    in.close();
                    out.close();
                    System.out.println("File saved: " + destination.getAbsolutePath());
                    updateLevelPanel(backgroundPanel);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        frame.add(backgroundPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void updateLevelPanel(JPanel backgroundPanel) {
    	
    	backgroundPanel.setVisible(false);
        backgroundPanel.setEnabled(false);
        
    	showLevelBuilderSelection();
        
    	
    }
    
    private String[] getCreateLevels() {
        String folderPath = "C:\\ProgramData\\LabyrinthGame\\CreateLevel";
        File folder = new File(folderPath);
        
        if (!folder.exists() || !folder.isDirectory()) {
            return null;
        }
        
        File[] txtFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        
        if (txtFiles == null || txtFiles.length == 0) {
            return null;
        }
        
        String[] txtFileNames = new String[txtFiles.length];
        for (int i = 0; i < txtFiles.length; i++) {
            txtFileNames[i] = txtFiles[i].getName().replace(".txt", "");
        }

        return txtFileNames;
    }

	public void showLevelSelection() {

        playerX = 650;
        playerY = 43;

        ImagePanel backgroundPanel = new ImagePanel("C:\\ProgramData\\LabyrinthGame\\BlockData\\ground.png", "C:\\ProgramData\\LabyrinthGame\\BlockData\\playerLeft.png");
        backgroundPanel.setBounds(0, 0, 800, 600);
        backgroundPanel.setLayout(null);

        JLabel Title = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        Title.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2, 25, buttonWidth, buttonHeight);
        Title.setFont(new Font("Arial", Font.BOLD, 45));
        Title.setForeground(Color.cyan);
        backgroundPanel.add(Title);
        
        JLabel TitleShadow = new JLabel("Labyrinth Game", SwingConstants.CENTER);
        TitleShadow.setBounds((backgroundPanel.getWidth() - buttonWidth) / 2 - 2, 25 + 2, buttonWidth, buttonHeight);
        TitleShadow.setFont(new Font("Arial", Font.BOLD, 45));
        TitleShadow.setForeground(Color.black);
        backgroundPanel.add(TitleShadow);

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

        FileManager fileManager = new FileManager();
        
        String[] levels = getAllLevels();
        
        int highestLevel = fileManager.lastLevel();
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS)); // Verwende BoxLayout
        buttonPanel.setBackground(Color.gray);

        for (int i = 0; i < levels.length; i++) {
            JButton levelButton = new JButton();
            levelButton.setAlignmentX(Component.CENTER_ALIGNMENT); // Zentriere die Schaltflächen
            levelButton.setMaximumSize(new java.awt.Dimension(buttonWidth, (int) (buttonHeight / 1.15)));
            levelButton.setFont(new Font("Arial", Font.BOLD, 25));
            levelButton.setBackground(Color.cyan);
            levelButton.setForeground(Color.BLACK);
            levelButton.setFocusable(false);
            levelButton.setBorder(compBorder);
            levelButton.setFocusPainted(false);
            
            int level = i + 1;
            levelButton.addActionListener(new ActionListener() {

                @Override
                public void actionPerformed(ActionEvent e) {
                    player.playSound("buttonClick.wav");
                    Game.officalGame = true;
                    startGame(level);
                }

            });
            
            buttonPanel.add(Box.createVerticalStrut(buttonYDistance / 4));
            buttonPanel.add(levelButton);
            
            if(highestLevel <= i) {
            	levelButton.setEnabled(false);
            	levelButton.setText(levels[i] + " not unlocked yet");
            } else {
                levelButton.addMouseListener(hoverAnimation);
            	levelButton.setText("Play " + levels[i]);
            }
        }
        
        JButton moreComingButton = new JButton("More Level Coming Soon");
        moreComingButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        moreComingButton.setMaximumSize(new java.awt.Dimension(buttonWidth, (int) (buttonHeight / 1.25)));
        moreComingButton.setFont(new Font("Arial", Font.BOLD, 25));
        moreComingButton.setBackground(Color.cyan);
        moreComingButton.setForeground(Color.BLACK);
        moreComingButton.setFocusable(false);
        moreComingButton.setBorder(compBorder);
        moreComingButton.setFocusPainted(false);
        
        buttonPanel.add(Box.createVerticalStrut(buttonYDistance / 4));
        buttonPanel.add(moreComingButton);
        
        buttonPanel.setPreferredSize(new java.awt.Dimension(buttonWidth, buttonYDistance * (levels.length + 1)));

        JScrollPane scrollPane = new JScrollPane(buttonPanel);
        scrollPane.setBounds(50, 100, 700, 400);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        
        backgroundPanel.add(scrollPane);
        
        JButton backButton = new JButton("< Back");
        backButton.setBounds(50, 515, 110, 40); // Positioniere den Button unten links
        backButton.setFont(new Font("Arial", Font.BOLD, 20));
        backButton.setBackground(Color.cyan);
        backButton.setForeground(Color.BLACK);
        backButton.setFocusable(false);
        backButton.setBorder(compBorder);
        backButton.setFocusPainted(false);
        backButton.addMouseListener(hoverAnimation);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                backgroundPanel.setVisible(false);
                backgroundPanel.setEnabled(false);
                showMenu();
            }
        });

        backgroundPanel.add(backButton);
        
        frame.add(backgroundPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public String[] getAllLevels() {
    	String[] levels = new String[getHighestLevel()];
    	
    	for(int i = 0; i < levels.length; i ++) {
    		levels[i] = "Level " + (i+1);
    	}
    	
    	return levels;
    }
    
    public int getHighestLevel() {
    	
        int highestLevel = 0;
        String filePath = "C:\\ProgramData\\LabyrinthGame\\LevelData\\";
        File folder = new File(filePath);

        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("The specified path is not a directory.");
            return highestLevel;
        }

        File[] files = folder.listFiles();
        if (files == null) {
            System.err.println("Failed to list files in the directory.");
            return highestLevel;
        }

        Pattern pattern = Pattern.compile("level-(\\d+)\\.txt");
        for (File file : files) {
            if (file.isFile()) {
                Matcher matcher = pattern.matcher(file.getName());
                if (matcher.matches()) {
                    int level = Integer.parseInt(matcher.group(1));
                    if (level > highestLevel) {
                        highestLevel = level;
                    }
                }
            }
        }

        return highestLevel;
    }
    
	public void startGame(int level) {
    	
        Game game = new Game();
        game.buildGame(String.valueOf(level));
        
        frame.dispose();
    	
    }
    
    class ImagePanel extends JPanel {
        private Image background;
        private Image player;

        public ImagePanel(String backgroundPath, String playerPath) {
            try {
                this.background = ImageIO.read(new File(backgroundPath));
                this.player = ImageIO.read(new File(playerPath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            int size = 300;
            
            if (background != null && player != null) {
            	
            	for(int y = 0; y < this.getHeight(); y = y + size) {
            		
                	for(int x = 0; x < this.getWidth(); x = x + size) {
                        g.drawImage(background, x, y, size, size, null);
                	}
                	
                	g.drawImage(player, playerX, playerY, 100, 100, null);
                	
            	}
            } else {
            	System.exit(0);
            	
            }
        }
    }
}
