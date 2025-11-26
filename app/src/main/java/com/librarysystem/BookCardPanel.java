package com.librarysystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

public class BookCardPanel extends JPanel {
  private static final int CARD_CORNER_RADIUS = 20;
  private static final int BOOK_COVER_CORNER_RADIUS = 12;
  private static final Color CARD_SHADOW = new Color(0, 0, 0, 30);
  private final String CURRENCY_FALLBACK_FONT = "Arial";

  private JLabel coverLabel;
  private JLabel titleLabel;
  private JLabel authorLabel;
  private JLabel availabilityLabel;
  private JLabel priceLabel;
  private JPanel coverContainer;
  private JPanel detailsPanel;
  private JPanel metadataPanel;
  private String bookId;
  private boolean isCurrentlySelected = false;
  private boolean isHovered = false;
  private BookCatalogPanel parentCatalog;

  public BookCardPanel(BookData data, BookCatalogPanel catalog) {
    this.bookId = data.bookId;
    this.parentCatalog = catalog;

    setOpaque(false);
    setLayout(new BorderLayout(0, 0));
    setPreferredSize(new Dimension(250, 420));
    setBorder(new EmptyBorder(15, 15, 15, 15));

    setupCoverPanel(data);
    setupDetailsPanel(data);
    setupMouseListeners();
  }

  private String formatCurrencyHTMLFragment(double amount) {
    String formattedAmount = String.format("%.2f", amount);
    return "<font face='" + CURRENCY_FALLBACK_FONT + "'>\u20B1</font>" + formattedAmount;
  }

