package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class HorizontalBarChartPanel extends JPanel {
  private List<ChartData> data;
  private int barHeight = 22;
  private int barGap = 8;
  private int labelWidth = 180;
  private int valueLabelWidth = 50;
  private Color[] chartColors = ReportsPanel.CHART_COLORS;

  public HorizontalBarChartPanel(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();

    setBackground(Colors.BACKGROUND);
    setOpaque(true);
  }

  public void setData(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();
    int preferredHeight = data.isEmpty() ? 100 : data.size() * (barHeight + barGap) + barGap * 2 + 20;

    setPreferredSize(new Dimension(getPreferredSize().width, preferredHeight));
    revalidate();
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
      String msg = "No data to display.";
      FontMetrics fm = g.getFontMetrics();
      g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
      return;
    }

    Graphics2D g2d = (Graphics2D) g;
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    double maxValue = 0;
    for (ChartData item : data) {
      if (item.getValue() > maxValue) {
        maxValue = item.getValue();
      }
    }
    if (maxValue == 0)
      maxValue = 1;

    int chartAreaWidth = getWidth() - labelWidth - valueLabelWidth - 30;
    int currentY = barGap + 15;

    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    FontMetrics fm = g2d.getFontMetrics();
    int colorIndex = 0;

    for (ChartData item : data) {
      g2d.setColor(Colors.TEXT_PRIMARY);
      String labelText = item.getLabel();

      if (fm.stringWidth(labelText) > labelWidth - 10) {
        while (fm.stringWidth(labelText + "...") > labelWidth - 10 && labelText.length() > 0) {
          labelText = labelText.substring(0, labelText.length() - 1);
        }
        labelText += "...";
      }
      g2d.drawString(labelText, 10, currentY + barHeight / 2 + fm.getAscent() / 2 - 2);

      int barLength = (int) ((item.getValue() / maxValue) * chartAreaWidth);

      Color barFillColor = (item.getColor() != null) ? item.getColor() : chartColors[colorIndex % chartColors.length];
      g2d.setColor(barFillColor);
      g2d.fillRoundRect(labelWidth, currentY, barLength, barHeight, 8, 8);

      g2d.setColor(Colors.TEXT_SECONDARY);
      String valueStr = String.format("%.0f", item.getValue());
      g2d.drawString(valueStr, labelWidth + barLength + 8, currentY + barHeight / 2 + fm.getAscent() / 2 - 2);

      currentY += barHeight + barGap;
      colorIndex++;
    }
  }
}
