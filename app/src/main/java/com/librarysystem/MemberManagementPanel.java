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
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MemberManagementPanel extends JPanel {

  private App app;
  private JTable memberTable;
  private DefaultTableModel tableModel;
  private JTextField searchField;
  private JComboBox<String> memberTypeFilterComboBox;
  private JButton addButton, editButton, deleteButton;
  private TableRowSorter<DefaultTableModel> sorter;

  private final String CURRENCY_FALLBACK_FONT = "Arial";

  private static final String[] COLUMN_NAMES = {
      "Member ID", "Name", "Member Type", "Books Borrowed", "Amount Unpaid"
  };

  static final int MEMBER_ID_COL = 0;
  static final int NAME_COL = 1;
  static final int TYPE_COL = 2;
  static final int BOOKS_BORROWED_COL = 3;
  static final int OUTSTANDING_FINES_COL = 4;

  public MemberManagementPanel(App app) {
    this.app = app;
    initComponents();
  }

  private String formatCellCurrencyHTML(double amount, Color fgColor) {
    String hexColor = String.format("#%02x%02x%02x", fgColor.getRed(), fgColor.getGreen(), fgColor.getBlue());
    String formattedAmount = String.format("%.2f", amount);
    return "<html><body style='margin:0; padding:0;'><span style='font-family:\"" + CURRENCY_FALLBACK_FONT
        + "\"; color:" + hexColor + ";'>\u20B1" + formattedAmount + "</span></body></html>";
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

    JLabel titleLabel = new JLabel("Member Management");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(Colors.PARCHMENT);

    JLabel subtitleLabel = new JLabel("Manage library member information and status.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));

    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);
    headerPanel.add(textPanel, BorderLayout.WEST);

    return headerPanel;
  }

  private JPanel createFilterPanel() {
    JPanel topControlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    topControlsPanel.setOpaque(false);
    topControlsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

    JLabel searchLabel = new JLabel("Search:");
    searchLabel.setFont(Fonts.BODY_BOLD);
    searchLabel.setForeground(Colors.TEXT_SECONDARY);
    topControlsPanel.add(searchLabel);

    searchField = new JTextField(20);
    searchField.putClientProperty("JTextField.placeholderText", "ID, Name, Type...");
    searchField.setFont(Fonts.BODY_REGULAR);
    searchField.setForeground(Colors.TEXT_PRIMARY);
    searchField.setBackground(Colors.WHITE);
    searchField.setCaretColor(Colors.TEXT_PRIMARY);
    searchField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    searchField.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        filterTable();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        filterTable();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        filterTable();
      }
    });
    topControlsPanel.add(searchField);

    JLabel typeFilterLabel = new JLabel("Type:");
    typeFilterLabel.setFont(Fonts.BODY_BOLD);
    typeFilterLabel.setForeground(Colors.TEXT_SECONDARY);
    topControlsPanel.add(typeFilterLabel);

    String[] memberTypesForFilter = { "All Types", "Student", "Faculty", "Administration" };
    memberTypeFilterComboBox = new JComboBox<>(memberTypesForFilter);
    memberTypeFilterComboBox.setFont(Fonts.BODY_REGULAR);
    memberTypeFilterComboBox.setForeground(Colors.TEXT_PRIMARY);
    memberTypeFilterComboBox.setBackground(Colors.WHITE);
    memberTypeFilterComboBox.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD));
    memberTypeFilterComboBox.setPreferredSize(new Dimension(150, searchField.getPreferredSize().height));
    memberTypeFilterComboBox.addActionListener(e -> filterTable());
    topControlsPanel.add(memberTypeFilterComboBox);

    return topControlsPanel;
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
          case BOOKS_BORROWED_COL:
            return Integer.class;
          case OUTSTANDING_FINES_COL:
            return Double.class;
          default:
            return String.class;
        }
      }
    };
    memberTable = new JTable(tableModel);
    memberTable.setFont(Fonts.BODY_REGULAR);
    memberTable.setRowHeight(28);
    memberTable.setGridColor(Colors.LIGHT_WOOD);
    memberTable.setShowGrid(true);
    memberTable.setSelectionBackground(Colors.SELECTED);
    memberTable.setSelectionForeground(Colors.TEXT_PRIMARY);
    memberTable.setAutoCreateRowSorter(true);

    memberTable.getTableHeader().setFont(Fonts.TABLE_HEADER);
    memberTable.getTableHeader().setBackground(Colors.TABLE_HEADER);
    memberTable.getTableHeader().setForeground(Colors.PARCHMENT);
    memberTable.getTableHeader().setReorderingAllowed(false);
    memberTable.getTableHeader().setPreferredSize(new Dimension(0, 35));

    try {
      MemberAlternatingRowRenderer renderer = new MemberAlternatingRowRenderer(
          Colors.BACKGROUND, Colors.TABLE_ROW_ALT, Colors.TEXT_PRIMARY, this::formatCellCurrencyHTML);
      memberTable.setDefaultRenderer(Object.class, renderer);
      memberTable.setDefaultRenderer(Double.class, renderer);
      memberTable.setDefaultRenderer(Integer.class, renderer);

      memberTable.getTableHeader().setDefaultRenderer(new CustomTableHeaderRenderer(
          memberTable.getTableHeader().getDefaultRenderer(),
          Fonts.TABLE_HEADER, Colors.PARCHMENT, Colors.TABLE_HEADER));
    } catch (Exception e) {
      System.err.println("MemberManagementPanel: error applying custom renderers: " + e.getMessage());
    }

    sorter = new TableRowSorter<>(tableModel);
    memberTable.setRowSorter(sorter);

    memberTable.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          openEditMemberDialog();
        }
      }
    });

    memberTable.getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting()) {
        updateActionButtonsState();
      }
    });

    JScrollPane scrollPane = new JScrollPane(memberTable);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    scrollPane.getViewport().setBackground(Colors.BACKGROUND);
    scrollPane.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.MEDIUM_WOOD));
    tablePanel.add(scrollPane, BorderLayout.CENTER);

    return tablePanel;
  }

  private JPanel createActionPanel() {
    JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    actionPanel.setOpaque(false);

    addButton = new JButton("Add Member");
    addButton.setFont(Fonts.SUBTITLE);
    addButton.setBackground(Colors.SUCCESS);
    addButton.setForeground(Colors.WHITE);
    addButton.setToolTipText("Add a new library member");
    addButton.setFocusPainted(false);
    addButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    addButton.addActionListener(e -> openAddMemberDialog());
    actionPanel.add(addButton);

    editButton = new JButton("Edit Selected");
    editButton.setFont(Fonts.SUBTITLE);
    editButton.setBackground(Colors.INFO);
    editButton.setForeground(Colors.WHITE);
    editButton.setToolTipText("Edit details of the selected member");
    editButton.setFocusPainted(false);
    editButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    editButton.addActionListener(e -> openEditMemberDialog());
    editButton.setEnabled(false);
    actionPanel.add(editButton);

    deleteButton = new JButton("Delete Selected");
    deleteButton.setFont(Fonts.SUBTITLE);
    deleteButton.setBackground(Colors.BURGUNDY);
    deleteButton.setForeground(Colors.WHITE);
    deleteButton.setToolTipText("Delete the selected member");
    deleteButton.setFocusPainted(false);
    deleteButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    deleteButton.addActionListener(e -> deleteSelectedMember());
    deleteButton.setEnabled(false);
    actionPanel.add(deleteButton);

    return actionPanel;
  }

  private void updateActionButtonsState() {
    boolean isSelected = memberTable.getSelectedRow() != -1;
    editButton.setEnabled(isSelected);
    deleteButton.setEnabled(isSelected);
  }

  private void filterTable() {
    if (sorter == null)
      return;
    String searchText = searchField.getText().trim();
    String selectedMemberType = (String) memberTypeFilterComboBox.getSelectedItem();
    List<RowFilter<Object, Object>> allFilters = new ArrayList<>();

    if (!searchText.isEmpty()) {
      try {

        String quotedSearchText = "(?i)" + Pattern.quote(searchText);
        List<RowFilter<Object, Object>> textSearchFilters = new ArrayList<>();
        textSearchFilters.add(RowFilter.regexFilter(quotedSearchText, MEMBER_ID_COL));
        textSearchFilters.add(RowFilter.regexFilter(quotedSearchText, NAME_COL));
        textSearchFilters.add(RowFilter.regexFilter(quotedSearchText, TYPE_COL));
        allFilters.add(RowFilter.orFilter(textSearchFilters));
      } catch (java.util.regex.PatternSyntaxException e) {
        System.err.println("Invalid regex in member search: " + e.getMessage());

      }
    }

    if (selectedMemberType != null && !"All Types".equals(selectedMemberType)) {
      allFilters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedMemberType) + "$", TYPE_COL));
    }

    try {
      sorter.setRowFilter(allFilters.isEmpty() ? null : RowFilter.andFilter(allFilters));
    } catch (Exception e) {
      System.err.println("Error applying member filters: " + e.getMessage());
      sorter.setRowFilter(null);
    }
  }

  private void loadMemberData() {
    int selectedViewRow = memberTable.getSelectedRow();
    String selectedMemberId = null;
    if (selectedViewRow != -1) {
      try {
        int modelRow = memberTable.convertRowIndexToModel(selectedViewRow);
        if (modelRow != -1 && modelRow < tableModel.getRowCount()) {
          selectedMemberId = (String) tableModel.getValueAt(modelRow, MEMBER_ID_COL);
        }
      } catch (IndexOutOfBoundsException e) {
        System.err.println("Error retrieving selected member ID before reload: " + e.getMessage());
        selectedMemberId = null;
      }
    }

    tableModel.setRowCount(0);
    if (DataManager.memberIds != null) {
      int memberCount = DataManager.memberIds.size();
      if (DataManager.memberNames.size() != memberCount ||
          DataManager.memberTypes.size() != memberCount ||
          DataManager.booksBorrowedCount.size() != memberCount) {
        System.err.println("MemberManagementPanel: Data inconsistency in member lists lengths.");
        JOptionPane.showMessageDialog(this, "Critical data inconsistency detected. Please check logs.", "Data Error",
            JOptionPane.ERROR_MESSAGE);
        return;
      }

      for (int i = 0; i < memberCount; i++) {
        String currentMemberId = DataManager.memberIds.get(i);
        double totalOutstandingFine = 0.0;

        if (DataManager.transactionIds != null) {
          for (int j = 0; j < DataManager.transactionIds.size(); j++) {
            if (j < DataManager.transactionMemberIds.size() &&
                j < DataManager.transactionFines.size() &&
                j < DataManager.transactionAmountPaid.size() &&
                j < DataManager.finesPaid.size()) {

              if (currentMemberId.equals(DataManager.transactionMemberIds.get(j))) {
                boolean isMarkedAsSettled = DataManager.finesPaid.get(j);
                if (!isMarkedAsSettled) {
                  double transactionFine = DataManager.transactionFines.get(j);
                  double amountPaid = DataManager.transactionAmountPaid.get(j);
                  double amountDue = Math.max(0, transactionFine - amountPaid);
                  if (amountDue > 0.009) {
                    totalOutstandingFine += amountDue;
                  }
                }
              }
            } else {
              System.err.println("MemberManagementPanel: Transaction data list inconsistency at index " + j
                  + " while calculating fines for member " + currentMemberId);

              break;
            }
          }
        }

        tableModel.addRow(new Object[] {
            currentMemberId,
            DataManager.memberNames.get(i),
            DataManager.memberTypes.get(i),
            DataManager.booksBorrowedCount.get(i),
            totalOutstandingFine
        });
      }
    }

    if (selectedMemberId != null) {
      for (int i = 0; i < tableModel.getRowCount(); i++) {
        if (tableModel.getValueAt(i, MEMBER_ID_COL).equals(selectedMemberId)) {
          try {
            int viewRowToReselect = memberTable.convertRowIndexToView(i);
            if (viewRowToReselect != -1) {
              memberTable.setRowSelectionInterval(viewRowToReselect, viewRowToReselect);
              memberTable.scrollRectToVisible(memberTable.getCellRect(viewRowToReselect, 0, true));
            }
          } catch (Exception e) {
          }
          break;
        }
      }
    } else if (memberTable.getRowCount() > 0) {
      selectFirstRow();
    }
    updateActionButtonsState();
  }

  private void openAddMemberDialog() {
    RegisterMemberDialog addDialog = new RegisterMemberDialog(app, true, null);
    addDialog.setVisible(true);
    if (addDialog.isSuccessful()) {
      loadMemberData();
      String newId = addDialog.getGeneratedMemberId();
      if (newId != null && !newId.isEmpty()) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
          if (tableModel.getValueAt(i, MEMBER_ID_COL).equals(newId)) {
            try {
              int viewRow = memberTable.convertRowIndexToView(i);
              if (viewRow != -1) {
                memberTable.setRowSelectionInterval(viewRow, viewRow);
                memberTable.scrollRectToVisible(memberTable.getCellRect(viewRow, 0, true));
              }
            } catch (Exception e) {
            }
            break;
          }
        }
      }
    }
  }

  private void openEditMemberDialog() {
    int selectedViewRow = memberTable.getSelectedRow();
    if (selectedViewRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select a member from the table to edit.",
          "No Member Selected", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRow = memberTable.convertRowIndexToModel(selectedViewRow);
    if (modelRow == -1)
      return;

    String memberIdToEdit = (String) tableModel.getValueAt(modelRow, MEMBER_ID_COL);
    RegisterMemberDialog editDialog = new RegisterMemberDialog(app, true, memberIdToEdit);
    editDialog.setVisible(true);
    if (editDialog.isSuccessful()) {
      loadMemberData();
    }
  }

  private void deleteSelectedMember() {
    int selectedViewRow = memberTable.getSelectedRow();
    if (selectedViewRow == -1) {
      JOptionPane.showMessageDialog(this, "Please select a member from the table to delete.",
          "No Member Selected", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int modelRow = memberTable.convertRowIndexToModel(selectedViewRow);
    if (modelRow == -1)
      return;

    String memberIdToDelete = (String) tableModel.getValueAt(modelRow, MEMBER_ID_COL);
    String memberName = (String) tableModel.getValueAt(modelRow, NAME_COL);

    int confirmation = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to delete member:\nID: " + memberIdToDelete + "\nName: " + memberName +
            "\n\nThis action cannot be undone.",
        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

    if (confirmation == JOptionPane.YES_OPTION) {
      int memberIndex = DataManager.memberIds.indexOf(memberIdToDelete);

      if (memberIndex != -1) {
        if (DataManager.booksBorrowedCount.get(memberIndex) > 0) {
          JOptionPane.showMessageDialog(this,
              "Member '" + memberName + "' currently has " + DataManager.booksBorrowedCount.get(memberIndex) +
                  " book(s) borrowed.\nPlease ensure all books are returned before deleting the member.",
              "Deletion Prevented", JOptionPane.ERROR_MESSAGE);
          return;
        }

        double outstandingFineForMember = 0.0;
        if (DataManager.transactionIds != null) {
          for (int j = 0; j < DataManager.transactionIds.size(); j++) {
            if (j < DataManager.transactionMemberIds.size() &&
                j < DataManager.transactionFines.size() &&
                j < DataManager.transactionAmountPaid.size() &&
                j < DataManager.finesPaid.size() &&
                memberIdToDelete.equals(DataManager.transactionMemberIds.get(j))) {

              boolean isMarkedAsSettled = DataManager.finesPaid.get(j);
              if (!isMarkedAsSettled) {
                double transactionFine = DataManager.transactionFines.get(j);
                double amountPaid = DataManager.transactionAmountPaid.get(j);
                double amountDue = Math.max(0, transactionFine - amountPaid);
                if (amountDue > 0.009) {
                  outstandingFineForMember += amountDue;
                }
              }
            }
          }
        }

        if (outstandingFineForMember > 0.009) {
          String formattedFineMessage = String.format(
              "<html>Member '%s' has outstanding unpaid fines amounting to <b>\u20B1%.2f</b>.<br>Please settle all dues before deleting the member.</html>",
              memberName, outstandingFineForMember);
          JOptionPane.showMessageDialog(this,
              formattedFineMessage,
              "Deletion Prevented", JOptionPane.ERROR_MESSAGE);
          return;
        }

        DataManager.memberIds.remove(memberIndex);
        DataManager.memberNames.remove(memberIndex);
        DataManager.memberTypes.remove(memberIndex);
        DataManager.booksBorrowedCount.remove(memberIndex);

        FileManager.saveMembers();
        loadMemberData();

        JOptionPane.showMessageDialog(this,
            "Member '" + memberName + "' (ID: " + memberIdToDelete + ") has been deleted successfully.",
            "Member Deleted", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this, "Error: Could not find member in data store.",
            "Deletion Failed", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void selectFirstRow() {
    SwingUtilities.invokeLater(() -> {
      if (memberTable.getRowCount() > 0) {
        try {
          int viewRow = memberTable.convertRowIndexToView(0);
          if (viewRow != -1) {
            memberTable.setRowSelectionInterval(viewRow, viewRow);
            memberTable.scrollRectToVisible(memberTable.getCellRect(viewRow, 0, true));
          } else {
            memberTable.setRowSelectionInterval(0, 0);
            memberTable.scrollRectToVisible(memberTable.getCellRect(0, 0, true));
          }
        } catch (Exception e) {
          if (memberTable.getRowCount() > 0) {
            memberTable.setRowSelectionInterval(0, 0);
          }
        }
      }
    });
  }

  public void onPanelShown() {
    loadMemberData();
    searchField.setText("");
    memberTypeFilterComboBox.setSelectedItem("All Types");
    filterTable();
    updateActionButtonsState();

    SwingUtilities.invokeLater(() -> {
      searchField.requestFocusInWindow();
      if (memberTable.getRowCount() > 0 && memberTable.getSelectedRow() == -1) {
        selectFirstRow();
      }
    });
  }

  public static void main(String[] args) {

    try {
      UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());

    } catch (UnsupportedLookAndFeelException e) {
      System.err.println("Failed to initialize FlatLaf: " + e.getMessage());
    }

    try {

      FileManager.loadAllData();
    } catch (Exception e) {
      System.err.println("Error loading initial data for testing MemberManagementPanel: " + e.getMessage());

      DataManager.memberIds.add("M0001");
      DataManager.memberNames.add("Test User");
      DataManager.memberTypes.add("Student");
      DataManager.booksBorrowedCount.add(0);
      DataManager.memberIds.add("M0002");
      DataManager.memberNames.add("Another User");
      DataManager.memberTypes.add("Faculty");
      DataManager.booksBorrowedCount.add(1);
    }

    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Member Management Panel Test");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setSize(1200, 700);

      MemberManagementPanel panel = new MemberManagementPanel(null);
      frame.add(panel);
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
      panel.onPanelShown();
    });
  }
}

@FunctionalInterface
interface MemberCellHtmlCurrencyFormatter {
  String format(double amount, Color fgColor);
}

class MemberAlternatingRowRenderer extends DefaultTableCellRenderer {
  private Color color1;
  private Color color2;
  private Color defaultForegroundColor;
  private final MemberCellHtmlCurrencyFormatter htmlFormatter;

  public MemberAlternatingRowRenderer(Color color1, Color color2, Color defaultForegroundColor,
      MemberCellHtmlCurrencyFormatter formatter) {
    this.color1 = color1;
    this.color2 = color2;
    this.defaultForegroundColor = defaultForegroundColor;
    this.htmlFormatter = formatter;
    setOpaque(true);
  }

  @Override
  public Component getTableCellRendererComponent(JTable table, Object value,
      boolean isSelected, boolean hasFocus,
      int row, int column) {
    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
    int modelColumn = table.convertColumnIndexToModel(column);
    Color currentCellForegroundColor;

    if (isSelected) {
      setBackground(table.getSelectionBackground());
      currentCellForegroundColor = table.getSelectionForeground();
    } else {
      setBackground(row % 2 == 0 ? color1 : color2);
      currentCellForegroundColor = this.defaultForegroundColor;
    }
    setForeground(currentCellForegroundColor);

    if (modelColumn == MemberManagementPanel.BOOKS_BORROWED_COL) {
      setHorizontalAlignment(SwingConstants.CENTER);
      setText(value != null ? value.toString() : "0");
    } else if (modelColumn == MemberManagementPanel.OUTSTANDING_FINES_COL) {
      if (value instanceof Double) {
        setText(htmlFormatter.format((Double) value, currentCellForegroundColor));
      } else {
        setText(htmlFormatter.format(0.0, currentCellForegroundColor));
      }
      setHorizontalAlignment(SwingConstants.RIGHT);
    } else {
      setText(value != null ? value.toString() : "");
      setHorizontalAlignment(SwingConstants.LEFT);
    }
    setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
    return this;
  }
}
