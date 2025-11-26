
package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedTextField extends JTextField {
  private static final int CORNER_RADIUS = 20;
  private String placeholder = "";

  public RoundedTextField(int columns) {
    super(columns);
    setOpaque(false);
    setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
    setBackground(com.librarysystem.Colors.PARCHMENT);

    setFont(com.librarysystem.Fonts.BODY_REGULAR);
    setForeground(com.librarysystem.Colors.TEXT_PRIMARY);
  }

  public void setPlaceholder(String placeholder) {
    this.placeholder = placeholder;
    repaint();
  }

  public String getPlaceholder() {
    return placeholder;
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(getBackground());
    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, CORNER_RADIUS, CORNER_RADIUS));
    super.paintComponent(g);
    if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !isFocusOwner()) {
      g2.setColor(com.librarysystem.Colors.TEXT_SECONDARY);
      g2.setFont(new Font(com.librarysystem.Fonts.SANS_FAMILY, Font.ITALIC, getFont().getSize()));
      FontMetrics fm = g2.getFontMetrics();
      Insets insets = getInsets();
      int placeholderX = insets.left;
      int placeholderY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
      g2.drawString(placeholder, placeholderX, placeholderY);
    }
    Color borderColor = isFocusOwner() ? com.librarysystem.Colors.GOLD : com.librarysystem.Colors.MEDIUM_WOOD;
    g2.setColor(borderColor);
    g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1f));
    g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, CORNER_RADIUS, CORNER_RADIUS));
    g2.dispose();
  }
}