  private void setupCoverPanel(BookData data) {
    coverContainer = new JPanel() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.LIGHT_WOOD);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), BOOK_COVER_CORNER_RADIUS, BOOK_COVER_CORNER_RADIUS);
        g2d.dispose();
      }
    };
    coverContainer.setLayout(new BorderLayout());
    coverContainer.setOpaque(false);
    coverContainer.setBorder(new EmptyBorder(12, 12, 12, 12));
    coverContainer.setPreferredSize(new Dimension(220, 220));

    coverLabel = new JLabel();
    coverLabel.setHorizontalAlignment(SwingConstants.CENTER);
    updateCover(data.cover);
    coverContainer.add(coverLabel, BorderLayout.CENTER);
    add(coverContainer, BorderLayout.NORTH);
  }

  private void setupDetailsPanel(BookData data) {
    detailsPanel = new JPanel();
    detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
    detailsPanel.setOpaque(false);
    detailsPanel.setBorder(new EmptyBorder(12, 8, 8, 8));

    titleLabel = new JLabel(data.title);
    titleLabel.setFont(Fonts.SUBHEADER);
    titleLabel.setForeground(Colors.TEXT_PRIMARY);
    titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    detailsPanel.add(titleLabel);
    detailsPanel.add(Box.createRigidArea(new Dimension(0, 6)));

    authorLabel = new JLabel("Author: " + data.author);
    authorLabel.setFont(new Font(Fonts.SERIF_FAMILY, Font.ITALIC, Fonts.SIZE_SUBTITLE));
    authorLabel.setForeground(Colors.LEATHER_MEDIUM);
    authorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    detailsPanel.add(authorLabel);
    detailsPanel.add(Box.createRigidArea(new Dimension(0, 4)));

    JSeparator separator = new JSeparator();
    separator.setMaximumSize(new Dimension(160, 1));
    separator.setForeground(Colors.LIGHT_WOOD);
    separator.setAlignmentX(Component.CENTER_ALIGNMENT);
    detailsPanel.add(separator);
    detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));

    setupMetadataPanel(data);
    detailsPanel.add(metadataPanel);

    add(detailsPanel, BorderLayout.CENTER);
  }

  private void setupMetadataPanel(BookData data) {
    metadataPanel = new JPanel();
    metadataPanel.setLayout(new BoxLayout(metadataPanel, BoxLayout.Y_AXIS));
    metadataPanel.setOpaque(false);
    metadataPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    metadataPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

    JPanel callNumPanel = createInfoPanel("Call #: ", data.callNumber);
    callNumPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    metadataPanel.add(callNumPanel);
    metadataPanel.add(Box.createRigidArea(new Dimension(0, 4)));

    JPanel availabilityPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
    availabilityPanel.setOpaque(false);
    availabilityPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

    availabilityLabel = new JLabel();
    availabilityLabel.setFont(Fonts.SMALL_BOLD);
    updateAvailabilityStatus(data.availableCopies, data.totalCopies);
    availabilityPanel.add(availabilityLabel);
    metadataPanel.add(availabilityPanel);
    metadataPanel.add(Box.createRigidArea(new Dimension(0, 4)));

    JPanel priceDisplayPanel = new JPanel() {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Colors.GOLD);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2d.dispose();
        super.paintComponent(g);
      }
    };
    priceDisplayPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    priceDisplayPanel.setOpaque(false);
    priceDisplayPanel.setMaximumSize(new Dimension(100, 25));
    priceDisplayPanel.setBorder(new EmptyBorder(4, 10, 4, 10));

    priceLabel = new JLabel("<html>" + formatCurrencyHTMLFragment(data.price) + "</html>");
    priceLabel.setFont(Fonts.SMALL_BOLD);
    priceLabel.setForeground(Colors.TEXT_PRIMARY);
    priceDisplayPanel.add(priceLabel);

    JPanel pricePanelContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    pricePanelContainer.setOpaque(false);
    pricePanelContainer.add(priceDisplayPanel);
    pricePanelContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
    metadataPanel.add(pricePanelContainer);

    if (data.genres != null && !data.genres.isEmpty()) {
      metadataPanel.add(Box.createRigidArea(new Dimension(0, 4)));
      JPanel genresPanel = createInfoPanel("Genre: ", data.genres);
      genresPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
      metadataPanel.add(genresPanel);
    }
  }

  private JPanel createInfoPanel(String prefix, String value) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
    panel.setOpaque(false);

    JLabel prefixLabel = new JLabel(prefix);
    prefixLabel.setFont(Fonts.SMALL);
    prefixLabel.setForeground(Colors.TEXT_SECONDARY);

    JLabel valueLabel = new JLabel(value != null ? value : "N/A");
    valueLabel.setFont(Fonts.SMALL);
    valueLabel.setForeground(Colors.TEXT_PRIMARY);

    panel.add(prefixLabel);
    panel.add(valueLabel);
    return panel;
  }

  private void setupMouseListeners() {
    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        if (parentCatalog != null) {
          parentCatalog.setSelectedCard(BookCardPanel.this);
          if (e.getClickCount() == 2) {
            parentCatalog.openBookCopiesManagementDialogForSelected();
          }
        }
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        isHovered = true;
        repaint();
      }

      @Override
      public void mouseExited(MouseEvent e) {
        setCursor(Cursor.getDefaultCursor());
        isHovered = false;
        repaint();
      }
    });
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

    g2.setColor(CARD_SHADOW);
    g2.fillRoundRect(4, 4, getWidth() - 4 - 1, getHeight() - 4 - 1, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);

    Paint cardPaint;
    if (isCurrentlySelected) {
      cardPaint = new GradientPaint(0, 0, Colors.SELECTED, 0, getHeight(),
          new Color(Colors.SELECTED.getRed(), Colors.SELECTED.getGreen(), Colors.SELECTED.getBlue(), 220));
    } else if (isHovered) {
      cardPaint = new GradientPaint(0, 0, Colors.HOVER, 0, getHeight(),
          new Color(Colors.HOVER.getRed(), Colors.HOVER.getGreen(), Colors.HOVER.getBlue(), 220));
    } else {
      cardPaint = new GradientPaint(0, 0, Colors.PARCHMENT, 0, getHeight(),
          new Color(Colors.PARCHMENT.getRed(), Colors.PARCHMENT.getGreen(), Colors.PARCHMENT.getBlue(), 240));
    }
    g2.setPaint(cardPaint);
    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);

    if (isCurrentlySelected) {
      g2.setColor(Colors.GOLD);
      g2.setStroke(new BasicStroke(2.5f));
      g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);

      g2.setColor(new Color(Colors.GOLD.getRed(), Colors.GOLD.getGreen(), Colors.GOLD.getBlue(), 60));
      g2.setStroke(new BasicStroke(5f));
      g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, CARD_CORNER_RADIUS + 2, CARD_CORNER_RADIUS + 2);
    } else if (isHovered) {
      g2.setColor(Colors.LEATHER_MEDIUM);
      g2.setStroke(new BasicStroke(1.5f));
      g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);
    } else {
      g2.setColor(Colors.LIGHT_WOOD);
      g2.setStroke(new BasicStroke(1f));
      g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);
    }
    g2.dispose();
  }

  private void updateCover(ImageIcon coverIcon) {
    int targetWidth = 190;
    int targetHeight = 190;
    ImageIcon displayIcon;

    if (coverIcon != null && coverIcon.getIconWidth() > 0 && coverIcon.getIconHeight() > 0) {
      Image img = coverIcon.getImage();
      int originalWidth = coverIcon.getIconWidth();
      int originalHeight = coverIcon.getIconHeight();
      float aspectRatio = (float) originalWidth / originalHeight;

      int newWidth = targetWidth;
      int newHeight = (int) (newWidth / aspectRatio);

      if (newHeight > targetHeight) {
        newHeight = targetHeight;
        newWidth = (int) (newHeight * aspectRatio);
      }
      if (newWidth > targetWidth) {
        newWidth = targetWidth;
        newHeight = (int) (newWidth / aspectRatio);
      }

      BufferedImage roundedImage = createRoundedImage(img, newWidth, newHeight, BOOK_COVER_CORNER_RADIUS);
      displayIcon = new ImageIcon(roundedImage);
    } else {
      BufferedImage placeholder = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = placeholder.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      g.setClip(new RoundRectangle2D.Float(0, 0, targetWidth, targetHeight, BOOK_COVER_CORNER_RADIUS,
          BOOK_COVER_CORNER_RADIUS));
      GradientPaint gp = new GradientPaint(0, 0, Colors.LEATHER_MEDIUM, 0, targetHeight, Colors.LEATHER_DARK);
      g.setPaint(gp);
      g.fillRect(0, 0, targetWidth, targetHeight);

      g.setColor(new Color(0, 0, 0, 10));
      for (int i = 0; i < targetHeight; i += 3) {
        g.drawLine(0, i, targetWidth, i);
      }
      g.setColor(Colors.GOLD);
      g.setStroke(new BasicStroke(1.5f));
      g.drawRoundRect(10, 10, targetWidth - 20, targetHeight - 20, 10, 10);

      g.setColor(Colors.PARCHMENT);
      g.setFont(new Font(Fonts.SERIF_FAMILY, Font.ITALIC, Fonts.SIZE_BODY));
      FontMetrics fm = g.getFontMetrics();
      String text = "No Cover Available";
      g.drawString(text, (targetWidth - fm.stringWidth(text)) / 2,
          fm.getAscent() + (targetHeight - fm.getHeight()) / 2);
      g.dispose();
      displayIcon = new ImageIcon(placeholder);
    }
    coverLabel.setIcon(displayIcon);
    coverLabel.setPreferredSize(new Dimension(displayIcon.getIconWidth(), displayIcon.getIconHeight()));
  }

  private BufferedImage createRoundedImage(Image img, int width, int height, int cornerRadius) {
    BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = output.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

    g2.setClip(new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius));
    g2.drawImage(img, 0, 0, width, height, null);

    g2.setColor(Colors.LEATHER_DARK);
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);

    g2.dispose();
    return output;
  }

  private void updateAvailabilityStatus(int available, int total) {
    String copiesStr = ((available == 1 && total == 1) || (available == 1 && total > 1)) ? "Copy" : "Copies";
    String statusText = String.format("%d/%d %s Available", available, total, copiesStr);
    String dotColor = available > 0 ? "#4C7E5C" : "#A63E3E";

    String availabilityHtml = String.format(
        "<html><div style='text-align:center;'><span style='color:%s;font-size:1.2em;'>●</span> %s</div></html>",
        dotColor, statusText);
    availabilityLabel.setText(availabilityHtml);
    availabilityLabel.setForeground(available > 0 ? Colors.SUCCESS : Colors.ERROR);
  }

  public void setSelected(boolean selected) {
    this.isCurrentlySelected = selected;
    repaint();
  }

  public String getBookId() {
    return bookId;
  }

  static class BookData {
    String bookId, title, author, callNumber, genres;
    ImageIcon cover;
    int totalCopies, availableCopies;
    double price;

    public BookData(String bookId, String title, String author, String callNumber, String genres, ImageIcon cover,
        int totalCopies, int availableCopies, double price) {
      this.bookId = bookId;
      this.title = title;
      this.author = author;
      this.callNumber = callNumber;
      this.genres = genres;
      this.cover = cover;
      this.totalCopies = totalCopies;
      this.availableCopies = availableCopies;
      this.price = price;
    }
  }
}
