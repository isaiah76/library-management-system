package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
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
import java.util.regex.Pattern;

public class AccountManagementPanel extends JPanel {

  private App app;
  private JTable accountsTable;
  private DefaultTableModel tableModel;
  private JTextField searchField;
  private JComboBox<String> accountTypeFilterComboBox;
  private JButton changeTypeButton;
  private JButton addUserButton;
  private JButton deleteUserButton;
  private TableRowSorter<DefaultTableModel> sorter;

  private static final int DIALOG_ICON_SIZE = 32;
  private static final int HEADER_ICON_SIZE = 48;
  private static final String PRIMARY_ADMIN_USER_ID = "U0001"; // special user id for the main admin

  public AccountManagementPanel(App app) {
    this.app = app;
    initComponents();
  }

  private void initComponents() {
    setLayout(new BorderLayout(0, 0));
    setBackground(Colors.BACKGROUND);

    JPanel mainContentWrapper = new JPanel(new BorderLayout(15, 20));
    mainContentWrapper.setOpaque(false);
    mainContentWrapper.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);

    JPanel controlsAndTablePanel = new JPanel(new BorderLayout(0, 15));
    controlsAndTablePanel.setOpaque(false);

    JPanel filterPanel = createFilterPanel();
    controlsAndTablePanel.add(filterPanel, BorderLayout.NORTH);

    JPanel tablePanel = createTablePanel();
    controlsAndTablePanel.add(tablePanel, BorderLayout.CENTER);

    mainContentWrapper.add(controlsAndTablePanel, BorderLayout.CENTER);

    JPanel actionPanel = createActionPanel();
    mainContentWrapper.add(actionPanel, BorderLayout.SOUTH);

    add(mainContentWrapper, BorderLayout.CENTER);
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JLabel titleLabel = new JLabel("Account Management");
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(Colors.PARCHMENT);

