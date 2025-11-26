package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.text.NumberFormat;

public class SettingsPanel extends JPanel {
  private App app;
  private JLabel actualUsernameDisplayLabel;

  private JTextField newUsernameField;
  private JPasswordField currentPasswordField;
  private JPasswordField newPasswordField;
  private JPasswordField confirmNewPasswordField;
  private JCheckBox showCurrentPasswordCheckbox;
  private JCheckBox showNewPasswordCheckbox;
  private JCheckBox showConfirmPasswordCheckbox;

  private JSpinner studentBorrowLimitSpinner;
  private JSpinner facultyBorrowLimitSpinner;
  private JSpinner adminBorrowLimitSpinner;
  private JSpinner studentBorrowDaysSpinner;
  private JSpinner facultyBorrowDaysSpinner;
  private JSpinner adminBorrowDaysSpinner;
  private JFormattedTextField overdueFinePerDayField;
  private JFormattedTextField borrowFeeField;
  private JSpinner maxOverdueDaysSpinner;

  private RoundedPanel systemSettingsContentPanel;

  public SettingsPanel(App app) {
    this.app = app;
    initComponents();
    loadUserData();
    boolean isHead = isHeadLibrarian();
    if (isHead) {
      loadSystemSettings();
    }
    if (systemSettingsContentPanel != null) {
      systemSettingsContentPanel.setVisible(isHead);
    }
  }

  private boolean isHeadLibrarian() {
    return DataManager.currentUser != -1 &&
        DataManager.isHeadLibrarians != null &&
        DataManager.currentUser < DataManager.isHeadLibrarians.size() &&
        DataManager.isHeadLibrarians.get(DataManager.currentUser);
  }

  private void togglePasswordVisibility(JPasswordField field, boolean show) {
    if (show) {
      field.setEchoChar((char) 0);
    } else {
      field.setEchoChar('\u2022');
    }
  }

  private void addButtonHoverEffect(JButton button) {
    final Color originalBg = button.getBackground();
    Color hoverBg;

    if (originalBg.equals(Colors.WARNING))
      hoverBg = Colors.WARNING.darker();
    else if (originalBg.equals(Colors.ERROR))
      hoverBg = Colors.ERROR.darker();
    else if (originalBg.equals(Colors.SUCCESS))
      hoverBg = Colors.SUCCESS.darker();
    else if (originalBg.equals(Colors.EMERALD))
      hoverBg = Colors.EMERALD.darker();
    else {

      boolean isLightColor = (originalBg.getRed() + originalBg.getGreen() + originalBg.getBlue()) > 382;
      hoverBg = isLightColor ? originalBg.darker() : originalBg.brighter();
    }
    final Color finalHoverBg = hoverBg;

    button.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        button.setBackground(finalHoverBg);
      }

