
package com.librarysystem;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class EditBookDialog extends JDialog {

  private App app;
  private BookCatalogPanel parentCatalogPanel;
  private String bookIdToEdit;
  private int bookIndex;

  private RoundedTextField titleField, authorField, callNumField, genresField, priceField;
  private JLabel coverPreviewLabel;
  private RoundedButton changeCoverButton, saveButton, cancelButton;

  private ImageIcon currentBookCover;
  private final int COVER_PREVIEW_WIDTH = 150;
  private final int COVER_PREVIEW_HEIGHT = 220;

  public EditBookDialog(App app, BookCatalogPanel parent, String bookIdToEdit) {
    super(app, "Edit Book Title Details", true);
    this.app = app;
    this.parentCatalogPanel = parent;
    this.bookIdToEdit = bookIdToEdit;
    this.bookIndex = DataManager.findBook(bookIdToEdit);

    if (this.bookIndex == -1) {
      JOptionPane.showMessageDialog(app, "Error: Could not find book data to edit.", "Error",
          JOptionPane.ERROR_MESSAGE);
      SwingUtilities.invokeLater(this::dispose);
      return;
    }

    initComponents();
    loadBookData();
    pack();
    setMinimumSize(new Dimension(650, 780));
    setLocationRelativeTo(app);
  }

  private void initComponents() {
    getContentPane().setBackground(Colors.BACKGROUND);
    setLayout(new BorderLayout(10, 10));
    ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

    JPanel mainPanel = new JPanel(new GridBagLayout());
    mainPanel.setBackground(Colors.BACKGROUND);
    mainPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 1),
        " Book Information (ID: " + bookIdToEdit + ") ",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,

        new Font(com.librarysystem.Fonts.SERIF_FAMILY, Font.BOLD, com.librarysystem.Fonts.SIZE_SUBHEADER),
        Colors.TEXT_PRIMARY));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    gbc.gridheight = 6;
    gbc.fill = GridBagConstraints.NONE;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    JPanel coverPanel = new JPanel(new BorderLayout(5, 5));
    coverPanel.setOpaque(false);
    coverPreviewLabel = new JLabel("No Cover", SwingConstants.CENTER);
    coverPreviewLabel.setPreferredSize(new Dimension(COVER_PREVIEW_WIDTH, COVER_PREVIEW_HEIGHT));
    coverPreviewLabel.setBorder(BorderFactory.createLineBorder(Colors.MEDIUM_WOOD, 2));
    coverPreviewLabel.setOpaque(true);
    coverPreviewLabel.setBackground(Colors.PARCHMENT);

    coverPreviewLabel.setFont(com.librarysystem.Fonts.BODY_ITALIC);
    coverPanel.add(coverPreviewLabel, BorderLayout.CENTER);

    changeCoverButton = new RoundedButton("Change Cover");

    changeCoverButton.setFont(com.librarysystem.Fonts.BODY_BOLD);
    changeCoverButton.addActionListener(this::performChangeCover);
    coverPanel.add(changeCoverButton, BorderLayout.SOUTH);
    mainPanel.add(coverPanel, gbc);

    gbc.gridx = 1;
    gbc.gridheight = 1;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    gbc.gridy = 0;
    mainPanel.add(createLabel("Title:"), gbc);
    gbc.gridy = 1;
    titleField = new RoundedTextField(30);
    titleField.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    mainPanel.add(titleField, gbc);

    gbc.gridy = 2;
    mainPanel.add(createLabel("Author:"), gbc);
    gbc.gridy = 3;
    authorField = new RoundedTextField(30);
    authorField.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    mainPanel.add(authorField, gbc);

    gbc.gridy = 4;
    mainPanel.add(createLabel("Call Number:"), gbc);
    gbc.gridy = 5;
    callNumField = new RoundedTextField(30);
    callNumField.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    mainPanel.add(callNumField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 6;
    gbc.gridwidth = 2;
    gbc.anchor = GridBagConstraints.WEST;

    mainPanel.add(createLabel("Genres (comma-separated):"), gbc);
    gbc.gridy = 7;
    genresField = new RoundedTextField(40);
    genresField.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    mainPanel.add(genresField, gbc);

    gbc.gridy = 8;
    mainPanel.add(createLabel("Price: \u20B1"), gbc);
    gbc.gridy = 9;
    priceField = new RoundedTextField(15);
    priceField.setFont(com.librarysystem.Fonts.BODY_REGULAR);
    mainPanel.add(priceField, gbc);

    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    buttonsPanel.setBackground(Colors.BACKGROUND);

    saveButton = new RoundedButton("Save Changes");
    saveButton.setBackground(Colors.SUCCESS);
    saveButton.setForeground(Colors.WHITE);
    saveButton.setFont(com.librarysystem.Fonts.BODY_BOLD);
    saveButton.addActionListener(this::performSaveChanges);

    cancelButton = new RoundedButton("Cancel");
    cancelButton.setBackground(Colors.ERROR);
    cancelButton.setForeground(Colors.WHITE);
    cancelButton.setFont(com.librarysystem.Fonts.BODY_BOLD);
    cancelButton.addActionListener(e -> dispose());

    buttonsPanel.add(cancelButton);
    buttonsPanel.add(saveButton);

    add(mainPanel, BorderLayout.CENTER);
    add(buttonsPanel, BorderLayout.SOUTH);
  }

  private JLabel createLabel(String text) {
    JLabel label = new JLabel(text);

    label.setFont(com.librarysystem.Fonts.SUBTITLE);
    label.setForeground(Colors.TEXT_SECONDARY);
    return label;
  }

  private void loadBookData() {
    titleField.setText(DataManager.bookTitles.get(bookIndex));
    authorField.setText(DataManager.bookAuthors.get(bookIndex));
    callNumField.setText(DataManager.callNumbers.get(bookIndex));
    genresField.setText(DataManager.bookGenres.get(bookIndex));
    priceField.setText(String.format("%.2f", DataManager.bookPrices.get(bookIndex)));

    if (bookIndex < DataManager.bookCovers.size()) {
      currentBookCover = DataManager.bookCovers.get(bookIndex);
    } else {
      currentBookCover = null;
      System.err.println("Warning: bookIndex " + bookIndex + " is out of bounds for bookCovers list of size "
          + DataManager.bookCovers.size() + ". No cover loaded.");
    }
    displayCoverPreview(currentBookCover);
  }

  private void displayCoverPreview(ImageIcon icon) {
    if (icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
      Image scaledImage = icon.getImage().getScaledInstance(COVER_PREVIEW_WIDTH, COVER_PREVIEW_HEIGHT,
          Image.SCALE_SMOOTH);
      coverPreviewLabel.setIcon(new ImageIcon(scaledImage));
      coverPreviewLabel.setText(null);
    } else {
      coverPreviewLabel.setIcon(null);
      coverPreviewLabel.setText("No Cover");

      coverPreviewLabel.setFont(com.librarysystem.Fonts.BODY_ITALIC);
    }
  }

  private void performChangeCover(ActionEvent e) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Select Book Cover Image");
    fileChooser.setAcceptAllFileFilterUsed(false);
    FileNameExtensionFilter filter = new FileNameExtensionFilter("Image Files (JPG, PNG, GIF)", "jpg", "jpeg", "png",
        "gif");
    fileChooser.addChoosableFileFilter(filter);

    int returnValue = fileChooser.showOpenDialog(this);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();
      try {
        BufferedImage originalImage = ImageIO.read(selectedFile);
        if (originalImage != null) {
          currentBookCover = new ImageIcon(originalImage);
          displayCoverPreview(currentBookCover);
        } else {
          JOptionPane.showMessageDialog(this,
              "Could not read the selected image file. The file might be corrupted or not a supported image type.",
              "Image Error", JOptionPane.ERROR_MESSAGE);
        }
      } catch (IOException ex) {
        JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage(), "File Error",
            JOptionPane.ERROR_MESSAGE);
        System.err.println("Error loading image for book cover: " + ex.getMessage());
      }
    }
  }

  private boolean validateInputs() {
    String title = titleField.getText().trim();
    String author = authorField.getText().trim();
    String callNum = callNumField.getText().trim();
    String priceStr = priceField.getText().trim();

    if (title.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
      titleField.requestFocusInWindow();
      return false;
    }
    if (author.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Author cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
      authorField.requestFocusInWindow();
      return false;
    }
    if (callNum.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Call Number cannot be empty.", "Validation Error",
          JOptionPane.ERROR_MESSAGE);
      callNumField.requestFocusInWindow();
      return false;
    }
    if (priceStr.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Price cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
      priceField.requestFocusInWindow();
      return false;
    }

    try {
      double price = Double.parseDouble(priceStr);
      if (price < 0) {
        JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        priceField.requestFocusInWindow();
        return false;
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Invalid price format. Please enter a valid number (e.g., 123.45).",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      priceField.requestFocusInWindow();
      return false;
    }
    return true;
  }

  private void performSaveChanges(ActionEvent e) {
    if (!validateInputs()) {
      return;
    }

    DataManager.bookTitles.set(bookIndex, titleField.getText().trim());
    DataManager.bookAuthors.set(bookIndex, authorField.getText().trim());
    DataManager.callNumbers.set(bookIndex, callNumField.getText().trim());
    DataManager.bookGenres.set(bookIndex, genresField.getText().trim());
    DataManager.bookPrices.set(bookIndex, Double.parseDouble(priceField.getText().trim()));

    while (DataManager.bookCovers.size() <= bookIndex) {
      DataManager.bookCovers.add(null);
    }
    DataManager.bookCovers.set(bookIndex, currentBookCover);

    FileManager.saveBooks();

    JOptionPane.showMessageDialog(this, "Book details updated successfully!", "Success",
        JOptionPane.INFORMATION_MESSAGE);
    if (parentCatalogPanel != null) {
      parentCatalogPanel.refreshBookCatalog();
    }
    dispose();
  }

}