    JLabel subtitleLabel = new JLabel("Manage user roles and access levels.");
    subtitleLabel.setFont(Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));

    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);

    headerPanel.add(textPanel, BorderLayout.WEST);

    ImageIcon headerIconImg = ImageLoader.loadScaledImage(ImageLoader.USER_COG_PATH, HEADER_ICON_SIZE,
        HEADER_ICON_SIZE);
    if (headerIconImg == null) { // fallback icon
      headerIconImg = ImageLoader.loadScaledImage(ImageLoader.USERS_PATH, HEADER_ICON_SIZE, HEADER_ICON_SIZE);
    }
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

    searchField = new JTextField(20);
    searchField.putClientProperty("JTextField.placeholderText", "Username or ID...");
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
    filterPanel.add(searchField);

    JLabel typeFilterLabel = new JLabel("Type:");
    typeFilterLabel.setFont(Fonts.BODY_BOLD);
    typeFilterLabel.setForeground(Colors.TEXT_SECONDARY);
    filterPanel.add(typeFilterLabel);

    String[] accountTypesForFilter = { "All Account Types", "Head Librarian", "Librarian" };
    accountTypeFilterComboBox = new JComboBox<>(accountTypesForFilter);
    accountTypeFilterComboBox.setFont(Fonts.BODY_REGULAR);
    accountTypeFilterComboBox.setForeground(Colors.TEXT_PRIMARY);
    accountTypeFilterComboBox.setBackground(Colors.WHITE);
    accountTypeFilterComboBox.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD));
    accountTypeFilterComboBox.setPreferredSize(new Dimension(180, searchField.getPreferredSize().height));
    accountTypeFilterComboBox.addActionListener(e -> filterTable());
    filterPanel.add(accountTypeFilterComboBox);

    return filterPanel;
  }

  private JPanel createTablePanel() {
    JPanel tablePanel = new JPanel(new BorderLayout());
    tablePanel.setOpaque(false);

    String[] columnNames = { "User ID", "Username", "Account Type" };
    tableModel = new DefaultTableModel(columnNames, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false; // disable cell editing
      }
    };
    accountsTable = new JTable(tableModel);

    accountsTable.setFont(Fonts.BODY_REGULAR);
    accountsTable.setRowHeight(30);
    accountsTable.setGridColor(Colors.LIGHT_WOOD);
    accountsTable.setShowGrid(true);
    accountsTable.setSelectionBackground(Colors.SELECTED);
    // selection foreground is handled by the renderer

    accountsTable.getTableHeader().setFont(Fonts.TABLE_HEADER);
    accountsTable.getTableHeader().setBackground(Colors.TABLE_HEADER);
    accountsTable.getTableHeader().setForeground(Colors.PARCHMENT);
    accountsTable.getTableHeader().setReorderingAllowed(false);
    accountsTable.getTableHeader().setPreferredSize(new Dimension(0, 35));

    accountsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value,
          boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        JLabel label = (JLabel) c;
        label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        String userIdInRow = "";
        String accountTypeInRow = "";
        String currentLoggedInUserId = null;
        int modelRowIndex = -1;

        try {
          modelRowIndex = table.convertRowIndexToModel(row);
          if (modelRowIndex >= 0 && modelRowIndex < tableModel.getRowCount()) {
            userIdInRow = (String) tableModel.getValueAt(modelRowIndex, 0);
            accountTypeInRow = (String) tableModel.getValueAt(modelRowIndex, 2);
          } else {
            userIdInRow = "";
            accountTypeInRow = "";
          }
        } catch (Exception ex) {
          System.err.println(
              "AccountManagementPanel renderer error (getting model data for row " + row + "): " + ex.getMessage());
          userIdInRow = "";
          accountTypeInRow = "";
        }

        if (DataManager.currentUser != -1 && DataManager.currentUser < DataManager.userIds.size()) {
          currentLoggedInUserId = DataManager.userIds.get(DataManager.currentUser);
        }

        Font determinedFont = Fonts.BODY_REGULAR;
        Color determinedForeground = Colors.TEXT_PRIMARY;

        boolean isCurrentAccount = currentLoggedInUserId != null && userIdInRow != null
            && userIdInRow.equals(currentLoggedInUserId);
        boolean isPrimaryAdmin = PRIMARY_ADMIN_USER_ID != null && userIdInRow != null
            && userIdInRow.equals(PRIMARY_ADMIN_USER_ID);

        if (isCurrentAccount) {
          determinedForeground = Colors.EMERALD;
          determinedFont = Fonts.BODY_BOLD;
        } else if (isPrimaryAdmin) {
          determinedForeground = Colors.EMERALD;
          determinedFont = Fonts.BODY_BOLD;
        } else if ("Head Librarian".equals(accountTypeInRow)) {
          determinedForeground = Colors.BURGUNDY;
          determinedFont = Fonts.BODY_BOLD;
        }

        label.setFont(determinedFont);

        if (isSelected) {
          c.setBackground(Colors.SELECTED);
          label.setForeground(isCurrentAccount ? Colors.EMERALD : Colors.TEXT_PRIMARY);
        } else {
          c.setBackground(row % 2 == 0 ? Colors.BACKGROUND : Colors.TABLE_ROW_ALT);
          label.setForeground(determinedForeground);
        }

        return c;
      }
    });

    sorter = new TableRowSorter<>(tableModel);
    accountsTable.setRowSorter(sorter);

    JScrollPane scrollPane = new JScrollPane(accountsTable);
    scrollPane.getViewport().setBackground(Colors.BACKGROUND);
    scrollPane.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.MEDIUM_WOOD));

    tablePanel.add(scrollPane, BorderLayout.CENTER);
    return tablePanel;
  }

  private JPanel createActionPanel() {
    JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actionPanel.setOpaque(false);
    actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    addUserButton = new JButton("Add New User");
    addUserButton.setFont(Fonts.SUBTITLE);
    addUserButton.setBackground(Colors.SUCCESS);
    addUserButton.setForeground(Colors.WHITE);
    addUserButton.setToolTipText("Add a new librarian or head librarian account");
    addUserButton.setFocusPainted(false);
    addUserButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
        BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    addUserButton.addActionListener(this::handleAddUserAction);
    actionPanel.add(addUserButton);

    changeTypeButton = new JButton("Change Account Type");
    changeTypeButton.setFont(Fonts.SUBTITLE);
    changeTypeButton.setBackground(Colors.INFO);
    changeTypeButton.setForeground(Colors.WHITE);
    changeTypeButton.setToolTipText("Promote or demote the selected user's account type");
    changeTypeButton.setFocusPainted(false);
    changeTypeButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
        BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    changeTypeButton.addActionListener(this::handleChangeAccountTypeAction);
    actionPanel.add(changeTypeButton);

    deleteUserButton = new JButton("Delete User");
    deleteUserButton.setFont(Fonts.SUBTITLE);
    deleteUserButton.setBackground(Colors.ERROR);
    deleteUserButton.setForeground(Colors.WHITE);
    deleteUserButton.setToolTipText("Permanently delete the selected user account");
    deleteUserButton.setFocusPainted(false);
    deleteUserButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
        BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    deleteUserButton.addActionListener(this::handleDeleteUserAction);
    actionPanel.add(deleteUserButton);

    return actionPanel;
  }

  private void handleAddUserAction(ActionEvent e) {
    showAddUserDialog();
  }

  private void handleDeleteUserAction(ActionEvent e) {
    int selectedViewRow = accountsTable.getSelectedRow();
    if (selectedViewRow == -1) {
      showWarningDialog("Please select a user account to delete.", "No User Selected");
      return;
    }

    int modelRow = -1;
    String targetUserId = null;
    String targetUsername = null;

    try {
      modelRow = accountsTable.convertRowIndexToModel(selectedViewRow);
      if (modelRow >= 0 && modelRow < tableModel.getRowCount()) {
        targetUserId = (String) tableModel.getValueAt(modelRow, 0);
        targetUsername = (String) tableModel.getValueAt(modelRow, 1);
      } else {
        showErrorDialog("Invalid selection. Please try again.", "Selection Error");
        return;
      }
    } catch (Exception ex) {
      showErrorDialog("Error processing selection. Please try again.", "Selection Error");
      return;
    }

    int targetUserIndexInDM = DataManager.userIds.indexOf(targetUserId);

    if (targetUserIndexInDM == -1) {
      showErrorDialog("Selected user data inconsistency or not found in master list. Cannot delete.", "Data Error");
      return;
    }

    if (PRIMARY_ADMIN_USER_ID.equals(targetUserId)) {
      showErrorDialog("The primary admin account ('" + targetUsername + "') cannot be deleted.", "Action Denied");
      return;
    }

    if (targetUserIndexInDM == DataManager.currentUser) {
      showErrorDialog("You cannot delete your own currently logged-in account.", "Action Denied");
      return;
    }

    boolean isTargetHeadLibrarian = DataManager.isHeadLibrarians.get(targetUserIndexInDM);
    if (isTargetHeadLibrarian) {
      long headLibrarianCount = countHeadLibrarians();
      if (headLibrarianCount <= 1) {
        showErrorDialog("Cannot delete '" + targetUsername
            + "' as they are the last Head Librarian. At least one Head Librarian must exist.", "Action Denied");
        return;
      }
    }

    String confirmationMessage = String.format(
        "<html><body>Are you absolutely sure you want to permanently delete the user:<br>" +
            "<b>ID:</b> %s<br>" +
            "<b>Username:</b> %s<br><br>" +
            "<font color='red'>This action cannot be undone.</font></body></html>",
        targetUserId, targetUsername);
    ImageIcon trashIcon = ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);

    int confirm = JOptionPane.showConfirmDialog(this,
        confirmationMessage,
        "Confirm User Deletion",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE,
        trashIcon);

    if (confirm == JOptionPane.YES_OPTION) {
      try {
        DataManager.userIds.remove(targetUserIndexInDM);
        DataManager.usernames.remove(targetUserIndexInDM);
        DataManager.passwords.remove(targetUserIndexInDM);
        DataManager.isHeadLibrarians.remove(targetUserIndexInDM);

        FileManager.saveUsers();
        loadAccountData();

        JOptionPane.showMessageDialog(this,
            "User '" + targetUsername + "' (ID: " + targetUserId + ") has been successfully deleted.",
            "Deletion Successful",
            JOptionPane.INFORMATION_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
      } catch (IndexOutOfBoundsException ex) {
        System.err
            .println("Error during user deletion: Index out of bounds. Data might be inconsistent. " + ex.getMessage());
        showErrorDialog("An error occurred during deletion due to data inconsistency. Please check the logs.",
            "Deletion Error");
        FileManager.loadUsers();
        loadAccountData();
      }
    }
  }

  private void showAddUserDialog() {
    JDialog addUserDialog = new JDialog(app, "Add New User Account", true);
    addUserDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    addUserDialog.setSize(450, 380);
    addUserDialog.setLocationRelativeTo(app);
    addUserDialog.getContentPane().setBackground(Colors.BACKGROUND);
    addUserDialog.setLayout(new BorderLayout(10, 10));

    ImageIcon addUserIcon = ImageLoader.loadScaledImage(ImageLoader.USER_ADD_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    if (addUserIcon != null) {
      addUserDialog.setIconImage(addUserIcon.getImage());
    }

    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setOpaque(false);
    formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel usernameLabel = new JLabel("Username:");
    usernameLabel.setFont(Fonts.BODY_BOLD);
    usernameLabel.setForeground(Colors.TEXT_PRIMARY);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    formPanel.add(usernameLabel, gbc);

    JTextField usernameField = new JTextField(20);
    usernameField.setFont(Fonts.BODY_REGULAR);
    usernameField.setForeground(Colors.TEXT_PRIMARY);
    usernameField.setBackground(Colors.WHITE);
    usernameField.setCaretColor(Colors.TEXT_PRIMARY);
    usernameField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(usernameField, gbc);
    gbc.weightx = 0;

    JLabel passwordLabel = new JLabel("Password:");
    passwordLabel.setFont(Fonts.BODY_BOLD);
    passwordLabel.setForeground(Colors.TEXT_PRIMARY);
    gbc.gridx = 0;
    gbc.gridy = 1;
    formPanel.add(passwordLabel, gbc);

    JPasswordField passwordField = new JPasswordField(20);
    passwordField.setFont(Fonts.BODY_REGULAR);
    passwordField.setForeground(Colors.TEXT_PRIMARY);
    passwordField.setBackground(Colors.WHITE);
    passwordField.setCaretColor(Colors.TEXT_PRIMARY);
    passwordField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    gbc.gridx = 1;
    formPanel.add(passwordField, gbc);

    JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
    confirmPasswordLabel.setFont(Fonts.BODY_BOLD);
    confirmPasswordLabel.setForeground(Colors.TEXT_PRIMARY);
    gbc.gridx = 0;
    gbc.gridy = 2;
    formPanel.add(confirmPasswordLabel, gbc);

    JPasswordField confirmPasswordField = new JPasswordField(20);
    confirmPasswordField.setFont(Fonts.BODY_REGULAR);
    confirmPasswordField.setForeground(Colors.TEXT_PRIMARY);
    confirmPasswordField.setBackground(Colors.WHITE);
    confirmPasswordField.setCaretColor(Colors.TEXT_PRIMARY);
    confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    gbc.gridx = 1;
    formPanel.add(confirmPasswordField, gbc);

    JLabel accountTypeLabel = new JLabel("Account Type:");
    accountTypeLabel.setFont(Fonts.BODY_BOLD);
    accountTypeLabel.setForeground(Colors.TEXT_PRIMARY);
    gbc.gridx = 0;
    gbc.gridy = 3;
    formPanel.add(accountTypeLabel, gbc);

    String[] accountTypes = { "Librarian", "Head Librarian" };
    JComboBox<String> accountTypeComboBox = new JComboBox<>(accountTypes);
    accountTypeComboBox.setFont(Fonts.BODY_REGULAR);
    accountTypeComboBox.setForeground(Colors.TEXT_PRIMARY);
    accountTypeComboBox.setBackground(Colors.WHITE);
    accountTypeComboBox.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD));
    accountTypeComboBox.setPreferredSize(new Dimension(100, usernameField.getPreferredSize().height));
    gbc.gridx = 1;
    formPanel.add(accountTypeComboBox, gbc);

    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    buttonsPanel.setOpaque(false);
    buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

    JButton confirmAddButton = new JButton("Add User");
    confirmAddButton.setFont(Fonts.SUBTITLE);
    confirmAddButton.setBackground(Colors.SUCCESS);
    confirmAddButton.setForeground(Colors.WHITE);
    confirmAddButton.setFocusPainted(false);
    confirmAddButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
        BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    confirmAddButton.addActionListener(ev -> {
      String username = usernameField.getText().trim();
      String password = new String(passwordField.getPassword());
      String confirmPassword = new String(confirmPasswordField.getPassword());
      String selectedAccountType = (String) accountTypeComboBox.getSelectedItem();

      if (username.isEmpty()) {
        showDialogWarning(addUserDialog, "Username cannot be empty.", "Input Error");
        usernameField.requestFocusInWindow();
        return;
      }
      if (username.length() < 3) {
        showDialogWarning(addUserDialog, "Username must be at least 3 characters long.", "Input Error");
        usernameField.requestFocusInWindow();
        return;
      }
      if (!username.matches("^[a-zA-Z0-9_]+$")) {
        showDialogWarning(addUserDialog, "Username can only contain letters, numbers, and underscores.", "Input Error");
        usernameField.requestFocusInWindow();
        return;
      }
      for (String existingUsername : DataManager.usernames) {
        if (existingUsername.equalsIgnoreCase(username)) {
          showDialogWarning(addUserDialog, "Username '" + username + "' already exists. Please choose a different one.",
              "Username Taken");
          usernameField.requestFocusInWindow();
          return;
        }
      }
      if (password.isEmpty()) {
        showDialogWarning(addUserDialog, "Password cannot be empty.", "Input Error");
        passwordField.requestFocusInWindow();
        return;
      }
      if (password.length() < 6) {
        showDialogWarning(addUserDialog, "Password must be at least 6 characters long.", "Input Error");
        passwordField.requestFocusInWindow();
        return;
      }
      if (!password.equals(confirmPassword)) {
        showDialogWarning(addUserDialog, "Passwords do not match.", "Input Error");
        confirmPasswordField.requestFocusInWindow();
        return;
      }

      boolean isHeadLibrarian = "Head Librarian".equals(selectedAccountType);
      String newUserId = DataManager.generateId("U", DataManager.userIds);

      DataManager.userIds.add(newUserId);
      DataManager.usernames.add(username);
      DataManager.passwords.add(password);
      DataManager.isHeadLibrarians.add(isHeadLibrarian);
      FileManager.saveUsers();
      loadAccountData();

      for (int i = 0; i < tableModel.getRowCount(); i++) {
        if (tableModel.getValueAt(i, 0).equals(newUserId)) {
          int viewRow = accountsTable.convertRowIndexToView(i);
          if (viewRow != -1) {
            accountsTable.setRowSelectionInterval(viewRow, viewRow);
            accountsTable.scrollRectToVisible(accountsTable.getCellRect(viewRow, 0, true));
          }
          break;
        }
      }
      ImageIcon successIcon = ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
      JOptionPane.showMessageDialog(addUserDialog,
          "User '" + username + "' added successfully as " + selectedAccountType + ".",
          "User Added", JOptionPane.INFORMATION_MESSAGE, successIcon);
      addUserDialog.dispose();
    });
    buttonsPanel.add(confirmAddButton);

    JButton cancelButton = new JButton("Cancel");
    cancelButton.setFont(Fonts.SUBTITLE);
    cancelButton.setBackground(Colors.MEDIUM_WOOD);
    cancelButton.setForeground(Colors.WHITE);
    cancelButton.setFocusPainted(false);
    cancelButton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
        BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    cancelButton.addActionListener(ev -> addUserDialog.dispose());
    buttonsPanel.add(cancelButton);

    addUserDialog.add(formPanel, BorderLayout.CENTER);
    addUserDialog.add(buttonsPanel, BorderLayout.SOUTH);
    SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    addUserDialog.setVisible(true);
  }

  private void showDialogWarning(JDialog parentDialog, String message, String title) {
    JOptionPane.showMessageDialog(parentDialog, message, title, JOptionPane.WARNING_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
  }

  private long countHeadLibrarians() {
    long count = 0;
    if (DataManager.isHeadLibrarians != null) {
      for (Boolean isHead : DataManager.isHeadLibrarians) {
        if (isHead != null && isHead) {
          count++;
        }
      }
    }
    return count;
  }

  private void handleChangeAccountTypeAction(ActionEvent e) {
    int selectedViewRow = accountsTable.getSelectedRow();
    if (selectedViewRow == -1) {
      showWarningDialog("Please select an account to modify.", "No Account Selected");
      return;
    }

    int modelRow = -1;
    String targetUserId = null;
    String targetUsername = null;
    try {
      modelRow = accountsTable.convertRowIndexToModel(selectedViewRow);
      if (modelRow >= 0 && modelRow < tableModel.getRowCount()) {
        targetUserId = (String) tableModel.getValueAt(modelRow, 0);
        targetUsername = (String) tableModel.getValueAt(modelRow, 1);
      } else {
        showErrorDialog("Invalid selection. Please try again.", "Selection Error");
        return;
      }
    } catch (Exception ex) {
      showErrorDialog("Error processing selection. Please try again.", "Selection Error");
      return;
    }

    int targetUserIndexInDM = DataManager.userIds.indexOf(targetUserId);

    if (targetUserIndexInDM == -1) {
      showErrorDialog("Selected user data inconsistency or not found in master list. Please refresh.", "Data Error");
      return;
    }

    boolean currentTargetStatusIsHead = DataManager.isHeadLibrarians.get(targetUserIndexInDM);
    String actionVerb = currentTargetStatusIsHead ? "Demote" : "Promote";
    String newRole = currentTargetStatusIsHead ? "Librarian" : "Head Librarian";

    if (PRIMARY_ADMIN_USER_ID.equals(targetUserId)) {
      showWarningDialog("The primary admin account ('" + targetUsername + "') type cannot be changed.",
          "Action Denied");
      return;
    }

    int currentLoggedInUserDMIndex = DataManager.currentUser;
    boolean isSelfModification = (currentLoggedInUserDMIndex == targetUserIndexInDM);

    if (isSelfModification) {
      if (!currentTargetStatusIsHead) {
        showWarningDialog("Self-promotion to Head Librarian is not permitted via this panel.", "Action Denied");
        return;
      }
      long headLibrarianCount = countHeadLibrarians();
      if (headLibrarianCount <= 1) {
        showErrorDialog("You are the only Head Librarian. You cannot demote your own account.", "Action Denied");
        return;
      }
      String selfDemoteWarning = "<html><body><b>CRITICAL WARNING!</b><br><br>" +
          "You are about to demote your own account from <b>Head Librarian</b> to <b>Librarian</b>.<br>" +
          "You will immediately <b>lose Head Librarian privileges</b>, including access to this panel.<br><br>" +
          "Are you absolutely sure you want to proceed?</body></html>";
      int selfDemoteConfirm = JOptionPane.showConfirmDialog(this, selfDemoteWarning, "Confirm Self-Demotion",
          JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
      if (selfDemoteConfirm != JOptionPane.YES_OPTION)
        return;

    } else {
      if (currentTargetStatusIsHead) {
        long headLibrarianCount = countHeadLibrarians();
        if (headLibrarianCount <= 1) {
          showErrorDialog("Cannot demote '" + targetUsername
              + "' as they are the last Head Librarian. At least one Head Librarian must exist.", "Action Denied");
          return;
        }
      }
    }

    String finalConfirmationMessage = String.format("Are you sure you want to %s '%s' to %s?",
        actionVerb.toLowerCase(), targetUsername, newRole);
    ImageIcon confirmIcon = ImageLoader.loadScaledImage(
        currentTargetStatusIsHead ? ImageLoader.GROUP_PATH : ImageLoader.USER_COG2_PATH,
        DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    if (confirmIcon == null) {
      confirmIcon = ImageLoader.loadScaledImage(ImageLoader.QUESTION_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    }

    int finalConfirmation = JOptionPane.showConfirmDialog(this, finalConfirmationMessage, actionVerb + " Account",
        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, confirmIcon);

    if (finalConfirmation == JOptionPane.YES_OPTION) {
      DataManager.isHeadLibrarians.set(targetUserIndexInDM, !currentTargetStatusIsHead);
      FileManager.saveUsers();
      String oldSelectedUserId = targetUserId;
      loadAccountData();

      SwingUtilities.invokeLater(() -> {
        for (int viewRow = 0; viewRow < accountsTable.getRowCount(); viewRow++) {
          int modelRowIdx = accountsTable.convertRowIndexToModel(viewRow);
          if (modelRowIdx != -1 && oldSelectedUserId.equals(tableModel.getValueAt(modelRowIdx, 0))) {
            accountsTable.setRowSelectionInterval(viewRow, viewRow);
            accountsTable.scrollRectToVisible(accountsTable.getCellRect(viewRow, 0, true));
            break;
          }
        }
      });

      String successMessage = "Account type for '" + targetUsername + "' successfully changed to " + newRole + ".";
      if (isSelfModification && !DataManager.isHeadLibrarians.get(targetUserIndexInDM)) {
        successMessage += "\nYou no longer have Head Librarian privileges and will be redirected.";
        if (app != null && app.getContentPanel() != null)
          app.getContentPanel().refreshSidePanelUserInfo();
        JOptionPane.showMessageDialog(this, successMessage, "Update Successful & Redirecting",
            JOptionPane.INFORMATION_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.INFO_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
        if (app != null && app.getContentPanel() != null)
          app.getContentPanel().navigateTo("Dashboard");
      } else {
        JOptionPane.showMessageDialog(this, successMessage, "Update Successful", JOptionPane.INFORMATION_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
      }
    }
  }

  private void showWarningDialog(String message, String title) {
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE));
  }

  private void showErrorDialog(String message, String title) {
    ImageIcon errorIcon = ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    if (errorIcon == null) {
      errorIcon = ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_ICON_SIZE, DIALOG_ICON_SIZE);
    }
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE, errorIcon);
  }

  public void onPanelShown() {
    loadAccountData();
    if (searchField != null)
      searchField.setText("");
    if (accountTypeFilterComboBox != null)
      accountTypeFilterComboBox.setSelectedItem("All Account Types");

    SwingUtilities.invokeLater(() -> {
      if (searchField != null)
        searchField.requestFocusInWindow();
      if (accountsTable.getRowCount() > 0 && accountsTable.getSelectedRow() == -1) {
        accountsTable.setRowSelectionInterval(0, 0);
      }
    });
  }

  private void filterTable() {
    if (sorter == null) {
      if (accountsTable.getRowSorter() instanceof TableRowSorter) {
        sorter = (TableRowSorter<DefaultTableModel>) accountsTable.getRowSorter();
      } else {
        System.err.println("AccountManagementPanel: Sorter not initialized for filtering.");
        return;
      }
    }

    String searchText = searchField.getText().trim();
    String selectedAccountTypeFilter = (String) accountTypeFilterComboBox.getSelectedItem();
    List<RowFilter<Object, Object>> allFilters = new ArrayList<>();

    if (!searchText.isEmpty()) {
      try {
        List<RowFilter<Object, Object>> textSearchOrFilters = new ArrayList<>();
        textSearchOrFilters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(searchText), 0));
        textSearchOrFilters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(searchText), 1));
        allFilters.add(RowFilter.orFilter(textSearchOrFilters));
      } catch (java.util.regex.PatternSyntaxException e) {
        System.err.println("AccountManagementPanel: Error in search regex pattern: " + e.getMessage());
      }
    }

    if (selectedAccountTypeFilter != null && !"All Account Types".equals(selectedAccountTypeFilter)) {
      allFilters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedAccountTypeFilter) + "$", 2));
    }

    try {
      if (allFilters.isEmpty()) {
        sorter.setRowFilter(null);
      } else {
        sorter.setRowFilter(RowFilter.andFilter(allFilters));
      }
    } catch (Exception e) {
      System.err.println("AccountManagementPanel: Error setting row filter: " + e.getMessage());
      sorter.setRowFilter(null);
    }
  }

  private void loadAccountData() {
    int selectedViewRow = accountsTable.getSelectedRow();
    String selectedUserIdToPreserve = null;

    if (selectedViewRow != -1) {
      try {
        int modelRow = accountsTable.convertRowIndexToModel(selectedViewRow);
        if (modelRow != -1 && modelRow < tableModel.getRowCount()) {
          selectedUserIdToPreserve = (String) tableModel.getValueAt(modelRow, 0);
        }
      } catch (Exception e) {
      }
    }

    tableModel.setRowCount(0);
    if (DataManager.userIds != null && DataManager.isHeadLibrarians != null && DataManager.usernames != null) {
      int minSize = Math.min(DataManager.userIds.size(),
          Math.min(DataManager.isHeadLibrarians.size(), DataManager.usernames.size()));

      for (int i = 0; i < minSize; i++) {
        String accountType = DataManager.isHeadLibrarians.get(i) ? "Head Librarian" : "Librarian";
        tableModel.addRow(new Object[] {
            DataManager.userIds.get(i),
            DataManager.usernames.get(i),
            accountType
        });
      }
      if (minSize < DataManager.userIds.size()) {
        System.err.println("AccountManagementPanel: Data inconsistency found during load. Displayed " + minSize + " of "
            + DataManager.userIds.size() + " users.");
      }
    }
    filterTable();

    if (selectedUserIdToPreserve != null) {
      final String finalSelectedUserId = selectedUserIdToPreserve;
      SwingUtilities.invokeLater(() -> {
        for (int viewRow = 0; viewRow < accountsTable.getRowCount(); viewRow++) {
          int modelRowIdx = accountsTable.convertRowIndexToModel(viewRow);
          if (modelRowIdx != -1 && finalSelectedUserId.equals(tableModel.getValueAt(modelRowIdx, 0))) {
            accountsTable.setRowSelectionInterval(viewRow, viewRow);
            accountsTable.scrollRectToVisible(accountsTable.getCellRect(viewRow, 0, true));
            return;
          }
        }
        if (accountsTable.getRowCount() > 0) {
          accountsTable.setRowSelectionInterval(0, 0);
        }
      });
    } else if (accountsTable.getRowCount() > 0) {
      SwingUtilities.invokeLater(() -> accountsTable.setRowSelectionInterval(0, 0));
    }
  }
}
