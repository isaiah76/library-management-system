package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class SidePanel extends JPanel {
  private App app;
  private NavigationListener navigationListener;
  private JLabel usernameLabelSidebar, accountTypeLabelSidebar;
  private String currentPage = "Dashboard";
  private String previousPage = "Dashboard";

  private Map<String, JButton> menuButtonsMap = new HashMap<>();
  private JPanel menuButtonContainer;
  private boolean currentRoleIsHead = false;

  private static final int SIDEBAR_ICON_SIZE = 24;
  private static final int DIALOG_ICON_SIZE = 32;

  private static ImageIcon BOOKOPEN_IMG_SIDEBAR, HOME_IMG_SIDEBAR, BOOK2_IMG_SIDEBAR, GROUP_IMG_SIDEBAR,
      USERCOG_IMG_SIDEBAR, EXCHANGE_IMG_SIDEBAR, BARCHART_IMG_SIDEBAR,
      SETTINGS_IMG_SIDEBAR, LOGOUT_IMG_SIDEBAR, QUESTION_IMG_DIALOG;
  static {
    try {
      BOOKOPEN_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.BOOK_OPEN_PATH, SIDEBAR_ICON_SIZE,
          SIDEBAR_ICON_SIZE);
      HOME_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.HOME_PATH, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
      BOOK2_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.BOOK2_PATH, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
      GROUP_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.GROUP_PATH, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
      USERCOG_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.USER_COG_PATH, SIDEBAR_ICON_SIZE,
          SIDEBAR_ICON_SIZE);
      EXCHANGE_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.EXCHANGE_PATH, SIDEBAR_ICON_SIZE,
          SIDEBAR_ICON_SIZE);
      BARCHART_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.BAR_CHART_PATH, SIDEBAR_ICON_SIZE,
          SIDEBAR_ICON_SIZE);
      SETTINGS_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.SETTINGS_PATH, SIDEBAR_ICON_SIZE,
          SIDEBAR_ICON_SIZE);
      LOGOUT_IMG_SIDEBAR = ImageLoader.loadScaledImage(ImageLoader.LOGOUT_PATH, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
      QUESTION_IMG_DIALOG = ImageLoader.loadScaledImage(ImageLoader.QUESTION_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);

    } catch (Exception e) {
      System.err.println("error loading sidebar images: " + e.getMessage());
    }
  }

  public SidePanel(App app, NavigationListener listener) {
    this.app = app;
    this.navigationListener = listener;
    initComponents();
  }

  private void initComponents() {
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setPreferredSize(new Dimension(260, getHeight()));
    setBackground(Colors.DARK_WOOD);
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 0, 1, Colors.LEATHER_DARK),
        BorderFactory.createEmptyBorder(20, 10, 20, 10)));

    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.X_AXIS));
    titlePanel.setOpaque(false);
    titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
    JLabel iconLabel = new JLabel(BOOKOPEN_IMG_SIDEBAR);
    iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
    JLabel titleTextLabel = new JLabel("Library System");
    titleTextLabel.setFont(Fonts.LARGE_HEADER);
    titleTextLabel.setForeground(Colors.PARCHMENT);
    titlePanel.add(iconLabel);
    titlePanel.add(titleTextLabel);
    add(titlePanel);
    add(Box.createRigidArea(new Dimension(0, 20)));

    JSeparator separator = new JSeparator();
    separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
    separator.setForeground(Colors.GOLD);
    add(separator);
    add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel userPanel = new JPanel();
    userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
    userPanel.setOpaque(false);
    userPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    userPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));
    usernameLabelSidebar = new JLabel("N/A");
    usernameLabelSidebar.setFont(Fonts.SUBHEADER);
    usernameLabelSidebar.setForeground(Colors.PARCHMENT);
    accountTypeLabelSidebar = new JLabel("N/A");
    accountTypeLabelSidebar.setFont(Fonts.SUBTITLE);
    accountTypeLabelSidebar.setForeground(Colors.GOLD);
    userPanel.add(usernameLabelSidebar);
    userPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    userPanel.add(accountTypeLabelSidebar);
    add(userPanel);
    add(Box.createRigidArea(new Dimension(0, 20)));

    menuButtonContainer = new JPanel();
    menuButtonContainer.setLayout(new BoxLayout(menuButtonContainer, BoxLayout.Y_AXIS));
    menuButtonContainer.setOpaque(false);
    menuButtonContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
    add(menuButtonContainer);

    rebuildMenuItems();
    refreshUserInfo();

    add(Box.createVerticalGlue());

    JSeparator logoutDivider = new JSeparator();
    logoutDivider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
    logoutDivider.setForeground(Colors.MEDIUM_WOOD);
    add(logoutDivider);
    add(Box.createRigidArea(new Dimension(0, 10)));

    JButton logoutButton = createMenuButton("Logout");
    add(logoutButton);
    add(Box.createRigidArea(new Dimension(0, 5)));

    updateButtonStates();
  }

  private void rebuildMenuItems() {
    if (menuButtonContainer == null)
      return;

    menuButtonContainer.removeAll();

    String[] rebuildableItems = { "Dashboard", "Book Catalog", "Member Management", "Account Management",
        "Transactions", "Reports", "Settings" };
    for (String item : rebuildableItems) {
      menuButtonsMap.remove(item);
    }

    boolean isHead = false;
    if (DataManager.currentUser != -1 && DataManager.isHeadLibrarians != null &&
        DataManager.currentUser < DataManager.isHeadLibrarians.size()) {
      isHead = DataManager.isHeadLibrarians.get(DataManager.currentUser);
    }

    String[] menuItems = { "Dashboard", "Book Catalog", "Member Management", "Transactions", "Reports", "Settings" };

    for (String menuItemText : menuItems) {
      if (menuItemText.equals("Account Management")) {
        continue;
      }
      JButton menuButton = createMenuButton(menuItemText);
      menuButtonContainer.add(menuButton);
      menuButtonContainer.add(Box.createRigidArea(new Dimension(0, 12)));

      if (menuItemText.equals("Member Management")) {
        if (isHead) {
          JButton accountManagementButton = createMenuButton("Account Management");
          menuButtonContainer.add(accountManagementButton);
          menuButtonContainer.add(Box.createRigidArea(new Dimension(0, 12)));
        }
      }
    }
    menuButtonContainer.revalidate();
    menuButtonContainer.repaint();
  }

  private void addStyledButtonHoverEffect(JButton button, Color originalBg, Color hoverBg, Color pressedBg) {
    button.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        button.setBackground(hoverBg);
      }

      @Override
      public void mouseExited(MouseEvent e) {
        button.setBackground(originalBg);
      }

      @Override
      public void mousePressed(MouseEvent e) {
        button.setBackground(pressedBg);
      }

      @Override
      public void mouseReleased(MouseEvent e) {
        if (button.contains(e.getPoint())) {
          button.setBackground(hoverBg);
        } else {
          button.setBackground(originalBg);
        }
      }
    });
  }

  private void performLogout() {
    JDialog logoutDialog = new JDialog(this.app, "Logout Confirmation", true);
    logoutDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    logoutDialog.setResizable(false);

    ImageIcon dialogIconImage = ImageLoader.loadScaledImage(ImageLoader.LOGOUT_PATH, DIALOG_ICON_SIZE,
        DIALOG_ICON_SIZE);
    if (dialogIconImage != null) {
      logoutDialog.setIconImage(dialogIconImage.getImage());
    }

    JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
    mainPanel.setBackground(Colors.BACKGROUND);
    mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JPanel messageArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
    messageArea.setOpaque(false);
    JLabel iconLabel = new JLabel(QUESTION_IMG_DIALOG != null ? QUESTION_IMG_DIALOG : LOGOUT_IMG_SIDEBAR);

    messageArea.add(iconLabel);
    JLabel messageLabel = new JLabel("Are you sure you want to logout?");
    messageLabel.setFont(Fonts.BODY_BOLD);
    messageLabel.setForeground(Colors.TEXT_PRIMARY);
    messageArea.add(messageLabel);
    mainPanel.add(messageArea, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    buttonPanel.setOpaque(false);
    buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

    JButton yesButton = new JButton("Yes, Logout");
    yesButton.setFont(Fonts.SUBTITLE);
    yesButton.setBackground(Colors.BURGUNDY);
    yesButton.setForeground(Colors.WHITE);
    yesButton.setFocusPainted(false);
    yesButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        new EmptyBorder(8, 20, 8, 20)));
    addStyledButtonHoverEffect(yesButton, Colors.BURGUNDY, Colors.BURGUNDY.darker(), Colors.BURGUNDY.darker().darker());

    JButton noButton = new JButton("No, Cancel");
    noButton.setFont(Fonts.SUBTITLE);
    noButton.setBackground(Colors.MEDIUM_WOOD);
    noButton.setForeground(Colors.WHITE);
    noButton.setFocusPainted(false);
    noButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        new EmptyBorder(8, 20, 8, 20)));
    addStyledButtonHoverEffect(noButton, Colors.MEDIUM_WOOD, Colors.MEDIUM_WOOD.brighter(),
        Colors.MEDIUM_WOOD.darker());

    yesButton.addActionListener(e -> {
      logoutDialog.dispose();
      DataManager.logoutUser();
      this.app.showPanelInCardLayout("login");
      this.currentPage = "Dashboard";
      this.previousPage = "Dashboard";
      refreshUserInfo();
    });

    noButton.addActionListener(e -> logoutDialog.dispose());

    buttonPanel.add(noButton);
    buttonPanel.add(yesButton);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    logoutDialog.setContentPane(mainPanel);
    logoutDialog.pack();
    logoutDialog.setLocationRelativeTo(this.app);
    logoutDialog.setVisible(true);
  }

  public void refreshUserInfo() {
    String username = "N/A";
    String accountType = "N/A";
    boolean isNowHead = false;

    boolean userIsValid = (DataManager.currentUser != -1 &&
        DataManager.usernames != null && DataManager.currentUser < DataManager.usernames.size() &&
        DataManager.isHeadLibrarians != null && DataManager.currentUser < DataManager.isHeadLibrarians.size());

    if (userIsValid) {
      username = DataManager.usernames.get(DataManager.currentUser);
      try {
        isNowHead = DataManager.isHeadLibrarians.get(DataManager.currentUser);
      } catch (IndexOutOfBoundsException e) {
        System.err
            .println("error in refreshuserinfo: indexoutofboundsexception for currentuser: " + DataManager.currentUser);
        isNowHead = false;
      }
      accountType = isNowHead ? "Head Librarian" : "Librarian";
    } else {

      currentPage = "Dashboard";
      previousPage = "Dashboard";
    }

    usernameLabelSidebar.setText(username);
    accountTypeLabelSidebar.setText(accountType);

    if (this.currentRoleIsHead != isNowHead || (!userIsValid && DataManager.currentUser == -1)) {
      this.currentRoleIsHead = isNowHead;
      rebuildMenuItems();
    }
    updateButtonStates();
  }

  private ImageIcon getIconForMenuItem(String menuItem) {
    switch (menuItem) {
      case "Dashboard":
        return HOME_IMG_SIDEBAR;
      case "Book Catalog":
        return BOOK2_IMG_SIDEBAR;
      case "Member Management":
        return GROUP_IMG_SIDEBAR;
      case "Account Management":
        return USERCOG_IMG_SIDEBAR;
      case "Transactions":
        return EXCHANGE_IMG_SIDEBAR;
      case "Reports":
        return BARCHART_IMG_SIDEBAR;
      case "Settings":
        return SETTINGS_IMG_SIDEBAR;
      case "Logout":
        return LOGOUT_IMG_SIDEBAR;
      default:
        return null;
    }
  }

  private JButton createMenuButton(String text) {

    JButton button = new JButton();
    button.setLayout(new BorderLayout(10, 0));
    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    button.setAlignmentX(Component.LEFT_ALIGNMENT);

    ImageIcon icon = getIconForMenuItem(text);
    JLabel iconLabelForButton = new JLabel(icon != null ? icon : new ImageIcon());

    iconLabelForButton.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

    JLabel textLabel = new JLabel(text);
    textLabel.setFont(Fonts.BODY_BOLD);

    button.add(iconLabelForButton, BorderLayout.WEST);
    button.add(textLabel, BorderLayout.CENTER);

    button.setFocusPainted(false);
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    final Color hoverBg = text.equals("Logout") ? Colors.BURGUNDY.darker() : Colors.LEATHER_MEDIUM;
    final Color pressedBg = text.equals("Logout") ? Colors.BURGUNDY.darker().darker() : Colors.LEATHER_DARK;

    button.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent evt) {

        if (text.equals("Logout") || !text.equals(currentPage)) {
          button.setBackground(hoverBg);
        }
      }

      @Override
      public void mouseExited(MouseEvent evt) {

        updateButtonStates();
      }

      @Override
      public void mousePressed(MouseEvent evt) {
        if (text.equals("Logout") || !text.equals(currentPage)) {
          button.setBackground(pressedBg);
        }
      }

      @Override
      public void mouseReleased(MouseEvent evt) {

        if (button.contains(evt.getPoint())) {
          if (text.equals("Logout") || !text.equals(currentPage)) {
            button.setBackground(hoverBg);
          } else {

            updateButtonStates();
          }
        } else {

          updateButtonStates();
        }
      }
    });

    button.addActionListener(e -> {
      if (text.equals("Logout")) {
        performLogout();
        return;
      }

      if (!this.currentPage.equals(text)) {
        this.previousPage = this.currentPage;
      }

      if (navigationListener != null) {
        navigationListener.navigateTo(text);
      } else {

        System.err.println("error in sidepanel: navigationlistener is null for " + text);
        this.currentPage = text;
        updateButtonStates();
      }
    });
    menuButtonsMap.put(text, button);
    return button;
  }

  public void updateButtonStates() {
    for (Map.Entry<String, JButton> entry : menuButtonsMap.entrySet()) {
      JButton btn = entry.getValue();
      String buttonText = entry.getKey();

      Border activeBorder = BorderFactory.createCompoundBorder(
          BorderFactory.createMatteBorder(0, 5, 0, 0, Colors.GOLD),
          BorderFactory.createEmptyBorder(10, 10, 10, 15));
      Border inactiveBorder = BorderFactory.createEmptyBorder(10, 15, 10, 15);

      JLabel textLabel = null;

      for (Component comp : btn.getComponents()) {
        if (comp instanceof JLabel && ((JLabel) comp).getIcon() == null) {

          textLabel = (JLabel) comp;
          break;
        }
      }

      if (buttonText.equals(currentPage)) {

        btn.setBackground(Colors.MEDIUM_WOOD);
        btn.setBorder(activeBorder);
        if (textLabel != null)
          textLabel.setForeground(Colors.WHITE);
      } else {

        btn.setBackground(Colors.DARK_WOOD);
        btn.setBorder(inactiveBorder);
        if (textLabel != null)
          textLabel.setForeground(Colors.PARCHMENT);

        if (buttonText.equals("Logout")) {
          btn.setBackground(Colors.BURGUNDY);
          if (textLabel != null)
            textLabel.setForeground(Colors.WHITE);
        }
      }
    }
  }

  public void setCurrentPageInternal(String pageName) {

    if (!this.currentPage.equals(pageName)) {
      this.previousPage = this.currentPage;
    }
    this.currentPage = pageName;
    updateButtonStates();
  }

  public void revertToPreviousPage() {
    this.currentPage = this.previousPage;
    updateButtonStates();
  }
}
