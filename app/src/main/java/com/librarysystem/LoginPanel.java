package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.Year;

public class LoginPanel extends JPanel {

  private App app;
  private JTextField usernameField;
  private JPasswordField passwordField;
  private JButton loginButton;
  private JButton togglePasswordButton;

  private static ImageIcon EYE_IMG;
  private static ImageIcon EYEHIDE_IMG;
  private static ImageIcon BACKGROUND_IMG;

  public static final Color COLOR_TEXT_DARK = new Color(69, 42, 14);
  public static final Color COLOR_TEXT_FIELD_BACKGROUND = new Color(243, 233, 210);
  public static final Color COLOR_TEXT_FIELD_BORDER = new Color(210, 198, 182);
  public static final Color COLOR_TEXT_FIELD_FOCUS_BORDER = new Color(101, 67, 33);
  public static final Color COLOR_LOGIN_BUTTON_BACKGROUND = new Color(69, 42, 14);
  public static final Color COLOR_LOGIN_BUTTON_TEXT = new Color(243, 233, 210);
  public static final Color COLOR_LOGIN_BUTTON_HOVER = new Color(89, 62, 34);
  public static final Color COLOR_FOOTER_TEXT = new Color(69, 42, 14);

  static {
    int iconSize = 28;
    EYE_IMG = ImageLoader.loadScaledImage(ImageLoader.EYE_PATH, iconSize, iconSize);
    EYEHIDE_IMG = ImageLoader.loadScaledImage(ImageLoader.EYE_HIDE_PATH, iconSize, iconSize);
    BACKGROUND_IMG = new ImageIcon(ImageLoader.loadHighQualityImage(ImageLoader.BACKGROUND_PATH, 960, 600));
  }

  public LoginPanel(App app) {
    this.app = app;
    initLoginPanel();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (BACKGROUND_IMG != null && BACKGROUND_IMG.getImage() != null) {
      g.drawImage(BACKGROUND_IMG.getImage(), 0, 0, this.getWidth(), this.getHeight(), this);
    } else {
      g.setColor(Color.GRAY);
      g.fillRect(0, 0, getWidth(), getHeight());
    }
  }

