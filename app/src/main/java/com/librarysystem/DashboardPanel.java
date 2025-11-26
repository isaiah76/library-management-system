package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet; 
import java.util.Set; 
import java.util.concurrent.TimeUnit;

public class DashboardPanel extends JPanel {

  private static final int DASHBOARD_CARD_ICON_SIZE = 36;
  private static ImageIcon BOOK_IMG_DASHBOARD;
  private static ImageIcon USERS_IMG_DASHBOARD;
  private static ImageIcon BORROWED_IMG_DASHBOARD_CARD;
  private static ImageIcon FINES_IMG_DASHBOARD;
  private static ImageIcon WARNING_IMG_DASHBOARD; 
  private static ImageIcon USER_LOCK_IMG_DASHBOARD; 
  private JPanel cardsContainerPanel;

  static {
    try {
      BOOK_IMG_DASHBOARD = ImageLoader.loadScaledImage(ImageLoader.BOOK_PATH, DASHBOARD_CARD_ICON_SIZE,
          DASHBOARD_CARD_ICON_SIZE);
      USERS_IMG_DASHBOARD = ImageLoader.loadScaledImage(ImageLoader.USERS_PATH, DASHBOARD_CARD_ICON_SIZE,
          DASHBOARD_CARD_ICON_SIZE);
      BORROWED_IMG_DASHBOARD_CARD = ImageLoader.loadScaledImage(ImageLoader.EXCHANGE3_PATH, DASHBOARD_CARD_ICON_SIZE,
          DASHBOARD_CARD_ICON_SIZE);
      WARNING_IMG_DASHBOARD = ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DASHBOARD_CARD_ICON_SIZE,
          DASHBOARD_CARD_ICON_SIZE);
      FINES_IMG_DASHBOARD = ImageLoader.loadScaledImage(ImageLoader.FINES_PATH, DASHBOARD_CARD_ICON_SIZE,
          DASHBOARD_CARD_ICON_SIZE);
      try {
        USER_LOCK_IMG_DASHBOARD = ImageLoader.loadScaledImage(ImageLoader.USERWARN_PATH, DASHBOARD_CARD_ICON_SIZE,
            DASHBOARD_CARD_ICON_SIZE);
        if (USER_LOCK_IMG_DASHBOARD == null)
          USER_LOCK_IMG_DASHBOARD = WARNING_IMG_DASHBOARD;
      } catch (Exception e) {
        System.err.println(
            "DashboardPanel: USER_LOCK_PATH icon not found or error loading, using fallback. " + e.getMessage());
        USER_LOCK_IMG_DASHBOARD = WARNING_IMG_DASHBOARD; 
      }

    } catch (NoClassDefFoundError e) {
      System.err.println(
          "DashboardPanel Error: ImageLoader, Colors, or Fonts class/constants not found. Check classpath and definitions. Using placeholders.");
      BOOK_IMG_DASHBOARD = USERS_IMG_DASHBOARD = BORROWED_IMG_DASHBOARD_CARD = WARNING_IMG_DASHBOARD = FINES_IMG_DASHBOARD = USER_LOCK_IMG_DASHBOARD = null;
    } catch (Exception e) {
      System.err.println("Error loading dashboard card images: " + e.getMessage());
      BOOK_IMG_DASHBOARD = USERS_IMG_DASHBOARD = BORROWED_IMG_DASHBOARD_CARD = WARNING_IMG_DASHBOARD = FINES_IMG_DASHBOARD = USER_LOCK_IMG_DASHBOARD = null;
    }
  }

  public DashboardPanel() {
    initComponents();
    addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        if (DashboardPanel.this.isShowing() && DashboardPanel.this.getWidth() > 0) {
          SwingUtilities.invokeLater(DashboardPanel.this::refreshDashboardStatsVisualsOnly);
        }
      }
    });
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
    JLabel titleLabel = new JLabel("Dashboard");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(Colors.PARCHMENT);
    JLabel subtitleLabel = new JLabel("Overview of library statistics and activity.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));
    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);
    headerPanel.add(textPanel, BorderLayout.WEST);
    JLabel reportIcon = new JLabel(ImageLoader.loadScaledImage(ImageLoader.BAR_CHART_PATH, 48, 48));
    reportIcon.setBorder(new EmptyBorder(0, 20, 0, 0));
    headerPanel.add(reportIcon, BorderLayout.EAST);
    headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return headerPanel;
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

  private void initComponents() {
    setLayout(new BorderLayout(0, 0));
    setBackground(Colors.BACKGROUND);
    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);
    JPanel mainContentAreaWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    mainContentAreaWrapper.setOpaque(false);
    mainContentAreaWrapper.setBorder(new EmptyBorder(25, 30, 25, 30));
    cardsContainerPanel = new JPanel(new GridBagLayout());
    cardsContainerPanel.setOpaque(false);
    mainContentAreaWrapper.add(cardsContainerPanel);
    JScrollPane scrollPane = createStyledScrollPane(mainContentAreaWrapper);
    add(scrollPane, BorderLayout.CENTER);
  }

  private void refreshDashboardStatsVisualsOnly() {
    if (cardsContainerPanel == null) {
      System.err.println("DashboardPanel: cardsContainerPanel is null. Cannot refresh stats.");
      return;
    }
    cardsContainerPanel.removeAll(); 

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(15, 15, 15, 15);
    gbc.anchor = GridBagConstraints.NORTHWEST;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    gbc.weighty = 0;

    int availableWidth = 0;
    Container scrollPaneViewport = SwingUtilities.getAncestorOfClass(JViewport.class, cardsContainerPanel);
    if (scrollPaneViewport != null) {
      availableWidth = scrollPaneViewport.getWidth();
    } else if (cardsContainerPanel.getParent() != null) {
      availableWidth = cardsContainerPanel.getParent().getWidth();
      if (cardsContainerPanel.getParent().getLayout() instanceof FlowLayout) {
        Insets parentInsets = cardsContainerPanel.getParent().getInsets();
        availableWidth -= (parentInsets.left + parentInsets.right);
      }
    }
    if (availableWidth <= 0) {
      availableWidth = this.getWidth() - (getInsets().left + getInsets().right) - (30 + 30); 
    }
    if (availableWidth <= 0)
      availableWidth = 800; 

    int cardPreferredWidth = 370;
    int effectiveCardWidth = cardPreferredWidth + gbc.insets.left + gbc.insets.right;
    int cardsPerRow = Math.max(1, availableWidth / effectiveCardWidth);

    JPanel[] cardsToDisplay = new JPanel[] {
        dashboardCard(BOOK_IMG_DASHBOARD, "Book Collection",
            (DataManager.bookIds != null ? DataManager.bookIds.size() : 0) + " Titles ("
                + (DataManager.bookAmounts != null ? DataManager.bookAmounts.stream().mapToInt(Integer::intValue).sum()
                    : 0)
                + " Copies)",
            (DataManager.availableAmount != null
                ? DataManager.availableAmount.stream().mapToInt(Integer::intValue).sum()
                : 0) + " Available / "
                + ((DataManager.bookAmounts != null && DataManager.availableAmount != null)
                    ? (DataManager.bookAmounts.stream().mapToInt(Integer::intValue).sum()
                        - DataManager.availableAmount.stream().mapToInt(Integer::intValue).sum())
                    : 0)
                + " Unavailable",
            Colors.INFO),
        dashboardCard(USERS_IMG_DASHBOARD, "Active Members",
            (DataManager.memberIds != null ? DataManager.memberIds.size() : 0) + " Total Members",
            countMemberType("Student") + " Students, " + countMemberType("Faculty") + " Faculty, "
                + countMemberType("Administration") + " Admin",
            Colors.MEDIUM_WOOD),
        dashboardCard(BORROWED_IMG_DASHBOARD_CARD, "Books Currently Borrowed",
            countActiveBorrows() + " Books", 
            "Status: Borrowed or Overdue",
            Colors.SUCCESS),
        createOutstandingFinesCard(), 
        createFinesCollectedCard(), 
        createMembersBlockedByOverdueCard() 
    };

    for (int i = 0; i < cardsToDisplay.length; i++) {
      gbc.gridx = i % cardsPerRow;
      gbc.gridy = i / cardsPerRow;
      gbc.gridwidth = 1;
      cardsContainerPanel.add(cardsToDisplay[i], gbc);
    }

    gbc.gridx = 0;
    gbc.gridy = (cardsToDisplay.length + cardsPerRow - 1) / cardsPerRow; 
    gbc.weightx = 1.0; 
    gbc.weighty = 1.0; 
    gbc.gridwidth = cardsPerRow; 
    gbc.fill = GridBagConstraints.BOTH;
    cardsContainerPanel.add(Box.createGlue(), gbc);

    cardsContainerPanel.revalidate();
    cardsContainerPanel.repaint();
    if (cardsContainerPanel.getParent() != null) {
      cardsContainerPanel.getParent().revalidate();
      cardsContainerPanel.getParent().repaint();
      if (cardsContainerPanel.getParent().getParent() instanceof JViewport) {
        JScrollPane scroller = (JScrollPane) cardsContainerPanel.getParent().getParent().getParent();
        if (scroller != null) {
          scroller.revalidate();
          scroller.repaint();
        }
      }
    }
  }

  private int countMemberType(String typeToCount) {
    if (DataManager.memberTypes == null)
      return 0;
    int count = 0;
    for (String type : DataManager.memberTypes) {
      if (typeToCount.equalsIgnoreCase(type))
        count++;
    }
    return count;
  }

  private int countActiveBorrows() {
    if (DataManager.transactionStatuses == null)
      return 0;
    int count = 0;
    for (String status : DataManager.transactionStatuses) {
      if ("Borrowed".equalsIgnoreCase(status) || "Overdue".equalsIgnoreCase(status)) {
        count++;
      }
    }
    return count;
  }

  private JPanel createOutstandingFinesCard() {
    int overdueBookCount = 0; 
    double totalActualOutstandingFineAmount = 0;

    if (DataManager.transactionIds != null) {
      for (int i = 0; i < DataManager.transactionIds.size(); i++) {
        if (DataManager.finesPaid.size() > i && !DataManager.finesPaid.get(i) &&
            DataManager.transactionFines.size() > i && DataManager.transactionAmountPaid.size() > i) {
          double fineOwed = DataManager.transactionFines.get(i);
          double finePaid = DataManager.transactionAmountPaid.get(i);
          totalActualOutstandingFineAmount += Math.max(0, fineOwed - finePaid);
        }

        String status = DataManager.transactionStatuses.get(i);
        if ("Overdue".equalsIgnoreCase(status)) {
          overdueBookCount++;
        }
      }
    }
    return dashboardCard(WARNING_IMG_DASHBOARD, "Fines & Overdues",
        String.format("₱%.2f Total Unpaid", totalActualOutstandingFineAmount),
        overdueBookCount + " Books Currently Overdue", 
        Colors.ERROR);
  }

  private JPanel createFinesCollectedCard() {
    double totalActualMoneyCollected = 0;
    if (DataManager.transactionFines != null && DataManager.finesPaid != null
        && DataManager.transactionAmountPaid != null) {
      for (int i = 0; i < DataManager.transactionFines.size(); i++) {
        if (DataManager.finesPaid.size() > i && DataManager.finesPaid.get(i) &&
            DataManager.transactionAmountPaid.size() > i) {
          totalActualMoneyCollected += DataManager.transactionAmountPaid.get(i);
        }
      }
    }
    return dashboardCard(FINES_IMG_DASHBOARD, "Total Money Collected",
        String.format("₱%.2f Collected", totalActualMoneyCollected),
        "From all settled fine transactions",
        Colors.GOLD);
  }

  private JPanel createMembersBlockedByOverdueCard() {
    Set<String> blockedMemberIds = new HashSet<>();
    LocalDate now = LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE; 
    long maxOverdueMillis = TimeUnit.DAYS.toMillis(DataManager.maxOverdueDays);

    if (DataManager.transactionIds != null && DataManager.memberIds != null) {
      for (int i = 0; i < DataManager.transactionIds.size(); i++) {
        String memberId = DataManager.transactionMemberIds.get(i);
        if (blockedMemberIds.contains(memberId)) {
          continue;
        }

        String status = DataManager.transactionStatuses.get(i);
        if (("Borrowed".equalsIgnoreCase(status) || "Overdue".equalsIgnoreCase(status))) {
          if (DataManager.transactionDueDates.size() > i) {
            String dueDateStr = DataManager.transactionDueDates.get(i);
            if (dueDateStr != null && !dueDateStr.isEmpty() && !dueDateStr.equalsIgnoreCase("N/A")) {
              try {
                LocalDate dueDate = LocalDate.parse(dueDateStr, formatter);
                long dueMillis = dueDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                long currentMillis = now.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

                if (currentMillis > dueMillis) { 
                  long overdueDurationMillis = currentMillis - dueMillis;
                  if (overdueDurationMillis > maxOverdueMillis) {
                    blockedMemberIds.add(memberId);
                  }
                }
              } catch (DateTimeParseException e) {
                System.err.println("Dashboard (Blocked Check): Could not parse due date: " + dueDateStr + " for TX ID "
                    + DataManager.transactionIds.get(i) + " - " + e.getMessage());
              }
            }
          }
        }
      }
    }
    return dashboardCard(USER_LOCK_IMG_DASHBOARD, "Members Blocked",
        blockedMemberIds.size() + " Members",
        "Due to items overdue by >" + DataManager.maxOverdueDays + " days",
        Colors.WARNING);
  }

  private JPanel dashboardCard(ImageIcon icon, String title, String value, String subtitle, Color accentColor) {
    JPanel card = new JPanel(new BorderLayout(12, 0));
    card.setBackground(Colors.PARCHMENT);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18))));
    Dimension cardSize = new Dimension(370, 170); 
    card.setPreferredSize(cardSize);
    card.setMinimumSize(cardSize); 
    card.setMaximumSize(cardSize); 

    JPanel iconPanel = new JPanel() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30)); 
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2d.dispose();
      }
    };
    iconPanel.setOpaque(false); 
    iconPanel.setPreferredSize(new Dimension(DASHBOARD_CARD_ICON_SIZE + 24, DASHBOARD_CARD_ICON_SIZE + 24));
    iconPanel.setLayout(new GridBagLayout()); 
    JLabel iconLabel = new JLabel();
    if (icon != null && icon.getIconWidth() > 0) {
      iconLabel.setIcon(icon);
    } else { 
      iconLabel.setText("!");
      iconLabel.setFont(Fonts.TITLE_ITALIC.deriveFont(Font.BOLD, DASHBOARD_CARD_ICON_SIZE - 4));
      iconLabel.setForeground(accentColor);
    }
    iconPanel.add(iconLabel);

    JPanel textContentPanel = new JPanel();
    textContentPanel.setLayout(new BoxLayout(textContentPanel, BoxLayout.Y_AXIS));
    textContentPanel.setOpaque(false); 

    JLabel titleLabelCard = new JLabel(title);
    titleLabelCard.setFont(Fonts.TITLE);
    titleLabelCard.setForeground(Colors.TEXT_PRIMARY);
    titleLabelCard.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel valueLabel = new JLabel(value);
    valueLabel.setFont(Fonts.HEADER);
    valueLabel.setForeground(accentColor);
    valueLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
    valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel subtitleLabelCard = new JLabel(
        "<html><body style='width: 220px;'>" + subtitle.replace(" | ", "<br>") + "</body></html>"); 
    subtitleLabelCard.setFont(Fonts.SMALL);
    subtitleLabelCard.setForeground(Colors.TEXT_SECONDARY);
    subtitleLabelCard.setAlignmentX(Component.LEFT_ALIGNMENT);

    textContentPanel.add(titleLabelCard);
    textContentPanel.add(Box.createVerticalStrut(5));
    textContentPanel.add(valueLabel);
    textContentPanel.add(Box.createVerticalStrut(6));
    textContentPanel.add(subtitleLabelCard);

    card.add(iconPanel, BorderLayout.WEST);
    card.add(textContentPanel, BorderLayout.CENTER);
    card.setCursor(Cursor.getDefaultCursor()); 
    return card;
  }

  public void onPanelShown() {
    System.out.println("DashboardPanel.onPanelShown called.");
    Runnable refreshAction = () -> {
      if (this.isShowing() && this.getWidth() > 0 && this.getHeight() > 0) {
        System.out.println("DashboardPanel: Updating overdue transaction statuses...");
        boolean statusesUpdated = DataManager.updateOverdueStatusesGlobally();
        if (statusesUpdated) {
          System.out.println("DashboardPanel: Transaction statuses were updated by global check.");
        } else {
          System.out.println("DashboardPanel: No transaction statuses required global updating.");
        }

        System.out.println("DashboardPanel: Refreshing dashboard visuals...");
        refreshDashboardStatsVisualsOnly(); 
      }
    };

    SwingUtilities.invokeLater(() -> {
      if (this.isShowing() && this.getWidth() > 0 && this.getHeight() > 0) {
        refreshAction.run();
      } else {
        System.out.println("DashboardPanel.onPanelShown: Panel not fully ready. Scheduling refresh with Timer.");
        Timer timer = new Timer(100, e -> {
          if (this.isShowing() && this.getWidth() > 0 && this.getHeight() > 0) {
            refreshAction.run(); 
            ((Timer) e.getSource()).stop();
            System.out.println("DashboardPanel: Refresh via Timer successful.");
          }
        });
        timer.setRepeats(true); 
        timer.start();

        new Timer(2000, e -> { 
          if (timer.isRunning()) {
            timer.stop();
            System.out.println("DashboardPanel: Fallback Timer stopped after timeout.");
            if (this.isShowing() && this.getWidth() > 0 && this.getHeight() > 0 && !timer.isRunning()) { 
            }
          }
        }).start();
      }
    });
  }

  private static class ModernScrollBarUI extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
      this.thumbColor = Colors.MEDIUM_WOOD;
      this.trackColor = new Color(Colors.LIGHT_WOOD.getRed(), Colors.LIGHT_WOOD.getGreen(), Colors.LIGHT_WOOD.getBlue(),
          100); 
      this.scrollBarWidth = 8; 
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
      return createZeroButton(); 
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
      return createZeroButton(); 
    }

    private JButton createZeroButton() {
      JButton button = new JButton();
      Dimension zeroDim = new Dimension(0, 0);
      button.setPreferredSize(zeroDim);
      button.setMinimumSize(zeroDim);
      button.setMaximumSize(zeroDim);
      return button;
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
      if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
        return;
      }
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
}
