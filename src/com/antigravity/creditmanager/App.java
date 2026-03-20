package com.antigravity.creditmanager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class App {
    private static MainFrame mainFrame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new MainFrame();
            setupSystemTray();
            
            // Initial auto-run setup (can be toggled in UI if needed, for now just set it)
            AutoRunHelper.setAutoRun(true);
            
            mainFrame.setVisible(true);
        });
    }

    private static void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("SystemTray is not supported");
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        // For a nice icon, we can use a small colored rectangle or a placeholder if no image exists
        Image iconImage = createTrayIconImage();
        
        TrayIcon trayIcon = new TrayIcon(iconImage, "Antigravity Credit Manager");
        trayIcon.setImageAutoSize(true);

        trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    mainFrame.setVisible(true);
                    mainFrame.setExtendedState(JFrame.NORMAL);
                }
            }
        });

        PopupMenu popup = new PopupMenu();
        MenuItem openItem = new MenuItem("Open");
        openItem.addActionListener(e -> {
            mainFrame.setVisible(true);
            mainFrame.setExtendedState(JFrame.NORMAL);
        });
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            System.exit(0);
        });

        popup.add(openItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon.setPopupMenu(popup);

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }

    private static Image createTrayIconImage() {
        // Create a simple 16x16 icon programmatically if no file is available
        BufferedImage image = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(new Color(66, 133, 244)); // Antigravity/Google-ish Blue
        g2.fillOval(2, 2, 12, 12);
        g2.dispose();
        return image;
    }
}
