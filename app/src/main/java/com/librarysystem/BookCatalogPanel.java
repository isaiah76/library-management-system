package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class BookCatalogPanel extends JPanel {

  private App app;
  private RoundedTextField searchField;
  private RoundedButton searchButton;
  private RoundedButton addBookButton;
  private RoundedButton editBookTitleButton;
  private RoundedButton removeBookTitleButton;
  private RoundedButton viewCopiesManageButton;
  private JComboBox<String> filterComboBox;

  private JPanel cardsPanel;
  private JScrollPane scrollPane;
  private List<BookCardPanel> allBookCards = new ArrayList<>();
  private BookCardPanel selectedBookCard = null;

  private static final String HEADER_ICON_PATH = ImageLoader.BOOK2_PATH;

  public BookCatalogPanel(App app) {
    this.app = app;
    initComponents();
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(com.librarysystem.Colors.DARK_WOOD);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JLabel titleLabel = new JLabel("Book Catalog");
    titleLabel.setFont(
        new Font(com.librarysystem.Fonts.SERIF_FAMILY, Font.BOLD, com.librarysystem.Fonts.SIZE_LARGE_HEADER + 2));
    titleLabel.setForeground(com.librarysystem.Colors.PARCHMENT);

    JLabel subtitleLabel = new JLabel("Browse and manage the library's book collection.");
    subtitleLabel.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    subtitleLabel.setForeground(com.librarysystem.Colors.PARCHMENT.brighter());
    subtitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));

    JPanel textPanel = new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.CENTER);

    headerPanel.add(textPanel, BorderLayout.WEST);

    JLabel headerIcon = new JLabel(ImageLoader.loadScaledImage(HEADER_ICON_PATH, 48, 48));
    headerIcon.setBorder(new EmptyBorder(0, 20, 0, 0));
    headerPanel.add(headerIcon, BorderLayout.EAST);

    headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return headerPanel;
  }

  private void initComponents() {
    setBackground(com.librarysystem.Colors.BACKGROUND);
    setLayout(new BorderLayout(0, 0));
    setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);

    JPanel mainContentPanel = new JPanel(new BorderLayout(0, 15));
    mainContentPanel.setOpaque(false);
    mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JPanel controlsPanel = new JPanel();
    controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
    controlsPanel.setOpaque(false);
    controlsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

    JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
    searchRow.setOpaque(false);
    JLabel filterLabel = new JLabel("Search by:");
    filterLabel.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    filterLabel.setForeground(com.librarysystem.Colors.TEXT_PRIMARY);
    searchRow.add(filterLabel);
    filterComboBox = new JComboBox<>(new String[] { "Title", "Author", "Call Number", "Genre" });
    filterComboBox.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    filterComboBox.setForeground(com.librarysystem.Colors.TEXT_PRIMARY);
    filterComboBox.setBackground(com.librarysystem.Colors.PARCHMENT);
    filterComboBox.setFocusable(false);
    filterComboBox.setRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
          boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setOpaque(true);
        if (isSelected) {
          label.setBackground(com.librarysystem.Colors.MEDIUM_WOOD);
          label.setForeground(com.librarysystem.Colors.PARCHMENT);
        } else {
          label.setBackground(com.librarysystem.Colors.PARCHMENT);
          label.setForeground(com.librarysystem.Colors.TEXT_PRIMARY);
        }
        label.setBorder(new EmptyBorder(5, 5, 5, 5));
        return label;
      }
    });
    searchRow.add(filterComboBox);
    searchField = new RoundedTextField(25);
    searchField.setPlaceholder("Enter search term...");
    searchField.addActionListener(e -> searchBooks());
    searchRow.add(searchField);
    searchButton = new RoundedButton("Search");
    searchButton.addActionListener(e -> searchBooks());
    searchRow.add(searchButton);
    controlsPanel.add(searchRow);
    controlsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

    JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
    actionRow.setOpaque(false);
    addBookButton = new RoundedButton("Add New Book");
    addBookButton.addActionListener(e -> openAddBookDialog());
    actionRow.add(addBookButton);

    editBookTitleButton = new RoundedButton("Edit Book");
    editBookTitleButton.addActionListener(e -> openEditBookDialog());
    editBookTitleButton.setEnabled(false);
    actionRow.add(editBookTitleButton);

    removeBookTitleButton = new RoundedButton("Remove Book");
    removeBookTitleButton.addActionListener(e -> performRemoveBookTitle());
    removeBookTitleButton.setEnabled(false);
    actionRow.add(removeBookTitleButton);

    viewCopiesManageButton = new RoundedButton("View/Manage Book Copies");
    viewCopiesManageButton.setEnabled(false);
    viewCopiesManageButton.addActionListener(e -> openBookCopiesManagementDialogForSelected());
    actionRow.add(viewCopiesManageButton);

    controlsPanel.add(actionRow);
    mainContentPanel.add(controlsPanel, BorderLayout.NORTH);

    cardsPanel = new JPanel(new WrapLayout(WrapLayout.LEADING, 25, 25));
    cardsPanel.setOpaque(false);

    scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.getViewport().setBackground(com.librarysystem.Colors.BACKGROUND);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(true);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.getVerticalScrollBar().setUI(new BookCatalogScrollBarUI());

    mainContentPanel.add(scrollPane, BorderLayout.CENTER);
    add(mainContentPanel, BorderLayout.CENTER);
  }

  private void loadBookDataFromServer() {
    allBookCards.clear();
    if (selectedBookCard != null) {
      selectedBookCard.setSelected(false);
      selectedBookCard = null;
    }
    if (DataManager.bookIds == null) {
      System.err.println("BookCatalogPanel: DataManager.bookIds is null. Cannot load books.");
      return;
    }
    for (int i = 0; i < DataManager.bookIds.size(); i++) {
      ImageIcon coverIcon = (DataManager.bookCovers != null && i < DataManager.bookCovers.size())
          ? DataManager.bookCovers.get(i)
          : null;
      double price = (DataManager.bookPrices != null && i < DataManager.bookPrices.size())
          ? DataManager.bookPrices.get(i)
          : 0.0;
      String genres = (DataManager.bookGenres != null && i < DataManager.bookGenres.size())
          ? DataManager.bookGenres.get(i)
          : "";
      String title = (DataManager.bookTitles != null && i < DataManager.bookTitles.size())
          ? DataManager.bookTitles.get(i)
          : "N/A";
      String author = (DataManager.bookAuthors != null && i < DataManager.bookAuthors.size())
          ? DataManager.bookAuthors.get(i)
          : "N/A";
      String callNum = (DataManager.callNumbers != null && i < DataManager.callNumbers.size())
          ? DataManager.callNumbers.get(i)
          : "N/A";
      int bookAmount = (DataManager.bookAmounts != null && i < DataManager.bookAmounts.size())
          ? DataManager.bookAmounts.get(i)
          : 0;
      int available = (DataManager.availableAmount != null && i < DataManager.availableAmount.size())
          ? DataManager.availableAmount.get(i)
          : 0;

      BookCardPanel.BookData data = new BookCardPanel.BookData(
          DataManager.bookIds.get(i), title, author, callNum, genres, coverIcon,
          bookAmount, available, price);
      allBookCards.add(new BookCardPanel(data, this));
    }
  }

  private void updateDisplayedBooks() {
    cardsPanel.removeAll();
    String searchText = searchField.getText().trim().toLowerCase();
    String filterBy = (String) filterComboBox.getSelectedItem();
    List<BookCardPanel> cardsToShow = new ArrayList<>();

    if (searchText.isEmpty()) {
      cardsToShow.addAll(allBookCards);
    } else {
      try {
        Pattern pattern = Pattern.compile(Pattern.quote(searchText), Pattern.CASE_INSENSITIVE);
        for (BookCardPanel card : allBookCards) {
          int bookIndex = DataManager.findBook(card.getBookId());
          if (bookIndex == -1)
            continue;
          String valueToSearch = "";
          switch (filterBy) {
            case "Title":
              valueToSearch = DataManager.bookTitles.get(bookIndex);
              break;
            case "Author":
              valueToSearch = DataManager.bookAuthors.get(bookIndex);
              break;
            case "Call Number":
              valueToSearch = DataManager.callNumbers.get(bookIndex);
              break;
            case "Genre":
              valueToSearch = DataManager.bookGenres.get(bookIndex);
              break;
          }
          if (valueToSearch != null && pattern.matcher(valueToSearch.toLowerCase()).find()) {
            cardsToShow.add(card);
          }
        }
      } catch (PatternSyntaxException pse) {
        System.err.println("Bad regex pattern in BookCatalogPanel: " + pse.getMessage());
        JOptionPane.showMessageDialog(this, "Invalid characters in search query.", "Search Error",
            JOptionPane.ERROR_MESSAGE,
            ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 32, 32));
        cardsToShow.addAll(allBookCards);
      }
    }
    for (BookCardPanel card : cardsToShow)
      cardsPanel.add(card);
    cardsPanel.revalidate();
    cardsPanel.repaint();

    if (selectedBookCard == null || !cardsToShow.contains(selectedBookCard)) {
      if (selectedBookCard != null) {
        selectedBookCard.setSelected(false);
        selectedBookCard = null;
      }
      if (selectedBookCard == null) {
        SwingUtilities.invokeLater(() -> scrollPane.getViewport().setViewPosition(new Point(0, 0)));
      }
    }
    updateButtonStates();
  }

  public void setSelectedCard(BookCardPanel card) {
    if (selectedBookCard != null && selectedBookCard != card) {
      selectedBookCard.setSelected(false);
    }
    selectedBookCard = card;
    if (selectedBookCard != null) {
      selectedBookCard.setSelected(true);
      SwingUtilities.invokeLater(() -> {
        Rectangle bounds = selectedBookCard.getBounds();
        if (bounds == null)
          return;
        JViewport viewport = scrollPane.getViewport();
        Rectangle viewRect = viewport.getViewRect();
        int newY = bounds.y;
        if (bounds.height < viewRect.height) {
          newY = Math.max(0, bounds.y - (viewRect.height - bounds.height) / 2);
        }
        newY = Math.min(newY, Math.max(0, cardsPanel.getHeight() - viewRect.height));
        newY = Math.max(0, newY);
        viewport.setViewPosition(new Point(viewRect.x, newY));
      });
    }
    updateButtonStates();
  }

  private void updateButtonStates() {
    boolean cardSelected = selectedBookCard != null;
    viewCopiesManageButton.setEnabled(cardSelected);

    boolean isHeadLibrarian = false;
    if (DataManager.currentUser != -1 && DataManager.isHeadLibrarians != null
        && DataManager.currentUser < DataManager.isHeadLibrarians.size()) {
      isHeadLibrarian = DataManager.isHeadLibrarians.get(DataManager.currentUser);
    }

    addBookButton.setVisible(isHeadLibrarian);
    editBookTitleButton.setEnabled(cardSelected && isHeadLibrarian);
    editBookTitleButton.setVisible(isHeadLibrarian);
    removeBookTitleButton.setEnabled(cardSelected && isHeadLibrarian);
    removeBookTitleButton.setVisible(isHeadLibrarian);
  }

  private void searchBooks() {
    String selectedIdBeforeSearch = null;
    if (selectedBookCard != null) {
      selectedIdBeforeSearch = selectedBookCard.getBookId();
      selectedBookCard.setSelected(false);
      selectedBookCard = null;
    }
    updateDisplayedBooks();
    boolean reselected = false;
    if (selectedIdBeforeSearch != null) {
      for (Component comp : cardsPanel.getComponents()) {
        if (comp instanceof BookCardPanel) {
          BookCardPanel currentCard = (BookCardPanel) comp;
          if (currentCard.getBookId().equals(selectedIdBeforeSearch)) {
            setSelectedCard(currentCard);
            reselected = true;
            break;
          }
        }
      }
    }
    if (!reselected) {
      updateButtonStates();
    }
  }

  public void refreshBookCatalog() {
    String currentSearchText = searchField.getText();
    String selectedFilter = (String) filterComboBox.getSelectedItem();
    String previouslySelectedBookId = (selectedBookCard != null) ? selectedBookCard.getBookId() : null;

    loadBookDataFromServer();
    searchField.setText(currentSearchText);
    if (selectedFilter != null)
      filterComboBox.setSelectedItem(selectedFilter);
    updateDisplayedBooks();

    boolean reselected = false;
    if (previouslySelectedBookId != null) {
      for (Component comp : cardsPanel.getComponents()) {
        if (comp instanceof BookCardPanel) {
          BookCardPanel card = (BookCardPanel) comp;
          if (card.getBookId().equals(previouslySelectedBookId)) {
            setSelectedCard(card);
            reselected = true;
            break;
          }
        }
      }
    }
    if (!reselected) {
      if (selectedBookCard != null) {
        selectedBookCard.setSelected(false);
        selectedBookCard = null;
      }
      updateButtonStates();
    }
  }

  private void openAddBookDialog() {
    AddBookDialog addBookDialog = new AddBookDialog(app, this);
    addBookDialog.setVisible(true);
  }

  private void openEditBookDialog() {
    if (selectedBookCard != null) {
      String bookIdToEdit = selectedBookCard.getBookId();
      EditBookDialog editBookDialog = new EditBookDialog(app, this, bookIdToEdit);
      editBookDialog.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(this, "Please select a book to edit.", "No Book Selected",
          JOptionPane.WARNING_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 32, 32));
    }
  }

  private void performRemoveBookTitle() {
    if (selectedBookCard == null) {
      JOptionPane.showMessageDialog(this, "Please select a book to remove.", "No Book Selected",
          JOptionPane.WARNING_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 32, 32));
      return;
    }
    String bookIdToRemove = selectedBookCard.getBookId();
    int bookTitleIdx = DataManager.findBook(bookIdToRemove);
    if (bookTitleIdx == -1) {
      JOptionPane.showMessageDialog(this, "Selected book not found in data.", "Error",
          JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 32, 32));
      return;
    }
    String bookTitleDisplay = DataManager.bookTitles.get(bookTitleIdx);
    List<Integer> copyIndicesForThisBook = DataManager.findCopiesForBook(bookIdToRemove);
    for (int copyIdx : copyIndicesForThisBook) {
      if (copyIdx < DataManager.copyStatuses.size() && "Borrowed".equals(DataManager.copyStatuses.get(copyIdx))) {
        JOptionPane.showMessageDialog(this,
            "Cannot remove book title '" + bookTitleDisplay + "'.\nOne or more copies are currently borrowed.",
            "Removal Denied", JOptionPane.ERROR_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.ERROR_PATH, 32, 32));
        return;
      }
    }
    int confirmation = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to permanently remove the book title:\n'" + bookTitleDisplay + "' (ID: " + bookIdToRemove
            + ")\nand ALL its associated copies?\nThis action cannot be undone.",
        "Confirm Remove Book Title", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
        ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 32, 32));

    if (confirmation == JOptionPane.YES_OPTION) {
      List<String> copyIdsToRemove = new ArrayList<>();
      for (int copyIdxVal : copyIndicesForThisBook) {
        if (copyIdxVal < DataManager.copyIds.size()) {
          copyIdsToRemove.add(DataManager.copyIds.get(copyIdxVal));
        }
      }
      for (String copyId : copyIdsToRemove) {
        int currentCopyIdx = DataManager.findCopy(copyId);
        if (currentCopyIdx != -1) {
          DataManager.copyIds.remove(currentCopyIdx);
          DataManager.parentBookIds.remove(currentCopyIdx);
          DataManager.copyStatuses.remove(currentCopyIdx);
          DataManager.damageReasons.remove(currentCopyIdx);
          DataManager.timesBorrowed.remove(currentCopyIdx);
          DataManager.currentTransactionIds.remove(currentCopyIdx);
        }
      }
      int currentBookTitleIdx = DataManager.findBook(bookIdToRemove);
      if (currentBookTitleIdx != -1) {
        DataManager.bookIds.remove(currentBookTitleIdx);
        DataManager.bookTitles.remove(currentBookTitleIdx);
        DataManager.bookAuthors.remove(currentBookTitleIdx);
        DataManager.callNumbers.remove(currentBookTitleIdx);
        DataManager.bookGenres.remove(currentBookTitleIdx);
        DataManager.bookPrices.remove(currentBookTitleIdx);
        DataManager.bookAmounts.remove(currentBookTitleIdx);
        DataManager.availableAmount.remove(currentBookTitleIdx);
        if (currentBookTitleIdx < DataManager.bookCovers.size()) {
          DataManager.bookCovers.remove(currentBookTitleIdx);
        }
      }
      FileManager.saveBooks();
      FileManager.saveCopies();
      refreshBookCatalog();
      JOptionPane.showMessageDialog(this, "Book title '" + bookTitleDisplay + "' and all its copies have been removed.",
          "Book Title Removed", JOptionPane.INFORMATION_MESSAGE,
          ImageLoader.loadScaledImage(ImageLoader.SUCCESS_PATH, 32, 32));
    }
  }

  public void openBookCopiesManagementDialogForSelected() {
    if (selectedBookCard != null) {
      String bookTitleId = selectedBookCard.getBookId();
      BookCopiesManagementDialog copiesDialog = new BookCopiesManagementDialog(app, bookTitleId, this);
      copiesDialog.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(this, "Please select a book title to manage its copies.", "No Book Selected",
          JOptionPane.WARNING_MESSAGE, ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 32, 32));
    }
  }

  public void onPanelShown() {
    refreshBookCatalog();
    SwingUtilities.invokeLater(() -> {
      if (searchField != null)
        searchField.requestFocusInWindow();
    });
  }
}
