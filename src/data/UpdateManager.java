package data;

import javax.swing.*;
import gui.MainMenu;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import system.Main;
import system.PlaySound;

public class UpdateManager {

    public static String latestVersion;
    public static String fileSize;
    public static String downloadLink;
    public static String updateInfo;
    
    PlaySound player = new PlaySound();

    public void doUpdates() {
        try {
            String content = readFromUrl(Main.versionsWebsiteURL);

            String[] updateData = parseUpdateData(content);
            if (updateData != null) {
                latestVersion = updateData[0];
                fileSize = updateData[1];
                downloadLink = updateData[2];
                updateInfo = updateData[3];

                if (!Main.developingGame) {
                    String destDir = "C:\\ProgramData\\LabyrinthGame";

                    // Levels
                    try {
                        Path zipPath = downloadZip(Main.levelDataURL, destDir, "LevelData.zip");
                        unzip(zipPath, destDir, "LevelData");
                        Files.delete(zipPath);

                        System.out.println("Level-Daten erfolgreich heruntergeladen und entpackt.");
                    } catch (IOException e) {
                        e.printStackTrace();
                        System.out.println("Fehler beim Herunterladen oder Entpacken der Level-Daten.");
                    }

                    // Block-Bilder
                    try {
                        Path zipPath = downloadZip(Main.blockDataURL, destDir, "BlockData.zip");
                        unzip(zipPath, destDir, "BlockData");
                        Files.delete(zipPath);

                        System.out.println("Block-Daten erfolgreich heruntergeladen und entpackt.");
                    } catch (IOException e) {
                        e.printStackTrace();
                        System.out.println("Fehler beim Herunterladen oder Entpacken der Block-Daten.");
                    }
                }

                if (!latestVersion.equals(Main.version)) {
                    showUpdateDialog();
                } else {
                    FileManager fileManager = new FileManager();
                    fileManager.checkForConfigData();

                    MainMenu mainMenu = new MainMenu();
                    mainMenu.MenuFrame();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Path downloadZip(String zipUrl, String destDir, String name) throws IOException {
        URL url = new URL(zipUrl);
        InputStream inputStream = url.openStream();
        Path zipPath = Paths.get(destDir, name);

        Files.createDirectories(zipPath.getParent());
        Files.copy(inputStream, zipPath, StandardCopyOption.REPLACE_EXISTING);

        inputStream.close();
        return zipPath;
    }

    private static void unzip(Path zipPath, String destDir, String name) throws IOException {
        File destDirFile = new File(destDir);
        File targetDir = new File(destDirFile, name);  // Name des Zielverzeichnisses

        if (targetDir.exists()) {
            deleteDirectory(targetDir);  // Löschen des Zielverzeichnisses, falls es existiert
        }

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath.toFile()))) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                File newFile = new File(destDirFile, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    if (!newFile.isDirectory() && !newFile.mkdirs()) {
                        throw new IOException("Fehler beim Erstellen von Verzeichnissen " + newFile);
                    }
                } else {
                    File parent = newFile.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("Fehler beim Erstellen von Verzeichnissen " + parent);
                    }

                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zipEntry = zis.getNextEntry();
            }
            zis.closeEntry();
        }
    }

    private static void deleteDirectory(File dir) throws IOException {
        File[] contents = dir.listFiles();
        if (contents != null) {
            for (File file : contents) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    if (!file.delete()) {
                        throw new IOException("Fehler beim Löschen der Datei " + file);
                    }
                }
            }
        }
        if (!dir.delete()) {
            throw new IOException("Fehler beim Löschen des Verzeichnisses " + dir);
        }
    }

    private String readFromUrl(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString().trim();
        }
    }

    private String[] parseUpdateData(String content) {
        Pattern pattern = Pattern.compile(
            "Latest Version Available: '([^']+)' - File Size: '([^']+)' - Download Link '([^']+)' - Update Information '([^']+)'"
        );
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            String latestVersion = matcher.group(1);
            String fileSize = matcher.group(2);
            String downloadLink = matcher.group(3);
            String updateInfo = matcher.group(4);
            return new String[]{latestVersion, fileSize, downloadLink, updateInfo};
        }
        return null;
    }

    private void showUpdateDialog() {
        JFrame frame = new JFrame("Software Update Available");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 300);
        frame.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        JLabel headerLabel = new JLabel("A New Update is Available!", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(headerLabel);

        // Information Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel infoLabel = new JLabel("<html><body style='text-align: center;'>"
                + "<b>&nbsp;&nbsp;&nbsp;Latest Version:</b> " + latestVersion + "<br>"
                + "<b>File Size:</b> " + fileSize + "<br>"
                + "</body></html>");
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea detailsText = new JTextArea(updateInfo);
        detailsText.setWrapStyleWord(true);
        detailsText.setLineWrap(true);
        detailsText.setEditable(false);
        detailsText.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton updateButton = new JButton("Update Now");
        updateButton.setBackground(new Color(34, 139, 34));
        updateButton.setForeground(Color.WHITE);
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                frame.dispose();
                downloadUpdate();
            }
        });

        JButton playButton = new JButton("Continue Without Update");
        playButton.setBackground(new Color(255, 165, 0));
        playButton.setForeground(Color.WHITE);
        playButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                frame.dispose();

                FileManager fileManager = new FileManager();
                fileManager.checkForConfigData();

                MainMenu mainMenu = new MainMenu();
                mainMenu.MenuFrame();
            }
        });

        JButton infoButton = new JButton("More Info");
        infoButton.setBackground(new Color(100, 149, 237));
        infoButton.setForeground(Color.WHITE);
        infoButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                player.playSound("buttonClick.wav");
                try {
                    Desktop.getDesktop().browse(new URL("https://github.com/Trenied-12/Labyrinth-Game").toURI());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        buttonPanel.add(updateButton);
        buttonPanel.add(playButton);
        buttonPanel.add(infoButton);

        // Assemble Frame
        frame.add(headerPanel, BorderLayout.NORTH);
        infoPanel.add(infoLabel);
        infoPanel.add(detailsText);
        frame.add(infoPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null); // Center the frame
        frame.setVisible(true);
    }

    void showDownloadProgress() {
        JFrame progressFrame = new JFrame("Downloading Update");
        progressFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        progressFrame.setSize(350, 150);
        progressFrame.setLayout(new BorderLayout());

        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BorderLayout());
        progressPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel progressLabel = new JLabel("Downloading update, please wait...");
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setIndeterminate(true);

        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        progressFrame.add(progressPanel, BorderLayout.CENTER);

        progressFrame.setLocationRelativeTo(null);
        progressFrame.setVisible(true);

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                downloadFile(downloadLink, "LabyrinthGame-" + latestVersion + ".jar");
                return null;
            }

            @Override
            protected void done() {
                progressBar.setIndeterminate(false);
                progressBar.setValue(100);
                progressLabel.setText("Download Complete! Launching updated version...");
                autoStart();

                Timer timer = new Timer(1750, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        progressFrame.dispose();
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        };

        worker.execute();
    }

    public void downloadUpdate() {
        showDownloadProgress();
    }

    public void autoStart() {
        FileManager fileManager = new FileManager();
        fileManager.saveUpdateData();

        String currentDirectory = System.getProperty("user.dir");
        String jarFileName = "LabyrinthGame-" + latestVersion + ".jar";
        String jarFilePath = Paths.get(currentDirectory, jarFileName).toString();

        try {
            String javaPath = Paths.get(System.getProperty("java.home"), "bin", "java").toString();

            ProcessBuilder processBuilder = new ProcessBuilder(javaPath, "-jar", jarFilePath);
            processBuilder.start();

            System.exit(0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void downloadFile(String fileURL, String fileName) throws IOException {
        URL url = new URL(fileURL);
        Path outputPath = Paths.get(fileName);

        try (InputStream in = url.openStream();
             OutputStream out = Files.newOutputStream(outputPath)) {

            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) != -1) {
                out.write(buffer, 0, length);
            }
        }
    }

    public boolean hasConnection() {
        try {
            InetAddress address = InetAddress.getByName("www.google.com");
            return address.isReachable(5000);
        } catch (UnknownHostException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
