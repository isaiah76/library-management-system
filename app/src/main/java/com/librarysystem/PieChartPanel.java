package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.List;
import java.util.ArrayList;

public class PieChartPanel extends JPanel {
  private List<ChartData> data;
  private Color[] chartColors = ReportsPanel.CHART_COLORS;
  private int legendRectSize = 12;
  private int legendGap = 8;
  private int textGap = 5;

  public PieChartPanel(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();
    setBackground(Colors.BACKGROUND);
    setOpaque(true);
  }

  public void setData(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();

    repaint();
  }

  public void setChartColors(Color[] colors) {
    if (colors != null && colors.length > 0) {
      this.chartColors = colors;
    }
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (data == null || data.isEmpty()) {
      g.setColor(Colors.TEXT_SECONDARY);
      g.setFont(new Font("Segoe UI", Font.ITALIC, 12));
      String msg = "No data";
      FontMetrics fm = g.getFontMetrics();
      g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
      return;
    }

    Graphics2D g2d = (Graphics2D) g.create();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

    double totalValue = 0;
    for (ChartData item : data) {
      totalValue += item.getValue();
    }
    if (totalValue == 0) {
      g.setColor(Colors.TEXT_SECONDARY);
      g.setFont(new Font("Segoe UI", Font.ITALIC, 12));
      String msg = "Data values are zero.";
      FontMetrics fm = g.getFontMetrics();
      g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
      g2d.dispose();
      return;
    }

    int width = getWidth();
    int height = getHeight();
    int legendAreaWidth = 0;

    Font legendFont = new Font("Segoe UI", Font.PLAIN, 11);
    g2d.setFont(legendFont);
    FontMetrics legendFm = g2d.getFontMetrics();
    int maxLegendTextWidth = 0;
    for (ChartData item : data) {
      String legendText = String.format("%s (%.0f)", item.getLabel(), item.getValue());
      if (legendFm.stringWidth(legendText) > maxLegendTextWidth) {
        maxLegendTextWidth = legendFm.stringWidth(legendText);
      }
    }
    legendAreaWidth = legendRectSize + textGap + maxLegendTextWidth + 20;
    int legendTotalHeight = data.size() * (legendFm.getHeight() + legendGap / 2) - legendGap / 2;

    int pieDiameter = Math.min(width - 20, height - legendTotalHeight - 30);
    int pieX = (width - pieDiameter) / 2;
    int pieY = 10;

    double currentAngle = 90.0;
    int colorIndex = 0;

    for (ChartData item : data) {
      double angle = (item.getValue() / totalValue) * 360.0;
      Color sliceColor = (item.getColor() != null) ? item.getColor() : chartColors[colorIndex % chartColors.length];
      g2d.setColor(sliceColor);
      g2d.fill(new Arc2D.Double(pieX, pieY, pieDiameter, pieDiameter, currentAngle, -angle, Arc2D.PIE));

      currentAngle -= angle;
      colorIndex++;
    }

    int legendX = (width - legendAreaWidth) / 2 + 10;
    if (legendX < 10)
      legendX = 10;
    int currentLegendY = pieY + pieDiameter + 15;
    colorIndex = 0;

    for (ChartData item : data) {
      Color legendColor = (item.getColor() != null) ? item.getColor() : chartColors[colorIndex % chartColors.length];
      g2d.setColor(legendColor);
      g2d.fillRect(legendX, currentLegendY, legendRectSize, legendRectSize);

      g2d.setColor(Colors.TEXT_PRIMARY);
      String legendText = String.format("%s (%,.0f)", item.getLabel(), item.getValue());
      g2d.drawString(legendText, legendX + legendRectSize + textGap, currentLegendY + legendFm.getAscent() - 2);

      currentLegendY += legendFm.getHeight() + legendGap / 2;
      colorIndex++;
    }
    g2d.dispose();
  }
}
