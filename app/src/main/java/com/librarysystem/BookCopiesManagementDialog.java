package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.*;

public class BookCopiesManagementDialog extends JDialog {
  private App app;
  private String bookId;
  private BookCatalogPanel parentCatalogPanel;

  private JLabel titleLabel, authorLabel, callNumLabel, genreLabel, priceLabel, coverDisplayLabel;
  private JTable copiesTable;
  private DefaultTableModel copiesTableModel;
  private JButton addCopyButton, borrowCopyButton, updateStatusButton;
  private JButton returnCopyButton;
  private JButton removeCopyButton;

  private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  private final String CURRENCY_FALLBACK_FONT = "Arial";
  private final Color TABLE_SELECTION_BACKGROUND = new Color(173, 216, 230);
  private final Color TABLE_SELECTION_FOREGROUND = Color.BLACK;

  public BookCopiesManagementDialog(App app, String bookId, BookCatalogPanel parentCatalogPanel) {
    super(app, "Manage Book Copies", true);
    this.app = app;
    this.bookId = bookId;
    this.parentCatalogPanel = parentCatalogPanel;

    getContentPane().setBackground(Colors.BACKGROUND);
    initComponents();
    loadBookTitleDetails();
    loadCopiesData();

    pack();
    setMinimumSize(new Dimension(850, 700));
    setLocationRelativeTo(app);
  }

  private String formatCurrencyHTMLFragment(double amount) {
    String formattedAmount = String.format("%.2f", amount);
    return "<font face='" + CURRENCY_FALLBACK_FONT + "'>\u20B1</font>" + formattedAmount;
  }

  private void styleLabel(JLabel label, boolean isDataField) {
    if (isDataField) {
      label.setFont(Fonts.SUBTITLE);
      label.setForeground(Colors.TEXT_PRIMARY);
    } else {
      label.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
      label.setForeground(Colors.TEXT_SECONDARY);
    }
  }

