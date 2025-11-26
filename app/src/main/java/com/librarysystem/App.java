package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import com.formdev.flatlaf.FlatLightLaf;

public class App extends JFrame {
  private JPanel mainPanel;
  private CardLayout cardLayout;
  private ContentPanel contentPanelInstance;

  public App() {
    setTitle("Library Management System");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    cardLayout = new CardLayout();
    mainPanel = new JPanel(cardLayout);

    LoginPanel loginPanel = new LoginPanel(this);
    addPanelToCardLayout(loginPanel, "login");

    add(mainPanel);

    setSize(976, 639);
    setMinimumSize(new Dimension(1280, 720));
    setLocationRelativeTo(null);

    SwingUtilities.invokeLater(() -> {
      setVisible(true);
      loginPanel.requestFocusInWindow();
    });
  }

  public void addPanelToCardLayout(JPanel panel, String name) {
    if (mainPanel != null && panel != null && name != null) {
      mainPanel.add(panel, name);
    } else {
      System.err.println("Error adding panel to CardLayout: mainPanel, panel, or name is null.");
    }
  }

  public void showPanelInCardLayout(String name) {
    if (cardLayout != null && mainPanel != null && name != null) {
      System.out.println("Switching to panel: " + name);
      cardLayout.show(mainPanel, name);
    } else {
      System.err.println("Error showing panel in CardLayout: cardLayout, mainPanel, or name is null.");
    }
  }

  public void setContentPanelAndShow(ContentPanel panel) {
    this.contentPanelInstance = panel;
    if (this.contentPanelInstance != null) {
      addPanelToCardLayout(this.contentPanelInstance, "mainAppPanel");
      showPanelInCardLayout("mainAppPanel");
      SwingUtilities.invokeLater(() -> this.contentPanelInstance.refreshSidePanelUserInfo());
    } else {
      System.err.println("Error: ContentPanel instance provided to App was null.");
    }
  }

  public ContentPanel getContentPanel() {
    return this.contentPanelInstance;
  }

  public static void main(String[] args) {
    UIManager.put("TextComponent.arc", 0);
    UIManager.put("Component.arc", 0);
    UIManager.put("Button.arc", 0);
    UIManager.put("JTextField.background", LoginPanel.COLOR_TEXT_FIELD_BACKGROUND);
    UIManager.put("JPasswordField.background", LoginPanel.COLOR_TEXT_FIELD_BACKGROUND);
    UIManager.put("OptionPane.background", Colors.BACKGROUND);
    UIManager.put("Panel.background", Colors.BACKGROUND);
    UIManager.put("OptionPane.messageForeground", Colors.TEXT_PRIMARY);
    FlatLightLaf.setup();
    try {
      UIManager.setLookAndFeel(new FlatLightLaf());
    } catch (UnsupportedLookAndFeelException ex) {
      System.err.println("Failed to initialize FlatLaf: " + ex.getMessage());
    }

    try {
      ImageLoader.preloadImages();
      Fonts.applySystemFonts();
      FileManager.loadAllData();

      System.out.println("Updating overdue transaction statuses on application startup...");
      boolean statusesUpdated = DataManager.updateOverdueStatusesGlobally();
      if (statusesUpdated) {
        System.out.println("Transaction statuses were updated.");
      } else {
        System.out.println("No transaction statuses required updating.");
      }

    } catch (Exception e) {
      System.err.println("Error during startup data and resources loading: " + e.getMessage());
      e.printStackTrace();
      JOptionPane.showMessageDialog(null,
          "Error during application startup: " + e.getMessage() +
              "\nThe application might not function correctly.",
          "Startup Error", JOptionPane.ERROR_MESSAGE);
    }

    SwingUtilities.invokeLater(App::new);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      System.out.println("Application shutting down. Saving data...");
      FileManager.saveAllData();
      System.out.println("Data saved. Exiting.");
    }));
  }
}