      @Override
      public void mouseExited(MouseEvent e) {
        button.setBackground(originalBg);
      }
    });
  }

  private JTextField createStyledTextField() {
    JTextField field = new JTextField();
    field.setFont(Fonts.BODY_REGULAR);
    field.setForeground(Colors.TEXT_PRIMARY);
    field.setBackground(Colors.WHITE);
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        new EmptyBorder(10, 12, 10, 12)));
    return field;
  }

  private JPasswordField createStyledPasswordField() {
    JPasswordField field = new JPasswordField();
    field.setFont(Fonts.BODY_REGULAR);
    field.setForeground(Colors.TEXT_PRIMARY);
    field.setBackground(Colors.WHITE);
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        new EmptyBorder(10, 12, 10, 12)));
    return field;
  }

  private JButton createStyledButton(String text, Color background) {
    JButton button = new JButton(text);
    button.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 14));
    button.setBackground(background);

    if ((background.getRed() * 0.299 + background.getGreen() * 0.587 + background.getBlue() * 0.114) > 186) {
      button.setForeground(Colors.TEXT_PRIMARY);
    } else {
      button.setForeground(Colors.WHITE);
    }
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setMargin(new Insets(10, 22, 10, 22));
    button.setBorder(new Border() {
      @Override
      public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
      }

      @Override
      public Insets getBorderInsets(Component c) {
        return new Insets(0, 0, 0, 0);
      }

      @Override
      public boolean isBorderOpaque() {
        return false;
      }
    });
    addButtonHoverEffect(button);
    return button;
  }

  private JSpinner createStyledSpinner() {
    JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));

    spinner.setFont(Fonts.BODY_REGULAR);
    JComponent editor = spinner.getEditor();
    if (editor instanceof JSpinner.DefaultEditor) {
      JTextField textField = ((JSpinner.DefaultEditor) editor).getTextField();
      textField.setFont(Fonts.BODY_REGULAR);
      textField.setForeground(Colors.TEXT_PRIMARY);
      textField.setBackground(Colors.WHITE);
      textField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
      textField.setHorizontalAlignment(JTextField.CENTER);
    }
    spinner.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1));
    Dimension prefSize = spinner.getPreferredSize();

    if (createStyledTextField().getPreferredSize() != null) {
      prefSize.height = createStyledTextField().getPreferredSize().height;
    } else {
      prefSize.height = 30;
    }
    prefSize.width = 80;
    spinner.setPreferredSize(prefSize);
    spinner.setMaximumSize(prefSize);
    return spinner;
  }

  private JFormattedTextField createStyledFormattedTextField() {
    NumberFormat format = NumberFormat.getNumberInstance();
    format.setMinimumFractionDigits(2);
    format.setMaximumFractionDigits(2);
    format.setGroupingUsed(false);
    NumberFormatter formatter = new NumberFormatter(format);
    formatter.setValueClass(Double.class);
    formatter.setAllowsInvalid(false);
    formatter.setCommitsOnValidEdit(true);

    JFormattedTextField textField = new JFormattedTextField(formatter);
    textField.setFont(Fonts.BODY_REGULAR);
    textField.setForeground(Colors.TEXT_PRIMARY);
    textField.setBackground(Colors.WHITE);
    textField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        new EmptyBorder(10, 12, 10, 12)));
    textField.setColumns(7);
    textField.setHorizontalAlignment(JTextField.RIGHT);
    Dimension prefSize = textField.getPreferredSize();
    textField.setMaximumSize(prefSize);
    return textField;
  }

  private void addSectionHeader(JPanel panel, GridBagConstraints gbc, String title, int yPos) {
    JLabel headerLabel = new JLabel(title);
    headerLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 18));
    headerLabel.setForeground(Colors.TEXT_PRIMARY);
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    headerPanel.add(headerLabel, BorderLayout.WEST);
    headerPanel.setBorder(new Border() {
      @Override
      public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.MEDIUM_WOOD);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(x, y + height - 1, x + width, y + height - 1);
        int bookWidth = 25;
        int gap = 8;
        int books = 6;
        int startX = x + 5;
        Color[] bookColors = { Colors.BURGUNDY, Colors.EMERALD, Colors.GOLD, Colors.LEATHER_DARK,
            Colors.LEATHER_MEDIUM };
        for (int i = 0; i < books; i++) {
          int bookX = startX + i * (bookWidth + gap);
          if (bookX + bookWidth < x + width) {
            g2d.setColor(bookColors[i % bookColors.length]);
            g2d.fillRect(bookX, y + height - 8, bookWidth, 7);
          }
        }
        g2d.dispose();
      }

      @Override
      public Insets getBorderInsets(Component c) {
        return new Insets(0, 0, 15, 0);
      }

      @Override
      public boolean isBorderOpaque() {
        return false;
      }
    });
    gbc.gridx = 0;
    gbc.gridy = yPos;
    gbc.gridwidth = GridBagConstraints.REMAINDER;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(30, 0, 20, 0);
    panel.add(headerPanel, gbc);
    gbc.insets = new Insets(8, 10, 8, 10);
    gbc.gridwidth = 1;
    gbc.fill = GridBagConstraints.NONE;
  }

  private JPanel createSettingsGroupPanel(String title) {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);
    panel.setBorder(new CompoundBorder(
        new Border() {
          @Override
          public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(new Color(0, 0, 0, 15));
            g2d.fillRoundRect(x + 3, y + 3, width - 1, height - 1, 10, 10);

            g2d.setColor(Colors.LIGHT_WOOD);
            g2d.setStroke(new BasicStroke(1f));
            g2d.drawRoundRect(x, y, width - 4, height - 4, 10, 10);

            g2d.setColor(Colors.GOLD);
            g2d.fillRoundRect(x, y, 6, height - 4, 3, 3);
            g2d.dispose();
          }

          @Override
          public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 4, 4);
          }

          @Override
          public boolean isBorderOpaque() {
            return false;
          }
        },
        BorderFactory.createEmptyBorder(16, 20, 16, 20)));
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 16));
    titleLabel.setForeground(Colors.TEXT_PRIMARY);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = GridBagConstraints.REMAINDER;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(0, 0, 14, 0);
    panel.add(titleLabel, gbc);
    return panel;
  }

  private void addSettingRowToGroup(JPanel groupPanel, int yPosInGroup, String labelText, JComponent component,
      String unitText) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridy = yPosInGroup + 1;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(6, 0, 6, 5);

    JLabel label = new JLabel(labelText);
    label.setFont(Fonts.BODY_REGULAR);
    label.setForeground(Colors.TEXT_SECONDARY);
    gbc.gridx = 0;
    gbc.weightx = 0.3;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    groupPanel.add(label, gbc);

    gbc.gridx = 1;
    gbc.weightx = 0.5;
    gbc.fill = GridBagConstraints.NONE;
    gbc.insets = new Insets(6, 5, 6, 5);
    groupPanel.add(component, gbc);

    if (unitText != null && !unitText.isEmpty()) {
      JLabel unitLabel = new JLabel(unitText);
      unitLabel.setFont(Fonts.SMALL);
      unitLabel.setForeground(Colors.TEXT_SECONDARY);
      gbc.gridx = 2;
      gbc.weightx = 0.2;
      gbc.fill = GridBagConstraints.HORIZONTAL;
      gbc.insets = new Insets(6, 5, 6, 0);
      groupPanel.add(unitLabel, gbc);
    } else {
      gbc.gridx = 2;
      gbc.weightx = 0.2;
      gbc.fill = GridBagConstraints.HORIZONTAL;
      groupPanel.add(Box.createHorizontalStrut(1), gbc);

    }
  }

  private void stylePasswordCheckbox(JCheckBox checkbox, final JPasswordField targetField) {
    checkbox.setFont(Fonts.SMALL);
    checkbox.setForeground(Colors.TEXT_SECONDARY);
    checkbox.setOpaque(false);
    checkbox.setCursor(new Cursor(Cursor.HAND_CURSOR));
    checkbox.setFocusPainted(false);
    checkbox.setIcon(new Icon() {
      @Override
      public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.MEDIUM_WOOD);
        g2d.drawRoundRect(x, y, 15, 15, 4, 4);
        if (checkbox.isSelected()) {

          g2d.setColor(Colors.EMERALD);
          g2d.setStroke(new BasicStroke(2f));
          g2d.drawLine(x + 4, y + 8, x + 7, y + 11);
          g2d.drawLine(x + 7, y + 11, x + 12, y + 5);
        }
        g2d.dispose();
      }

      @Override
      public int getIconWidth() {
        return 16;
      }

      @Override
      public int getIconHeight() {
        return 16;
      }
    });
    checkbox.addActionListener(e -> togglePasswordVisibility(targetField, checkbox.isSelected()));
  }

  private JScrollPane createStyledScrollPane(Component view) {
    JScrollPane scrollPane = new JScrollPane(view);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    return scrollPane;
  }

  private void styleHintLabel(JLabel label) {
    label.setFont(Fonts.SMALL);
    label.setForeground(Colors.TEXT_SECONDARY);
  }

  private JPanel createSettingsHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
    JLabel titleLabel = new JLabel("Settings");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(Colors.PARCHMENT);
    JLabel subtitleLabel = new JLabel("Manage your account details and library system configurations.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));
    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);
    headerPanel.add(textPanel, BorderLayout.WEST);
    JLabel settingsIcon = new JLabel(ImageLoader.loadScaledImage(ImageLoader.SETTINGS_PATH, 48, 48));
    settingsIcon.setBorder(new EmptyBorder(0, 20, 0, 0));
    headerPanel.add(settingsIcon, BorderLayout.EAST);
    headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return headerPanel;
  }

  private void initComponents() {
    setLayout(new BorderLayout());
    setBackground(Colors.BACKGROUND);

    JPanel masterContentPanel = new JPanel();
    masterContentPanel.setLayout(new BoxLayout(masterContentPanel, BoxLayout.Y_AXIS));
    masterContentPanel.setOpaque(false);
    masterContentPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

    JPanel header = createSettingsHeaderPanel();
    masterContentPanel.add(header);

    JPanel mainArea = new JPanel();
    mainArea.setLayout(new BoxLayout(mainArea, BoxLayout.Y_AXIS));
    mainArea.setOpaque(false);
    mainArea.setBorder(new EmptyBorder(25, 30, 25, 30));
    masterContentPanel.add(mainArea);

    RoundedPanel accountSettingsPanel = new RoundedPanel(15, Colors.PARCHMENT);
    accountSettingsPanel.setLayout(new GridBagLayout());
    accountSettingsPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
    accountSettingsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    GridBagConstraints agbc = new GridBagConstraints();
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.anchor = GridBagConstraints.WEST;

    JPanel accountHeaderPanel = new JPanel(new BorderLayout());
    accountHeaderPanel.setOpaque(false);
    JLabel accountTitle = new JLabel("Account Information");
    accountTitle.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 22));
    accountTitle.setForeground(Colors.DARK_WOOD);
    accountHeaderPanel.add(accountTitle, BorderLayout.CENTER);
    accountHeaderPanel.setBorder(new Border() {
      @Override
      public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.MEDIUM_WOOD);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(x, y + height - 1, x + width, y + height - 1);
        int bookX = x + width - 40, bookY = y + 5, bookW = 30, bookH = 20;
        g2d.setColor(Colors.GOLD);
        g2d.fillRect(bookX, bookY, bookW, bookH);
        g2d.setColor(Colors.WHITE);
        g2d.fillRect(bookX + 2, bookY + 3, bookW - 4, bookH - 6);
        g2d.setColor(Colors.GOLD.darker());
        g2d.fillRect(bookX, bookY, 3, bookH);
        g2d.dispose();
      }

      @Override
      public Insets getBorderInsets(Component c) {
        return new Insets(0, 0, 20, 0);
      }

      @Override
      public boolean isBorderOpaque() {
        return false;
      }
    });
    agbc.gridx = 0;
    agbc.gridy = 0;
    agbc.gridwidth = 3;
    agbc.weightx = 1.0;
    agbc.insets = new Insets(0, 0, 0, 0);
    accountSettingsPanel.add(accountHeaderPanel, agbc);
    agbc.gridwidth = 1;
    agbc.weightx = 0;
    agbc.insets = new Insets(8, 10, 8, 10);

    JPanel usernamePanel = new JPanel(new BorderLayout(10, 0));
    usernamePanel.setOpaque(false);
    usernamePanel.setBorder(new Border() {
      @Override
      public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.MEDIUM_WOOD);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
        g2d.setColor(Colors.GOLD);
        g2d.fillRect(x, y + 10, width, 5);
        g2d.dispose();
      }

      @Override
      public Insets getBorderInsets(Component c) {
        return new Insets(25, 15, 15, 15);
      }

      @Override
      public boolean isBorderOpaque() {
        return false;
      }
    });
    JPanel usernameContent = new JPanel(new BorderLayout(5, 10));
    usernameContent.setOpaque(false);
    JLabel currentUsernameTitleLabel = new JLabel("LIBRARY CARD HOLDER");
    currentUsernameTitleLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, Fonts.SIZE_SMALL));
    currentUsernameTitleLabel.setForeground(Colors.MEDIUM_WOOD);
    actualUsernameDisplayLabel = new JLabel();
    actualUsernameDisplayLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 18));
    actualUsernameDisplayLabel.setForeground(Colors.TEXT_PRIMARY);
    usernameContent.add(currentUsernameTitleLabel, BorderLayout.NORTH);
    usernameContent.add(actualUsernameDisplayLabel, BorderLayout.CENTER);
    usernamePanel.add(usernameContent, BorderLayout.CENTER);
    agbc.gridx = 0;
    agbc.gridy = 1;
    agbc.gridwidth = 3;
    agbc.weightx = 1.0;
    agbc.insets = new Insets(5, 0, 25, 0);
    accountSettingsPanel.add(usernamePanel, agbc);
    agbc.gridwidth = 1;
    agbc.weightx = 0;
    agbc.insets = new Insets(8, 10, 8, 10);

    JLabel changeUsernameLabel = new JLabel("New Username");
    changeUsernameLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 14));
    changeUsernameLabel.setForeground(Colors.TEXT_SECONDARY);
    agbc.gridx = 0;
    agbc.gridy = 2;
    agbc.anchor = GridBagConstraints.LINE_START;
    agbc.insets.right = 10;
    accountSettingsPanel.add(changeUsernameLabel, agbc);
    newUsernameField = createStyledTextField();
    agbc.gridx = 1;
    agbc.gridy = 2;
    agbc.gridwidth = 2;
    agbc.weightx = 1.0;
    agbc.insets.left = 0;
    agbc.insets.right = 0;
    accountSettingsPanel.add(newUsernameField, agbc);
    JLabel usernameHintLabel = new JLabel("Current password required to change username");
    styleHintLabel(usernameHintLabel);
    agbc.gridx = 1;
    agbc.gridy = 3;
    agbc.gridwidth = 2;
    agbc.anchor = GridBagConstraints.LINE_START;
    agbc.insets = new Insets(0, 0, 20, 0);
    accountSettingsPanel.add(usernameHintLabel, agbc);

    JPanel decorativeSeparator = new JPanel() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.LIGHT_WOOD);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
        int bookW = 15, bookH = 10, spacing = 60, numBooks = getWidth() / spacing;
        Color[] bookColors = { Colors.GOLD, Colors.MEDIUM_WOOD, Colors.BURGUNDY, Colors.EMERALD, Colors.LEATHER_DARK };
        for (int i = 0; i < numBooks; i++) {
          int bookX = i * spacing + spacing / 2 - bookW / 2;
          int bookY = getHeight() / 2 - bookH / 2;
          g2d.setColor(bookColors[i % bookColors.length]);
          Path2D.Float bookPath = new Path2D.Float();
          bookPath.moveTo(bookX, bookY + bookH);
          bookPath.lineTo(bookX, bookY);
          bookPath.lineTo(bookX + bookW / 2, bookY - 2);
          bookPath.lineTo(bookX + bookW, bookY);
          bookPath.lineTo(bookX + bookW, bookY + bookH);
          bookPath.lineTo(bookX + bookW / 2, bookY + bookH + 2);
          bookPath.closePath();
          g2d.fill(bookPath);
        }
        g2d.dispose();
      }
    };
    decorativeSeparator.setOpaque(false);
    decorativeSeparator.setPreferredSize(new Dimension(100, 20));
    agbc.gridx = 0;
    agbc.gridy = 4;
    agbc.gridwidth = 3;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets = new Insets(20, 0, 20, 0);
    accountSettingsPanel.add(decorativeSeparator, agbc);
    agbc.fill = GridBagConstraints.NONE;

    JLabel passwordSectionTitle = new JLabel("Change Password");
    passwordSectionTitle.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 18));
    passwordSectionTitle.setForeground(Colors.DARK_WOOD);
    agbc.gridx = 0;
    agbc.gridy = 5;
    agbc.gridwidth = 3;
    agbc.anchor = GridBagConstraints.LINE_START;
    agbc.insets = new Insets(0, 0, 15, 0);
    accountSettingsPanel.add(passwordSectionTitle, agbc);
    agbc.gridwidth = 1;
    agbc.weightx = 0;
    agbc.insets = new Insets(8, 0, 4, 10);
    agbc.anchor = GridBagConstraints.LINE_START;

    JLabel currentPasswordLabel = new JLabel("Current Password");
    currentPasswordLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 14));
    currentPasswordLabel.setForeground(Colors.TEXT_SECONDARY);
    agbc.gridx = 0;
    agbc.gridy = 6;
    accountSettingsPanel.add(currentPasswordLabel, agbc);
    currentPasswordField = createStyledPasswordField();
    agbc.gridx = 1;
    agbc.gridy = 6;
    agbc.weightx = 1.0;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets.right = 0;
    accountSettingsPanel.add(currentPasswordField, agbc);
    showCurrentPasswordCheckbox = new JCheckBox("Show");
    stylePasswordCheckbox(showCurrentPasswordCheckbox, currentPasswordField);
    agbc.gridx = 2;
    agbc.gridy = 6;
    agbc.weightx = 0.1;
    agbc.fill = GridBagConstraints.NONE;
    agbc.insets.left = 10;
    agbc.insets.right = 0;
    accountSettingsPanel.add(showCurrentPasswordCheckbox, agbc);
    JLabel currentPasswordHint = new JLabel("Required for any changes");
    styleHintLabel(currentPasswordHint);
    agbc.gridx = 1;
    agbc.gridy = 7;
    agbc.gridwidth = 2;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets = new Insets(0, 0, 15, 0);
    accountSettingsPanel.add(currentPasswordHint, agbc);

    agbc.gridwidth = 1;
    agbc.weightx = 0;
    agbc.insets = new Insets(8, 0, 4, 10);
    JLabel newPasswordLabel = new JLabel("New Password");
    newPasswordLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 14));
    newPasswordLabel.setForeground(Colors.TEXT_SECONDARY);
    agbc.gridx = 0;
    agbc.gridy = 8;
    accountSettingsPanel.add(newPasswordLabel, agbc);
    newPasswordField = createStyledPasswordField();
    agbc.gridx = 1;
    agbc.gridy = 8;
    agbc.weightx = 1.0;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets.right = 0;
    accountSettingsPanel.add(newPasswordField, agbc);
    showNewPasswordCheckbox = new JCheckBox("Show");
    stylePasswordCheckbox(showNewPasswordCheckbox, newPasswordField);
    agbc.gridx = 2;
    agbc.gridy = 8;
    agbc.weightx = 0.1;
    agbc.fill = GridBagConstraints.NONE;
    agbc.insets.left = 10;
    agbc.insets.right = 0;
    accountSettingsPanel.add(showNewPasswordCheckbox, agbc);
    JLabel newPasswordHint = new JLabel("Leave blank to keep current password");
    styleHintLabel(newPasswordHint);
    agbc.gridx = 1;
    agbc.gridy = 9;
    agbc.gridwidth = 2;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets = new Insets(0, 0, 15, 0);
    accountSettingsPanel.add(newPasswordHint, agbc);

    agbc.gridwidth = 1;
    agbc.weightx = 0;
    agbc.insets = new Insets(8, 0, 4, 10);
    JLabel confirmPasswordLabel = new JLabel("Confirm Password");
    confirmPasswordLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 14));
    confirmPasswordLabel.setForeground(Colors.TEXT_SECONDARY);
    agbc.gridx = 0;
    agbc.gridy = 10;
    accountSettingsPanel.add(confirmPasswordLabel, agbc);
    confirmNewPasswordField = createStyledPasswordField();
    agbc.gridx = 1;
    agbc.gridy = 10;
    agbc.weightx = 1.0;
    agbc.fill = GridBagConstraints.HORIZONTAL;
    agbc.insets.right = 0;
    accountSettingsPanel.add(confirmNewPasswordField, agbc);
    showConfirmPasswordCheckbox = new JCheckBox("Show");
    stylePasswordCheckbox(showConfirmPasswordCheckbox, confirmNewPasswordField);
    agbc.gridx = 2;
    agbc.gridy = 10;
    agbc.weightx = 0.1;
    agbc.fill = GridBagConstraints.NONE;
    agbc.insets.left = 10;
    agbc.insets.right = 0;
    accountSettingsPanel.add(showConfirmPasswordCheckbox, agbc);

    JButton saveAccountButton = createStyledButton("Update Account", Colors.SUCCESS);
    agbc.gridx = 0;
    agbc.gridy = 11;
    agbc.gridwidth = 3;
    agbc.anchor = GridBagConstraints.CENTER;
    agbc.fill = GridBagConstraints.NONE;
    agbc.weightx = 0;
    agbc.insets = new Insets(25, 0, 8, 0);
    accountSettingsPanel.add(saveAccountButton, agbc);
    saveAccountButton.addActionListener(e -> saveAccountChanges());

    mainArea.add(accountSettingsPanel);
    mainArea.add(Box.createRigidArea(new Dimension(0, 30)));

    systemSettingsContentPanel = createSystemSettingsPanel();
    systemSettingsContentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    mainArea.add(systemSettingsContentPanel);

    JScrollPane mainScrollPane = createStyledScrollPane(masterContentPanel);
    add(mainScrollPane, BorderLayout.CENTER);
  }

  private RoundedPanel createSystemSettingsPanel() {
    RoundedPanel panel = new RoundedPanel(15, Colors.PARCHMENT);
    panel.setLayout(new GridBagLayout());
    panel.setBorder(new EmptyBorder(25, 30, 25, 30));
    GridBagConstraints sgbc = new GridBagConstraints();
    sgbc.fill = GridBagConstraints.HORIZONTAL;
    sgbc.anchor = GridBagConstraints.WEST;
    sgbc.gridwidth = GridBagConstraints.REMAINDER;
    sgbc.weightx = 1.0;
    sgbc.insets = new Insets(0, 0, 0, 0);

    JPanel systemHeaderPanel = new JPanel(new BorderLayout());
    systemHeaderPanel.setOpaque(false);
    JLabel systemTitle = new JLabel("System Configuration");
    systemTitle.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 22));
    systemTitle.setForeground(Colors.DARK_WOOD);
    systemHeaderPanel.add(systemTitle, BorderLayout.CENTER);
    systemHeaderPanel.setBorder(new Border() {
      @Override
      public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.MEDIUM_WOOD);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(x, y + height - 1, x + width, y + height - 1);
        int bookX = x + width - 25, bookY = y + 5, bookW = 20, bookH = 15;
        g2d.setColor(Colors.EMERALD);
        g2d.fillRect(bookX, bookY, bookW, bookH);
        g2d.setColor(Colors.WHITE);
        g2d.fillRect(bookX + 2, bookY + 2, bookW - 4, bookH - 4);
        g2d.setColor(Colors.EMERALD.darker());
        g2d.fillRect(bookX, bookY, 3, bookH);
        g2d.dispose();
      }

      @Override
      public Insets getBorderInsets(Component c) {
        return new Insets(0, 0, 20, 0);
      }

      @Override
      public boolean isBorderOpaque() {
        return false;
      }
    });
    sgbc.gridy = 0;
    panel.add(systemHeaderPanel, sgbc);

    int currentY = 1;

    sgbc.insets = new Insets(0, 0, 10, 0);

    addSectionHeader(panel, sgbc, "Borrowing Rules", currentY++);
    sgbc.insets = new Insets(0, 0, 10, 0);

    JPanel studentPanel = createSettingsGroupPanel("Student Settings");
    studentBorrowLimitSpinner = createStyledSpinner();
    studentBorrowDaysSpinner = createStyledSpinner();
    addSettingRowToGroup(studentPanel, 0, "Borrow Limit:", studentBorrowLimitSpinner, "books");
    addSettingRowToGroup(studentPanel, 1, "Duration:", studentBorrowDaysSpinner, "days");
    sgbc.gridy = currentY++;
    panel.add(studentPanel, sgbc);

    JPanel facultyPanel = createSettingsGroupPanel("Faculty Settings");
    facultyBorrowLimitSpinner = createStyledSpinner();
    facultyBorrowDaysSpinner = createStyledSpinner();
    addSettingRowToGroup(facultyPanel, 0, "Borrow Limit:", facultyBorrowLimitSpinner, "books");
    addSettingRowToGroup(facultyPanel, 1, "Duration:", facultyBorrowDaysSpinner, "days");
    sgbc.gridy = currentY++;
    panel.add(facultyPanel, sgbc);

    JPanel adminPanel = createSettingsGroupPanel("Admin Staff Settings");
    adminBorrowLimitSpinner = createStyledSpinner();
    adminBorrowDaysSpinner = createStyledSpinner();
    addSettingRowToGroup(adminPanel, 0, "Borrow Limit:", adminBorrowLimitSpinner, "books");
    addSettingRowToGroup(adminPanel, 1, "Duration:", adminBorrowDaysSpinner, "days");
    sgbc.gridy = currentY++;
    panel.add(adminPanel, sgbc);

    JPanel loanPolicyPanel = createSettingsGroupPanel("Loan Sanctions");
    maxOverdueDaysSpinner = createStyledSpinner();
    SpinnerNumberModel maxOverdueModel = new SpinnerNumberModel(
        90,
        7,
        365,
        1);
    maxOverdueDaysSpinner.setModel(maxOverdueModel);
    addSettingRowToGroup(loanPolicyPanel, 0, "Max Overdue Lock:", maxOverdueDaysSpinner, "days");
    sgbc.gridy = currentY++;

    panel.add(loanPolicyPanel, sgbc);

    addSectionHeader(panel, sgbc, "Fees & Fines", currentY++);
    sgbc.insets = new Insets(0, 0, 10, 0);

    JPanel feesPanel = createSettingsGroupPanel("Fee Configuration");
    overdueFinePerDayField = createStyledFormattedTextField();
    borrowFeeField = createStyledFormattedTextField();
    addSettingRowToGroup(feesPanel, 0, "Overdue Fine:", overdueFinePerDayField, "per day");
    addSettingRowToGroup(feesPanel, 1, "Borrow Fee:", borrowFeeField, "per item");
    sgbc.gridy = currentY++;

    panel.add(feesPanel, sgbc);

    addSectionHeader(panel, sgbc, "Data Management", currentY++);
    JPanel backupRestorePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
    backupRestorePanel.setOpaque(false);
    JButton backupDataButton = createStyledButton("Create Backup", Colors.WARNING);
    backupDataButton.addActionListener(e -> backupData());
    backupRestorePanel.add(backupDataButton);
    JButton restoreDataButton = createStyledButton("Restore from Backup", Colors.ERROR);
    restoreDataButton.addActionListener(e -> restoreData());
    backupRestorePanel.add(restoreDataButton);
    sgbc.gridy = currentY++;
    sgbc.insets = new Insets(5, 0, 20, 0);
    sgbc.fill = GridBagConstraints.NONE;
    sgbc.anchor = GridBagConstraints.CENTER;
    panel.add(backupRestorePanel, sgbc);
    sgbc.fill = GridBagConstraints.HORIZONTAL;
    sgbc.anchor = GridBagConstraints.WEST;

    JButton saveSystemSettingsButton = createStyledButton("Save System Configuration", Colors.EMERALD);
    JPanel sysButtonOuterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    sysButtonOuterPanel.setOpaque(false);
    sysButtonOuterPanel.add(saveSystemSettingsButton);
    sgbc.gridy = currentY++;
    sgbc.gridwidth = GridBagConstraints.REMAINDER;
    sgbc.anchor = GridBagConstraints.CENTER;
    sgbc.fill = GridBagConstraints.NONE;
    sgbc.insets = new Insets(25, 0, 10, 0);
    panel.add(sysButtonOuterPanel, sgbc);
    saveSystemSettingsButton.addActionListener(e -> saveSystemSettings());

    return panel;
  }

  private class ModernScrollBarUI extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
      this.thumbColor = Colors.MEDIUM_WOOD;
      this.trackColor = new Color(Colors.LIGHT_WOOD.getRed(), Colors.LIGHT_WOOD.getGreen(), Colors.LIGHT_WOOD.getBlue(),
          100);
      this.scrollBarWidth = 8;
    }

    @Override
    protected JButton createDecreaseButton(int o) {
      return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int o) {
      return createZeroButton();
    }

    private JButton createZeroButton() {
      JButton b = new JButton();
      b.setPreferredSize(new Dimension(0, 0));
      b.setMinimumSize(new Dimension(0, 0));
      b.setMaximumSize(new Dimension(0, 0));
      return b;
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
      if (thumbBounds.isEmpty() || !scrollbar.isEnabled())
        return;
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(thumbColor);
      g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 1, thumbBounds.width - 2, thumbBounds.height - 2, 8, 8);
      g2.dispose();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(trackColor);
      g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
      g2.dispose();
    }
  }

  public void onPanelShown() {
    loadUserData();
    boolean isHead = isHeadLibrarian();
    if (isHead) {
      loadSystemSettings();
    }
    if (systemSettingsContentPanel != null) {
      systemSettingsContentPanel.setVisible(isHead);
    }

    SwingUtilities.invokeLater(() -> {
      if (this.getParent() != null) {
        this.getParent().revalidate();
        this.getParent().repaint();
      } else {
        this.revalidate();
        this.repaint();
      }
    });
  }

  private void loadUserData() {
    if (DataManager.currentUser != -1 && actualUsernameDisplayLabel != null) {
      actualUsernameDisplayLabel.setText(DataManager.usernames.get(DataManager.currentUser));
      if (newUsernameField != null)
        newUsernameField.setText("");
      if (currentPasswordField != null) {
        currentPasswordField.setText("");
        if (showCurrentPasswordCheckbox != null) {
          showCurrentPasswordCheckbox.setSelected(false);
          togglePasswordVisibility(currentPasswordField, false);
        }
      }
      if (newPasswordField != null) {
        newPasswordField.setText("");
        if (showNewPasswordCheckbox != null) {
          showNewPasswordCheckbox.setSelected(false);
          togglePasswordVisibility(newPasswordField, false);
        }
      }
      if (confirmNewPasswordField != null) {
        confirmNewPasswordField.setText("");
        if (showConfirmPasswordCheckbox != null) {
          showConfirmPasswordCheckbox.setSelected(false);
          togglePasswordVisibility(confirmNewPasswordField, false);
        }
      }
    } else if (actualUsernameDisplayLabel != null) {
      actualUsernameDisplayLabel.setText("N/A (Not Logged In)");
    }
  }

  private void loadSystemSettings() {

    if (!isHeadLibrarian() || studentBorrowLimitSpinner == null || maxOverdueDaysSpinner == null) {
      return;
    }
    studentBorrowLimitSpinner.setValue(DataManager.studentBorrowLimit);
    facultyBorrowLimitSpinner.setValue(DataManager.facultyBorrowLimit);
    adminBorrowLimitSpinner.setValue(DataManager.administrationBorrowLimit);
    studentBorrowDaysSpinner.setValue(DataManager.studentBorrowDays);
    facultyBorrowDaysSpinner.setValue(DataManager.facultyBorrowDays);
    adminBorrowDaysSpinner.setValue(DataManager.adminBorrowDays);
    overdueFinePerDayField.setValue(DataManager.overdueFinePerDay);
    borrowFeeField.setValue(DataManager.borrowFee);
    maxOverdueDaysSpinner.setValue(DataManager.maxOverdueDays);
  }

  private void saveAccountChanges() {
    if (currentPasswordField == null || newUsernameField == null || newPasswordField == null
        || confirmNewPasswordField == null) {
      System.err.println("SettingsPanel: Account settings fields not fully initialized.");
      return;
    }
    String newUsername = newUsernameField.getText().trim();
    String currentPasswordStr = new String(currentPasswordField.getPassword());
    String newPasswordStr = new String(newPasswordField.getPassword());
    String confirmNewPasswordStr = new String(confirmNewPasswordField.getPassword());
    int currentUserIndex = DataManager.currentUser;

    if (currentUserIndex == -1) {
      JOptionPane.showMessageDialog(this, "No user logged in.", "Error", JOptionPane.ERROR_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
      return;
    }
    boolean wantsToChangeUsername = !newUsername.isEmpty()
        && !newUsername.equals(DataManager.usernames.get(currentUserIndex));
    boolean wantsToChangePassword = !newPasswordStr.isEmpty();

    if (!wantsToChangeUsername && !wantsToChangePassword) {
      JOptionPane.showMessageDialog(this, "No changes to save.", "Information", JOptionPane.INFORMATION_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.INFO_PATH, 24, 24));
      return;
    }
    if (currentPasswordStr.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Please enter your current password to make any changes.",
          "Authentication Required", JOptionPane.WARNING_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 24, 24));
      currentPasswordField.requestFocusInWindow();
      return;
    }
    if (!DataManager.passwords.get(currentUserIndex).equals(currentPasswordStr)) {
      JOptionPane.showMessageDialog(this, "Incorrect current password.", "Authentication Error",
          JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
      currentPasswordField.setText("");
      currentPasswordField.requestFocusInWindow();
      return;
    }
    if (wantsToChangePassword) {

      if (newPasswordStr.length() < 6) {
        JOptionPane.showMessageDialog(this, "New password must be at least 6 characters long.", "Validation Error",
            JOptionPane.WARNING_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 24, 24));
        newPasswordField.requestFocusInWindow();
        return;
      }
      if (!newPasswordStr.equals(confirmNewPasswordStr)) {
        JOptionPane.showMessageDialog(this, "New passwords do not match.", "Validation Error",
            JOptionPane.WARNING_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 24, 24));
        newPasswordField.setText("");
        confirmNewPasswordField.setText("");
        newPasswordField.requestFocusInWindow();
        return;
      }
    }
    if (wantsToChangeUsername) {
      for (int i = 0; i < DataManager.usernames.size(); i++) {
        if (i != currentUserIndex && DataManager.usernames.get(i).equalsIgnoreCase(newUsername)) {
          JOptionPane.showMessageDialog(this, "Username '" + newUsername + "' already exists.", "Error",
              JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
          newUsernameField.requestFocusInWindow();
          return;
        }
      }
      DataManager.usernames.set(currentUserIndex, newUsername);
    }
    if (wantsToChangePassword) {
      DataManager.passwords.set(currentUserIndex, newPasswordStr);
    }
    FileManager.saveUsers();
    JOptionPane.showMessageDialog(this, "Account settings updated successfully!", "Success",
        JOptionPane.INFORMATION_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 24, 24));
    loadUserData();
    if (app != null && app.getContentPanel() != null)
      app.getContentPanel().refreshSidePanelUserInfo();
  }

  private void saveSystemSettings() {

    if (studentBorrowLimitSpinner == null || maxOverdueDaysSpinner == null) {
      System.err.println("SettingsPanel: System settings fields not fully initialized.");
      return;
    }
    try {
      DataManager.studentBorrowLimit = (Integer) studentBorrowLimitSpinner.getValue();
      DataManager.facultyBorrowLimit = (Integer) facultyBorrowLimitSpinner.getValue();
      DataManager.administrationBorrowLimit = (Integer) adminBorrowLimitSpinner.getValue();
      DataManager.studentBorrowDays = (Integer) studentBorrowDaysSpinner.getValue();
      DataManager.facultyBorrowDays = (Integer) facultyBorrowDaysSpinner.getValue();
      DataManager.adminBorrowDays = (Integer) adminBorrowDaysSpinner.getValue();

      Object fineValueObj = overdueFinePerDayField.getValue();
      DataManager.overdueFinePerDay = (fineValueObj instanceof Number) ? ((Number) fineValueObj).doubleValue()
          : Double.parseDouble(String.valueOf(fineValueObj));
      Object feeValueObj = borrowFeeField.getValue();
      DataManager.borrowFee = (feeValueObj instanceof Number) ? ((Number) feeValueObj).doubleValue()
          : Double.parseDouble(String.valueOf(feeValueObj));

      DataManager.maxOverdueDays = (Integer) maxOverdueDaysSpinner.getValue();

      if (DataManager.overdueFinePerDay < 0 || DataManager.borrowFee < 0 || DataManager.maxOverdueDays <= 0) {
        JOptionPane.showMessageDialog(this, "Fees and fines cannot be negative. Max overdue days must be positive.",
            "Validation Error", JOptionPane.WARNING_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 24, 24));
        return;
      }
      FileManager.saveSettings();
      JOptionPane.showMessageDialog(this, "System settings updated successfully!", "Success",
          JOptionPane.INFORMATION_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 24, 24));
      loadSystemSettings();
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this, "Invalid number format for fees/fines: " + ex.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(this, "Error saving system settings: " + ex.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
      ex.printStackTrace();
    }
  }

  private void backupData() {
    int confirmation = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to create a backup of all library data?\nThis will create a timestamped copy in the 'data' directory.",
        "Confirm Backup", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.INFO_PATH, 24, 24));
    if (confirmation == JOptionPane.YES_OPTION) {
      FileManager.createBackup();
      JOptionPane.showMessageDialog(this, "Data backup created successfully!", "Backup Complete",
          JOptionPane.INFORMATION_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 24, 24));
    }
  }

  private void restoreData() {
    JFileChooser fileChooser = new JFileChooser("./data/");
    fileChooser.setDialogTitle("Select Backup Directory to Restore From");
    fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
    fileChooser.setAcceptAllFileFilterUsed(false);

    if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      String backupDir = fileChooser.getSelectedFile().getAbsolutePath();
      if (!fileChooser.getSelectedFile().getName().startsWith("backup_")) {
        JOptionPane.showMessageDialog(this,
            "The selected directory does not appear to be a valid backup folder.\nBackup folders are typically named 'backup_YYYYMMDD_HHMMSS'.",
            "Invalid Backup Folder", JOptionPane.WARNING_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 24, 24));
        return;
      }
      int confirmation = JOptionPane.showConfirmDialog(this,
          "<html><body style='width: 300px;'><b>WARNING:</b> Restoring from a backup will OVERWRITE all current library data (users, books, transactions, settings).<br><br>This action CANNOT be undone.<br><br>Are you absolutely sure you want to proceed?</body></html>",
          "Confirm Data Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 32, 32));

      if (confirmation == JOptionPane.YES_OPTION) {
        boolean success = FileManager.restoreFromBackup(backupDir);
        if (success) {
          JOptionPane.showMessageDialog(this,
              "Data restored successfully from '" + fileChooser.getSelectedFile().getName()
                  + "'.\nPlease restart the application for all changes to take full effect.",
              "Restore Complete", JOptionPane.INFORMATION_MESSAGE,
              ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 24, 24));
          onPanelShown();
          if (app != null && app.getContentPanel() != null) {
            app.getContentPanel().refreshSidePanelUserInfo();
            app.getContentPanel().navigateTo("Dashboard");
          }
        } else {
          JOptionPane.showMessageDialog(this,
              "Failed to restore data from '" + fileChooser.getSelectedFile().getName()
                  + "'. Check console for errors.",
              "Restore Failed", JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 24, 24));
        }
      }
    }
  }
}
