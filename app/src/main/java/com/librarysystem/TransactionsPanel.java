package com.librarysystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Pattern;

public class TransactionsPanel extends JPanel {

  private App app;
  private JTable transactionsTable;
  private DefaultTableModel tableModel;
  private JTextField searchField;
  private JComboBox<String> statusFilterComboBox;
  private JButton payFineButton;
  private TableRowSorter<DefaultTableModel> sorter;

  private static final int BUTTON_ICON_SIZE = 18;
  private static final int HEADER_ICON_SIZE = 48;
  private static final int DIALOG_ICON_SIZE = 32;

  private final String CURRENCY_FALLBACK_FONT = "Arial";

  private final String[] COLUMN_NAMES = {
      "Transaction ID", "Book Title", "Copy ID", "Member Name", "Member ID",
      "Borrow Date", "Due Date", "Return Date", "Status",
      "Total Fine", "Amount Paid", "Amount Unpaid", "Fines Paid?"
  };

  static final int TX_ID_COL = 0;
  static final int BOOK_TITLE_COL = 1;
  static final int COPY_ID_COL = 2;
  static final int MEMBER_NAME_COL = 3;
  static final int MEMBER_ID_COL = 4;
  static final int STATUS_COL = 8;
  static final int TOTAL_FINE_COL = 9;
  static final int AMOUNT_PAID_COL = 10;
  static final int AMOUNT_DUE_COL = 11;
  static final int FINE_SETTLED_COL = 12;

  public TransactionsPanel(App app) {
    this.app = app;
    initComponents();
  }

  private String getCurrencySymbolPlain() {
    return "\u20B1";
  }

  private String formatCellCurrencyHTML(double amount, Color fgColor) {
    String hexColor = String.format("#%02x%02x%02x", fgColor.getRed(), fgColor.getGreen(), fgColor.getBlue());
    String formattedAmount = String.format("%.2f", amount);
    return "<html><body style='margin:0; padding:0;'><span style='font-family:\"" + CURRENCY_FALLBACK_FONT
        + "\"; color:" + hexColor + ";'>\u20B1" + formattedAmount + "</span></body></html>";
  }

  private String formatDialogCurrencySpan(double amount, Color fgColor) {
    String hexColor = String.format("#%02x%02x%02x", fgColor.getRed(), fgColor.getGreen(), fgColor.getBlue());
    String formattedAmount = String.format("%.2f", amount);
    return "<span style='font-family:\"" + CURRENCY_FALLBACK_FONT
        + "\"; color:" + hexColor + ";'>\u20B1" + formattedAmount + "</span>";
  }

  private void initComponents() {
    setLayout(new BorderLayout(0, 0));
    setBackground(Colors.BACKGROUND);

    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);

    JPanel mainContentWrapper = new JPanel(new BorderLayout(15, 15));
    mainContentWrapper.setOpaque(false);
    mainContentWrapper.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JPanel filterPanel = createFilterPanel();
    mainContentWrapper.add(filterPanel, BorderLayout.NORTH);

    JPanel tablePanel = createTablePanel();
    mainContentWrapper.add(tablePanel, BorderLayout.CENTER);

    JPanel actionPanel = createActionPanel();
    mainContentWrapper.add(actionPanel, BorderLayout.SOUTH);

