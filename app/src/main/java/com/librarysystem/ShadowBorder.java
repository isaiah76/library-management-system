package com.librarysystem;

import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ShadowBorder extends AbstractBorder {
  private static final int SHADOW_SIZE = 5;
  private static final Color SHADOW_COLOR_START = new Color(0, 0, 0, 50);
  private static final Color SHADOW_COLOR_END = new Color(0, 0, 0, 0);
  private int cornerRadius;

  public ShadowBorder() {
    this(ReportsPanel.CARD_RADIUS);
  }

  public ShadowBorder(int cornerRadius) {
    this.cornerRadius = cornerRadius;
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics2D g2d = (Graphics2D) g.create();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    RoundRectangle2D componentShape = new RoundRectangle2D.Double(x, y, width - SHADOW_SIZE - 1,
        height - SHADOW_SIZE - 1, cornerRadius, cornerRadius);

    for (int i = 0; i < SHADOW_SIZE; i++) {
      float alpha = (float) (SHADOW_COLOR_START.getAlpha() / 255.0) * (1.0f - (float) i / SHADOW_SIZE);
      g2d.setColor(new Color(SHADOW_COLOR_START.getRed(), SHADOW_COLOR_START.getGreen(), SHADOW_COLOR_START.getBlue(),
          (int) (alpha * 255)));

      g2d.draw(new RoundRectangle2D.Double(x + i, y + i,
          width - SHADOW_SIZE - 1 - i * 2 + i,
          height - SHADOW_SIZE - 1 - i * 2 + i,
          cornerRadius, cornerRadius));
    }
    g2d.dispose();
  }

  @Override
  public Insets getBorderInsets(Component c) {
    return new Insets(1, 1, SHADOW_SIZE + 1, SHADOW_SIZE + 1);
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    insets.left = insets.top = 1;
    insets.right = insets.bottom = SHADOW_SIZE + 1;
    return insets;
  }

  @Override
  public boolean isBorderOpaque() {
    return false;
  }
}
