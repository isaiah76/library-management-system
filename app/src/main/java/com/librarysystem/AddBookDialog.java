package com.librarysystem;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AddBookDialog extends JDialog {
  private App app;
  private BookCatalogPanel bookCatalogPanel;

  private JTextField titleField, authorField, callNumberField, genreField, priceField, initialCopiesField;
  private JLabel coverPreviewLabel;
  private ImageIcon selectedCoverIcon;
  private JButton chooseCoverButton, saveButton, cancelButton;

  private final Color darkWood = new Color(59, 41, 27);
  private final Color mediumWood = new Color(101, 67, 33);
  private final Color lightWood = new Color(181, 136, 99);
  private final Color vintage = new Color(244, 226, 198);
  private final Color vintageText = new Color(61, 44, 29);

  public AddBookDialog(App app, BookCatalogPanel bookCatalogPanel) {
    super(app, "Add New Book Title", true);
    this.app = app;
    this.bookCatalogPanel = bookCatalogPanel;
    initComponents();
    pack();
    setMinimumSize(new Dimension(600, 520));
    setLocationRelativeTo(app);
  }

  private void initComponents() {
    Container contentPane = getContentPane();
    contentPane.setBackground(vintage);
    ((JComponent) contentPane).setBorder(
        new CompoundBorder(
            new LineBorder(darkWood, 4),
            new EmptyBorder(15, 20, 15, 20)));
    setLayout(new BorderLayout(15, 15));

    JPanel titlePanel = createTitlePanel();
    add(titlePanel, BorderLayout.NORTH);

    JPanel formPanel = createFormPanel();
    add(formPanel, BorderLayout.CENTER);

    JPanel buttonPanel = createButtonPanel();
    add(buttonPanel, BorderLayout.SOUTH);
  }

  private JPanel createTitlePanel() {
    JPanel titlePanel = new JPanel(new BorderLayout());
    titlePanel.setBackground(vintage);

    JLabel headerLabel = new JLabel("New Addition to Collection");
    headerLabel.setFont(new Font("Bookman Old Style", Font.BOLD, 22));
    headerLabel.setForeground(darkWood);
    headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
    headerLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

    titlePanel.add(headerLabel, BorderLayout.CENTER);

    JSeparator separator = new JSeparator();
    separator.setForeground(mediumWood);
    separator.setBackground(vintage);
    titlePanel.add(separator, BorderLayout.SOUTH);

    return titlePanel;
  }

  private JPanel createFormPanel() {
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBackground(vintage);

    JPanel detailsPanel = new JPanel(new GridBagLayout());
    detailsPanel.setBackground(vintage);
    detailsPanel.setBorder(new CompoundBorder(
        new TitledBorder(
            new LineBorder(mediumWood, 2),
            "Book Details",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Bookman Old Style", Font.BOLD, 14),
            darkWood),
        new EmptyBorder(10, 15, 10, 15)));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;

    int y = 0;

    addFormField(detailsPanel, gbc, y++, "Title:", titleField = createStyledTextField(25));
    addFormField(detailsPanel, gbc, y++, "Author:", authorField = createStyledTextField(25));
    addFormField(detailsPanel, gbc, y++, "Call Number:", callNumberField = createStyledTextField(15));
    addFormField(detailsPanel, gbc, y++, "Genres (comma-separated):", genreField = createStyledTextField(20));
    addFormField(detailsPanel, gbc, y++, "Price (for damage/loss):", priceField = createStyledTextField(10));
    addFormField(detailsPanel, gbc, y++, "Initial Copies:", initialCopiesField = createStyledTextField(5));

    formPanel.add(detailsPanel);
    formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

    JPanel coverPanel = createCoverPanel();
    formPanel.add(coverPanel);

    return formPanel;
  }

  private JTextField createStyledTextField(int columns) {
    JTextField field = new JTextField(columns);
    field.setFont(new Font("Georgia", Font.PLAIN, 14));
    field.setBackground(new Color(255, 250, 240));
    field.setForeground(vintageText);
    field.setBorder(new CompoundBorder(
        new LineBorder(mediumWood, 1),
        new EmptyBorder(5, 7, 5, 7)));
    return field;
  }

  private void addFormField(JPanel panel, GridBagConstraints gbc, int y, String labelText, JComponent field) {
    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Georgia", Font.BOLD, 14));
    label.setForeground(darkWood);

    gbc.gridx = 0;
    gbc.gridy = y;
    gbc.weightx = 0.3;
    panel.add(label, gbc);

    gbc.gridx = 1;
    gbc.weightx = 0.7;
    panel.add(field, gbc);
  }

  private JPanel createCoverPanel() {
    JPanel coverPanel = new JPanel(new GridBagLayout());
    coverPanel.setBackground(vintage);
    coverPanel.setBorder(new CompoundBorder(
        new TitledBorder(
            new LineBorder(mediumWood, 2),
            "Book Cover",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Bookman Old Style", Font.BOLD, 14),
            darkWood),
        new EmptyBorder(10, 15, 10, 15)));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);

    coverPreviewLabel = new JLabel("No Cover Selected", SwingConstants.CENTER);
    coverPreviewLabel.setFont(new Font("Georgia", Font.ITALIC, 14));
    coverPreviewLabel.setForeground(darkWood);
    coverPreviewLabel.setPreferredSize(new Dimension(150, 180));
    coverPreviewLabel.setMinimumSize(new Dimension(150, 180));
    coverPreviewLabel.setBackground(new Color(244, 238, 224));
    coverPreviewLabel.setOpaque(true);
    coverPreviewLabel.setBorder(new CompoundBorder(
        new LineBorder(darkWood, 1),
        new BevelBorder(BevelBorder.LOWERED)));

    chooseCoverButton = new JButton("Choose Cover Image");
    chooseCoverButton.setFont(new Font("Georgia", Font.PLAIN, 14));
    chooseCoverButton.setBackground(mediumWood);
    chooseCoverButton.setForeground(Color.WHITE);
    chooseCoverButton.setBorder(new CompoundBorder(
        new LineBorder(darkWood, 1),
        new EmptyBorder(8, 15, 8, 15)));
    chooseCoverButton.setFocusPainted(false);
    chooseCoverButton.addActionListener(e -> chooseCoverImage());

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.weighty = 0.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    coverPanel.add(chooseCoverButton, gbc);

    gbc.gridy = 1;
    gbc.weighty = 1.0;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.insets = new Insets(10, 8, 8, 8);
    coverPanel.add(coverPreviewLabel, gbc);

    return coverPanel;
  }

  private JPanel createButtonPanel() {
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
    buttonPanel.setBackground(vintage);
    buttonPanel.setBorder(new EmptyBorder(5, 0, 0, 0));

    cancelButton = createStyledButton("Cancel", false);
    cancelButton.addActionListener(e -> dispose());

    saveButton = createStyledButton("Save Book", true);
    saveButton.addActionListener(e -> saveBook());

    buttonPanel.add(cancelButton);
    buttonPanel.add(saveButton);

    return buttonPanel;
  }

  private JButton createStyledButton(String text, boolean isPrimary) {
    JButton button = new JButton(text);
    button.setFont(new Font("Georgia", Font.BOLD, 14));

    if (isPrimary) {
      button.setBackground(mediumWood);
      button.setForeground(Color.WHITE);
    } else {
      button.setBackground(lightWood);
      button.setForeground(darkWood);
    }

    button.setBorder(new CompoundBorder(
        new LineBorder(darkWood, 1),
        new EmptyBorder(10, 20, 10, 20)));
    button.setFocusPainted(false);

    return button;
  }

  private void chooseCoverImage() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Select Book Cover Image");
    fileChooser.setAcceptAllFileFilterUsed(false);
    FileNameExtensionFilter filter = new FileNameExtensionFilter("Image files (PNG, JPG, GIF)", "png", "jpg", "jpeg",
        "gif");
    fileChooser.addChoosableFileFilter(filter);

    if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();
      try {
        selectedCoverIcon = new ImageIcon(selectedFile.getAbsolutePath());
        if (selectedCoverIcon.getIconWidth() <= 0 || selectedCoverIcon.getIconHeight() <= 0) {
          throw new Exception("Invalid image dimensions.");
        }

        Image image = selectedCoverIcon.getImage().getScaledInstance(140, 170, Image.SCALE_SMOOTH);
        coverPreviewLabel.setIcon(new ImageIcon(image));
        coverPreviewLabel.setText(null);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Error loading image: " + ex.getMessage(),
            "Image Error",
            JOptionPane.ERROR_MESSAGE);
        selectedCoverIcon = null;
        coverPreviewLabel.setIcon(null);
        coverPreviewLabel.setText("No Cover Selected");
      }
    }
  }

  private void saveBook() {
    String title = titleField.getText().trim();
    String author = authorField.getText().trim();
    String callNumber = callNumberField.getText().trim();
    String genresInput = genreField.getText().trim();

    if (title.isEmpty() || author.isEmpty() || callNumber.isEmpty()) {
      showErrorDialog("Title, Author, and Call Number are required.");
      return;
    }

    if (DataManager.findBookByCallNumber(callNumber) != -1) {
      showErrorDialog("Call Number already exists. Please use a unique Call Number.");
      return;
    }

    if (genresInput.isEmpty()) {
      showErrorDialog("At least one genre is required.");
      return;
    }

    double price;
    try {
      price = Double.parseDouble(priceField.getText().trim());
      if (price < 0)
        throw new NumberFormatException("Price cannot be negative.");
    } catch (NumberFormatException e) {
      showErrorDialog("Invalid price: " + e.getMessage());
      return;
    }

    int initialCopies;
    try {
      initialCopies = Integer.parseInt(initialCopiesField.getText().trim());
      if (initialCopies < 0)
        throw new NumberFormatException("Initial copies cannot be negative.");
    } catch (NumberFormatException e) {
      showErrorDialog("Invalid initial copies: " + e.getMessage());
      return;
    }

    String bookId = DataManager.generateId("B", DataManager.bookIds);
    DataManager.bookIds.add(bookId);
    DataManager.bookTitles.add(title);
    DataManager.bookAuthors.add(author);
    DataManager.callNumbers.add(callNumber);
    DataManager.bookGenres.add(genresInput);
    DataManager.bookPrices.add(price);
    DataManager.bookAmounts.add(initialCopies);
    DataManager.availableAmount.add(initialCopies);
    DataManager.bookCovers.add(selectedCoverIcon);

    for (int i = 0; i < initialCopies; i++) {
      String copyId = DataManager.generateId("C", DataManager.copyIds);
      DataManager.copyIds.add(copyId);
      DataManager.parentBookIds.add(bookId);
      DataManager.copyStatuses.add("Available");
      DataManager.damageReasons.add("N/A");
      DataManager.timesBorrowed.add(0);
      DataManager.currentTransactionIds.add("-1");
    }

    FileManager.saveBooks();
    FileManager.saveCopies();

    JOptionPane.showMessageDialog(this,
        "Book title and " + initialCopies + " copie(s) added successfully with Book ID: " + bookId,
        "Success",
        JOptionPane.INFORMATION_MESSAGE);

    if (bookCatalogPanel != null) {
      bookCatalogPanel.refreshBookCatalog();
    }
    dispose();
  }

  private void showErrorDialog(String message) {
    JOptionPane.showMessageDialog(this,
        message,
        "Validation Error",
        JOptionPane.ERROR_MESSAGE);
  }
}