    add(mainContentWrapper, BorderLayout.CENTER);
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
    JLabel titleLabel = new JLabel("Library Transactions");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(Colors.PARCHMENT);
    JLabel subtitleLabel = new JLabel("Browse and manage all borrowing records.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));
    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);
    headerPanel.add(textPanel, BorderLayout.WEST);
    ImageIcon headerIconImg = ImageLoader.loadScaledImage(ImageLoader.EXCHANGE_PATH, HEADER_ICON_SIZE,
        HEADER_ICON_SIZE);
    if (headerIconImg != null) {
      JLabel iconLabel = new JLabel(headerIconImg);
      iconLabel.setBorder(new EmptyBorder(0, 0, 0, 10));
      headerPanel.add(iconLabel, BorderLayout.EAST);
    }
    return headerPanel;
  }

  private JPanel createFilterPanel() {
    JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    filterPanel.setOpaque(false);
    filterPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

    JLabel searchLabel = new JLabel("Search:");
    searchLabel.setFont(Fonts.BODY_BOLD);
    searchLabel.setForeground(Colors.TEXT_SECONDARY);
    filterPanel.add(searchLabel);

    searchField = new JTextField(25);
    searchField.putClientProperty("JTextField.placeholderText", "Transaction ID, Book, Member...");
    searchField.setFont(Fonts.BODY_REGULAR);
    searchField.setForeground(Colors.TEXT_PRIMARY);
    searchField.setBackground(Colors.WHITE);
    searchField.setCaretColor(Colors.TEXT_PRIMARY);
    searchField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    searchField.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        filterTable();
      }

      public void removeUpdate(DocumentEvent e) {
        filterTable();
      }

      public void changedUpdate(DocumentEvent e) {
        filterTable();
      }
    });
    filterPanel.add(searchField);

    JLabel statusFilterLabel = new JLabel("Status:");
    statusFilterLabel.setFont(Fonts.BODY_BOLD);
    statusFilterLabel.setForeground(Colors.TEXT_SECONDARY);
    filterPanel.add(statusFilterLabel);

    String[] statuses = {
        "All Statuses", "Borrowed", "Overdue", "Returned",
        "Unpaid", "Paid", "Damaged", "Lost"
    };
    statusFilterComboBox = new JComboBox<>(statuses);
    statusFilterComboBox.setFont(Fonts.BODY_REGULAR);
    statusFilterComboBox.setForeground(Colors.TEXT_PRIMARY);
    statusFilterComboBox.setBackground(Colors.WHITE);
    statusFilterComboBox.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD));
    statusFilterComboBox.setPreferredSize(new Dimension(200, searchField.getPreferredSize().height));
    statusFilterComboBox.addActionListener(e -> filterTable());
    filterPanel.add(statusFilterComboBox);

    return filterPanel;
  }

  private JPanel createTablePanel() {
    JPanel tablePanel = new JPanel(new BorderLayout());
    tablePanel.setOpaque(false);

    tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }

      @Override
      public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
          case TOTAL_FINE_COL:
          case AMOUNT_PAID_COL:
          case AMOUNT_DUE_COL:
            return Double.class;
          default:
            return String.class;
        }
      }
    };
    transactionsTable = new JTable(tableModel);
    transactionsTable.setFont(Fonts.BODY_REGULAR);
    transactionsTable.setRowHeight(28);
    transactionsTable.setGridColor(Colors.LIGHT_WOOD);
    transactionsTable.setShowGrid(true);
    transactionsTable.setSelectionBackground(Colors.SELECTED);
    transactionsTable.setSelectionForeground(Colors.TEXT_PRIMARY);
    transactionsTable.setAutoCreateRowSorter(true);
    sorter = (TableRowSorter<DefaultTableModel>) transactionsTable.getRowSorter();

    transactionsTable.getTableHeader().setFont(Fonts.TABLE_HEADER);
    transactionsTable.getTableHeader().setBackground(Colors.TABLE_HEADER);
    transactionsTable.getTableHeader().setForeground(Colors.PARCHMENT);
    transactionsTable.getTableHeader().setReorderingAllowed(false);
    transactionsTable.getTableHeader().setPreferredSize(new Dimension(0, 35));

    try {
      transactionsTable.setDefaultRenderer(Object.class, new AlternatingRowRenderer(
          Colors.BACKGROUND, Colors.TABLE_ROW_ALT, Colors.TEXT_PRIMARY, this::formatCellCurrencyHTML));
      transactionsTable.setDefaultRenderer(Double.class, new AlternatingRowRenderer(
          Colors.BACKGROUND, Colors.TABLE_ROW_ALT, Colors.TEXT_PRIMARY, this::formatCellCurrencyHTML));
      transactionsTable.getTableHeader().setDefaultRenderer(new CustomTableHeaderRenderer(
          transactionsTable.getTableHeader().getDefaultRenderer(),
          Fonts.TABLE_HEADER, Colors.PARCHMENT, Colors.TABLE_HEADER));
    } catch (Exception e) {
      System.err.println("TransactionsPanel: error applying custom renderers: " + e.getMessage());
    }

    transactionsTable.getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting()) {
        updatePayFineButtonState();
      }
    });

    JScrollPane scrollPane = new JScrollPane(transactionsTable);
    scrollPane.getViewport().setBackground(Colors.BACKGROUND);
    scrollPane.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.MEDIUM_WOOD));
    tablePanel.add(scrollPane, BorderLayout.CENTER);

    return tablePanel;
  }

  private JPanel createActionPanel() {
    JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    actionPanel.setOpaque(false);
    payFineButton = new JButton("Pay Fine");
    try {
      ImageIcon payIcon = ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, BUTTON_ICON_SIZE, BUTTON_ICON_SIZE);
      if (payIcon != null)
        payFineButton.setIcon(payIcon);
    } catch (Exception e) {
    }
    payFineButton.setFont(Fonts.SUBTITLE);
    payFineButton.setBackground(Colors.SUCCESS);
    payFineButton.setForeground(Colors.WHITE);
    payFineButton.setToolTipText("Record a payment for the selected transaction's outstanding fine");
    payFineButton.setFocusPainted(false);
    payFineButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    payFineButton.addActionListener(this::performPayFineAction);
    payFineButton.setEnabled(false);
    actionPanel.add(payFineButton);
    return actionPanel;
  }

  private void performPayFineAction(ActionEvent e) {
    int selectedViewRow = transactionsTable.getSelectedRow();
    if (selectedViewRow == -1) {
      showErrorDialog("Please select a transaction with an outstanding fine.", "No Transaction Selected");
      return;
    }
    int modelRowInTable;
    try {
      modelRowInTable = transactionsTable.convertRowIndexToModel(selectedViewRow);
    } catch (Exception ex) {
      showErrorDialog("Error identifying selected transaction.", "Selection Error");
      return;
    }

    if (modelRowInTable < 0 || modelRowInTable >= tableModel.getRowCount()) {
      showErrorDialog("Selected row data is invalid or out of sync after filtering.", "Data Error");
      return;
    }
    String transactionIdFromTable = (String) tableModel.getValueAt(modelRowInTable, TX_ID_COL);
    int originalDataManagerIndex = DataManager.findTransaction(transactionIdFromTable);

    if (originalDataManagerIndex == -1) {
      showErrorDialog("Selected transaction not found in master data. Please refresh.", "Data Sync Error");
      return;
    }

    String currentStatusForPayment = DataManager.transactionStatuses.get(originalDataManagerIndex);
    if ("Borrowed".equals(currentStatusForPayment) || "Overdue".equals(currentStatusForPayment)) {
      showWarningDialog(
          "This item has not been processed for return or loss yet. Fine payment is not applicable at this stage.",
          "Action Not Available");
      return;
    }

    double totalFineOwed = DataManager.transactionFines.get(originalDataManagerIndex);
    double currentAmountPaid = DataManager.transactionAmountPaid.get(originalDataManagerIndex);
    boolean isAlreadySettledByData = DataManager.finesPaid.get(originalDataManagerIndex);

    if (isAlreadySettledByData) {
      showInfoDialog("This transaction's fine is already marked as settled.", "Fine Settled");
      String expectedStatus = "Returned (Fines Settled)";

      String currentDMStatus = DataManager.transactionStatuses.get(originalDataManagerIndex);
      if (!expectedStatus.equals(currentDMStatus) &&
          !"Lost".equals(currentDMStatus) &&
          !"Returned (Lost)".equals(currentDMStatus)) {
        DataManager.transactionStatuses.set(originalDataManagerIndex, expectedStatus);
        FileManager.saveTransactions();
        onPanelShown();
      }
      return;
    }

    double amountDue = totalFineOwed - currentAmountPaid;
    if (amountDue <= 0.009) {
      DataManager.finesPaid.set(originalDataManagerIndex, true);
      if (currentAmountPaid < totalFineOwed) {
        DataManager.transactionAmountPaid.set(originalDataManagerIndex, totalFineOwed);
      }
      String currentDMStatus = DataManager.transactionStatuses.get(originalDataManagerIndex);
      if (!"Lost".equals(currentDMStatus) && !"Returned (Lost)".equals(currentDMStatus)) {
        DataManager.transactionStatuses.set(originalDataManagerIndex, "Returned (Fines Settled)");
      }
      FileManager.saveTransactions();
      onPanelShown();
      showInfoDialog("Fine was already covered or negligible. Status updated to settled.", "Status Corrected");
      return;
    }

    String currencySymbolForDialogTitle = getCurrencySymbolPlain();
    String dialogTextColorHex = String.format("#%02x%02x%02x", Colors.TEXT_PRIMARY.getRed(),
        Colors.TEXT_PRIMARY.getGreen(), Colors.TEXT_PRIMARY.getBlue());
    String errorTextColorHex = String.format("#%02x%02x%02x", Colors.ERROR.getRed(), Colors.ERROR.getGreen(),
        Colors.ERROR.getBlue());
    String bodyStyle = String.format("color:%s; font-family:'%s'; font-size:%dpt;", dialogTextColorHex,
        Fonts.SANS_FAMILY, Fonts.SIZE_BODY);

    String promptMessage = String.format(
        "<html><body style=\"%s\">" +
            "Transaction ID: <b>%s</b><br>" +
            "Total Fine: %s<br>" +
            "Amount Paid: %s<br>" +
            "Amount Due: <span style='color:%s; font-weight:bold;'>%s</span><br><br>" +
            "Enter amount being paid now:</body></html>",
        bodyStyle, transactionIdFromTable,
        formatDialogCurrencySpan(totalFineOwed, Colors.TEXT_PRIMARY),
        formatDialogCurrencySpan(currentAmountPaid, Colors.TEXT_PRIMARY),
        errorTextColorHex, formatDialogCurrencySpan(amountDue, Colors.ERROR));

    String paymentInput = JOptionPane.showInputDialog(this, promptMessage,
        "Enter Payment (" + currencySymbolForDialogTitle + ")", JOptionPane.PLAIN_MESSAGE);
    if (paymentInput == null)
      return;

    double paymentAmount;
    try {
      paymentAmount = Double.parseDouble(paymentInput.trim());
      if (paymentAmount <= 0)
        throw new NumberFormatException("Payment must be positive.");
    } catch (NumberFormatException ex) {
      showErrorDialog("Invalid payment amount: " + ex.getMessage(), "Input Error");
      return;
    }

    double newTotalPaidForTransaction = currentAmountPaid + paymentAmount;

    if (newTotalPaidForTransaction > totalFineOwed + 0.009) {
      String overpayMessage = String.format(
          "<html><body style=\"%s\">" +
              "Payment (%s) plus existing paid (%s) totals %s, which exceeds the fine of %s.<br>" +
              "Record payment as %s (settling the fine)?<br>" +
              "<small>(Excess payment is not refunded by this system.)</small></body></html>",
          bodyStyle, formatDialogCurrencySpan(paymentAmount, Colors.TEXT_PRIMARY),
          formatDialogCurrencySpan(currentAmountPaid, Colors.TEXT_PRIMARY),
          formatDialogCurrencySpan(newTotalPaidForTransaction, Colors.TEXT_PRIMARY),
          formatDialogCurrencySpan(totalFineOwed, Colors.TEXT_PRIMARY),
          formatDialogCurrencySpan(amountDue, Colors.TEXT_PRIMARY));
      int confirmOverpay = JOptionPane.showConfirmDialog(this, overpayMessage,
          "Confirm Overpayment (" + currencySymbolForDialogTitle + ")", JOptionPane.YES_NO_OPTION,
          JOptionPane.WARNING_MESSAGE);
      if (confirmOverpay == JOptionPane.NO_OPTION)
        return;
      paymentAmount = amountDue;
      newTotalPaidForTransaction = totalFineOwed;
    }

    DataManager.transactionAmountPaid.set(originalDataManagerIndex, newTotalPaidForTransaction);
    boolean nowFullySettled = (newTotalPaidForTransaction >= totalFineOwed - 0.009);
    DataManager.finesPaid.set(originalDataManagerIndex, nowFullySettled);

    String oldStatus = DataManager.transactionStatuses.get(originalDataManagerIndex);
    String newStatusToSet = oldStatus;

    if (nowFullySettled) {

      if (!"Lost".equals(oldStatus) && !"Returned (Lost)".equals(oldStatus)) {
        newStatusToSet = "Returned (Fines Settled)";
      }
    } else {

      if ("Borrowed".equals(oldStatus) || "Overdue".equals(oldStatus) ||
          ("Returned".equals(oldStatus) && totalFineOwed > 0.009)) {
        newStatusToSet = "Returned (Fines Assessed)";
      }

    }
    DataManager.transactionStatuses.set(originalDataManagerIndex, newStatusToSet);

    FileManager.saveTransactions();
    onPanelShown();

    String statusMessage = nowFullySettled ? "Fine fully settled."
        : String.format("Partial payment recorded. Amount still due: %s",
            formatDialogCurrencySpan(Math.max(0, totalFineOwed - newTotalPaidForTransaction), Colors.ERROR));
    showInfoDialog(
        String.format("<html><body style=\"%s\">Payment recorded for Transaction %s.<br>%s</body></html>",
            bodyStyle, transactionIdFromTable, statusMessage),
        "Payment Processed");
  }

  private void updatePayFineButtonState() {
    int selectedViewRow = transactionsTable.getSelectedRow();
    payFineButton.setEnabled(false);

    if (selectedViewRow != -1) {
      try {
        int modelRow = transactionsTable.convertRowIndexToModel(selectedViewRow);
        if (modelRow != -1 && modelRow < tableModel.getRowCount()) {
          String transactionIdFromTable = (String) tableModel.getValueAt(modelRow, TX_ID_COL);
          int originalDataManagerIndex = DataManager.findTransaction(transactionIdFromTable);

          if (originalDataManagerIndex != -1 &&
              originalDataManagerIndex < DataManager.finesPaid.size() &&
              originalDataManagerIndex < DataManager.transactionFines.size() &&
              originalDataManagerIndex < DataManager.transactionAmountPaid.size() &&
              originalDataManagerIndex < DataManager.transactionStatuses.size()) {

            boolean isSettled = DataManager.finesPaid.get(originalDataManagerIndex);
            double totalFine = DataManager.transactionFines.get(originalDataManagerIndex);
            double amountPaid = DataManager.transactionAmountPaid.get(originalDataManagerIndex);
            double amountDue = Math.max(0, totalFine - amountPaid);
            String currentStatus = DataManager.transactionStatuses.get(originalDataManagerIndex);

            boolean isReturnProcessedOrLostOrDamaged = !(currentStatus.equals("Borrowed")
                || currentStatus.equals("Overdue"));

            if (!isSettled && amountDue > 0.009 && isReturnProcessedOrLostOrDamaged) {
              payFineButton.setEnabled(true);
            }
          }
        }
      } catch (Exception ex) {
        System.err.println("Error updating pay fine button state: " + ex.getMessage());
        payFineButton.setEnabled(false);
      }
    }
  }

  public void onPanelShown() {
    System.out.println("TransactionsPanel is now visible.");
    System.out.println("Updating overdue transaction statuses for TransactionsPanel...");
    DataManager.updateOverdueStatusesGlobally();

    loadTransactionsData();

    if (searchField != null)
      searchField.setText("");
    if (statusFilterComboBox != null)
      statusFilterComboBox.setSelectedIndex(0);

    filterTable();
    updatePayFineButtonState();

    SwingUtilities.invokeLater(() -> {
      if (searchField != null)
        searchField.requestFocusInWindow();
      if (transactionsTable.getRowCount() > 0 && transactionsTable.getSelectedRow() == -1) {
        selectFirstRow();
      }
    });
  }

  private void selectFirstRow() {
    SwingUtilities.invokeLater(() -> {
      if (transactionsTable.getRowCount() > 0) {
        try {
          transactionsTable.setRowSelectionInterval(0, 0);
          transactionsTable.scrollRectToVisible(transactionsTable.getCellRect(0, 0, true));
        } catch (Exception e) {
          System.err.println("Error selecting first row: " + e.getMessage());
        }
      }
    });
  }

  private String getDisplayStatus(String internalStatus) {
    if (internalStatus == null)
      return "[N/A]";
    switch (internalStatus) {
      case "Returned (Fines Assessed)":
        return "Unpaid";
      case "Returned (Fines Settled)":
        return "Paid";
      case "Returned Damaged":
        return "Damaged";
      case "Lost":

        return "Lost";
      case "Borrowed":
      case "Overdue":
      case "Returned":
        return internalStatus;
      default:

        return internalStatus;
    }
  }

  private void loadTransactionsData() {
    int selectedViewRow = transactionsTable.getSelectedRow();
    String selectedTxId = null;
    if (selectedViewRow != -1) {
      try {
        int modelRow = transactionsTable.convertRowIndexToModel(selectedViewRow);
        if (modelRow != -1 && modelRow < tableModel.getRowCount()) {
          selectedTxId = (String) tableModel.getValueAt(modelRow, TX_ID_COL);
        }
      } catch (Exception e) {
      }
    }

    tableModel.setRowCount(0);

    if (DataManager.transactionIds == null || DataManager.transactionIds.isEmpty()) {
      updatePayFineButtonState();
      return;
    }

    int transactionCount = DataManager.transactionIds.size();
    if (!(transactionCount <= DataManager.transactionCopyIds.size() &&
        transactionCount <= DataManager.transactionMemberIds.size() &&

        transactionCount <= DataManager.transactionStatuses.size() &&
        transactionCount <= DataManager.transactionAmountPaid.size() &&
        transactionCount <= DataManager.finesPaid.size())) {
      System.err.println(
          "TransactionsPanel: Data inconsistency - list sizes mismatch. Some transactions may not load correctly.");

    }

    for (int i = 0; i < DataManager.transactionIds.size(); i++) {

      if (i >= DataManager.transactionCopyIds.size() ||
          i >= DataManager.transactionMemberIds.size() ||
          i >= DataManager.transactionBorrowDates.size() ||
          i >= DataManager.transactionDueDates.size() ||
          i >= DataManager.transactionReturnDates.size() ||
          i >= DataManager.transactionStatuses.size() ||
          i >= DataManager.transactionFines.size() ||
          i >= DataManager.transactionAmountPaid.size() ||
          i >= DataManager.finesPaid.size()) {
        System.err.println("TransactionsPanel: Skipping transaction at index " + i + " due to data list mismatch.");
        continue;
      }

      Vector<Object> row = new Vector<>();
      row.add(DataManager.transactionIds.get(i));

      String bookTitle = "[N/A]";
      try {
        String copyId = DataManager.transactionCopyIds.get(i);
        int copyIndex = DataManager.findCopy(copyId);
        if (copyIndex != -1 && copyIndex < DataManager.parentBookIds.size()) {
          String parentBookId = DataManager.parentBookIds.get(copyIndex);
          int bookIndex = DataManager.findBook(parentBookId);
          if (bookIndex != -1 && bookIndex < DataManager.bookTitles.size()) {
            bookTitle = DataManager.bookTitles.get(bookIndex);
          } else {
            bookTitle = "[Book ID " + parentBookId + "?]";
          }
        } else {
          bookTitle = "[Copy ID " + copyId + "?]";
        }
      } catch (Exception e) {
        bookTitle = "[Error Book Title]";
        System.err
            .println("Error loading book title for TX ID " + DataManager.transactionIds.get(i) + ": " + e.getMessage());
      }
      row.add(bookTitle);
      row.add(DataManager.transactionCopyIds.get(i));

      String memberName = "[N/A]";
      try {
        String memberId = DataManager.transactionMemberIds.get(i);
        int memberIndex = DataManager.findMember(memberId);
        if (memberIndex != -1 && memberIndex < DataManager.memberNames.size()) {
          memberName = DataManager.memberNames.get(memberIndex);
        } else {
          memberName = "[Member ID " + memberId + "?]";
        }
      } catch (Exception e) {
        memberName = "[Error Member Name]";
        System.err.println(
            "Error loading member name for TX ID " + DataManager.transactionIds.get(i) + ": " + e.getMessage());
      }
      row.add(memberName);
      row.add(DataManager.transactionMemberIds.get(i));
      row.add(DataManager.transactionBorrowDates.get(i));
      row.add(DataManager.transactionDueDates.get(i));
      row.add(DataManager.transactionReturnDates.get(i));

      String internalStatus = DataManager.transactionStatuses.get(i);
      row.add(getDisplayStatus(internalStatus));

      double totalFine = DataManager.transactionFines.get(i);
      double amountPaid = DataManager.transactionAmountPaid.get(i);
      boolean isSettled = DataManager.finesPaid.get(i);
      double amountDue = Math.max(0, totalFine - amountPaid);

      row.add(totalFine);
      row.add(amountPaid);
      row.add(amountDue);
      row.add(isSettled ? "Yes" : "No");

      tableModel.addRow(row);
    }

    if (sorter == null && transactionsTable.getRowSorter() instanceof TableRowSorter) {
      sorter = (TableRowSorter<DefaultTableModel>) transactionsTable.getRowSorter();
    }

    if (selectedTxId != null) {
      final String finalSelectedTxId = selectedTxId;
      SwingUtilities.invokeLater(() -> {
        for (int viewRow = 0; viewRow < transactionsTable.getRowCount(); viewRow++) {
          try {
            int modelRowIdx = transactionsTable.convertRowIndexToModel(viewRow);
            if (modelRowIdx != -1 && finalSelectedTxId.equals(tableModel.getValueAt(modelRowIdx, TX_ID_COL))) {
              transactionsTable.setRowSelectionInterval(viewRow, viewRow);
              transactionsTable.scrollRectToVisible(transactionsTable.getCellRect(viewRow, 0, true));
              break;
            }
          } catch (Exception ex) {
          }
        }
        updatePayFineButtonState();
      });
    } else if (transactionsTable.getRowCount() > 0) {
      selectFirstRow();
    } else {
      updatePayFineButtonState();
    }
  }

  private void filterTable() {
    if (sorter == null) {
      if (transactionsTable.getRowSorter() instanceof TableRowSorter) {
        sorter = (TableRowSorter<DefaultTableModel>) transactionsTable.getRowSorter();
      } else {
        System.err.println("TransactionsPanel: Sorter not available for filtering.");
        return;
      }
    }

    String searchText = searchField.getText().trim();
    String selectedFilterDisplayStatus = (String) statusFilterComboBox.getSelectedItem();
    List<RowFilter<Object, Object>> allFilters = new ArrayList<>();

    if (!searchText.isEmpty()) {
      try {

        String regexSearchText = "(?i)" + Pattern.quote(searchText);
        List<RowFilter<Object, Object>> textSearchFilters = new ArrayList<>();
        textSearchFilters.add(RowFilter.regexFilter(regexSearchText, TX_ID_COL));
        textSearchFilters.add(RowFilter.regexFilter(regexSearchText, BOOK_TITLE_COL));
        textSearchFilters.add(RowFilter.regexFilter(regexSearchText, COPY_ID_COL));
        textSearchFilters.add(RowFilter.regexFilter(regexSearchText, MEMBER_NAME_COL));
        textSearchFilters.add(RowFilter.regexFilter(regexSearchText, MEMBER_ID_COL));
        allFilters.add(RowFilter.orFilter(textSearchFilters));
      } catch (java.util.regex.PatternSyntaxException e) {
        System.err.println("Invalid regex in transaction search: " + e.getMessage());

      }
    }

    if (selectedFilterDisplayStatus != null && !"All Statuses".equals(selectedFilterDisplayStatus)) {

      allFilters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedFilterDisplayStatus) + "$", STATUS_COL));
    }

    try {
      sorter.setRowFilter(allFilters.isEmpty() ? null : RowFilter.andFilter(allFilters));
    } catch (Exception e) {
      System.err.println("Error applying combined filters to transactions table: " + e.getMessage());
      sorter.setRowFilter(null);
    }
    updatePayFineButtonState();
  }

  private void showInfoDialog(String message, String title) {
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.INFO_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
  }

  private void showWarningDialog(String message, String title) {
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
  }

  private void showErrorDialog(String message, String title) {
    ImageIcon errorIcon = ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    if (errorIcon == null)
      errorIcon = ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE, errorIcon);
  }

  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
      if (Fonts.SANS_FAMILY == null) {
        try {
          Fonts.applySystemFonts();
        } catch (Exception e) {
          System.err.println("Test main: Fonts not available/loaded.");
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

    try {
      ImageLoader.preloadImages();
      DataManager.clearAllData();

      DataManager.userIds.add("U0001");
      DataManager.usernames.add("testlib");
      DataManager.passwords.add("pass");
      DataManager.isHeadLibrarians.add(true);
      DataManager.currentUser = 0;

      DataManager.bookIds.add("B001");
      DataManager.bookTitles.add("Java Deep Dive");
      DataManager.bookAmounts.add(2);
      DataManager.availableAmount.add(0);
      DataManager.bookIds.add("B002");
      DataManager.bookTitles.add("Algorithms Explained");
      DataManager.bookAmounts.add(1);
      DataManager.availableAmount.add(0);
      DataManager.bookIds.add("B003");
      DataManager.bookTitles.add("Lost Art of Testing");
      DataManager.bookAmounts.add(1);
      DataManager.availableAmount.add(0);

      DataManager.copyIds.add("C001");
      DataManager.parentBookIds.add("B001");
      DataManager.copyStatuses.add("Borrowed");
      DataManager.damageReasons.add("N/A");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("T0001");
      DataManager.copyIds.add("C002");
      DataManager.parentBookIds.add("B002");
      DataManager.copyStatuses.add("Returned");
      DataManager.damageReasons.add("N/A");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("-1");
      DataManager.copyIds.add("C003");
      DataManager.parentBookIds.add("B001");
      DataManager.copyStatuses.add("Returned");
      DataManager.damageReasons.add("N/A");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("-1");
      DataManager.copyIds.add("C004");
      DataManager.parentBookIds.add("B001");
      DataManager.copyStatuses.add("Returned");
      DataManager.damageReasons.add("N/A");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("-1");
      DataManager.copyIds.add("C005");
      DataManager.parentBookIds.add("B003");
      DataManager.copyStatuses.add("Lost");
      DataManager.damageReasons.add("Reported lost");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("-1");

      DataManager.memberIds.add("M001");
      DataManager.memberNames.add("Alice Test");
      DataManager.memberTypes.add("Student");
      DataManager.booksBorrowedCount.add(1);
      DataManager.memberIds.add("M002");
      DataManager.memberNames.add("Bob Check");
      DataManager.memberTypes.add("Faculty");
      DataManager.booksBorrowedCount.add(0);

      DataManager.transactionIds.add("T0000");
      DataManager.transactionCopyIds.add("C003");
      DataManager.transactionMemberIds.add("M002");
      DataManager.transactionBorrowDates.add("2023-01-01");
      DataManager.transactionDueDates.add("2023-01-15");
      DataManager.transactionReturnDates.add("2023-01-14");
      DataManager.transactionStatuses.add("Returned");
      DataManager.transactionFines.add(0.0);
      DataManager.transactionAmountPaid.add(0.0);
      DataManager.finesPaid.add(true);
      DataManager.fineReasons.add("N/A");
      DataManager.damageCompensation.add(0.0);
      DataManager.lossCompensation.add(0.0);

      DataManager.transactionIds.add("T0001");
      DataManager.transactionCopyIds.add("C001");
      DataManager.transactionMemberIds.add("M001");
      DataManager.transactionBorrowDates.add("2024-03-01");
      DataManager.transactionDueDates.add("2024-03-08");
      DataManager.transactionReturnDates.add("N/A");
      DataManager.transactionStatuses.add("Borrowed");
      DataManager.transactionFines.add(0.0);
      DataManager.transactionAmountPaid.add(0.0);
      DataManager.finesPaid.add(false);
      DataManager.fineReasons.add("N/A");
      DataManager.damageCompensation.add(0.0);
      DataManager.lossCompensation.add(0.0);

      DataManager.transactionIds.add("T0002");
      DataManager.transactionCopyIds.add("C002");
      DataManager.transactionMemberIds.add("M001");
      DataManager.transactionBorrowDates.add("2023-04-01");
      DataManager.transactionDueDates.add("2023-04-10");
      DataManager.transactionReturnDates.add("2023-04-12");
      DataManager.transactionStatuses.add("Returned (Fines Assessed)");
      DataManager.transactionFines.add(20.0);
      DataManager.transactionAmountPaid.add(5.0);
      DataManager.finesPaid.add(false);
      DataManager.fineReasons.add("Overdue by 2 days");
      DataManager.damageCompensation.add(0.0);
      DataManager.lossCompensation.add(0.0);

      DataManager.transactionIds.add("T0003");
      DataManager.transactionCopyIds.add("C004");
      DataManager.transactionMemberIds.add("M002");
      DataManager.transactionBorrowDates.add("2023-05-01");
      DataManager.transactionDueDates.add("2023-05-15");
      DataManager.transactionReturnDates.add("2023-05-18");
      DataManager.transactionStatuses.add("Returned (Fines Settled)");
      DataManager.transactionFines.add(30.0);
      DataManager.transactionAmountPaid.add(30.0);
      DataManager.finesPaid.add(true);
      DataManager.fineReasons.add("Overdue by 3 days");
      DataManager.damageCompensation.add(0.0);
      DataManager.lossCompensation.add(0.0);

      DataManager.transactionIds.add("T0004");
      DataManager.transactionCopyIds.add("C005");
      DataManager.transactionMemberIds.add("M001");
      DataManager.transactionBorrowDates.add("2023-06-01");
      DataManager.transactionDueDates.add("2023-06-15");
      DataManager.transactionReturnDates.add("2023-06-20");
      DataManager.transactionStatuses.add("Lost");
      DataManager.transactionFines.add(150.0);
      DataManager.transactionAmountPaid.add(0.0);
      DataManager.finesPaid.add(false);
      DataManager.fineReasons.add("Book reported lost by member.");
      DataManager.damageCompensation.add(0.0);
      DataManager.lossCompensation.add(150.0);

      DataManager.bookIds.add("B004");
      DataManager.bookTitles.add("Fragile Things");
      DataManager.bookAmounts.add(1);
      DataManager.availableAmount.add(0);
      DataManager.copyIds.add("C006");
      DataManager.parentBookIds.add("B004");
      DataManager.copyStatuses.add("Damaged");
      DataManager.damageReasons.add("Water damage");
      DataManager.timesBorrowed.add(1);
      DataManager.currentTransactionIds.add("-1");

      DataManager.transactionIds.add("T0005");
      DataManager.transactionCopyIds.add("C006");
      DataManager.transactionMemberIds.add("M002");
      DataManager.transactionBorrowDates.add("2023-07-01");
      DataManager.transactionDueDates.add("2023-07-15");
      DataManager.transactionReturnDates.add("2023-07-16");
      DataManager.transactionStatuses.add("Returned Damaged");
      DataManager.transactionFines.add(75.0);
      DataManager.transactionAmountPaid.add(0.0);
      DataManager.finesPaid.add(false);
      DataManager.fineReasons.add("Water damage to cover and pages.");
      DataManager.damageCompensation.add(75.0);
      DataManager.lossCompensation.add(0.0);

      System.out.println("Test Main: Updating overdue statuses before panel display...");
      DataManager.updateOverdueStatusesGlobally();
    } catch (Exception e) {
      e.printStackTrace();

    }

    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Transactions Panel Test Standalone");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setSize(1400, 800);
      TransactionsPanel transactionsPanel = new TransactionsPanel(null);
      frame.add(transactionsPanel);
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
      transactionsPanel.onPanelShown();
    });
  }
}

