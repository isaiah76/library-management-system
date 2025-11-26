package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedPanel extends JPanel {
  private int arcRadius;
  private Color backgroundColor;

  public RoundedPanel(int arcRadius) {
    this(arcRadius, Color.WHITE);
  }

  public RoundedPanel(int arcRadius, Color backgroundColor) {
    super();
    this.arcRadius = arcRadius;
    this.backgroundColor = backgroundColor;
    setOpaque(false);
  }

  @Override
  public void setBackground(Color bg) {

    this.backgroundColor = bg;
    super.setBackground(bg);
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Graphics2D g2d = (Graphics2D) g.create();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    if (backgroundColor != null) {
      g2d.setColor(backgroundColor);
    } else {
      g2d.setColor(getBackground());
    }

    g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arcRadius, arcRadius));

    g2d.dispose();
  }

}
