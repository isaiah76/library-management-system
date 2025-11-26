
package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class RoundedButton extends JButton {
  private static final int CORNER_RADIUS = 20;
  private boolean isHovered = false;

  public RoundedButton(String text) {
    super(text);
    setOpaque(false);
    setFocusPainted(false);
    setBorderPainted(false);
    setContentAreaFilled(false);

    setFont(com.librarysystem.Fonts.BODY_BOLD);
    setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    setCursor(new Cursor(Cursor.HAND_CURSOR));

    addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        if (isEnabled()) {
          isHovered = true;
          repaint();
        }
      }

      @Override
      public void mouseExited(MouseEvent e) {
        isHovered = false;
        repaint();
      }
    });
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    ButtonModel model = getModel();
    Color bgColor;
    Color currentTextColor;

    if (!model.isEnabled()) {
      bgColor = com.librarysystem.Colors.TABLE_ROW_ALT;
      currentTextColor = com.librarysystem.Colors.TEXT_SECONDARY;
    } else {
      currentTextColor = com.librarysystem.Colors.PARCHMENT;
      if (model.isPressed()) {
        bgColor = com.librarysystem.Colors.DARK_WOOD;
      } else if (isHovered) {
        bgColor = com.librarysystem.Colors.LEATHER_DARK;
      } else {
        bgColor = com.librarysystem.Colors.MEDIUM_WOOD;
      }
    }
    g2.setColor(bgColor);
    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS));
    g2.dispose();

    Color originalForeground = getForeground();
    setForeground(currentTextColor);
    super.paintComponent(g);
    setForeground(originalForeground);
  }
}