  private void initLoginPanel() {
    setLayout(new GridBagLayout());
    GridBagLayout panelLayout = (GridBagLayout) getLayout();
    panelLayout.columnWeights = new double[] { 0.85, 0.85 };
    panelLayout.rowWeights = new double[] { 1.0 };

    final int formElementWidth = 380;
    final int fieldHeight = 48;
    final int labelPanelHeight = 35;
    final int loginButtonHeight = 60;
    final int toggleButtonWidth = fieldHeight;

    JPanel formContainer = new JPanel();
    formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
    formContainer.setOpaque(false);
    formContainer.setBorder(BorderFactory.createEmptyBorder(50, 25, 50, 25));

    JPanel titlePanel = new JPanel(new GridBagLayout());
    titlePanel.setOpaque(false);
    titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    String titleLine1 = "Library";
    String titleLine2 = "Management";
    String titleLine3 = "System";
    JLabel titleLabel = new JLabel("<html><div style='text-align:center;'>" +
        titleLine1 + "<br>" +
        titleLine2 + "<br>" +
        titleLine3 +
        "</div></html>");
    titleLabel.setFont(new Font("Serif", Font.BOLD, 44));
    titleLabel.setForeground(COLOR_TEXT_DARK);
    GridBagConstraints gbcTitleLabel = new GridBagConstraints();
    gbcTitleLabel.anchor = GridBagConstraints.CENTER;
    titlePanel.add(titleLabel, gbcTitleLabel);

    int titleLabelPrefHeight = titleLabel.getPreferredSize().height;
    titlePanel.setMaximumSize(new Dimension(formElementWidth, titleLabelPrefHeight + 15));

    JPanel usernameLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    usernameLabelPanel.setOpaque(false);
    usernameLabelPanel.setMaximumSize(new Dimension(formElementWidth, labelPanelHeight));
    usernameLabelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel usernameLabel = new JLabel("Username:");
    usernameLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
    usernameLabel.setForeground(COLOR_TEXT_DARK);
    usernameLabelPanel.add(usernameLabel);

    usernameField = new JTextField(20);
    usernameField.setMaximumSize(new Dimension(formElementWidth, fieldHeight));
    usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
    usernameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
    usernameField.setBackground(COLOR_TEXT_FIELD_BACKGROUND);
    usernameField.setForeground(COLOR_TEXT_DARK);
    usernameField.setCaretColor(COLOR_TEXT_DARK);
    usernameField.setOpaque(true);
    usernameField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(COLOR_TEXT_FIELD_BORDER, 1),
        BorderFactory.createEmptyBorder(7, 12, 7, 12)));

    usernameField.addFocusListener(new FocusAdapter() {
      @Override
      public void focusGained(FocusEvent e) {
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_TEXT_FIELD_FOCUS_BORDER, 2),
            BorderFactory.createEmptyBorder(6, 11, 6, 11)));
      }

      @Override
      public void focusLost(FocusEvent e) {
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_TEXT_FIELD_BORDER, 1),
            BorderFactory.createEmptyBorder(7, 12, 7, 12)));
      }
    });

    JPanel passwordLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    passwordLabelPanel.setOpaque(false);
    passwordLabelPanel.setMaximumSize(new Dimension(formElementWidth, labelPanelHeight));
    passwordLabelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel passwordLabelText = new JLabel("Password:");
    passwordLabelText.setFont(new Font("SansSerif", Font.PLAIN, 18));
    passwordLabelText.setForeground(COLOR_TEXT_DARK);
    passwordLabelPanel.add(passwordLabelText);

    passwordField = new JPasswordField(20);
    passwordField.setFont(new Font("SansSerif", Font.PLAIN, 18));
    passwordField.setBackground(COLOR_TEXT_FIELD_BACKGROUND);
    passwordField.setForeground(COLOR_TEXT_DARK);
    passwordField.setCaretColor(COLOR_TEXT_DARK);
    passwordField.setOpaque(true);

    togglePasswordButton = new JButton(EYEHIDE_IMG);
    togglePasswordButton.setFocusable(false);
    togglePasswordButton.setPreferredSize(new Dimension(toggleButtonWidth, fieldHeight));
    togglePasswordButton.setMaximumSize(new Dimension(toggleButtonWidth, fieldHeight));
    togglePasswordButton.setToolTipText("Show/Hide Password");
    togglePasswordButton.setBackground(COLOR_TEXT_FIELD_BACKGROUND);
    togglePasswordButton.setOpaque(true);
    togglePasswordButton.setContentAreaFilled(true);

    JPanel passwordFieldPanel = new JPanel(new BorderLayout());
    passwordFieldPanel.setMaximumSize(new Dimension(formElementWidth, fieldHeight));
    passwordFieldPanel.setOpaque(false);
    passwordFieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    passwordField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 0, COLOR_TEXT_FIELD_BORDER),
        BorderFactory.createEmptyBorder(7, 12, 7, 0)));
    togglePasswordButton.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, COLOR_TEXT_FIELD_BORDER));

    passwordField.addFocusListener(new FocusAdapter() {
      @Override
      public void focusGained(FocusEvent e) {
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 2, 2, 0, COLOR_TEXT_FIELD_FOCUS_BORDER),
            BorderFactory.createEmptyBorder(6, 11, 6, 0)));
        togglePasswordButton.setBorder(BorderFactory.createMatteBorder(2, 0, 2, 2, COLOR_TEXT_FIELD_FOCUS_BORDER));
      }

      @Override
      public void focusLost(FocusEvent e) {
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 1, 1, 0, COLOR_TEXT_FIELD_BORDER),
            BorderFactory.createEmptyBorder(7, 12, 7, 0)));
        togglePasswordButton.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, COLOR_TEXT_FIELD_BORDER));
      }
    });
    togglePasswordButton.addActionListener(e -> {
      boolean isHidden = passwordField.getEchoChar() != '\u0000';
      passwordField.setEchoChar(isHidden ? '\u0000' : ((Character) UIManager.get("PasswordField.echoChar")));
      togglePasswordButton.setIcon(isHidden ? EYE_IMG : EYEHIDE_IMG);
    });
    passwordFieldPanel.add(passwordField, BorderLayout.CENTER);
    passwordFieldPanel.add(togglePasswordButton, BorderLayout.EAST);

    loginButton = new JButton("Log in");
    loginButton.setMaximumSize(new Dimension(formElementWidth, loginButtonHeight));
    loginButton.setPreferredSize(new Dimension(formElementWidth, loginButtonHeight));
    loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    loginButton.setFont(new Font("SansSerif", Font.BOLD, 20));
    loginButton.setBackground(COLOR_LOGIN_BUTTON_BACKGROUND);
    loginButton.setForeground(COLOR_LOGIN_BUTTON_TEXT);
    loginButton.setFocusPainted(false);
    loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    loginButton.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
    loginButton.setOpaque(true);
    loginButton.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        loginButton.setBackground(COLOR_LOGIN_BUTTON_HOVER);
      }

      @Override
      public void mouseExited(MouseEvent e) {
        loginButton.setBackground(COLOR_LOGIN_BUTTON_BACKGROUND);
      }
    });

    JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    footerPanel.setOpaque(false);
    footerPanel.setMaximumSize(new Dimension(formElementWidth, 35));
    footerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel footerLabel = new JLabel("© " + Year.now().getValue() + " Library Management System");
    footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    footerLabel.setForeground(COLOR_FOOTER_TEXT);
    footerPanel.add(footerLabel);

    formContainer.add(titlePanel);
    formContainer.add(Box.createRigidArea(new Dimension(0, 45)));
    formContainer.add(usernameLabelPanel);
    formContainer.add(Box.createRigidArea(new Dimension(0, 10)));
    formContainer.add(usernameField);
    formContainer.add(Box.createRigidArea(new Dimension(0, 25)));
    formContainer.add(passwordLabelPanel);
    formContainer.add(Box.createRigidArea(new Dimension(0, 10)));
    formContainer.add(passwordFieldPanel);
    formContainer.add(Box.createRigidArea(new Dimension(0, 40)));
    formContainer.add(loginButton);
    formContainer.add(Box.createVerticalGlue());
    formContainer.add(footerPanel);
    formContainer.add(Box.createRigidArea(new Dimension(0, 20)));

    GridBagConstraints gbcForm = new GridBagConstraints();
    gbcForm.gridx = 1;
    gbcForm.gridy = 0;
    gbcForm.weightx = 1.0;
    gbcForm.weighty = 1.0;
    gbcForm.anchor = GridBagConstraints.CENTER;
    gbcForm.fill = GridBagConstraints.NONE;
    add(formContainer, gbcForm);

    loginButton.addActionListener(e -> handleLogin());
    passwordField.addActionListener(e -> handleLogin());
    usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
  }

  private void handleLogin() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    if (username.isEmpty() || password.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Username and password cannot be empty.", "Login Error",
          JOptionPane.ERROR_MESSAGE);
      return;
    }

    if (DataManager.authenticateUser(username, password)) {
      usernameField.setText("");
      passwordField.setText("");
      passwordField.setEchoChar((Character) UIManager.get("PasswordField.echoChar"));
      if (EYEHIDE_IMG != null) {
        togglePasswordButton.setIcon(EYEHIDE_IMG);
      }
      ContentPanel mainAppPanel = new ContentPanel(app);
      app.setContentPanelAndShow(mainAppPanel);
    } else {
      JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Error", JOptionPane.ERROR_MESSAGE);
      passwordField.setText("");
      passwordField.requestFocusInWindow();
    }
  }
}