  private void styleButton(JButton button, Color bgColor, Color fgColor, boolean isPrimary) {
    button.setBackground(bgColor);
    button.setForeground(fgColor);
    button.setFocusPainted(false);
    button.setFont(isPrimary ? Fonts.SUBTITLE : Fonts.BODY_BOLD.deriveFont((float) Fonts.SIZE_SUBTITLE));
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1),
        BorderFactory.createEmptyBorder(7, 15, 7, 15)));
  }

  private void initComponents() {
    ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    setLayout(new BorderLayout(15, 15));

    JPanel bookInfoPanel = new JPanel(new GridBagLayout());
    bookInfoPanel.setBackground(Colors.BACKGROUND);
    bookInfoPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        " Book Title Details ",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font(Fonts.SERIF_FAMILY, Font.BOLD, 15), Colors.TEXT_PRIMARY));
    GridBagConstraints gbcInfo = new GridBagConstraints();
    gbcInfo.insets = new Insets(6, 8, 6, 8);
    gbcInfo.anchor = GridBagConstraints.WEST;

    coverDisplayLabel = new JLabel("No Cover", SwingConstants.CENTER);
    coverDisplayLabel.setPreferredSize(new Dimension(120, 170));
    coverDisplayLabel.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 2));
    coverDisplayLabel.setOpaque(true);
    coverDisplayLabel.setBackground(Colors.PARCHMENT);
    gbcInfo.gridx = 0;
    gbcInfo.gridy = 0;
    gbcInfo.gridheight = 5;
    gbcInfo.fill = GridBagConstraints.NONE;
    gbcInfo.anchor = GridBagConstraints.NORTHEAST;
    gbcInfo.weighty = 0;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(coverDisplayLabel, gbcInfo);

    gbcInfo.gridheight = 1;
    gbcInfo.fill = GridBagConstraints.HORIZONTAL;
    gbcInfo.anchor = GridBagConstraints.WEST;

    JLabel titleDesc = new JLabel("Title:");
    styleLabel(titleDesc, false);
    titleLabel = new JLabel();
    styleLabel(titleLabel, true);
    gbcInfo.gridx = 1;
    gbcInfo.gridy = 0;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(titleDesc, gbcInfo);
    gbcInfo.gridx = 2;
    gbcInfo.weightx = 1.0;
    bookInfoPanel.add(titleLabel, gbcInfo);

    JLabel authorDesc = new JLabel("Author:");
    styleLabel(authorDesc, false);
    authorLabel = new JLabel();
    styleLabel(authorLabel, true);
    gbcInfo.gridx = 1;
    gbcInfo.gridy = 1;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(authorDesc, gbcInfo);
    gbcInfo.gridx = 2;
    gbcInfo.weightx = 1.0;
    bookInfoPanel.add(authorLabel, gbcInfo);

    JLabel callNumDesc = new JLabel("Call #:");
    styleLabel(callNumDesc, false);
    callNumLabel = new JLabel();
    styleLabel(callNumLabel, true);
    gbcInfo.gridx = 1;
    gbcInfo.gridy = 2;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(callNumDesc, gbcInfo);
    gbcInfo.gridx = 2;
    gbcInfo.weightx = 1.0;
    bookInfoPanel.add(callNumLabel, gbcInfo);

    JLabel genreDesc = new JLabel("Genres:");
    styleLabel(genreDesc, false);
    genreLabel = new JLabel();
    styleLabel(genreLabel, true);
    gbcInfo.gridx = 1;
    gbcInfo.gridy = 3;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(genreDesc, gbcInfo);
    gbcInfo.gridx = 2;
    gbcInfo.weightx = 1.0;
    bookInfoPanel.add(genreLabel, gbcInfo);

    JLabel priceDesc = new JLabel("Price (Loss/Damage):");
    styleLabel(priceDesc, false);
    priceLabel = new JLabel();
    priceLabel.setFont(Fonts.SUBTITLE);
    priceLabel.setForeground(Colors.TEXT_PRIMARY);
    gbcInfo.gridx = 1;
    gbcInfo.gridy = 4;
    gbcInfo.weightx = 0;
    bookInfoPanel.add(priceDesc, gbcInfo);
    gbcInfo.gridx = 2;
    gbcInfo.weightx = 1.0;
    bookInfoPanel.add(priceLabel, gbcInfo);

    add(bookInfoPanel, BorderLayout.NORTH);

    String[] copiesColumnNames = { "Copy ID", "Status", "Damage/Loss Reason", "Times Borrowed" };
    copiesTableModel = new DefaultTableModel(copiesColumnNames, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
    copiesTable = new JTable(copiesTableModel);
    copiesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    copiesTable.setRowHeight(30);
    copiesTable.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
    copiesTable.setGridColor(Colors.LIGHT_WOOD);
    copiesTable.setShowGrid(true);
    copiesTable.setAutoCreateRowSorter(true);

    copiesTable.getColumnModel().getColumn(0).setPreferredWidth(80);
    copiesTable.getColumnModel().getColumn(1).setPreferredWidth(100);
    copiesTable.getColumnModel().getColumn(2).setPreferredWidth(250);
    copiesTable.getColumnModel().getColumn(3).setPreferredWidth(110);

    JTableHeader header = copiesTable.getTableHeader();
    header.setBackground(Colors.TABLE_HEADER);
    header.setForeground(Colors.WHITE);
    header.setFont(Fonts.TABLE_HEADER.deriveFont(13f));
    ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    header.setPreferredSize(new Dimension(header.getWidth(), 35));

    copiesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
          int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        c.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        if (isSelected) {
          c.setBackground(TABLE_SELECTION_BACKGROUND);
          c.setForeground(TABLE_SELECTION_FOREGROUND);
        } else {
          c.setForeground(Colors.TEXT_PRIMARY);
          String status = null;
          try {
            int modelRow = table.convertRowIndexToModel(row);
            if (modelRow >= 0 && modelRow < table.getModel().getRowCount()) {
              status = (String) table.getModel().getValueAt(modelRow, 1);
            }
          } catch (Exception e) {
            status = null;
          }

          if ("Borrowed".equals(status)) {
            c.setBackground(Colors.WARNING);
            c.setForeground(Colors.TEXT_PRIMARY);
          } else if ("Damaged".equals(status)) {
            c.setBackground(Colors.ERROR);
            c.setForeground(Colors.WHITE);
          } else if ("Lost".equals(status)) {
            c.setBackground(Colors.LEATHER_MEDIUM);
            c.setForeground(Colors.WHITE);
          } else {
            c.setBackground((row % 2 == 0) ? Colors.BACKGROUND : Colors.TABLE_ROW_ALT);
          }
        }
        setHorizontalAlignment((column == 2) ? SwingConstants.LEFT : SwingConstants.CENTER);
        return c;
      }
    });

    copiesTable.getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting()) {
        updateCopyActionButtonsState();
      }
    });

    JScrollPane scrollPane = new JScrollPane(copiesTable);
    scrollPane.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        " Book Copies ",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font(Fonts.SERIF_FAMILY, Font.BOLD, 15), Colors.TEXT_PRIMARY));
    scrollPane.getViewport().setBackground(Colors.BACKGROUND);
    add(scrollPane, BorderLayout.CENTER);

    JPanel actionsOuterPanel = new JPanel(new BorderLayout());
    actionsOuterPanel.setBackground(Colors.BACKGROUND);
    actionsOuterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
    JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
    actionsPanel.setBackground(Colors.BACKGROUND);

    addCopyButton = new JButton("Add New Copy");
    styleButton(addCopyButton, Colors.EMERALD, Colors.WHITE, true);
    borrowCopyButton = new JButton("Borrow Selected");
    styleButton(borrowCopyButton, Colors.SUCCESS, Colors.WHITE, false);
    returnCopyButton = new JButton("Return Selected");
    styleButton(returnCopyButton, Colors.INFO, Colors.WHITE, false);
    updateStatusButton = new JButton("Update Status");
    styleButton(updateStatusButton, Colors.GOLD, Colors.TEXT_PRIMARY, false);
    removeCopyButton = new JButton("Remove Selected Copy");
    styleButton(removeCopyButton, Colors.BURGUNDY, Colors.WHITE, false);

    addCopyButton.addActionListener(this::performAddCopy);
    borrowCopyButton.addActionListener(this::performBorrowCopy);
    returnCopyButton.addActionListener(this::performReturnCopy);
    updateStatusButton.addActionListener(this::performUpdateStatus);
    removeCopyButton.addActionListener(this::performRemoveCopy);

    actionsPanel.add(addCopyButton);
    actionsPanel.add(borrowCopyButton);
    actionsPanel.add(returnCopyButton);
    actionsPanel.add(updateStatusButton);
    actionsPanel.add(removeCopyButton);

    actionsOuterPanel.add(actionsPanel, BorderLayout.CENTER);
    add(actionsOuterPanel, BorderLayout.SOUTH);
    updateCopyActionButtonsState();
  }

  private void loadBookTitleDetails() {
    int bookIndex = DataManager.findBook(bookId);
    if (bookIndex != -1) {
      setTitle("Manage Copies: " + DataManager.bookTitles.get(bookIndex));
      titleLabel
          .setText("<html><body style='width: 350px'>" + DataManager.bookTitles.get(bookIndex) + "</body></html>");
      authorLabel
          .setText("<html><body style='width: 350px'>" + DataManager.bookAuthors.get(bookIndex) + "</body></html>");
      callNumLabel.setText(DataManager.callNumbers.get(bookIndex));
      genreLabel
          .setText("<html><body style='width: 350px'>" + DataManager.bookGenres.get(bookIndex) + "</body></html>");
      priceLabel.setText("<html>" + formatCurrencyHTMLFragment(DataManager.bookPrices.get(bookIndex)) + "</html>");

      ImageIcon cover = DataManager.bookCovers.get(bookIndex);
      if (cover != null && cover.getIconWidth() > 0 && cover.getIconHeight() > 0) {
        coverDisplayLabel.setIcon(new ImageIcon(cover.getImage().getScaledInstance(120, 170, Image.SCALE_SMOOTH)));
        coverDisplayLabel.setText(null);
      } else {
        coverDisplayLabel.setIcon(null);
        coverDisplayLabel.setText("No Cover");
      }
    } else {
      setTitle("Manage Copies - Book Not Found");
      titleLabel.setText("Book Title Not Found");
      authorLabel.setText("N/A");
      callNumLabel.setText("N/A");
      genreLabel.setText("N/A");
      priceLabel.setText("<html>" + formatCurrencyHTMLFragment(0.00) + "</html>");
      coverDisplayLabel.setIcon(null);
      coverDisplayLabel.setText("Error");
      addCopyButton.setEnabled(false);
      borrowCopyButton.setEnabled(false);
      updateStatusButton.setEnabled(false);
      returnCopyButton.setEnabled(false);
      removeCopyButton.setEnabled(false);
    }
  }

  public void loadCopiesData() {
    int selectedRowInView = copiesTable.getSelectedRow();
    String selectedCopyId = null;
    if (selectedRowInView != -1) {
      try {
        int modelRow = copiesTable.convertRowIndexToModel(selectedRowInView);
        if (modelRow >= 0 && modelRow < copiesTableModel.getRowCount()) {
          selectedCopyId = (String) copiesTableModel.getValueAt(modelRow, 0);
        }
      } catch (IndexOutOfBoundsException e) {
        selectedCopyId = null;
      }
    }

    copiesTableModel.setRowCount(0);
    List<Integer> copyIndices = DataManager.findCopiesForBook(bookId);
    for (int index : copyIndices) {
      copiesTableModel.addRow(new Object[] {
          DataManager.copyIds.get(index),
          DataManager.copyStatuses.get(index),
          DataManager.damageReasons.get(index),
          DataManager.timesBorrowed.get(index)
      });
    }

    if (selectedCopyId != null) {
      for (int modelRowIndex = 0; modelRowIndex < copiesTableModel.getRowCount(); modelRowIndex++) {
        if (selectedCopyId.equals(copiesTableModel.getValueAt(modelRowIndex, 0))) {
          try {
            int viewRowToSelect = copiesTable.convertRowIndexToView(modelRowIndex);
            if (viewRowToSelect != -1) {
              copiesTable.setRowSelectionInterval(viewRowToSelect, viewRowToSelect);
              copiesTable.scrollRectToVisible(copiesTable.getCellRect(viewRowToSelect, 0, true));
            }
          } catch (Exception ex) {
          }
          break;
        }
      }
    }
    updateCopyActionButtonsState();
    if (parentCatalogPanel != null) {
      parentCatalogPanel.refreshBookCatalog();
    }
  }

  private void performUpdateStatus(ActionEvent e) {
    int selectedViewRow = copiesTable.getSelectedRow();
    if (selectedViewRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select a copy.", "No Copy Selected", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRow = copiesTable.convertRowIndexToModel(selectedViewRow);
    String copyId = (String) copiesTableModel.getValueAt(modelRow, 0);
    int copyIndex = DataManager.findCopy(copyId);
    if (copyIndex == -1) {
      JOptionPane.showMessageDialog(this, "Error: Copy not found in data.", "Error", JOptionPane.ERROR_MESSAGE);
      return;
    }
    String currentStatus = DataManager.copyStatuses.get(copyIndex);
    if ("Borrowed".equals(currentStatus)) {
      JOptionPane.showMessageDialog(this,
          "Cannot change status of a 'Borrowed' copy here.\nUse the 'Return Book' process.", "Action Denied",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    final JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(Colors.BACKGROUND);
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    GridBagConstraints gbcDialog = new GridBagConstraints();
    gbcDialog.insets = new Insets(5, 5, 5, 5);
    gbcDialog.anchor = GridBagConstraints.WEST;

    JLabel newStatusDescLabel = new JLabel("New Status:");
    styleLabel(newStatusDescLabel, false);
    gbcDialog.gridx = 0;
    gbcDialog.gridy = 0;
    gbcDialog.weightx = 0;
    panel.add(newStatusDescLabel, gbcDialog);

    String[] possibleStatuses = { "Available", "Damaged", "Lost" };
    final JComboBox<String> statusCombo = new JComboBox<>(possibleStatuses);
    statusCombo.setSelectedItem(currentStatus);
    statusCombo.setBackground(Colors.WHITE);
    statusCombo.setForeground(Colors.TEXT_PRIMARY);
    statusCombo.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
    statusCombo.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD));
    gbcDialog.gridx = 1;
    gbcDialog.weightx = 1.0;
    gbcDialog.fill = GridBagConstraints.HORIZONTAL;
    panel.add(statusCombo, gbcDialog);

    final JLabel reasonLabel = new JLabel("Reason (Required):");
    styleLabel(reasonLabel, false);
    gbcDialog.gridx = 0;
    gbcDialog.gridy = 1;
    gbcDialog.weightx = 0;
    gbcDialog.fill = GridBagConstraints.NONE;
    panel.add(reasonLabel, gbcDialog);

    final JTextArea reasonArea = new JTextArea(4, 25);
    reasonArea.setLineWrap(true);
    reasonArea.setWrapStyleWord(true);
    reasonArea.setBackground(Colors.WHITE);
    reasonArea.setForeground(Colors.TEXT_PRIMARY);
    reasonArea.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
    Border reasonTextAreaBorder = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD), BorderFactory.createEmptyBorder(5, 5, 5, 5));
    reasonArea.setBorder(reasonTextAreaBorder);
    final JScrollPane reasonScrollPane = new JScrollPane(reasonArea);
    reasonScrollPane.getViewport().setBackground(Colors.WHITE);
    gbcDialog.gridx = 1;
    gbcDialog.weightx = 1.0;
    gbcDialog.weighty = 1.0;
    gbcDialog.fill = GridBagConstraints.BOTH;
    panel.add(reasonScrollPane, gbcDialog);

    boolean reasonInitiallyVisible = "Damaged".equals(currentStatus) || "Lost".equals(currentStatus);
    reasonLabel.setVisible(reasonInitiallyVisible);
    reasonScrollPane.setVisible(reasonInitiallyVisible);

    GridBagConstraints initialConstraintsForScrollPane = ((GridBagLayout) panel.getLayout())
        .getConstraints(reasonScrollPane);
    if (reasonInitiallyVisible) {
      reasonArea.setText(
          DataManager.damageReasons.get(copyIndex).equals("N/A") ? "" : DataManager.damageReasons.get(copyIndex));
      initialConstraintsForScrollPane.weighty = 1.0;
    } else {
      initialConstraintsForScrollPane.weighty = 0.0;
    }
    ((GridBagLayout) panel.getLayout()).setConstraints(reasonScrollPane, initialConstraintsForScrollPane);

    if ("Lost".equals(currentStatus)) {
      reasonLabel.setText("Reason (Optional):");
    } else {
      reasonLabel.setText("Reason (Required):");
    }

    statusCombo.addActionListener(ev -> {
      String selectedStatus = (String) statusCombo.getSelectedItem();
      boolean showReasonField = "Damaged".equals(selectedStatus) || "Lost".equals(selectedStatus);
      reasonLabel.setVisible(showReasonField);
      reasonScrollPane.setVisible(showReasonField);

      if ("Damaged".equals(selectedStatus)) {
        reasonLabel.setText("Reason (Required):");
      } else if ("Lost".equals(selectedStatus)) {
        reasonLabel.setText("Reason (Optional):");
      }

      GridBagConstraints constraints = ((GridBagLayout) panel.getLayout()).getConstraints(reasonScrollPane);
      constraints.weighty = showReasonField ? 1.0 : 0.0;
      ((GridBagLayout) panel.getLayout()).setConstraints(reasonScrollPane, constraints);

      if (showReasonField) {
        if (reasonArea.getText().isEmpty() && !DataManager.damageReasons.get(copyIndex).equals("N/A") &&
            (selectedStatus.equals(currentStatus) || (currentStatus.equals("Damaged") && selectedStatus.equals("Lost"))
                || (currentStatus.equals("Lost") && selectedStatus.equals("Damaged")))) {
          reasonArea.setText(DataManager.damageReasons.get(copyIndex));
        } else if (reasonArea.getText().isEmpty() && selectedStatus.equals(currentStatus)) {
          reasonArea.setText(
              DataManager.damageReasons.get(copyIndex).equals("N/A") ? "" : DataManager.damageReasons.get(copyIndex));
        }
        SwingUtilities.invokeLater(reasonArea::requestFocusInWindow);
      } else {
        reasonArea.setText("");
      }

      Window window = SwingUtilities.getWindowAncestor(panel);
      if (window instanceof JDialog) {
        JDialog dialog = (JDialog) window;
        Point oldLocation = dialog.getLocation();
        dialog.pack();
        dialog.setLocation(oldLocation);
      } else if (window != null) {
        window.invalidate();
        window.validate();
        window.repaint();
      } else {
        panel.revalidate();
        panel.repaint();
      }
    });
    statusCombo.getActionListeners()[0]
        .actionPerformed(new ActionEvent(statusCombo, ActionEvent.ACTION_PERFORMED, null));

    int result = JOptionPane.showConfirmDialog(this, panel, "Update Copy Status", JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      String newStatus = (String) statusCombo.getSelectedItem();
      String reasonInput = reasonArea.getText().trim();
      if ("Damaged".equals(newStatus) && reasonInput.isEmpty()) {
        JOptionPane.showMessageDialog(this, "A reason is required if status is 'Damaged'.", "Input Required",
            JOptionPane.ERROR_MESSAGE);
        return;
      }
      String oldStatusInData = DataManager.copyStatuses.get(copyIndex);

      DataManager.copyStatuses.set(copyIndex, newStatus);
      String damageReasonToSave = "N/A";
      if ("Damaged".equals(newStatus)) {
        damageReasonToSave = reasonInput;
      } else if ("Lost".equals(newStatus)) {
        damageReasonToSave = reasonInput.isEmpty() ? "Marked as lost" : reasonInput;
      }
      DataManager.damageReasons.set(copyIndex, damageReasonToSave);

      int bookIdx = DataManager.findBook(DataManager.parentBookIds.get(copyIndex));
      if (bookIdx != -1) {
        if (oldStatusInData.equals("Available") && !newStatus.equals("Available")) {
          DataManager.availableAmount.set(bookIdx, Math.max(0, DataManager.availableAmount.get(bookIdx) - 1));
        } else if (!oldStatusInData.equals("Available") && !oldStatusInData.equals("Borrowed")
            && newStatus.equals("Available")) {
          DataManager.availableAmount.set(bookIdx,
              Math.min(DataManager.bookAmounts.get(bookIdx), DataManager.availableAmount.get(bookIdx) + 1));
        }
        if (DataManager.availableAmount.get(bookIdx) > DataManager.bookAmounts.get(bookIdx)) {
          DataManager.availableAmount.set(bookIdx, DataManager.bookAmounts.get(bookIdx));
        }
      }
      FileManager.saveCopies();
      FileManager.saveBooks();
      loadCopiesData();
      JOptionPane.showMessageDialog(this, "Copy " + copyId + " status updated to '" + newStatus + "'.", "Success",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private void performReturnCopy(ActionEvent e) {
    int selectedViewRow = copiesTable.getSelectedRow();
    if (selectedViewRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select a 'Borrowed' copy.", "No Copy Selected",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRowInTable = copiesTable.convertRowIndexToModel(selectedViewRow);
    String copyIdToReturn = (String) copiesTableModel.getValueAt(modelRowInTable, 0);
    if (!"Borrowed".equals(copiesTableModel.getValueAt(modelRowInTable, 1))) {
      JOptionPane.showMessageDialog(this, "Selected copy is not 'Borrowed'.", "Cannot Return",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int currentCopyIdx = DataManager.findCopy(copyIdToReturn);
    if (currentCopyIdx == -1) {
      JOptionPane.showMessageDialog(this, "Error: Copy data inconsistency.", "Error", JOptionPane.ERROR_MESSAGE);
      return;
    }
    int activeTransactionIdx = DataManager.findActiveTransactionForCopy(copyIdToReturn);
    if (activeTransactionIdx == -1) {
      JOptionPane.showMessageDialog(this, "Error: No active transaction found for this copy.", "Transaction Error",
          JOptionPane.ERROR_MESSAGE);
      return;
    }

    String memberIdFromTransaction = DataManager.transactionMemberIds.get(activeTransactionIdx);
    int memberIdx = DataManager.findMember(memberIdFromTransaction);
    int parentBookTitleIdx = DataManager.findBook(DataManager.parentBookIds.get(currentCopyIdx));
    final double previouslyRecordedTotalFineForTx = DataManager.transactionFines.get(activeTransactionIdx);
    final double amountAlreadyPaidOnThisTx = DataManager.transactionAmountPaid.get(activeTransactionIdx);
    final String existingFineReasonForTx = DataManager.fineReasons.get(activeTransactionIdx);
    String dueDateStr = DataManager.transactionDueDates.get(activeTransactionIdx);

    JPanel returnPanel = new JPanel();
    returnPanel.setLayout(new BoxLayout(returnPanel, BoxLayout.Y_AXIS));
    returnPanel.setBackground(Colors.BACKGROUND);
    returnPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    headerPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.MEDIUM_WOOD.darker()),
        BorderFactory.createEmptyBorder(0, 0, 10, 0)));
    String bookTitle = (parentBookTitleIdx != -1) ? DataManager.bookTitles.get(parentBookTitleIdx) : "Unknown Title";
    JLabel bookTitleLabel = new JLabel("<html><div style='width: 400px;'><b>" + bookTitle
        + "</b><br><font color='#5A5A5A'>Copy ID: " + copyIdToReturn + "</font></div></html>");
    bookTitleLabel.setFont(Fonts.TITLE.deriveFont(Fonts.TITLE.getSize() * 1.1f));
    bookTitleLabel.setForeground(Colors.TEXT_PRIMARY);
    headerPanel.add(bookTitleLabel, BorderLayout.CENTER);
    returnPanel.add(headerPanel);
    returnPanel.add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel infoCardPanel = new JPanel();
    infoCardPanel.setLayout(new BoxLayout(infoCardPanel, BoxLayout.Y_AXIS));
    infoCardPanel.setOpaque(false);
    infoCardPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.LIGHT_WOOD, 1, true),
        BorderFactory.createEmptyBorder(12, 15, 12, 15)));
    JLabel infoLabel, infoValue;
    JPanel infoRowPanel;

    infoRowPanel = new JPanel(new BorderLayout(10, 0));
    infoRowPanel.setOpaque(false);
    infoLabel = new JLabel("Member:");
    infoLabel.setFont(Fonts.BODY_REGULAR.deriveFont(Font.BOLD));
    infoLabel.setForeground(Colors.TEXT_SECONDARY);
    infoValue = new JLabel(
        (memberIdx != -1) ? DataManager.memberNames.get(memberIdx) : "ID Not Found: " + memberIdFromTransaction);
    infoValue.setFont(Fonts.BODY_REGULAR);
    infoValue.setForeground(Colors.TEXT_PRIMARY);
    infoValue.setHorizontalAlignment(SwingConstants.RIGHT);
    infoRowPanel.add(infoLabel, BorderLayout.WEST);
    infoRowPanel.add(infoValue, BorderLayout.CENTER);
    infoCardPanel.add(infoRowPanel);
    infoCardPanel.add(Box.createRigidArea(new Dimension(0, 8)));

    infoRowPanel = new JPanel(new BorderLayout(10, 0));
    infoRowPanel.setOpaque(false);
    infoLabel = new JLabel("Due Date:");
    infoLabel.setFont(Fonts.BODY_REGULAR.deriveFont(Font.BOLD));
    infoLabel.setForeground(Colors.TEXT_SECONDARY);
    infoValue = new JLabel(dueDateStr);
    infoValue.setFont(Fonts.BODY_REGULAR);
    infoValue.setForeground(Colors.TEXT_PRIMARY);
    infoValue.setHorizontalAlignment(SwingConstants.RIGHT);
    infoRowPanel.add(infoLabel, BorderLayout.WEST);
    infoRowPanel.add(infoValue, BorderLayout.CENTER);
    infoCardPanel.add(infoRowPanel);
    infoCardPanel.add(Box.createRigidArea(new Dimension(0, 8)));

    double existingUnpaidPortion = Math.max(0, previouslyRecordedTotalFineForTx - amountAlreadyPaidOnThisTx);
    infoRowPanel = new JPanel(new BorderLayout(10, 0));
    infoRowPanel.setOpaque(false);
    infoLabel = new JLabel("Existing Unpaid Fine:");
    infoLabel.setFont(Fonts.BODY_REGULAR.deriveFont(Font.BOLD));
    infoLabel.setForeground(Colors.TEXT_SECONDARY);
    infoValue = new JLabel("<html>" + formatCurrencyHTMLFragment(existingUnpaidPortion) + "</html>");
    infoValue.setFont(Fonts.BODY_REGULAR);
    infoValue.setForeground((existingUnpaidPortion > 0.009) ? Colors.BURGUNDY : Colors.TEXT_PRIMARY);
    infoValue.setHorizontalAlignment(SwingConstants.RIGHT);
    infoRowPanel.add(infoLabel, BorderLayout.WEST);
    infoRowPanel.add(infoValue, BorderLayout.CENTER);
    infoCardPanel.add(infoRowPanel);
    infoCardPanel.add(Box.createRigidArea(new Dimension(0, 8)));

    infoRowPanel = new JPanel(new BorderLayout(10, 0));
    infoRowPanel.setOpaque(false);
    infoLabel = new JLabel("Additional Overdue Fine:");
    infoLabel.setFont(Fonts.BODY_REGULAR.deriveFont(Font.BOLD));
    infoLabel.setForeground(Colors.TEXT_SECONDARY);
    final JLabel overdueFineDisplayLabel = new JLabel("<html>" + formatCurrencyHTMLFragment(0.0) + "</html>");
    overdueFineDisplayLabel.setFont(Fonts.BODY_REGULAR);
    overdueFineDisplayLabel.setForeground(Colors.TEXT_PRIMARY);
    overdueFineDisplayLabel.setHorizontalAlignment(SwingConstants.RIGHT);
    infoRowPanel.add(infoLabel, BorderLayout.WEST);
    infoRowPanel.add(overdueFineDisplayLabel, BorderLayout.CENTER);
    infoCardPanel.add(infoRowPanel);
    returnPanel.add(infoCardPanel);
    returnPanel.add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel conditionPanel = new JPanel(new BorderLayout(0, 10));
    conditionPanel.setOpaque(false);
    conditionPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true), " Return Condition ",
        TitledBorder.LEADING, TitledBorder.TOP, Fonts.SUBTITLE.deriveFont(Font.BOLD), Colors.TEXT_PRIMARY));
    JPanel comboBoxPanel = new JPanel(new BorderLayout(10, 0));
    comboBoxPanel.setOpaque(false);
    JLabel returnAsLabel = new JLabel("Status:");
    returnAsLabel.setFont(Fonts.BODY_REGULAR.deriveFont(Font.BOLD));
    returnAsLabel.setForeground(Colors.TEXT_SECONDARY);
    comboBoxPanel.add(returnAsLabel, BorderLayout.WEST);
    final JComboBox<String> returnedAsStatusComboBox = new JComboBox<>(
        new String[] { "Good", "Minor Damage", "Severe Damage", "Lost" });
    returnedAsStatusComboBox.setBackground(Colors.WHITE);
    returnedAsStatusComboBox.setForeground(Colors.TEXT_PRIMARY);
    returnedAsStatusComboBox.setFont(Fonts.BODY_REGULAR);
    returnedAsStatusComboBox.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    comboBoxPanel.add(returnedAsStatusComboBox, BorderLayout.CENTER);
    conditionPanel.add(comboBoxPanel, BorderLayout.NORTH);

    JPanel damageFeesPanel = new JPanel(new GridLayout(2, 2, 15, 8));
    damageFeesPanel.setOpaque(false);
    damageFeesPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

    final JLabel minorDamageFeeLabel = new JLabel(
        "<html>Minor Damage Fee (" + formatCurrencyHTMLFragment(0.00) + "):</html>");
    minorDamageFeeLabel.setFont(Fonts.BODY_REGULAR);
    minorDamageFeeLabel.setForeground(Colors.TEXT_SECONDARY);

    final JTextField minorDamageFeeField = new JTextField("0.00", 7);
    minorDamageFeeField.setBackground(Colors.WHITE);
    minorDamageFeeField.setForeground(Colors.TEXT_PRIMARY);
    minorDamageFeeField.setFont(Fonts.BODY_REGULAR);
    minorDamageFeeField.setHorizontalAlignment(JTextField.RIGHT);
    minorDamageFeeField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    damageFeesPanel.add(minorDamageFeeLabel);
    damageFeesPanel.add(minorDamageFeeField);

    final JLabel severeDamageFeeLabel = new JLabel(
        "<html>Severe Damage Fee (" + formatCurrencyHTMLFragment(0.00) + "):</html>");
    severeDamageFeeLabel.setFont(Fonts.BODY_REGULAR);
    severeDamageFeeLabel.setForeground(Colors.TEXT_SECONDARY);

    final JTextField severeDamageFeeField = new JTextField("0.00", 7);
    severeDamageFeeField.setBackground(Colors.WHITE);
    severeDamageFeeField.setForeground(Colors.TEXT_PRIMARY);
    severeDamageFeeField.setFont(Fonts.BODY_REGULAR);
    severeDamageFeeField.setHorizontalAlignment(JTextField.RIGHT);
    severeDamageFeeField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    damageFeesPanel.add(severeDamageFeeLabel);
    damageFeesPanel.add(severeDamageFeeField);

    minorDamageFeeLabel.setVisible(false);
    minorDamageFeeField.setVisible(false);
    severeDamageFeeLabel.setVisible(false);
    severeDamageFeeField.setVisible(false);
    conditionPanel.add(damageFeesPanel, BorderLayout.CENTER);
    returnPanel.add(conditionPanel);
    returnPanel.add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel notesPanel = new JPanel(new BorderLayout());
    notesPanel.setOpaque(false);
    final JTextArea notesOrDamageReasonArea = new JTextArea(3, 20);
    notesOrDamageReasonArea.setBackground(Colors.PARCHMENT);
    notesOrDamageReasonArea.setForeground(Colors.TEXT_PRIMARY);
    notesOrDamageReasonArea.setFont(Fonts.BODY_REGULAR);
    notesOrDamageReasonArea.setLineWrap(true);
    notesOrDamageReasonArea.setWrapStyleWord(true);
    JScrollPane scrollNotes = new JScrollPane(notesOrDamageReasonArea);
    scrollNotes.getViewport().setBackground(Colors.PARCHMENT);
    TitledBorder notesBorder = BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true), " Notes / Reason ",
        TitledBorder.LEADING, TitledBorder.TOP, Fonts.BODY_REGULAR.deriveFont(Font.BOLD), Colors.TEXT_SECONDARY);
    scrollNotes.setBorder(BorderFactory.createCompoundBorder(notesBorder, BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    notesPanel.add(scrollNotes, BorderLayout.CENTER);
    notesPanel.setVisible(false);
    returnPanel.add(notesPanel);
    returnPanel.add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel totalsPanel = new JPanel();
    totalsPanel.setLayout(new BoxLayout(totalsPanel, BoxLayout.Y_AXIS));
    totalsPanel.setOpaque(false);
    totalsPanel.setBorder(
        BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Colors.MEDIUM_WOOD.darker()),
            BorderFactory.createEmptyBorder(12, 0, 0, 5)));
    final JLabel totalNewChargesDisplayLabel = new JLabel(
        "<html>ADDITIONAL CHARGES: " + formatCurrencyHTMLFragment(0.0) + "</html>");
    totalNewChargesDisplayLabel.setFont(Fonts.TITLE);
    totalNewChargesDisplayLabel.setForeground(Colors.GOLD);
    totalNewChargesDisplayLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
    totalsPanel.add(totalNewChargesDisplayLabel);
    totalsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    final JLabel grandTotalDueForTxLabel = new JLabel(
        "<html>TOTAL DUE: " + formatCurrencyHTMLFragment(0.0) + "</html>");
    grandTotalDueForTxLabel.setFont(Fonts.SUBHEADER);
    grandTotalDueForTxLabel.setForeground(Colors.ERROR);
    grandTotalDueForTxLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
    totalsPanel.add(grandTotalDueForTxLabel);
    returnPanel.add(totalsPanel);

    Runnable updateReturnFinesAndTotals = () -> {
      double existingUnpaid = Math.max(0, previouslyRecordedTotalFineForTx - amountAlreadyPaidOnThisTx);
      double newOverdueFine = calculateOverdueFineAmount(dueDateStr);
      double currentReturnNewCharges = newOverdueFine;
      String selectedOutcome = (String) returnedAsStatusComboBox.getSelectedItem();
      try {
        if ("Minor Damage".equals(selectedOutcome) && minorDamageFeeField.isVisible()) {
          currentReturnNewCharges += Double.parseDouble(minorDamageFeeField.getText());
        } else if ("Severe Damage".equals(selectedOutcome) && severeDamageFeeField.isVisible()) {
          currentReturnNewCharges += Double.parseDouble(severeDamageFeeField.getText());
        } else if ("Lost".equals(selectedOutcome) && parentBookTitleIdx != -1) {
          currentReturnNewCharges += DataManager.bookPrices.get(parentBookTitleIdx);
        }
      } catch (NumberFormatException ignored) {
      }
      double grandTotalOwedForTx = existingUnpaid + currentReturnNewCharges;

      overdueFineDisplayLabel.setText("<html>" + formatCurrencyHTMLFragment(newOverdueFine) + "</html>");
      overdueFineDisplayLabel.setForeground(newOverdueFine > 0.009 ? Colors.WARNING : Colors.TEXT_PRIMARY);
      totalNewChargesDisplayLabel
          .setText("<html>ADDITIONAL CHARGES: " + formatCurrencyHTMLFragment(currentReturnNewCharges) + "</html>");
      grandTotalDueForTxLabel
          .setText("<html>TOTAL DUE: " + formatCurrencyHTMLFragment(grandTotalOwedForTx) + "</html>");

      if (SwingUtilities.isEventDispatchThread()) {
        returnPanel.revalidate();
        returnPanel.repaint();
      } else {
        SwingUtilities.invokeLater(() -> {
          returnPanel.revalidate();
          returnPanel.repaint();
        });
      }
    };

    minorDamageFeeField.getDocument().addDocumentListener(new SimpleDocumentListener(updateReturnFinesAndTotals));
    severeDamageFeeField.getDocument().addDocumentListener(new SimpleDocumentListener(updateReturnFinesAndTotals));

    returnedAsStatusComboBox.addItemListener(it -> {
      if (it.getStateChange() == ItemEvent.SELECTED) {
        String selected = (String) it.getItem();
        boolean isMinor = "Minor Damage".equals(selected);
        boolean isSevere = "Severe Damage".equals(selected);
        boolean isLost = "Lost".equals(selected);
        boolean showNotes = isMinor || isSevere || isLost;

        minorDamageFeeLabel.setVisible(isMinor);
        minorDamageFeeField.setVisible(isMinor);
        if (isMinor) {
          minorDamageFeeField.setText("0.00");
        }
        severeDamageFeeLabel.setVisible(isSevere);
        severeDamageFeeField.setVisible(isSevere);
        if (isSevere) {
          severeDamageFeeField.setText(String.format("%.2f",
              (parentBookTitleIdx != -1 && DataManager.bookPrices.get(parentBookTitleIdx) > 0)
                  ? DataManager.bookPrices.get(parentBookTitleIdx) * 0.50
                  : 0.00));
        }
        notesPanel.setVisible(showNotes);
        notesOrDamageReasonArea.setEnabled(showNotes);
        String notesTitle = "Notes / Reason";
        if (isMinor)
          notesTitle = "Minor Damage Details (Optional)";
        else if (isSevere)
          notesTitle = "Severe Damage Details (Required)";
        else if (isLost)
          notesTitle = "Notes on Loss (Optional)";
        ((TitledBorder) ((CompoundBorder) scrollNotes.getBorder()).getOutsideBorder()).setTitle(" " + notesTitle + " ");

        if (showNotes) {
          SwingUtilities.invokeLater(notesOrDamageReasonArea::requestFocusInWindow);
        } else {
          notesOrDamageReasonArea.setText("");
        }
        updateReturnFinesAndTotals.run();
        Window win = SwingUtilities.getWindowAncestor(returnPanel);
        if (win instanceof JDialog) {
          ((JDialog) win).pack();
        } else if (win != null) {
          win.invalidate();
          win.validate();
          win.repaint();
        }
      }
    });
    updateReturnFinesAndTotals.run();

    final JDialog returnDialog = new JDialog(this, "Process Book Return", true);
    returnDialog.setResizable(false);
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    buttonPanel.setBackground(Colors.BACKGROUND);
    buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));
    JButton cancelButton = new JButton("Cancel");
    styleButton(cancelButton, Colors.LIGHT_WOOD, Colors.TEXT_PRIMARY, false);
    cancelButton.addActionListener(event -> returnDialog.dispose());
    JButton confirmButton = new JButton("Confirm Return");
    styleButton(confirmButton, Colors.EMERALD, Colors.WHITE, true);
    buttonPanel.add(cancelButton);
    buttonPanel.add(confirmButton);
    JPanel contentPane = new JPanel(new BorderLayout());
    contentPane.setBackground(Colors.BACKGROUND);
    contentPane.add(returnPanel, BorderLayout.CENTER);
    contentPane.add(buttonPanel, BorderLayout.SOUTH);
    returnDialog.setContentPane(contentPane);
    returnDialog.pack();
    returnDialog.setLocationRelativeTo(this);
    final int[] dialogResult = { JOptionPane.CANCEL_OPTION };

    confirmButton.addActionListener(event -> {
      String selectedOutcome = (String) returnedAsStatusComboBox.getSelectedItem();
      String notes = notesOrDamageReasonArea.getText().trim();
      if ("Minor Damage".equals(selectedOutcome)) {
        try {
          double fee = Double.parseDouble(minorDamageFeeField.getText());
          if (fee < 0)
            throw new NumberFormatException("Fee cannot be negative.");
        } catch (NumberFormatException ex) {
          JOptionPane.showMessageDialog(returnDialog, "Invalid Minor Damage Fee: " + ex.getMessage(), "Input Error",
              JOptionPane.ERROR_MESSAGE);
          return;
        }
      }
      if ("Severe Damage".equals(selectedOutcome)) {
        if (notes.isEmpty()) {
          JOptionPane.showMessageDialog(returnDialog, "Notes are required for Severe Damage.", "Input Required",
              JOptionPane.WARNING_MESSAGE);
          return;
        }
        try {
          double fee = Double.parseDouble(severeDamageFeeField.getText());
          if (fee < 0)
            throw new NumberFormatException("Fee cannot be negative.");
        } catch (NumberFormatException ex) {
          JOptionPane.showMessageDialog(returnDialog, "Invalid Severe Damage Fee: " + ex.getMessage(), "Input Error",
              JOptionPane.ERROR_MESSAGE);
          return;
        }
      }
      dialogResult[0] = JOptionPane.OK_OPTION;
      returnDialog.dispose();
    });
    returnDialog.setVisible(true);

    if (dialogResult[0] == JOptionPane.OK_OPTION) {
      String selectedOutcome = (String) returnedAsStatusComboBox.getSelectedItem();
      String notes = notesOrDamageReasonArea.getText().trim();
      double feeForMinorDamage = 0.0, feeForSevereDamage = 0.0;

      if ("Minor Damage".equals(selectedOutcome)) {
        try {
          feeForMinorDamage = Double.parseDouble(minorDamageFeeField.getText());
        } catch (NumberFormatException ex) {
          feeForMinorDamage = 0;
        }
      }
      if ("Severe Damage".equals(selectedOutcome)) {
        try {
          feeForSevereDamage = Double.parseDouble(severeDamageFeeField.getText());
        } catch (NumberFormatException ex) {
          feeForSevereDamage = 0;
        }
      }

      double newlyCalculatedOverdueFine = calculateOverdueFineAmount(dueDateStr);
      double newChargesThisReturn = newlyCalculatedOverdueFine;
      if ("Minor Damage".equals(selectedOutcome))
        newChargesThisReturn += feeForMinorDamage;
      if ("Severe Damage".equals(selectedOutcome))
        newChargesThisReturn += feeForSevereDamage;
      if ("Lost".equals(selectedOutcome) && parentBookTitleIdx != -1)
        newChargesThisReturn += DataManager.bookPrices.get(parentBookTitleIdx);

      double updatedTotalFineForTx = previouslyRecordedTotalFineForTx + newChargesThisReturn;
      double requiredPaymentForSettlement = Math.max(0, updatedTotalFineForTx - amountAlreadyPaidOnThisTx);
      double paymentMadeThisSession = 0.0;

      if (requiredPaymentForSettlement > 0.009) {
        Double paymentObj = showPaymentDialog(requiredPaymentForSettlement);
        if (paymentObj == null) {
          JOptionPane.showMessageDialog(this,
              "Return process aborted because payment was not completed.\nThe book has NOT been marked as returned.",
              "Return Aborted", JOptionPane.WARNING_MESSAGE);
          loadCopiesData();
          return;
        }
        paymentMadeThisSession = paymentObj;
      }

      StringBuilder fineReasonBuilder = new StringBuilder(
          existingFineReasonForTx == null || existingFineReasonForTx.equalsIgnoreCase("N/A")
              || existingFineReasonForTx.trim().isEmpty() ? "" : existingFineReasonForTx.trim());
      if (fineReasonBuilder.length() > 0 && !fineReasonBuilder.toString().endsWith(".")
          && !fineReasonBuilder.toString().endsWith(" "))
        fineReasonBuilder.append(". ");
      else if (fineReasonBuilder.length() > 0 && !fineReasonBuilder.toString().endsWith(" "))
        fineReasonBuilder.append(" ");

      if (newlyCalculatedOverdueFine > 0)
        fineReasonBuilder.append("Overdue: ").append(formatCurrencyHTMLFragment(newlyCalculatedOverdueFine))
            .append(". ");

      String finalTransactionStatus = "Returned", finalCopyStatus = "Available", copyDamageReason = "N/A";
      double lossFeeForThisReturn = 0;

      switch (selectedOutcome) {
        case "Minor Damage":
          copyDamageReason = notes.isEmpty() ? "Marked as damaged" : notes;
          if (feeForMinorDamage > 0)
            fineReasonBuilder.append("Minor Damage Fee: ").append(formatCurrencyHTMLFragment(feeForMinorDamage))
                .append(". ");
          if (!notes.isEmpty() && !"Marked as damaged".equals(notes))
            fineReasonBuilder.append("Damage Notes: ").append(notes).append(". ");
          else if (notes.isEmpty() && feeForMinorDamage > 0)
            fineReasonBuilder.append("Damage Notes: Marked as damaged. ");
          DataManager.damageCompensation.set(activeTransactionIdx,
              DataManager.damageCompensation.get(activeTransactionIdx) + feeForMinorDamage);
          break;
        case "Severe Damage":
          finalTransactionStatus = "Returned Damaged";
          finalCopyStatus = "Damaged";
          copyDamageReason = notes.isEmpty() ? "Marked as damaged" : notes;
          fineReasonBuilder.append("Severe Damage Fee: ").append(formatCurrencyHTMLFragment(feeForSevereDamage))
              .append(". Notes: ").append(copyDamageReason).append(". ");
          DataManager.damageCompensation.set(activeTransactionIdx,
              DataManager.damageCompensation.get(activeTransactionIdx) + feeForSevereDamage);
          break;
        case "Lost":
          finalTransactionStatus = "Lost";
          finalCopyStatus = "Lost";
          copyDamageReason = notes.isEmpty() ? "Marked as lost" : notes;
          if (parentBookTitleIdx != -1) {
            lossFeeForThisReturn = DataManager.bookPrices.get(parentBookTitleIdx);
            fineReasonBuilder.append("Lost Book Fee: ").append(formatCurrencyHTMLFragment(lossFeeForThisReturn))
                .append(". ");
            if (!notes.isEmpty() && !"Marked as lost".equals(notes))
              fineReasonBuilder.append("Notes on Loss: ").append(notes).append(". ");
            else if (notes.isEmpty())
              fineReasonBuilder.append("Notes on Loss: Marked as lost. ");
            DataManager.lossCompensation.set(activeTransactionIdx,
                DataManager.lossCompensation.get(activeTransactionIdx) + lossFeeForThisReturn);
          } else {
            fineReasonBuilder.append("Lost book fee error (book price not found). ");
          }
          break;
      }

      DataManager.transactionFines.set(activeTransactionIdx, updatedTotalFineForTx);
      if (paymentMadeThisSession > 0) {
        DataManager.transactionAmountPaid.set(activeTransactionIdx, amountAlreadyPaidOnThisTx + paymentMadeThisSession);
      }

      boolean isFineNowCompletelySettled = (DataManager.transactionAmountPaid
          .get(activeTransactionIdx) >= updatedTotalFineForTx - 0.009);
      DataManager.finesPaid.set(activeTransactionIdx, isFineNowCompletelySettled);

      if (!"Returned Damaged".equals(finalTransactionStatus) && !"Lost".equals(finalTransactionStatus)) {
        if (!isFineNowCompletelySettled && updatedTotalFineForTx > 0.009) {
          finalTransactionStatus = "Returned (Fines Assessed)";
        } else if (isFineNowCompletelySettled && updatedTotalFineForTx > 0.009) {
          finalTransactionStatus = "Returned (Fines Settled)";
        } else {
          finalTransactionStatus = "Returned";
        }
      }

      DataManager.transactionStatuses.set(activeTransactionIdx, finalTransactionStatus);
      DataManager.fineReasons.set(activeTransactionIdx,
          fineReasonBuilder.toString().trim().isEmpty() ? "N/A" : fineReasonBuilder.toString().trim());
      DataManager.copyStatuses.set(currentCopyIdx, finalCopyStatus);
      DataManager.damageReasons.set(currentCopyIdx, copyDamageReason);
      DataManager.currentTransactionIds.set(currentCopyIdx, "-1");

      if (parentBookTitleIdx != -1) {
        if (finalCopyStatus.equals("Available")) {
          DataManager.availableAmount.set(parentBookTitleIdx,
              Math.min(DataManager.bookAmounts.get(parentBookTitleIdx),
                  DataManager.availableAmount.get(parentBookTitleIdx) + 1));
        }
      }

      if (memberIdx != -1) {
        DataManager.booksBorrowedCount.set(memberIdx, Math.max(0, DataManager.booksBorrowedCount.get(memberIdx) - 1));
      }
      DataManager.transactionReturnDates.set(activeTransactionIdx, dateFormat.format(new Date()));

      FileManager.saveAllData();
      loadCopiesData();

      double finalAmountStillDueAfterReturn = DataManager.transactionFines.get(activeTransactionIdx)
          - DataManager.transactionAmountPaid.get(activeTransactionIdx);
      String paymentConfirmationHTML = (paymentMadeThisSession > 0)
          ? "<br>Payment of " + formatCurrencyHTMLFragment(paymentMadeThisSession) + " recorded."
          : "";
      String finalMessage = "<html>Return processed for Copy ID: " + copyIdToReturn +
          "<br>Final Book Status: " + finalCopyStatus +
          paymentConfirmationHTML +
          (finalAmountStillDueAfterReturn > 0.009
              ? "<br>Total Amount Still Due: " + formatCurrencyHTMLFragment(finalAmountStillDueAfterReturn)
              : "<br>Transaction Settled.")
          + "</html>";
      JOptionPane.showMessageDialog(this, finalMessage, "Return Processed", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private double calculateOverdueFineAmount(String dueDateStr) {
    try {
      Date dueDate = dateFormat.parse(dueDateStr);
      Calendar calToday = Calendar.getInstance();
      calToday.set(Calendar.HOUR_OF_DAY, 0);
      calToday.set(Calendar.MINUTE, 0);
      calToday.set(Calendar.SECOND, 0);
      calToday.set(Calendar.MILLISECOND, 0);
      Date today = calToday.getTime();

      Calendar calDue = Calendar.getInstance();
      calDue.setTime(dueDate);
      calDue.set(Calendar.HOUR_OF_DAY, 0);
      calDue.set(Calendar.MINUTE, 0);
      calDue.set(Calendar.SECOND, 0);
      calDue.set(Calendar.MILLISECOND, 0);
      Date dueDayOnly = calDue.getTime();

      if (dueDayOnly.before(today)) {
        long diffInMillis = today.getTime() - dueDayOnly.getTime();
        long daysOverdue = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS);
        if (daysOverdue <= 0 && diffInMillis > 0)
          daysOverdue = 1;
        daysOverdue = Math.min(daysOverdue, DataManager.maxOverdueDays);
        return daysOverdue * DataManager.overdueFinePerDay;
      }
    } catch (ParseException ex) {
      System.err.println("Error parsing due date for fine calculation: " + dueDateStr + " - " + ex.getMessage());
    }
    return 0.0;
  }

  private void updateCopyActionButtonsState() {
    int selectedRow = copiesTable.getSelectedRow();
    boolean isCopySelected = selectedRow != -1;
    boolean isHeadLibrarian = DataManager.currentUser != -1
        && DataManager.currentUser < DataManager.isHeadLibrarians.size()
        && DataManager.isHeadLibrarians.get(DataManager.currentUser);

    addCopyButton.setVisible(isHeadLibrarian);
    removeCopyButton.setVisible(isHeadLibrarian);

    String status = "";
    if (isCopySelected) {
      try {
        int modelRowIndex = copiesTable.convertRowIndexToModel(selectedRow);
        if (modelRowIndex >= 0 && modelRowIndex < copiesTableModel.getRowCount()) {
          status = (String) copiesTableModel.getValueAt(modelRowIndex, 1);
        } else {
          isCopySelected = false;
        }
      } catch (Exception e) {
        isCopySelected = false;
      }
    }

    borrowCopyButton.setEnabled(isCopySelected && "Available".equals(status));
    returnCopyButton.setEnabled(isCopySelected && "Borrowed".equals(status));
    updateStatusButton.setEnabled(isCopySelected && !"Borrowed".equals(status));
    removeCopyButton.setEnabled(isCopySelected && isHeadLibrarian && !"Borrowed".equals(status));

    if (!isCopySelected) {
      borrowCopyButton.setEnabled(false);
      returnCopyButton.setEnabled(false);
      updateStatusButton.setEnabled(false);
      if (removeCopyButton.isVisible())
        removeCopyButton.setEnabled(false);
    }
    addCopyButton.setEnabled(isHeadLibrarian);
  }

  private void performAddCopy(ActionEvent e) {
    int bookIndex = DataManager.findBook(bookId);
    if (bookIndex == -1) {
      JOptionPane.showMessageDialog(this, "Parent book title not found. Cannot add copy.", "Error",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    String newCopyId = DataManager.generateId("C", DataManager.copyIds);
    DataManager.copyIds.add(newCopyId);
    DataManager.parentBookIds.add(bookId);
    DataManager.copyStatuses.add("Available");
    DataManager.damageReasons.add("N/A");
    DataManager.timesBorrowed.add(0);
    DataManager.currentTransactionIds.add("-1");
    DataManager.bookAmounts.set(bookIndex, DataManager.bookAmounts.get(bookIndex) + 1);
    DataManager.availableAmount.set(bookIndex, DataManager.availableAmount.get(bookIndex) + 1);
    FileManager.saveCopies();
    FileManager.saveBooks();
    loadCopiesData();
    JOptionPane.showMessageDialog(this, "New copy " + newCopyId + " added successfully.", "Success",
        JOptionPane.INFORMATION_MESSAGE);
  }

  private void performBorrowCopy(ActionEvent e) {
    int selectedRow = copiesTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select an available copy to borrow.", "No Copy Selected",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRow = copiesTable.convertRowIndexToModel(selectedRow);
    String copyId = (String) copiesTableModel.getValueAt(modelRow, 0);

    if (!"Available".equals((String) copiesTableModel.getValueAt(modelRow, 1))) {
      JOptionPane.showMessageDialog(this, "Selected copy is not available.", "Copy Unavailable",
          JOptionPane.WARNING_MESSAGE);
      loadCopiesData();
      return;
    }

    BorrowBookDialog borrowDialog = new BorrowBookDialog(app, copyId, this);
    borrowDialog.setVisible(true);
  }

  private void performRemoveCopy(ActionEvent e) {
    int selectedViewRow = copiesTable.getSelectedRow();
    if (selectedViewRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select a copy to remove.", "No Copy Selected",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRow = copiesTable.convertRowIndexToModel(selectedViewRow);
    String copyIdToRemove = (String) copiesTableModel.getValueAt(modelRow, 0);
    int copyIndex = DataManager.findCopy(copyIdToRemove);

    if (copyIndex == -1) {
      JOptionPane.showMessageDialog(this, "Error: Selected copy not found in internal data.", "Error",
          JOptionPane.ERROR_MESSAGE);
      return;
    }

    String currentStatus = DataManager.copyStatuses.get(copyIndex);
    if ("Borrowed".equals(currentStatus)) {
      JOptionPane.showMessageDialog(this, "Cannot remove a 'Borrowed' copy. Please return it first.", "Action Denied",
          JOptionPane.ERROR_MESSAGE);
      return;
    }

    int confirmation = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to permanently remove copy '" + copyIdToRemove + "'?\nThis action cannot be undone.",
        "Confirm Remove Copy", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

    if (confirmation == JOptionPane.YES_OPTION) {
      String parentBookIdOfCopy = DataManager.parentBookIds.get(copyIndex);
      int bookTitleIndex = DataManager.findBook(parentBookIdOfCopy);

      DataManager.copyIds.remove(copyIndex);
      DataManager.parentBookIds.remove(copyIndex);
      DataManager.copyStatuses.remove(copyIndex);
      DataManager.damageReasons.remove(copyIndex);
      DataManager.timesBorrowed.remove(copyIndex);
      DataManager.currentTransactionIds.remove(copyIndex);

      if (bookTitleIndex != -1) {
        DataManager.bookAmounts.set(bookTitleIndex, Math.max(0, DataManager.bookAmounts.get(bookTitleIndex) - 1));
        if ("Available".equals(currentStatus)) {
          DataManager.availableAmount.set(bookTitleIndex,
              Math.max(0, DataManager.availableAmount.get(bookTitleIndex) - 1));
        }
        if (DataManager.availableAmount.get(bookTitleIndex) > DataManager.bookAmounts.get(bookTitleIndex)) {
          DataManager.availableAmount.set(bookTitleIndex, DataManager.bookAmounts.get(bookTitleIndex));
        }
      }

      FileManager.saveCopies();
      FileManager.saveBooks();
      loadCopiesData();
      JOptionPane.showMessageDialog(this, "Copy '" + copyIdToRemove + "' has been removed.", "Copy Removed",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private Double showPaymentDialog(double amountDue) {
    JTextField paymentField = new JTextField(10);
    paymentField.setBackground(Colors.WHITE);
    paymentField.setForeground(Colors.TEXT_PRIMARY);
    paymentField.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
    paymentField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1, true),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    paymentField.setHorizontalAlignment(JTextField.RIGHT);

    JPanel paymentPanel = new JPanel(new GridBagLayout());
    paymentPanel.setBackground(Colors.BACKGROUND);
    paymentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    GridBagConstraints gbcPay = new GridBagConstraints();
    gbcPay.insets = new Insets(5, 5, 5, 5);
    gbcPay.anchor = GridBagConstraints.WEST;

    JLabel paymentPromptLabel = new JLabel(
        "<html>Total due: " + formatCurrencyHTMLFragment(amountDue) + ". Enter payment:</html>");
    paymentPromptLabel.setFont(Fonts.BODY_REGULAR.deriveFont((float) Fonts.SIZE_SUBTITLE));
    paymentPromptLabel.setForeground(Colors.TEXT_SECONDARY);
    gbcPay.gridx = 0;
    gbcPay.gridy = 0;
    gbcPay.gridwidth = 2;
    paymentPanel.add(paymentPromptLabel, gbcPay);

    gbcPay.gridy = 1;
    gbcPay.gridx = 0;
    gbcPay.gridwidth = 2;
    gbcPay.fill = GridBagConstraints.HORIZONTAL;
    gbcPay.weightx = 1.0;
    paymentPanel.add(paymentField, gbcPay);

    SwingUtilities.invokeLater(paymentField::requestFocusInWindow);

    int paymentDialogResult = JOptionPane.showConfirmDialog(this,
        paymentPanel, "Record Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (paymentDialogResult == JOptionPane.OK_OPTION) {
      String paymentInputStr = paymentField.getText();
      double paymentMade = 0.0;
      if (paymentInputStr != null && !paymentInputStr.trim().isEmpty()) {
        try {
          paymentMade = Double.parseDouble(paymentInputStr.trim());
          if (paymentMade < 0) {
            JOptionPane.showMessageDialog(this, "Payment amount cannot be negative.", "Invalid Payment",
                JOptionPane.ERROR_MESSAGE);
            return 0.0;
          } else if (paymentMade > amountDue + 0.001) {
            String overPaymentMsg = "<html>Payment " + formatCurrencyHTMLFragment(paymentMade) +
                " exceeds amount due " + formatCurrencyHTMLFragment(amountDue) +
                ".<br>Record payment as " + formatCurrencyHTMLFragment(amountDue) + "?</html>";
            int confirmOver = JOptionPane.showConfirmDialog(this, overPaymentMsg,
                "Confirm Overpayment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            return (confirmOver == JOptionPane.YES_OPTION) ? amountDue : 0.0;
          }
          return paymentMade;
        } catch (NumberFormatException ex) {
          JOptionPane.showMessageDialog(this, "Invalid payment amount entered.", "Invalid Input",
              JOptionPane.ERROR_MESSAGE);
          return 0.0;
        }
      }
      return 0.0;
    }
    return null;
  }

  private static class SimpleDocumentListener implements DocumentListener {
    private Runnable action;

    public SimpleDocumentListener(Runnable action) {
      this.action = action;
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
      action.run();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
      action.run();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
    }
  }
}