@FunctionalInterface
interface CellHtmlCurrencyFormatter {
  String format(double amount, Color fgColor);
}

class AlternatingRowRenderer extends DefaultTableCellRenderer {
  private Color color1, color2, defaultForegroundColor;
  private final CellHtmlCurrencyFormatter htmlFormatter;

  public AlternatingRowRenderer(Color c1, Color c2, Color fg, CellHtmlCurrencyFormatter fmt) {
    this.color1 = c1;
    this.color2 = c2;
    this.defaultForegroundColor = fg;
    this.htmlFormatter = fmt;
    setOpaque(true);
  }

  @Override
  public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int col) {
    super.getTableCellRendererComponent(t, val, isSel, hasFoc, r, col);
    int modelColumn = t.convertColumnIndexToModel(col);
    Color currentFgColor;

    if (isSel) {
      setBackground(t.getSelectionBackground());
      currentFgColor = t.getSelectionForeground();
    } else {
      setBackground(r % 2 == 0 ? color1 : color2);
      currentFgColor = this.defaultForegroundColor;
    }
    setForeground(currentFgColor);

    if (val instanceof Double &&
        (modelColumn == TransactionsPanel.TOTAL_FINE_COL ||
            modelColumn == TransactionsPanel.AMOUNT_PAID_COL ||
            modelColumn == TransactionsPanel.AMOUNT_DUE_COL)) {
      setText(htmlFormatter.format((Double) val, currentFgColor));
      setHorizontalAlignment(SwingConstants.RIGHT);
    } else {
      setText(val != null ? val.toString() : "");

      if (modelColumn == TransactionsPanel.FINE_SETTLED_COL) {
        setHorizontalAlignment(SwingConstants.CENTER);
      } else if (modelColumn == TransactionsPanel.STATUS_COL) {
        setHorizontalAlignment(SwingConstants.LEFT);
      } else {
        setHorizontalAlignment(SwingConstants.LEFT);
      }
    }
    setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
    return this;
  }
}

class CustomTableHeaderRenderer implements javax.swing.table.TableCellRenderer {
  private javax.swing.table.TableCellRenderer defaultRenderer;
  private Font headerFont;
  private Color textColor, backgroundColor;

  public CustomTableHeaderRenderer(javax.swing.table.TableCellRenderer defaultRenderer, Font font, Color textColor,
      Color backgroundColor) {
    this.defaultRenderer = defaultRenderer;
    this.headerFont = font;
    this.textColor = textColor;
    this.backgroundColor = backgroundColor;
  }

  @Override
  public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
      int row, int column) {
    Component component = defaultRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
        column);
    if (component instanceof JLabel) {
      JLabel label = (JLabel) component;
      label.setFont(headerFont);
      label.setForeground(textColor);
      label.setBackground(backgroundColor);
      label.setOpaque(true);

      label.setBorder(BorderFactory.createCompoundBorder(
          UIManager.getBorder("TableHeader.cellBorder"),
          BorderFactory.createEmptyBorder(3, 5, 3, 5)));
      label.setHorizontalAlignment(SwingConstants.LEADING);
    }
    return component;
  }
}
