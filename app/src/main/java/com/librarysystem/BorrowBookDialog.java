package com.librarysystem;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BorrowBookDialog extends JDialog {

  private App app;
  private String copyIdToBorrow;
  private BookCopiesManagementDialog parentDialog;

  private JComboBox<Object> memberSelectionComboBox;
  private JLabel bookInfoLabel, memberInfoLabel, dueDateLabel, borrowFeeInfoLabel;
  private JButton registerMemberButton, confirmBorrowButton, cancelButton;
  private JPanel memberPanel;
  private JPanel scrollableInfoContentPanel;

  private int selectedMemberIndex = -1;
  private static final String SELECT_MEMBER_PROMPT = "-- Select Member --";

  private record MemberDisplayItem(String id, String name) {
    @Override
    public String toString() {
      return name + " (ID: " + id + ")";
    }
  }

  public BorrowBookDialog(App app, String copyId, BookCopiesManagementDialog parentDialog) {
    super(app, "Borrow Book Copy", true);
    this.app = app;
    this.copyIdToBorrow = copyId;
    this.parentDialog = parentDialog;
    setUndecorated(true);
    initComponents();
    displayBookInfo();
    pack();
    setMinimumSize(new Dimension(680, 620));
    setLocationRelativeTo(parentDialog != null ? parentDialog : app);
  }

  private void initComponents() {
    JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
    mainPanel.setBackground(Colors.BACKGROUND);
    mainPanel.setBorder(createThemedBorder());
    setContentPane(mainPanel);

    JPanel titleBar = createTitleBar("Borrow Book");
    mainPanel.add(titleBar, BorderLayout.NORTH);

    JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
    contentPanel.setBackground(Colors.BACKGROUND);
    contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    mainPanel.add(contentPanel, BorderLayout.CENTER);

    JPanel bookInfoPanel = createBookInfoPanel();
    contentPanel.add(bookInfoPanel, BorderLayout.NORTH);

    memberPanel = createMemberPanel();
    contentPanel.add(memberPanel, BorderLayout.CENTER);

    JPanel actionPanel = createActionPanel();
    contentPanel.add(actionPanel, BorderLayout.SOUTH);
  }

  private Border createThemedBorder() {
    return BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.DARK_WOOD, 4),
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)));
  }

  private JPanel createTitleBar(String title) {
    JPanel titleBar = new JPanel(new BorderLayout());
    titleBar.setBackground(Colors.BACKGROUND);
    titleBar.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.MEDIUM_WOOD),
        BorderFactory.createEmptyBorder(10, 15, 10, 15)));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.BOLD, 18));
    titleLabel.setForeground(Colors.TEXT_PRIMARY);
    titleBar.add(titleLabel, BorderLayout.WEST);

    JButton closeButton = new JButton("\u00D7");
    closeButton.setFont(new Font(Fonts.SANS_FAMILY, Font.BOLD, 20));
    closeButton.setForeground(Colors.TEXT_PRIMARY);
    closeButton.setMargin(new Insets(0, 0, 0, 0));
    closeButton.setContentAreaFilled(false);
    closeButton.setBorderPainted(false);
    closeButton.setFocusPainted(false);
    closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    closeButton.addActionListener(e -> dispose());
    titleBar.add(closeButton, BorderLayout.EAST);
    return titleBar;
  }

  private JPanel createBookInfoPanel() {
    JPanel bookPanelContainer = new JPanel(new BorderLayout());
    bookPanelContainer.setBackground(Colors.PARCHMENT);
    bookPanelContainer.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 2),
        BorderFactory.createEmptyBorder(12, 15, 12, 15)));
    Dimension bookInfoFixedSize = new Dimension(0, 140);
    bookPanelContainer.setPreferredSize(bookInfoFixedSize);
    bookPanelContainer.setMinimumSize(bookInfoFixedSize);

    JLabel bookHeaderLabel = new JLabel("BOOK DETAILS");
    bookHeaderLabel.setFont(Fonts.TITLE);
    bookHeaderLabel.setForeground(Colors.TEXT_PRIMARY);
    bookPanelContainer.add(bookHeaderLabel, BorderLayout.NORTH);

    bookInfoLabel = new JLabel("Loading book information...");
    bookInfoLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.PLAIN, Fonts.SIZE_TITLE));
    bookInfoLabel.setForeground(Colors.TEXT_PRIMARY);
    bookInfoLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

    JScrollPane bookInfoScrollPane = new JScrollPane(bookInfoLabel);
    bookInfoScrollPane.setBorder(BorderFactory.createEmptyBorder());
    bookInfoScrollPane.getViewport().setBackground(Colors.PARCHMENT);
    bookInfoScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    bookPanelContainer.add(bookInfoScrollPane, BorderLayout.CENTER);
    return bookPanelContainer;
  }

  private JPanel createMemberPanel() {
    JPanel outerMemberPanel = new JPanel();
    outerMemberPanel.setLayout(new BoxLayout(outerMemberPanel, BoxLayout.Y_AXIS));
    outerMemberPanel.setOpaque(false);
    outerMemberPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

    JPanel selectionPanel = new JPanel(new BorderLayout(10, 0));
    selectionPanel.setOpaque(false);
    selectionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

    JLabel memberIdLabel = new JLabel("Select Member:");
    memberIdLabel.setFont(Fonts.TITLE);
    memberIdLabel.setForeground(Colors.TEXT_PRIMARY);
    selectionPanel.add(memberIdLabel, BorderLayout.WEST);

    memberSelectionComboBox = new JComboBox<>();
    populateMemberDropdown();

    memberSelectionComboBox.setFont(new Font(Fonts.SERIF_FAMILY, Font.PLAIN, Fonts.SIZE_TITLE));
    memberSelectionComboBox.setBackground(Colors.PARCHMENT);
    memberSelectionComboBox.setForeground(Colors.TEXT_PRIMARY);
    memberSelectionComboBox.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        BorderFactory.createEmptyBorder(5, 7, 5, 7)));
    Dimension comboBoxPreferredSize = new Dimension(400, memberSelectionComboBox.getPreferredSize().height);
    memberSelectionComboBox.setPreferredSize(comboBoxPreferredSize);
    memberSelectionComboBox.setMinimumSize(comboBoxPreferredSize);
    memberSelectionComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, comboBoxPreferredSize.height));

    memberSelectionComboBox.addActionListener(e -> {
      Object selectedItem = memberSelectionComboBox.getSelectedItem();
      if (selectedItem instanceof MemberDisplayItem) {
        MemberDisplayItem memberItem = (MemberDisplayItem) selectedItem;
        processMemberSelection(memberItem.id());
      } else {
        clearMemberInfoAndDisableConfirm();
      }
    });
    selectionPanel.add(memberSelectionComboBox, BorderLayout.CENTER);
    outerMemberPanel.add(selectionPanel);

    JPanel infoCardPanel = new JPanel(new BorderLayout());
    infoCardPanel.setBackground(Colors.PARCHMENT);
    infoCardPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 2),
        BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    Dimension infoPanelFixedSize = new Dimension(0, 220);
    infoCardPanel.setPreferredSize(infoPanelFixedSize);
    infoCardPanel.setMinimumSize(infoPanelFixedSize);

    scrollableInfoContentPanel = new JPanel();
    scrollableInfoContentPanel.setLayout(new BoxLayout(scrollableInfoContentPanel, BoxLayout.Y_AXIS));
    scrollableInfoContentPanel.setBackground(Colors.PARCHMENT);
    scrollableInfoContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JLabel memberHeaderLabel = new JLabel("MEMBER INFORMATION");
    memberHeaderLabel.setFont(Fonts.TITLE);
    memberHeaderLabel.setForeground(Colors.TEXT_PRIMARY);
    memberHeaderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    scrollableInfoContentPanel.add(memberHeaderLabel);
    scrollableInfoContentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

    memberInfoLabel = new JLabel("<html><i>Select a member from the list above.</i></html>");
    memberInfoLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.PLAIN, Fonts.SIZE_TITLE));
    memberInfoLabel.setForeground(Colors.TEXT_PRIMARY);
    memberInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    scrollableInfoContentPanel.add(memberInfoLabel);
    scrollableInfoContentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

    JPanel dueDateSubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    dueDateSubPanel.setOpaque(false);
    JLabel dueDateHeaderLabel = new JLabel("Due Date: ");
    dueDateHeaderLabel.setFont(Fonts.TITLE);
    dueDateHeaderLabel.setForeground(Colors.TEXT_SECONDARY);
    dueDateSubPanel.add(dueDateHeaderLabel);

    dueDateLabel = new JLabel("N/A");
    dueDateLabel.setFont(Fonts.TITLE);
    dueDateLabel.setForeground(Colors.BURGUNDY);
    dueDateSubPanel.add(dueDateLabel);
    dueDateSubPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    scrollableInfoContentPanel.add(dueDateSubPanel);
    scrollableInfoContentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

    JPanel feeSubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    feeSubPanel.setOpaque(false);
    JLabel feeHeaderLabel = new JLabel("Borrow Fee: ");
    feeHeaderLabel.setFont(Fonts.TITLE);
    feeHeaderLabel.setForeground(Colors.TEXT_SECONDARY);
    feeSubPanel.add(feeHeaderLabel);

    borrowFeeInfoLabel = new JLabel(String.format("₱%.2f (Standard fee)", DataManager.borrowFee));
    borrowFeeInfoLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.ITALIC, Fonts.SIZE_TITLE));
    borrowFeeInfoLabel.setForeground(Colors.TEXT_PRIMARY);
    feeSubPanel.add(borrowFeeInfoLabel);
    feeSubPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    scrollableInfoContentPanel.add(feeSubPanel);

    JScrollPane infoScrollPane = new JScrollPane(scrollableInfoContentPanel);
    infoScrollPane.setBorder(BorderFactory.createEmptyBorder());
    infoScrollPane.getViewport().setBackground(Colors.PARCHMENT);
    infoScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    infoScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

    infoCardPanel.add(infoScrollPane, BorderLayout.CENTER);
    outerMemberPanel.add(infoCardPanel);
    return outerMemberPanel;
  }

  private void populateMemberDropdown() {
    if (memberSelectionComboBox == null)
      return;
    System.out.println("BorrowBookDialog: populateMemberDropdown() called.");

    memberSelectionComboBox.removeAllItems();
    memberSelectionComboBox.addItem(SELECT_MEMBER_PROMPT);
    List<String> memberIds = DataManager.memberIds;
    List<String> memberNames = DataManager.memberNames;

    int count = 0;
    if (memberIds != null && memberNames != null) {
      count = Math.min(memberIds.size(), memberNames.size());
      System.out.println("BorrowBookDialog: Populating with " + count + " members from DataManager.");
    } else {
      System.out.println("BorrowBookDialog: DataManager member lists are null or mismatched.");
    }

    for (int i = 0; i < count; i++) {
      String id = memberIds.get(i);
      String name = memberNames.get(i);
      if (id != null && name != null) {
        memberSelectionComboBox.addItem(new MemberDisplayItem(id, name));
      } else {
        System.err.println("BorrowBookDialog: Skipped adding null member data at index " + i);
      }
    }
  }

  public void refreshMemberDropdown(String newMemberIdToSelect) {
    if (memberSelectionComboBox != null) {
      System.out.println("BorrowBookDialog: refreshMemberDropdown(String) called. Attempting to select ID: " +
          (newMemberIdToSelect == null ? "[retaining previous or defaulting]" : newMemberIdToSelect));
      System.out.println("  DataManager.memberIds size before populate: "
          + (DataManager.memberIds != null ? DataManager.memberIds.size() : "null"));
      if (DataManager.memberIds != null && !DataManager.memberIds.isEmpty()) {
        int lastIndex = DataManager.memberIds.size() - 1;
        System.out.println("  Last member in DataManager before populate: ID=" + DataManager.memberIds.get(lastIndex) +
            ", Name="
            + (lastIndex < DataManager.memberNames.size() ? DataManager.memberNames.get(lastIndex) : "[Name N/A]"));
      }

      Object previouslySelectedObject = memberSelectionComboBox.getSelectedItem();
      String idToAttemptReselection = null;

      if (previouslySelectedObject instanceof MemberDisplayItem) {
        idToAttemptReselection = ((MemberDisplayItem) previouslySelectedObject).id();
      }

      populateMemberDropdown();

      String finalIdToSelect = (newMemberIdToSelect != null) ? newMemberIdToSelect : idToAttemptReselection;
      boolean selectionMade = false;

      if (finalIdToSelect != null) {
        for (int i = 0; i < memberSelectionComboBox.getItemCount(); i++) {
          if (memberSelectionComboBox.getItemAt(i) instanceof MemberDisplayItem) {
            MemberDisplayItem currentItem = (MemberDisplayItem) memberSelectionComboBox.getItemAt(i);
            if (currentItem.id().equals(finalIdToSelect)) {
              memberSelectionComboBox.setSelectedIndex(i);
              selectionMade = true;
              System.out.println("BorrowBookDialog: Successfully selected member in dropdown: " + currentItem);
              // Manually trigger action listener if a NEW member was specified and selected
              if (newMemberIdToSelect != null && newMemberIdToSelect.equals(finalIdToSelect)) {
                ActionEvent actionEvent = new ActionEvent(
                    memberSelectionComboBox, ActionEvent.ACTION_PERFORMED, memberSelectionComboBox.getActionCommand());
                for (ActionListener listener : memberSelectionComboBox.getActionListeners()) {
                  listener.actionPerformed(actionEvent);
                }
              }
              break;
            }
          }
        }
      }

      if (!selectionMade) {
        System.out.println("BorrowBookDialog: Could not select '" + finalIdToSelect
            + "' or no specific selection requested. Defaulting to prompt.");
        memberSelectionComboBox.setSelectedIndex(0);
        clearMemberInfoAndDisableConfirm();
      }
    } else {
      System.err.println("BorrowBookDialog: refreshMemberDropdown() called but memberSelectionComboBox is null.");
    }
  }

  public void refreshMemberDropdown() {
    refreshMemberDropdown(null);
  }

  private JPanel createActionPanel() {
    JPanel actionPanelContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actionPanelContainer.setOpaque(false);
    actionPanelContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    cancelButton = createStyledButton("Cancel", Colors.MEDIUM_WOOD, Colors.WHITE);
    cancelButton.addActionListener(e -> dispose());
    actionPanelContainer.add(cancelButton);

    registerMemberButton = createStyledButton("Register New Member", Colors.INFO, Colors.WHITE);
    registerMemberButton.addActionListener(e -> {
      RegisterMemberDialog regDialog = new RegisterMemberDialog(app, this);
      regDialog.setVisible(true);
    });
    actionPanelContainer.add(registerMemberButton);

    confirmBorrowButton = createStyledButton("Confirm Borrow", Colors.SUCCESS, Colors.WHITE);
    confirmBorrowButton.setFont(Fonts.TITLE);
    confirmBorrowButton.setEnabled(false);
    confirmBorrowButton.addActionListener(this::confirmBorrowAction);
    actionPanelContainer.add(confirmBorrowButton);

    return actionPanelContainer;
  }

  private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
    JButton button = new JButton(text);
    button.setFont(new Font(Fonts.SERIF_FAMILY, Font.PLAIN, Fonts.SIZE_TITLE));
    button.setForeground(fgColor);
    button.setBackground(bgColor);
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1),
        BorderFactory.createEmptyBorder(7, 15, 7, 15)));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return button;
  }

  private void displayBookInfo() {
    int copyIndex = DataManager.findCopy(copyIdToBorrow);
    String htmlColor = String.format("rgb(%d,%d,%d)", Colors.TEXT_PRIMARY.getRed(), Colors.TEXT_PRIMARY.getGreen(),
        Colors.TEXT_PRIMARY.getBlue());
    String errorColor = String.format("rgb(%d,%d,%d)", Colors.ERROR.getRed(), Colors.ERROR.getGreen(),
        Colors.ERROR.getBlue());
    String fontFamily = Fonts.SERIF_FAMILY;
    String bookHtmlInfo;

    if (copyIndex != -1 && copyIndex < DataManager.parentBookIds.size()
        && copyIndex < DataManager.copyStatuses.size()) {
      String parentBookId = DataManager.parentBookIds.get(copyIndex);
      int bookIndex = DataManager.findBook(parentBookId);
      if (bookIndex != -1 && bookIndex < DataManager.bookTitles.size() &&
          bookIndex < DataManager.bookAuthors.size() && bookIndex < DataManager.callNumbers.size()) {
        bookHtmlInfo = "<html><div style='width: 550px; font-family: " + fontFamily + "; line-height: 1.5; color:"
            + htmlColor + ";'>" +
            "<b>Title:</b> " + DataManager.bookTitles.get(bookIndex) + "<br>" +
            "<b>Author:</b> " + DataManager.bookAuthors.get(bookIndex) + "<br>" +
            "<b>Call #:</b> " + DataManager.callNumbers.get(bookIndex) + "<br>" +
            "<b>Copy ID:</b> " + copyIdToBorrow + " (Status: " + DataManager.copyStatuses.get(copyIndex) + ")" +
            "</div></html>";
      } else {
        bookHtmlInfo = "<html><div style='width: 550px; font-family: " + fontFamily + "; color:" + errorColor + ";'>" +
            "Error: Parent book information not found for copy " + copyIdToBorrow + "</div></html>";
      }
    } else {
      bookHtmlInfo = "<html><div style='width: 550px; font-family: " + fontFamily + "; color:" + errorColor + ";'>" +
          "Error: Copy " + copyIdToBorrow + " information not found.</div></html>";
    }
    if (bookInfoLabel != null)
      bookInfoLabel.setText(bookHtmlInfo);
  }

  private void clearMemberInfoAndDisableConfirm() {
    selectedMemberIndex = -1;
    if (memberInfoLabel != null)
      memberInfoLabel.setText("<html><i>Select a member from the list.</i></html>");
    if (dueDateLabel != null) {
      dueDateLabel.setText("N/A");
      dueDateLabel.setForeground(Colors.BURGUNDY);
    }
    if (confirmBorrowButton != null)
      confirmBorrowButton.setEnabled(false);
    if (scrollableInfoContentPanel != null) {
      scrollableInfoContentPanel.revalidate();
      scrollableInfoContentPanel.repaint();
    }
    if (memberPanel != null) {
      memberPanel.revalidate();
      memberPanel.repaint();
    }
  }

  private void processMemberSelection(String memberId) {
    selectedMemberIndex = -1;
    if (memberInfoLabel == null || dueDateLabel == null || confirmBorrowButton == null)
      return;

    memberInfoLabel.setText("<html><i>Searching...</i></html>");
    dueDateLabel.setText("N/A");
    dueDateLabel.setForeground(Colors.BURGUNDY);
    confirmBorrowButton.setEnabled(false);

    if (memberId == null || memberId.isEmpty()) {
      clearMemberInfoAndDisableConfirm();
      memberInfoLabel.setText("<html><i>Invalid member selection.</i></html>");
      return;
    }

    selectedMemberIndex = DataManager.findMember(memberId);
    String htmlTextColor = String.format("rgb(%d,%d,%d)", Colors.TEXT_PRIMARY.getRed(), Colors.TEXT_PRIMARY.getGreen(),
        Colors.TEXT_PRIMARY.getBlue());
    String fontFamily = Fonts.SERIF_FAMILY;

    if (selectedMemberIndex != -1 &&
        selectedMemberIndex < DataManager.memberNames.size() &&
        selectedMemberIndex < DataManager.memberTypes.size() &&
        selectedMemberIndex < DataManager.booksBorrowedCount.size()) {
      String memberName = DataManager.memberNames.get(selectedMemberIndex);
      String memberType = DataManager.memberTypes.get(selectedMemberIndex);
      int booksCurrentlyBorrowed = DataManager.booksBorrowedCount.get(selectedMemberIndex);
      memberInfoLabel.setText(
          "<html><div style='width: 350px; font-family: " + fontFamily + "; line-height: 1.5; color:" + htmlTextColor
              + ";'>" +
              "<b>Name:</b> " + memberName + "<br>" +
              "<b>Type:</b> " + memberType + "<br>" +
              "<b>Currently Borrowed:</b> " + booksCurrentlyBorrowed + " book(s)" +
              "</div></html>");
      calculateAndDisplayDueDate(memberType);
      validateBorrowingEligibility();
    } else {
      String errorColor = String.format("rgb(%d,%d,%d)", Colors.ERROR.getRed(), Colors.ERROR.getGreen(),
          Colors.ERROR.getBlue());
      memberInfoLabel.setText("<html><div style='width: 350px; font-family: " + fontFamily
          + "; font-style: italic; color:" + errorColor + ";'>" +
          "Member ID '" + memberId + "' not found or data inconsistent.</div></html>");
      selectedMemberIndex = -1;
    }
    if (scrollableInfoContentPanel != null) {
      scrollableInfoContentPanel.revalidate();
      scrollableInfoContentPanel.repaint();
    }
    if (memberPanel != null) {
      memberPanel.revalidate();
      memberPanel.repaint();
    }
  }

  public void setMemberIdAndFind(String memberId) {
    if (memberSelectionComboBox == null || memberId == null)
      return;
    for (int i = 0; i < memberSelectionComboBox.getItemCount(); i++) {
      Object item = memberSelectionComboBox.getItemAt(i);
      if (item instanceof MemberDisplayItem && ((MemberDisplayItem) item).id().equals(memberId)) {
        memberSelectionComboBox.setSelectedIndex(i);
        return;
      }
    }
    memberSelectionComboBox.setSelectedItem(SELECT_MEMBER_PROMPT);
    clearMemberInfoAndDisableConfirm();
  }

  private void calculateAndDisplayDueDate(String memberType) {
    if (dueDateLabel == null)
      return;
    int borrowDays = 0;
    switch (memberType) {
      case "Student":
        borrowDays = DataManager.studentBorrowDays;
        break;
      case "Faculty":
        borrowDays = DataManager.facultyBorrowDays;
        break;
      case "Administration":
        borrowDays = DataManager.adminBorrowDays;
        break;
      default:
        dueDateLabel.setText("Invalid type");
        dueDateLabel.setForeground(Colors.ERROR);
        return;
    }
    Calendar calendar = Calendar.getInstance();
    calendar.add(Calendar.DAY_OF_YEAR, borrowDays);
    Date date = calendar.getTime();
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    dueDateLabel.setText(sdf.format(date));
    dueDateLabel.setForeground(Colors.BURGUNDY);
  }

  private void validateBorrowingEligibility() {
    if (selectedMemberIndex == -1 || confirmBorrowButton == null) {
      if (confirmBorrowButton != null)
        confirmBorrowButton.setEnabled(false);
      return;
    }
    if (selectedMemberIndex >= DataManager.memberNames.size() || selectedMemberIndex >= DataManager.memberTypes.size()
        ||
        selectedMemberIndex >= DataManager.booksBorrowedCount.size()
        || selectedMemberIndex >= DataManager.memberIds.size()) {
      showCustomErrorDialog("Member data is inconsistent. Cannot validate eligibility.");
      confirmBorrowButton.setEnabled(false);
      return;
    }
    String memberName = DataManager.memberNames.get(selectedMemberIndex);
    String memberType = DataManager.memberTypes.get(selectedMemberIndex);
    int booksCurrentlyBorrowed = DataManager.booksBorrowedCount.get(selectedMemberIndex);
    int borrowLimit = 0;
    switch (memberType) {
      case "Student":
        borrowLimit = DataManager.studentBorrowLimit;
        break;
      case "Faculty":
        borrowLimit = DataManager.facultyBorrowLimit;
        break;
      case "Administration":
        borrowLimit = DataManager.administrationBorrowLimit;
        break;
      default:
        showCustomErrorDialog("Unknown member type for " + memberName + ".");
        confirmBorrowButton.setEnabled(false);
        return;
    }
    String memberId = DataManager.memberIds.get(selectedMemberIndex);
    long maxOverdueMillis = TimeUnit.DAYS.toMillis(DataManager.maxOverdueDays);
    long nowMillis = System.currentTimeMillis();
    boolean hasSeverelyOverdueItem = false;
    String severelyOverdueBookInfo = "";
    SimpleDateFormat localSdf = new SimpleDateFormat("yyyy-MM-dd");

    for (int i = 0; i < DataManager.transactionIds.size(); i++) {
      if (i >= DataManager.transactionMemberIds.size() || i >= DataManager.transactionStatuses.size()
          || i >= DataManager.transactionDueDates.size() || i >= DataManager.transactionCopyIds.size())
        continue;
      if (memberId.equals(DataManager.transactionMemberIds.get(i))
          && (DataManager.transactionStatuses.get(i).equals("Borrowed")
              || DataManager.transactionStatuses.get(i).equals("Overdue"))) {
        try {
          Date transactionDueDate = localSdf.parse(DataManager.transactionDueDates.get(i));
          long dueMillis = transactionDueDate.getTime();
          if (nowMillis > dueMillis) {
            long overdueDurationMillis = nowMillis - dueMillis;
            if (overdueDurationMillis > maxOverdueMillis) {
              hasSeverelyOverdueItem = true;
              String overdueCopyId = DataManager.transactionCopyIds.get(i);
              // This is the line that was causing the error, getBookTitleForCopy is now
              // present
              severelyOverdueBookInfo = getBookTitleForCopy(overdueCopyId) + " (Copy ID: " + overdueCopyId + ")";
              break;
            }
          }
        } catch (ParseException ex) {
          System.err
              .println("Error parsing due date '" + DataManager.transactionDueDates.get(i) + "': " + ex.getMessage());
        }
      }
    }
    if (hasSeverelyOverdueItem) {
      showCustomErrorDialog(
          "Member " + memberName + " cannot borrow new items.\n\n" + "An item (" + severelyOverdueBookInfo
              + ") is overdue by more than\n" + "the maximum allowed " + DataManager.maxOverdueDays + " days.");
      confirmBorrowButton.setEnabled(false);
      return;
    }
    if (booksCurrentlyBorrowed >= borrowLimit) {
      showCustomWarningDialog("Member " + memberName + " has reached their borrow limit\n" + "("
          + booksCurrentlyBorrowed + "/" + borrowLimit + " books).");
      confirmBorrowButton.setEnabled(false);
    } else {
      int copyIdx = DataManager.findCopy(copyIdToBorrow);
      if (copyIdx != -1 && copyIdx < DataManager.copyStatuses.size()
          && "Available".equals(DataManager.copyStatuses.get(copyIdx))) {
        confirmBorrowButton.setEnabled(true);
      } else {
        showCustomWarningDialog("The selected book copy is no longer available.");
        confirmBorrowButton.setEnabled(false);
        if (parentDialog != null)
          parentDialog.loadCopiesData();
      }
    }
  }

  // ***** HELPER METHOD ADDED BACK *****
  private String getBookTitleForCopy(String copyId) {
    if (copyId == null || DataManager.copyIds == null || DataManager.parentBookIds == null
        || DataManager.bookTitles == null || DataManager.bookIds == null) {
      return "[Data N/A]";
    }
    int copyIdx = DataManager.findCopy(copyId);
    if (copyIdx != -1 && copyIdx < DataManager.parentBookIds.size()) {
      String parentBookId = DataManager.parentBookIds.get(copyIdx);
      int bookIdx = DataManager.findBook(parentBookId);
      if (bookIdx != -1 && bookIdx < DataManager.bookTitles.size()) {
        return DataManager.bookTitles.get(bookIdx);
      }
      return "[Book N/A for ParentID: " + parentBookId + "]";
    }
    return "[Copy ID " + copyId + " N/A]";
  }
  // ***** END OF HELPER METHOD *****

  private void confirmBorrowAction(ActionEvent e) {
    if (selectedMemberIndex == -1) {
      showCustomErrorDialog("No valid member selected or member is ineligible.");
      return;
    }
    int copyIndex = DataManager.findCopy(copyIdToBorrow);
    if (copyIndex == -1 || copyIndex >= DataManager.copyStatuses.size()
        || !"Available".equals(DataManager.copyStatuses.get(copyIndex))) {
      showCustomErrorDialog("Book copy is no longer available to borrow.");
      if (parentDialog != null)
        parentDialog.loadCopiesData();
      dispose();
      return;
    }
    processMemberSelection(DataManager.memberIds.get(selectedMemberIndex));
    if (!confirmBorrowButton.isEnabled()) {
      return;
    }
    String transactionId = DataManager.generateId("T", DataManager.transactionIds);
    DataManager.transactionIds.add(transactionId);
    DataManager.transactionCopyIds.add(copyIdToBorrow);
    DataManager.transactionMemberIds.add(DataManager.memberIds.get(selectedMemberIndex));
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String borrowDate = sdf.format(new Date());
    DataManager.transactionBorrowDates.add(borrowDate);
    String memberType = DataManager.memberTypes.get(selectedMemberIndex);
    int borrowDays = switch (memberType) {
      case "Student" -> DataManager.studentBorrowDays;
      case "Faculty" -> DataManager.facultyBorrowDays;
      case "Administration" -> DataManager.adminBorrowDays;
      default -> 0;
    };
    Calendar cal = Calendar.getInstance();
    cal.add(Calendar.DAY_OF_YEAR, borrowDays);
    String dueDateString = sdf.format(cal.getTime());
    DataManager.transactionDueDates.add(dueDateString);
    DataManager.transactionReturnDates.add("N/A");
    DataManager.transactionStatuses.add("Borrowed");
    double initialFineAmount = DataManager.borrowFee;
    String fineReasonText = (DataManager.borrowFee > 0)
        ? String.format("Standard Borrow Fee: ₱%.2f", DataManager.borrowFee)
        : "N/A";
    DataManager.transactionFines.add(initialFineAmount);
    DataManager.finesPaid.add(initialFineAmount <= 0.009);
    DataManager.transactionAmountPaid.add(0.0);
    DataManager.fineReasons.add(fineReasonText);
    DataManager.damageCompensation.add(0.0);
    DataManager.lossCompensation.add(0.0);
    DataManager.copyStatuses.set(copyIndex, "Borrowed");
    DataManager.currentTransactionIds.set(copyIndex, transactionId);
    DataManager.timesBorrowed.set(copyIndex, DataManager.timesBorrowed.get(copyIndex) + 1);
    String parentBookId = DataManager.parentBookIds.get(copyIndex);
    int bookIndex = DataManager.findBook(parentBookId);
    if (bookIndex != -1 && bookIndex < DataManager.availableAmount.size()) {
      DataManager.availableAmount.set(bookIndex, Math.max(0, DataManager.availableAmount.get(bookIndex) - 1));
    }
    DataManager.booksBorrowedCount.set(selectedMemberIndex,
        DataManager.booksBorrowedCount.get(selectedMemberIndex) + 1);
    FileManager.saveAllData();
    String successMessage = "Book copy " + copyIdToBorrow + " borrowed successfully by "
        + DataManager.memberNames.get(selectedMemberIndex) + ".\n\nDue Date: " + dueDateString;
    if (initialFineAmount > 0) {
      successMessage += String.format("\n\nBorrow Fee Applied: ₱%.2f (Outstanding)", initialFineAmount);
    }
    showCustomSuccessDialog(successMessage);
    if (parentDialog != null)
      parentDialog.loadCopiesData();
    dispose();
  }

  private void showCustomErrorDialog(String message) {
    showCustomDialog(message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  private void showCustomWarningDialog(String message) {
    showCustomDialog(message, "Warning", JOptionPane.WARNING_MESSAGE);
  }

  private void showCustomSuccessDialog(String message) {
    showCustomDialog(message, "Success", JOptionPane.INFORMATION_MESSAGE);
  }

  private void showCustomDialog(String message, String title, int messageType) {
    JDialog dialog = new JDialog(this, title, true);
    dialog.setUndecorated(true);
    JPanel dialogMainPanel = new JPanel(new BorderLayout());
    dialogMainPanel.setBackground(Colors.BACKGROUND);
    dialogMainPanel.setBorder(createThemedBorder());
    JPanel dialogTitleBar = createTitleBar(title);
    JLabel titleLabelInDialog = null;
    if (dialogTitleBar.getLayout() instanceof BorderLayout) {
      BorderLayout layout = (BorderLayout) dialogTitleBar.getLayout();
      Component westComp = layout.getLayoutComponent(BorderLayout.WEST);
      if (westComp instanceof JLabel)
        titleLabelInDialog = (JLabel) westComp;
    }
    ImageIcon dialogTypeIcon = null;
    if (messageType == JOptionPane.INFORMATION_MESSAGE) {
      dialogTypeIcon = ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 18, 18);
    } else if (messageType == JOptionPane.WARNING_MESSAGE) {
      dialogTypeIcon = ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 18, 18);
    } else if (messageType == JOptionPane.ERROR_MESSAGE) {
      dialogTypeIcon = ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 18, 18);
    }
    if (titleLabelInDialog != null && dialogTypeIcon != null) {
      titleLabelInDialog.setIcon(dialogTypeIcon);
      titleLabelInDialog.setIconTextGap(10);
    }
    dialogMainPanel.add(dialogTitleBar, BorderLayout.NORTH);
    JPanel messagePanelContainer = new JPanel(new BorderLayout(10, 10));
    messagePanelContainer.setBackground(Colors.PARCHMENT);
    messagePanelContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    JTextArea messageArea = new JTextArea(message);
    messageArea.setEditable(false);
    messageArea.setFont(new Font(Fonts.SERIF_FAMILY, Font.PLAIN, Fonts.SIZE_TITLE));
    messageArea.setBackground(Colors.PARCHMENT);
    messageArea.setForeground(Colors.TEXT_PRIMARY);
    messageArea.setLineWrap(true);
    messageArea.setWrapStyleWord(true);
    messageArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    messagePanelContainer.add(messageArea, BorderLayout.CENTER);
    dialogMainPanel.add(messagePanelContainer, BorderLayout.CENTER);
    JPanel buttonPanelContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanelContainer.setBackground(Colors.PARCHMENT);
    buttonPanelContainer.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
    JButton okButton = createStyledButton("OK", Colors.MEDIUM_WOOD, Colors.WHITE);
    okButton.addActionListener(e -> dialog.dispose());
    buttonPanelContainer.add(okButton);
    dialogMainPanel.add(buttonPanelContainer, BorderLayout.SOUTH);
    dialog.setContentPane(dialogMainPanel);
    dialog.pack();
    dialog.setSize(Math.max(500, dialog.getPreferredSize().width + 20),
        Math.max(250, dialog.getPreferredSize().height + 10));
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
  }
}
