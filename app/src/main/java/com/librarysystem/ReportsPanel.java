package com.librarysystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ReportsPanel extends JPanel {

  public static final Color[] CHART_COLORS = {
      Colors.BURGUNDY,
      Colors.MEDIUM_WOOD,
      Colors.GOLD,
      Colors.LEATHER_MEDIUM,
      Colors.EMERALD,
      Colors.LIGHT_WOOD,
      Colors.ERROR,
      Colors.DARK_WOOD.brighter()
  };

  public static final int CARD_RADIUS = 15;
  private static final int CARD_PADDING = 20;
  private static final int CHART_BAR_MAX_ITEMS = 7;
  private static final int TABLE_VISIBLE_ROWS = 5;
  private static final int HEADER_ICON_SIZE = 48;
  private final String CURRENCY_FALLBACK_FONT = "Arial";

  private App app;
  private JPanel dashboardContainer;
  private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

  private DefaultTableModel mostBorrowedTableModel;
  private JTable mostBorrowedTable;
  private HorizontalBarChartPanel mostBorrowedChartPanel;
  private JLabel mostBorrowedSummaryLabel;

  private VerticalBarChartPanel genrePopularityChartPanel;
  private JLabel genrePopularitySummaryLabel;

  private DefaultTableModel inventoryTableModel;
  private JTable inventoryTable;
  private PieChartPanel inventoryPieChartPanel;
  private JLabel inventorySummaryStatsValueLabel;

  private DefaultTableModel overdueBooksTableModel;
  private JTable overdueBooksTable;
  private JLabel overdueSummaryLabel;

  private JLabel finesAccruedValueLabel, finesPaidValueLabel, finesOutstandingValueLabel, finesRateValueLabel;
  private PieChartPanel finesPieChartPanel;

  public ReportsPanel(App app) {
    this.app = app;
    initComponents();
  }

  private String formatCurrencyForLabel(double amount) {
    String formattedAmount = String.format("%.2f", amount);

    return "<html><font face='" + CURRENCY_FALLBACK_FONT + "'>\u20B1</font>" + formattedAmount + "</html>";
  }

  private void initComponents() {
    setLayout(new BorderLayout());
    setBackground(Colors.BACKGROUND);

    JPanel headerPanel = createHeaderPanel();

    dashboardContainer = new JPanel();
    dashboardContainer.setLayout(new BoxLayout(dashboardContainer, BoxLayout.Y_AXIS));
    dashboardContainer.setBackground(Colors.BACKGROUND);
    dashboardContainer.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

    dashboardContainer.add(createMostBorrowedBooksReportPanel());
    dashboardContainer.add(Box.createRigidArea(new Dimension(0, 25)));

    JPanel rowPanel1 = new JPanel(new GridLayout(1, 2, 25, 0));
    rowPanel1.setOpaque(false);
    rowPanel1.add(createGenrePopularityReportPanel());
    rowPanel1.add(createFinesSummaryReportPanel());
    dashboardContainer.add(rowPanel1);
    dashboardContainer.add(Box.createRigidArea(new Dimension(0, 25)));

    dashboardContainer.add(createInventorySummaryReportPanel());
    dashboardContainer.add(Box.createRigidArea(new Dimension(0, 25)));
    dashboardContainer.add(createOverdueBooksReportPanel());

    JScrollPane mainScrollPane = new JScrollPane(dashboardContainer);
    mainScrollPane.setBorder(BorderFactory.createEmptyBorder());
    mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    mainScrollPane.setBackground(Colors.BACKGROUND);
    mainScrollPane.getViewport().setBackground(Colors.BACKGROUND);
    mainScrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());

    add(headerPanel, BorderLayout.NORTH);
    add(mainScrollPane, BorderLayout.CENTER);
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JLabel titleLabel = new JLabel("Reports");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER));
    titleLabel.setForeground(Colors.PARCHMENT);

    JLabel subtitleLabel = new JLabel(
        "Statistics and insights into library activity and collection status.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));

    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);

    headerPanel.add(textPanel, BorderLayout.WEST);

    ImageIcon headerIconImg = ImageLoader.loadScaledImage(ImageLoader.BAR_CHART_PATH, HEADER_ICON_SIZE,
        HEADER_ICON_SIZE);
    if (headerIconImg == null) {
      headerIconImg = ImageLoader.loadScaledImage(ImageLoader.INFO_PATH, HEADER_ICON_SIZE, HEADER_ICON_SIZE);
    }

    if (headerIconImg != null) {
      JLabel iconLabel = new JLabel(headerIconImg);
      iconLabel.setBorder(new EmptyBorder(0, 0, 0, 10));
      headerPanel.add(iconLabel, BorderLayout.EAST);
    }
    return headerPanel;
  }

  public void onPanelShown() {
    System.out.println("ReportsPanel is now visible.");

    System.out.println("ReportsPanel: Updating overdue transaction statuses...");
    boolean statusesUpdated = DataManager.updateOverdueStatusesGlobally();
    if (statusesUpdated) {
      System.out.println("ReportsPanel: Transaction statuses were updated by global check.");
    } else {
      System.out.println("ReportsPanel: No transaction statuses required global updating for reports.");
    }

    loadAllReportData();
  }

  private void loadAllReportData() {
    SwingUtilities.invokeLater(() -> {
      System.out.println("ReportsPanel: Loading all report data...");
      loadMostBorrowedBooksData();
      loadGenrePopularityData();
      loadInventorySummaryData();
      loadOverdueBooksData();
      loadFinesSummaryData();

      if (dashboardContainer != null) {
        dashboardContainer.revalidate();
        dashboardContainer.repaint();
      }
      System.out.println("ReportsPanel: All report data loaded and panel refreshed.");
    });
  }

  private JPanel createSectionPanel(String title) {
    RoundedPanel sectionPanel = new RoundedPanel(CARD_RADIUS, Colors.PARCHMENT);
    sectionPanel.setLayout(new BorderLayout());
    sectionPanel.setBorder(BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 22));
    titleLabel.setForeground(Colors.DARK_WOOD);
    titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
    sectionPanel.add(titleLabel, BorderLayout.NORTH);
    return sectionPanel;
  }

  private JPanel createMostBorrowedBooksReportPanel() {
    JPanel sectionPanel = createSectionPanel("Most Borrowed Books");
    mostBorrowedChartPanel = new HorizontalBarChartPanel(new ArrayList<>());
    mostBorrowedChartPanel.setChartColors(CHART_COLORS);
    mostBorrowedChartPanel.setPreferredSize(new Dimension(0, 230));
    mostBorrowedChartPanel.setBackground(Colors.WHITE);

    String[] columnNames = { "#", "Title", "ID", "Borrows" };
    mostBorrowedTableModel = new DefaultTableModel(columnNames, 0) {
      @Override
      public boolean isCellEditable(int r, int c) {
        return false;
      }
    };
    mostBorrowedTable = new JTable(mostBorrowedTableModel);
    styleTable(mostBorrowedTable, false);
    JScrollPane tableScrollPane = new JScrollPane(mostBorrowedTable);
    tableScrollPane.getViewport().setBackground(Colors.WHITE);
    int tableHeight = TABLE_VISIBLE_ROWS * mostBorrowedTable.getRowHeight()
        + mostBorrowedTable.getTableHeader().getPreferredSize().height + 4;
    tableScrollPane.setPreferredSize(new Dimension(0, tableHeight));
    tableScrollPane.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1));

    mostBorrowedSummaryLabel = createSummaryStatisticLabel("");
    JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
    contentPanel.setOpaque(false);
    contentPanel.add(mostBorrowedChartPanel, BorderLayout.NORTH);
    contentPanel.add(tableScrollPane, BorderLayout.CENTER);
    contentPanel.add(mostBorrowedSummaryLabel, BorderLayout.SOUTH);
    sectionPanel.add(contentPanel, BorderLayout.CENTER);
    return sectionPanel;
  }

  private void loadMostBorrowedBooksData() {
    Map<String, Integer> bookBorrowCounts = new HashMap<>();
    Map<String, String> bookIdToTitleMap = new HashMap<>();
    long totalBorrowsOfAllBooks = 0;

    if (DataManager.copyIds == null || DataManager.parentBookIds == null || DataManager.timesBorrowed == null ||
        DataManager.bookTitles == null || DataManager.bookIds == null) {
      if (mostBorrowedSummaryLabel != null)
        mostBorrowedSummaryLabel.setText("Data not available.");
      if (mostBorrowedChartPanel != null)
        mostBorrowedChartPanel.setData(new ArrayList<>());
      if (mostBorrowedTableModel != null)
        mostBorrowedTableModel.setRowCount(0);
      return;
    }

    for (int i = 0; i < DataManager.copyIds.size(); i++) {
      if (i >= DataManager.parentBookIds.size() || i >= DataManager.timesBorrowed.size())
        continue;

      String parentBookId = DataManager.parentBookIds.get(i);
      int timesBorrowed = DataManager.timesBorrowed.get(i);
      bookBorrowCounts.put(parentBookId, bookBorrowCounts.getOrDefault(parentBookId, 0) + timesBorrowed);
      totalBorrowsOfAllBooks += timesBorrowed;

      if (!bookIdToTitleMap.containsKey(parentBookId)) {
        int bookIdx = DataManager.findBook(parentBookId);
        if (bookIdx != -1 && bookIdx < DataManager.bookTitles.size()) {
          bookIdToTitleMap.put(parentBookId, DataManager.bookTitles.get(bookIdx));
        } else {
          bookIdToTitleMap.put(parentBookId, "[Unknown Title: " + parentBookId + "]");
        }
      }
    }

    List<Map.Entry<String, Integer>> sortedBooks = bookBorrowCounts.entrySet().stream()
        .filter(entry -> entry.getValue() > 0)
        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
            .thenComparing(entry -> bookIdToTitleMap.getOrDefault(entry.getKey(), "")))
        .collect(Collectors.toList());

    List<ChartData> chartData = new ArrayList<>();
    if (mostBorrowedTableModel != null)
      mostBorrowedTableModel.setRowCount(0);
    int rank = 1;
    for (Map.Entry<String, Integer> entry : sortedBooks) {
      String title = bookIdToTitleMap.getOrDefault(entry.getKey(), "[Unknown Title]");
      if (rank <= CHART_BAR_MAX_ITEMS) {
        chartData.add(new ChartData(title, entry.getValue(), CHART_COLORS[(rank - 1) % CHART_COLORS.length]));
      }
      if (mostBorrowedTableModel != null && rank <= TABLE_VISIBLE_ROWS) {
        mostBorrowedTableModel.addRow(new Object[] { rank, title, entry.getKey(), entry.getValue() });
      }
      rank++;
    }

    if (mostBorrowedChartPanel != null)
      mostBorrowedChartPanel.setData(chartData);
    if (mostBorrowedSummaryLabel != null)
      mostBorrowedSummaryLabel.setText(String.format(
          "Top %d titles displayed. Total distinct titles borrowed: %d. Total borrow instances: %d.",
          Math.min(CHART_BAR_MAX_ITEMS, sortedBooks.size()), sortedBooks.size(), totalBorrowsOfAllBooks));
  }

  private JPanel createGenrePopularityReportPanel() {
    JPanel sectionPanel = createSectionPanel("Genre Popularity");
    genrePopularityChartPanel = new VerticalBarChartPanel(new ArrayList<>());
    genrePopularityChartPanel.setChartColors(CHART_COLORS);
    genrePopularityChartPanel.setPreferredSize(new Dimension(0, 250));
    genrePopularityChartPanel.setBackground(Colors.WHITE);

    genrePopularitySummaryLabel = createSummaryStatisticLabel("");

    JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
    contentPanel.setOpaque(false);
    contentPanel.add(genrePopularityChartPanel, BorderLayout.CENTER);
    contentPanel.add(genrePopularitySummaryLabel, BorderLayout.SOUTH);
    sectionPanel.add(contentPanel, BorderLayout.CENTER);
    return sectionPanel;
  }

  private void loadGenrePopularityData() {
    Map<String, Integer> genreBorrowCounts = new HashMap<>();
    long totalGenreTagsInBorrows = 0;

    if (DataManager.transactionIds == null || DataManager.transactionCopyIds == null ||
        DataManager.parentBookIds == null || DataManager.bookGenres == null || DataManager.copyIds == null ||
        DataManager.bookIds == null) {
      if (genrePopularitySummaryLabel != null)
        genrePopularitySummaryLabel.setText("Data not available.");
      if (genrePopularityChartPanel != null)
        genrePopularityChartPanel.setData(new ArrayList<>());
      return;
    }

    for (int i = 0; i < DataManager.transactionIds.size(); i++) {
      if (i >= DataManager.transactionCopyIds.size())
        continue;
      String copyId = DataManager.transactionCopyIds.get(i);
      int copyIdx = DataManager.findCopy(copyId);

      if (copyIdx != -1 && copyIdx < DataManager.parentBookIds.size()) {
        String parentBookId = DataManager.parentBookIds.get(copyIdx);
        int bookIdx = DataManager.findBook(parentBookId);

        if (bookIdx != -1 && bookIdx < DataManager.bookGenres.size()) {
          String genresString = DataManager.bookGenres.get(bookIdx);
          if (genresString != null && !genresString.isEmpty() && !genresString.equalsIgnoreCase("N/A")) {
            String[] genres = genresString.split(",");
            for (String genre : genres) {
              String trimmedGenre = genre.trim();
              if (!trimmedGenre.isEmpty()) {
                genreBorrowCounts.put(trimmedGenre, genreBorrowCounts.getOrDefault(trimmedGenre, 0) + 1);
                totalGenreTagsInBorrows++;
              }
            }
          }
        }
      }
    }

    List<Map.Entry<String, Integer>> sortedGenres = genreBorrowCounts.entrySet().stream()
        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
        .collect(Collectors.toList());

    List<ChartData> chartData = new ArrayList<>();
    int count = 0;
    for (Map.Entry<String, Integer> entry : sortedGenres) {
      if (count < CHART_BAR_MAX_ITEMS) {
        chartData.add(new ChartData(entry.getKey(), entry.getValue(), CHART_COLORS[count % CHART_COLORS.length]));
      } else {
        break;
      }
      count++;
    }
    if (genrePopularityChartPanel != null)
      genrePopularityChartPanel.setData(chartData);
    if (genrePopularitySummaryLabel != null)
      genrePopularitySummaryLabel.setText(String.format(
          "Popularity based on %d genre mentions in borrowed books. Top %d genres shown.",
          totalGenreTagsInBorrows, chartData.size()));
  }

  private JPanel createInventorySummaryReportPanel() {
    JPanel sectionPanel = createSectionPanel("Book Inventory Overview");
    inventoryPieChartPanel = new PieChartPanel(new ArrayList<>());
    inventoryPieChartPanel.setChartColors(new Color[] { Colors.SUCCESS, Colors.WARNING, Colors.ERROR });
    inventoryPieChartPanel.setPreferredSize(new Dimension(200, 200));
    inventoryPieChartPanel.setBackground(Colors.WHITE);

    inventorySummaryStatsValueLabel = new JLabel("Loading...");
    inventorySummaryStatsValueLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.PLAIN, Fonts.SIZE_SMALL - 1));
    inventorySummaryStatsValueLabel.setForeground(Colors.TEXT_PRIMARY);
    inventorySummaryStatsValueLabel.setVerticalAlignment(SwingConstants.TOP);
    inventorySummaryStatsValueLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

    String[] columnNames = { "Title", "ID", "Total", "Available", "On Loan", "% Avail." };
    inventoryTableModel = new DefaultTableModel(columnNames, 0) {
      @Override
      public boolean isCellEditable(int r, int c) {
        return false;
      }
    };
    inventoryTable = new JTable(inventoryTableModel);
    styleTable(inventoryTable, true);
    JScrollPane tableScrollPane = new JScrollPane(inventoryTable);
    tableScrollPane.getViewport().setBackground(Colors.WHITE);
    int tableHeight = TABLE_VISIBLE_ROWS * inventoryTable.getRowHeight()
        + inventoryTable.getTableHeader().getPreferredSize().height + 4;
    tableScrollPane.setPreferredSize(new Dimension(0, tableHeight));
    tableScrollPane.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1));

    JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
    leftPanel.setOpaque(false);
    leftPanel.add(inventoryPieChartPanel, BorderLayout.CENTER);
    leftPanel.add(inventorySummaryStatsValueLabel, BorderLayout.SOUTH);
    leftPanel.setPreferredSize(new Dimension(240, 0));

    JPanel contentPanel = new JPanel(new BorderLayout(20, 0));
    contentPanel.setOpaque(false);
    contentPanel.add(leftPanel, BorderLayout.WEST);
    contentPanel.add(tableScrollPane, BorderLayout.CENTER);
    sectionPanel.add(contentPanel, BorderLayout.CENTER);
    return sectionPanel;
  }

  private void loadInventorySummaryData() {
    if (inventoryTableModel != null)
      inventoryTableModel.setRowCount(0);

    if (DataManager.bookIds == null || DataManager.bookTitles == null || DataManager.bookAmounts == null
        || DataManager.availableAmount == null) {
      if (inventorySummaryStatsValueLabel != null)
        inventorySummaryStatsValueLabel.setText("Data not available.");
      if (inventoryPieChartPanel != null)
        inventoryPieChartPanel.setData(new ArrayList<>());
      return;
    }

    int grandTotalCopies = 0, grandTotalAvailable = 0, grandTotalNotAvailable = 0;
    int distinctTitles = DataManager.bookIds.size();

    for (int i = 0; i < distinctTitles; i++) {
      if (i >= DataManager.bookTitles.size() || i >= DataManager.bookAmounts.size()
          || i >= DataManager.availableAmount.size())
        continue;

      String title = DataManager.bookTitles.get(i);
      String bookId = DataManager.bookIds.get(i);
      int totalCopies = DataManager.bookAmounts.get(i);
      int availableCopies = DataManager.availableAmount.get(i);
      int notAvailableCopies = totalCopies - availableCopies;
      double percentAvailable = totalCopies > 0 ? ((double) availableCopies / totalCopies) * 100 : 0;

      if (inventoryTableModel != null) {
        inventoryTableModel.addRow(new Object[] {
            title, bookId, totalCopies, availableCopies, notAvailableCopies, String.format("%.1f%%", percentAvailable)
        });
      }
      grandTotalCopies += totalCopies;
      grandTotalAvailable += availableCopies;
      grandTotalNotAvailable += notAvailableCopies;
    }

    List<ChartData> pieData = new ArrayList<>();
    if (grandTotalCopies > 0) {
      pieData.add(new ChartData("Available", grandTotalAvailable, Colors.SUCCESS));
      pieData.add(new ChartData("Not Available", grandTotalNotAvailable, Colors.WARNING));
    }

    if (inventoryPieChartPanel != null)
      inventoryPieChartPanel.setData(pieData);
    if (inventorySummaryStatsValueLabel != null) {
      String summaryHtml = String.format(
          "<html><div style='padding-top:10px; line-height: 1.4;'>" +
              "<b style='color:rgb(%d,%d,%d); font-size:%dpt;'>Overall Collection:</b><br>" +
              "&bull; Distinct Titles: <b style='color:rgb(%d,%d,%d);'>%d</b><br>" +
              "&bull; Total Copies: <b style='color:rgb(%d,%d,%d);'>%d</b><br>" +
              "&bull; Available: <b style='color:rgb(%d,%d,%d);'>%d</b> (%s)<br>" +
              "&bull; Not Available: <b style='color:rgb(%d,%d,%d);'>%d</b> (%s)</div></html>",
          Colors.DARK_WOOD.getRed(), Colors.DARK_WOOD.getGreen(), Colors.DARK_WOOD.getBlue(), (Fonts.SIZE_SMALL),
          Colors.TEXT_PRIMARY.getRed(), Colors.TEXT_PRIMARY.getGreen(), Colors.TEXT_PRIMARY.getBlue(), distinctTitles,
          Colors.TEXT_PRIMARY.getRed(), Colors.TEXT_PRIMARY.getGreen(), Colors.TEXT_PRIMARY.getBlue(), grandTotalCopies,
          Colors.SUCCESS.getRed(), Colors.SUCCESS.getGreen(), Colors.SUCCESS.getBlue(), grandTotalAvailable,
          String.format("%.1f%%", grandTotalCopies > 0 ? (double) grandTotalAvailable / grandTotalCopies * 100 : 0),
          Colors.WARNING.getRed(), Colors.WARNING.getGreen(), Colors.WARNING.getBlue(), grandTotalNotAvailable,
          String.format("%.1f%%", grandTotalCopies > 0 ? (double) grandTotalNotAvailable / grandTotalCopies * 100 : 0));
      inventorySummaryStatsValueLabel.setText(summaryHtml);
    }
  }

  private JPanel createOverdueBooksReportPanel() {
    JPanel sectionPanel = createSectionPanel("Currently Overdue Books");
    String[] columnNames = { "Book Title", "Copy ID", "Member", "Due Date", "Days Overdue" };
    overdueBooksTableModel = new DefaultTableModel(columnNames, 0) {
      @Override
      public boolean isCellEditable(int r, int c) {
        return false;
      }
    };
    overdueBooksTable = new JTable(overdueBooksTableModel);
    styleTable(overdueBooksTable, true);
    JScrollPane tableScrollPane = new JScrollPane(overdueBooksTable);
    tableScrollPane.getViewport().setBackground(Colors.WHITE);
    int tableHeight = TABLE_VISIBLE_ROWS * overdueBooksTable.getRowHeight()
        + overdueBooksTable.getTableHeader().getPreferredSize().height + 4;
    tableScrollPane.setPreferredSize(new Dimension(0, tableHeight));
    tableScrollPane.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1));

    overdueSummaryLabel = createSummaryStatisticLabel("");
    JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
    contentPanel.setOpaque(false);
    contentPanel.add(tableScrollPane, BorderLayout.CENTER);
    contentPanel.add(overdueSummaryLabel, BorderLayout.SOUTH);
    sectionPanel.add(contentPanel, BorderLayout.CENTER);
    return sectionPanel;
  }

  private void loadOverdueBooksData() {
    if (overdueBooksTableModel != null)
      overdueBooksTableModel.setRowCount(0);

    if (DataManager.transactionIds == null || DataManager.transactionStatuses == null
        || DataManager.transactionDueDates == null ||
        DataManager.transactionCopyIds == null || DataManager.transactionMemberIds == null) {
      if (overdueSummaryLabel != null)
        overdueSummaryLabel.setText("Data not available.");
      return;
    }

    Date today = new Date();
    int overdueCount = 0;
    long totalDaysOverdueSum = 0;

    for (int i = 0; i < DataManager.transactionIds.size(); i++) {
      if (i >= DataManager.transactionStatuses.size() || i >= DataManager.transactionDueDates.size() ||
          i >= DataManager.transactionCopyIds.size() || i >= DataManager.transactionMemberIds.size()) {
        continue;
      }

      String status = DataManager.transactionStatuses.get(i);
      if ("Overdue".equalsIgnoreCase(status)) {
        String dueDateStr = DataManager.transactionDueDates.get(i);
        try {
          Date dueDate = dateFormat.parse(dueDateStr);
          long diffMillis = today.getTime() - dueDate.getTime();
          long daysOverdue = TimeUnit.MILLISECONDS.toDays(diffMillis);
          daysOverdue = Math.max(0, daysOverdue);

          String copyId = DataManager.transactionCopyIds.get(i);
          String memberId = DataManager.transactionMemberIds.get(i);
          String bookTitle = getBookTitleForCopy(copyId);
          String memberName = getMemberName(memberId);

          if (overdueBooksTableModel != null) {
            overdueBooksTableModel.addRow(new Object[] { bookTitle, copyId, memberName, dueDateStr, daysOverdue });
          }
          overdueCount++;
          totalDaysOverdueSum += daysOverdue;

        } catch (ParseException e) {
          System.err.println("ReportsPanel (Overdue): Error parsing due date '" + dueDateStr + "': " + e.getMessage());
        }
      }
    }
    double avgDaysOverdue = overdueCount > 0 ? (double) totalDaysOverdueSum / overdueCount : 0;
    if (overdueSummaryLabel != null)
      overdueSummaryLabel.setText(String.format(
          "Total Items Currently Overdue: %d. Average Days Overdue: %.1f.", overdueCount, avgDaysOverdue));
  }

  private JPanel createFinesSummaryReportPanel() {
    JPanel sectionPanel = createSectionPanel("Fines & Collections");
    finesPieChartPanel = new PieChartPanel(new ArrayList<>());
    finesPieChartPanel.setChartColors(new Color[] { Colors.GOLD, Colors.ERROR });
    finesPieChartPanel.setPreferredSize(new Dimension(180, 180));
    finesPieChartPanel.setBackground(Colors.WHITE);

    finesAccruedValueLabel = new JLabel(formatCurrencyForLabel(0.00));
    styleValueLabel(finesAccruedValueLabel, false, Fonts.SIZE_BODY + 2, Colors.TEXT_PRIMARY);
    finesPaidValueLabel = new JLabel(formatCurrencyForLabel(0.00));
    styleValueLabel(finesPaidValueLabel, false, Fonts.SIZE_BODY, Colors.TEXT_PRIMARY);
    finesOutstandingValueLabel = new JLabel(formatCurrencyForLabel(0.00));
    styleValueLabel(finesOutstandingValueLabel, true, Fonts.SIZE_BODY, Colors.ERROR);
    finesRateValueLabel = new JLabel("0%");
    styleValueLabel(finesRateValueLabel, false, Fonts.SIZE_BODY, Colors.TEXT_PRIMARY);

    JPanel textSummaryPanel = new JPanel();
    textSummaryPanel.setLayout(new BoxLayout(textSummaryPanel, BoxLayout.Y_AXIS));
    textSummaryPanel.setOpaque(false);
    textSummaryPanel.setBorder(new EmptyBorder(0, 0, 0, 10));

    textSummaryPanel.add(createDetailRow("Total Accrued:", finesAccruedValueLabel));
    textSummaryPanel.add(Box.createRigidArea(new Dimension(0, 8)));
    textSummaryPanel.add(createDetailRow("Total Paid:", finesPaidValueLabel));
    textSummaryPanel.add(Box.createRigidArea(new Dimension(0, 8)));
    textSummaryPanel.add(createDetailRow("Outstanding:", finesOutstandingValueLabel));
    textSummaryPanel.add(Box.createRigidArea(new Dimension(0, 12)));
    textSummaryPanel.add(createDetailRow("Collection Rate:", finesRateValueLabel));

    JPanel contentPanel = new JPanel(new BorderLayout(20, 0));
    contentPanel.setOpaque(false);
    contentPanel.add(textSummaryPanel, BorderLayout.CENTER);
    contentPanel.add(finesPieChartPanel, BorderLayout.EAST);
    sectionPanel.add(contentPanel, BorderLayout.CENTER);
    return sectionPanel;
  }

  private void styleValueLabel(JLabel valueLabel, boolean isError, int fontSize, Color defaultColor) {
    valueLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, fontSize));
    valueLabel.setForeground(isError ? Colors.ERROR : defaultColor);
    valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
  }

  private JPanel createDetailRow(String labelText, JLabel valueComponent) {
    JPanel panel = new JPanel(new BorderLayout(5, 0));
    panel.setOpaque(false);
    JLabel staticLabel = new JLabel(labelText);
    staticLabel.setFont(new Font(Fonts.SANS_FAMILY, Font.PLAIN, Fonts.SIZE_SMALL));
    staticLabel.setForeground(Colors.TEXT_SECONDARY);
    panel.add(staticLabel, BorderLayout.WEST);
    panel.add(valueComponent, BorderLayout.CENTER);
    return panel;
  }

  private void loadFinesSummaryData() {
    String zeroCurrency = formatCurrencyForLabel(0.00);
    if (DataManager.transactionIds == null || DataManager.transactionFines == null
        || DataManager.transactionAmountPaid == null) {
      if (finesAccruedValueLabel != null)
        finesAccruedValueLabel.setText(zeroCurrency);
      if (finesPaidValueLabel != null)
        finesPaidValueLabel.setText(zeroCurrency);
      if (finesOutstandingValueLabel != null)
        finesOutstandingValueLabel.setText(zeroCurrency);
      if (finesRateValueLabel != null)
        finesRateValueLabel.setText("0%");
      if (finesPieChartPanel != null)
        finesPieChartPanel.setData(new ArrayList<>());
      return;
    }

    double totalAccrued = 0, totalActuallyPaid = 0;
    for (int i = 0; i < DataManager.transactionIds.size(); i++) {
      if (i >= DataManager.transactionFines.size() || i >= DataManager.transactionAmountPaid.size())
        continue;

      double fineAmount = DataManager.transactionFines.get(i);
      totalAccrued += fineAmount;
      totalActuallyPaid += DataManager.transactionAmountPaid.get(i);
    }
    totalActuallyPaid = Math.min(totalActuallyPaid, totalAccrued);

    double totalOutstanding = Math.max(0, totalAccrued - totalActuallyPaid);
    double collectionRate = totalAccrued > 0.009 ? (totalActuallyPaid / totalAccrued) * 100 : 0;
    collectionRate = Math.min(collectionRate, 100.0);

    if (finesAccruedValueLabel != null)
      finesAccruedValueLabel.setText(formatCurrencyForLabel(totalAccrued));
    if (finesPaidValueLabel != null)
      finesPaidValueLabel.setText(formatCurrencyForLabel(totalActuallyPaid));
    if (finesOutstandingValueLabel != null)
      finesOutstandingValueLabel.setText(formatCurrencyForLabel(totalOutstanding));
    if (finesRateValueLabel != null)
      finesRateValueLabel.setText(String.format("%.1f%%", collectionRate));

    List<ChartData> pieData = new ArrayList<>();
    if (totalAccrued > 0.009) {
      pieData.add(new ChartData("Paid", totalActuallyPaid, Colors.GOLD));
      if (totalOutstanding > 0.009) {
        pieData.add(new ChartData("Outstanding", totalOutstanding, Colors.ERROR));
      }
    } else {
      pieData.add(new ChartData("No Fines Data", 1, Colors.LIGHT_WOOD));
    }
    if (finesPieChartPanel != null)
      finesPieChartPanel.setData(pieData);
  }

  private String getBookTitleForCopy(String copyId) {
    if (DataManager.copyIds == null)
      return "[Data N/A]";
    int copyIdx = DataManager.findCopy(copyId);
    if (copyIdx != -1) {
      if (DataManager.parentBookIds == null || copyIdx >= DataManager.parentBookIds.size())
        return "[Parent ID N/A]";
      String parentBookId = DataManager.parentBookIds.get(copyIdx);
      int bookIdx = DataManager.findBook(parentBookId);
      if (bookIdx != -1) {
        if (DataManager.bookTitles == null || bookIdx >= DataManager.bookTitles.size())
          return "[Title N/A]";
        return DataManager.bookTitles.get(bookIdx);
      }
      return "[Book N/A for " + parentBookId + "]";
    }
    return "[Copy ID " + copyId + " N/A]";
  }

  private String getMemberName(String memberId) {
    if (DataManager.memberIds == null)
      return "[Data N/A]";
    int memberIdx = DataManager.findMember(memberId);
    if (memberIdx != -1) {
      if (DataManager.memberNames == null || memberIdx >= DataManager.memberNames.size())
        return "[Name N/A]";
      return DataManager.memberNames.get(memberIdx);
    }
    return "[Member ID " + memberId + " N/A]";
  }

  private JLabel createSummaryStatisticLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font(Fonts.SANS_FAMILY, Font.ITALIC, Fonts.SIZE_SMALL));
    label.setForeground(Colors.TEXT_SECONDARY);
    label.setBorder(new EmptyBorder(10, 5, 5, 5));
    label.setHorizontalAlignment(SwingConstants.CENTER);
    return label;
  }

  private void styleTable(JTable table, boolean enableSorter) {
    table.setFont(Fonts.BODY_REGULAR);
    table.setForeground(Colors.TEXT_PRIMARY);
    table.setRowHeight(28);
    table.setGridColor(Colors.MEDIUM_WOOD.darker());
    table.setShowGrid(true);
    table.setIntercellSpacing(new Dimension(0, 0));
    table.setSelectionBackground(Colors.SELECTED);
    table.setSelectionForeground(Colors.WHITE);

    table.getTableHeader().setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, Fonts.SIZE_BODY));
    table.getTableHeader().setBackground(Colors.TABLE_HEADER);
    table.getTableHeader().setForeground(Colors.WHITE);
    table.getTableHeader().setReorderingAllowed(false);
    table.getTableHeader().setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.DARK_WOOD),
        new EmptyBorder(6, 8, 6, 8)));

    table.setDefaultRenderer(Object.class, new ModernTableCellRenderer(
        Colors.WHITE,
        Colors.TABLE_ROW_ALT));

    if (enableSorter && table.getModel() instanceof DefaultTableModel) {
      TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) table.getModel());
      table.setRowSorter(sorter);
    }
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
}
