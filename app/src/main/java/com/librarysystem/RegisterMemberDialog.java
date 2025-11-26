package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegisterMemberDialog extends JDialog {
  private App app;
  private BorrowBookDialog callingBorrowDialog;

  private JPanel formPanel;
  private JPanel buttonPanel;
  private JTextField memberNameField;
  private JComboBox<String> memberTypeComboBox;
  private JButton saveButton, cancelButton;

  private String memberIdToEdit;
  private boolean editMode = false;
  private boolean successful = false;
  private String generatedMemberId = null;

  private static final int DIALOG_MESSAGE_ICON_SIZE = 32;

  public RegisterMemberDialog(Frame owner, boolean modal, String memberIdToEdit) {
    super(owner, modal);
    if (owner instanceof App) {
      this.app = (App) owner;
    }
    this.memberIdToEdit = memberIdToEdit;
    this.editMode = (this.memberIdToEdit != null && !this.memberIdToEdit.trim().isEmpty());

    initComponents();
    applyStyling();
    setupForMode();

    pack();

    setMinimumSize(new Dimension(450, getPreferredSize().height + 20));
    setLocationRelativeTo(owner);
  }

  public RegisterMemberDialog(App app, BorrowBookDialog borrowDialog) {
    this(app, true, null);
    this.callingBorrowDialog = borrowDialog;

    if (this.callingBorrowDialog != null && this.callingBorrowDialog.isShowing()) {
      setLocationRelativeTo(this.callingBorrowDialog);
    } else {
      setLocationRelativeTo(app);
    }
  }

  public RegisterMemberDialog(App app) {
    this(app, true, null);
  }

  private void initComponents() {
    setLayout(new BorderLayout(10, 10));

    this.formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.anchor = GridBagConstraints.WEST;

    gbc.gridx = 0;
    gbc.gridy = 0;
    JLabel nameLabel = new JLabel("Member Name:");
    this.formPanel.add(nameLabel, gbc);

    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    memberNameField = new JTextField(25);
    this.formPanel.add(memberNameField, gbc);
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;

    gbc.gridx = 0;
    gbc.gridy = 1;
    JLabel typeLabel = new JLabel("Member Type:");
    this.formPanel.add(typeLabel, gbc);

    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    memberTypeComboBox = new JComboBox<>(new String[] { "Student", "Faculty", "Administration" });
    this.formPanel.add(memberTypeComboBox, gbc);
    gbc.fill = GridBagConstraints.NONE;

    add(this.formPanel, BorderLayout.CENTER);

    this.buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    saveButton = new JButton();
    saveButton.addActionListener(this::saveMemberAction);
    this.buttonPanel.add(saveButton);

    cancelButton = new JButton("Cancel");
    cancelButton.addActionListener(e -> {
      successful = false;
      dispose();
    });
    this.buttonPanel.add(cancelButton);
    add(this.buttonPanel, BorderLayout.SOUTH);
  }

  private void applyStyling() {
    getContentPane().setBackground(Colors.BACKGROUND);
    if (getContentPane() instanceof JComponent) {
      ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    if (this.formPanel != null) {
      this.formPanel.setBackground(Colors.BACKGROUND);
      for (Component comp : this.formPanel.getComponents()) {
        if (comp instanceof JLabel) {
          comp.setFont(Fonts.BODY_BOLD);
          comp.setForeground(Colors.TEXT_PRIMARY);
        } else if (comp instanceof JTextField || comp instanceof JComboBox) {
          comp.setFont(Fonts.BODY_REGULAR);
          comp.setForeground(Colors.TEXT_PRIMARY);
          ((JComponent) comp).setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.LIGHT_WOOD),
              BorderFactory.createEmptyBorder(5, 8, 5, 8)));
          if (comp instanceof JTextField) {
            ((JTextField) comp).setBackground(Colors.WHITE);
            ((JTextField) comp).setCaretColor(Colors.TEXT_PRIMARY);
          } else if (comp instanceof JComboBox) {
            ((JComboBox<?>) comp).setBackground(Colors.WHITE);
          }
        }
      }
    }

    if (this.buttonPanel != null) {
      this.buttonPanel.setBackground(Colors.BACKGROUND);
    }

    if (saveButton != null) {
      saveButton.setFont(Fonts.SUBTITLE);
      saveButton.setForeground(Colors.WHITE);
      saveButton.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
          BorderFactory.createEmptyBorder(5, 15, 5, 15)));
      saveButton.setFocusPainted(false);
    }

    if (cancelButton != null) {
      cancelButton.setFont(Fonts.SUBTITLE);
      cancelButton.setBackground(Colors.MEDIUM_WOOD);
      cancelButton.setForeground(Colors.WHITE);
      cancelButton.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createMatteBorder(1, 1, 1, 1, Colors.DARK_WOOD.darker()),
          BorderFactory.createEmptyBorder(5, 15, 5, 15)));
      cancelButton.setFocusPainted(false);
    }
  }

  private void setupForMode() {
    if (editMode) {
      setTitle("Edit Member - " + memberIdToEdit);
      saveButton.setText("Update Member");
      if (saveButton != null)
        saveButton.setBackground(Colors.INFO);

      int memberIndex = DataManager.findMember(memberIdToEdit);
      if (memberIndex != -1) {

        if (DataManager.memberNames != null && memberIndex < DataManager.memberNames.size()) {
          memberNameField.setText(DataManager.memberNames.get(memberIndex));
        }
        if (DataManager.memberTypes != null && memberIndex < DataManager.memberTypes.size()) {
          memberTypeComboBox.setSelectedItem(DataManager.memberTypes.get(memberIndex));
        }
      } else {
        JOptionPane.showMessageDialog(this,
            "Error: Member ID '" + memberIdToEdit + "' not found. Cannot edit.",
            "Load Error", JOptionPane.ERROR_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));
        if (memberNameField != null)
          memberNameField.setEnabled(false);
        if (memberTypeComboBox != null)
          memberTypeComboBox.setEnabled(false);
        if (saveButton != null)
          saveButton.setEnabled(false);
      }
    } else {
      setTitle("Register New Member");
      if (saveButton != null) {
        saveButton.setText("Save Member");
        saveButton.setBackground(Colors.SUCCESS);
      }
    }
  }

  private void saveMemberAction(ActionEvent e) {
    String name = memberNameField.getText().trim();
    String newSelectedType = (String) memberTypeComboBox.getSelectedItem();

    if (name.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Member name cannot be empty.", "Validation Error",
          JOptionPane.ERROR_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));
      return;
    }

    if (editMode) {
      int memberIndex = DataManager.findMember(memberIdToEdit);
      if (memberIndex == -1) {
        JOptionPane.showMessageDialog(this, "Error: Could not find member ID '" + memberIdToEdit + "' to update.",
            "Update Error", JOptionPane.ERROR_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));
        successful = false;
        return;
      }

      String originalMemberType = DataManager.memberTypes.get(memberIndex);
      if (!originalMemberType.equals(newSelectedType)) {
        int booksBorrowed = DataManager.booksBorrowedCount.get(memberIndex);
        int newBorrowLimit = 0;
        switch (newSelectedType) {
          case "Student":
            newBorrowLimit = DataManager.studentBorrowLimit;
            break;
          case "Faculty":
            newBorrowLimit = DataManager.facultyBorrowLimit;
            break;
          case "Administration":
            newBorrowLimit = DataManager.administrationBorrowLimit;
            break;
          default:
            System.err.println("Unknown member type: " + newSelectedType);
            break;
        }

        if (newBorrowLimit > 0 && booksBorrowed > newBorrowLimit) {
          String warningMessage = String.format(
              "<html><body><b>Warning:</b> Changing member type to <b>%s</b> will place them over their new borrowing limit.<br><br>"
                  + "Current books borrowed: <b>%d</b><br>" + "New borrow limit for %s: <b>%d</b><br><br>"
                  + "They will not be able to borrow more books until items are returned.<br><br>"
                  + "Proceed with the type change?</body></html>",
              newSelectedType, booksBorrowed, newSelectedType, newBorrowLimit);
          int confirmation = JOptionPane.showConfirmDialog(this, warningMessage, "Borrow Limit Will Be Exceeded",
              JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, ImageLoader
                  .loadScaledImage(ImageLoader.WARNING_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));
          if (confirmation != JOptionPane.YES_OPTION) {
            successful = false;
            return;
          }
        }
      }

      DataManager.memberNames.set(memberIndex, name);
      DataManager.memberTypes.set(memberIndex, newSelectedType);

      FileManager.saveMembers();
      JOptionPane.showMessageDialog(this, "Member " + name + " (ID: " + memberIdToEdit + ") updated successfully.",
          "Update Successful", JOptionPane.INFORMATION_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.USER_COG_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));
      successful = true;
      dispose();

    } else {
      generatedMemberId = DataManager.generateId("M", DataManager.memberIds);

      DataManager.memberIds.add(generatedMemberId);
      DataManager.memberNames.add(name);
      DataManager.memberTypes.add(newSelectedType);
      DataManager.booksBorrowedCount.add(0);
      System.out.println(
          "[RegisterMemberDialog] New member added to DataManager: ID=" + generatedMemberId + ", Name=" + name);

      FileManager.saveMembers();
      System.out.println("[RegisterMemberDialog] Member data saved to file.");

      successful = true;

      if (callingBorrowDialog != null) {
        System.out.println(
            "[RegisterMemberDialog] Calling refreshMemberDropdown on parent with new ID: " + generatedMemberId);
        callingBorrowDialog.refreshMemberDropdown(generatedMemberId);
      } else {
        System.err
            .println("[RegisterMemberDialog] ERROR: callingBorrowDialog instance is null! Cannot refresh dropdown.");
      }

      JOptionPane.showMessageDialog(this, "Member " + name + " registered successfully with ID: " + generatedMemberId,
          "Registration Successful", JOptionPane.INFORMATION_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.USERS_PATH, DIALOG_MESSAGE_ICON_SIZE, DIALOG_MESSAGE_ICON_SIZE));

      dispose();
    }
  }

  public boolean isSuccessful() {
    return successful;
  }

  public String getGeneratedMemberId() {
    return generatedMemberId;
  }
}
