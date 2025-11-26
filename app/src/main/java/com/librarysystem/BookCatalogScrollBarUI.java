// File: com/librarysystem/BookCatalogScrollBarUI.java
package com.librarysystem;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class BookCatalogScrollBarUI extends BasicScrollBarUI {
  private static final int SCROLL_BAR_WIDTH = 8;
  private static final int THUMB_WIDTH = 8;

  @Override
  protected void configureScrollBarColors() {
    this.thumbColor = com.librarysystem.Colors.MEDIUM_WOOD;
    this.trackColor = new Color(com.librarysystem.Colors.LIGHT_WOOD.getRed(),
        com.librarysystem.Colors.LIGHT_WOOD.getGreen(),
        com.librarysystem.Colors.LIGHT_WOOD.getBlue(),
        100);
  }

  @Override
  protected JButton createDecreaseButton(int orientation) {
    return createZeroButton();
  }

  @Override
  protected JButton createIncreaseButton(int orientation) {
    return createZeroButton();
  }

  private JButton createZeroButton() {
    JButton button = new JButton();
    Dimension zeroDim = new Dimension(0, 0);
    button.setPreferredSize(zeroDim);
    button.setMinimumSize(zeroDim);
    button.setMaximumSize(zeroDim);
    return button;
  }

  @Override
  public Dimension getPreferredSize(JComponent c) {
    if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
      return new Dimension(SCROLL_BAR_WIDTH, super.getPreferredSize(c).height);
    } else {
      return new Dimension(super.getPreferredSize(c).width, SCROLL_BAR_WIDTH);
    }
  }

  @Override
  protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(trackColor);
    g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
    g2.dispose();
  }

  @Override
  protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
    if (thumbBounds.isEmpty() || !scrollbar.isEnabled())
      return;
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    Color currentThumbColor = isThumbRollover() ? com.librarysystem.Colors.DARK_WOOD : thumbColor;
    g2.setColor(currentThumbColor);

    int arc = THUMB_WIDTH;
    if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
      int thumbX = thumbBounds.x + (thumbBounds.width - THUMB_WIDTH) / 2;
      g2.fillRoundRect(thumbX, thumbBounds.y, THUMB_WIDTH, thumbBounds.height, arc, arc);
    } else {
      int thumbY = thumbBounds.y + (thumbBounds.height - THUMB_WIDTH) / 2;
      g2.fillRoundRect(thumbBounds.x, thumbY, thumbBounds.width, THUMB_WIDTH, arc, arc);
    }
    g2.dispose();
  }
}
