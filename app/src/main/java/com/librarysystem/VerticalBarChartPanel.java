package com.librarysystem;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class VerticalBarChartPanel extends JPanel {
  private List<ChartData> data;
  private Color[] chartColors = ReportsPanel.CHART_COLORS;
  private int barGap = 20;
  private int bottomLabelHeight = 40;
  private int leftValueLabelWidth = 40;
  private int topPadding = 30;
  private int rightPadding = 20;

  public VerticalBarChartPanel(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();
    setBackground(Colors.BACKGROUND);
    setOpaque(true);
  }

  public void setData(List<ChartData> data) {
    this.data = data != null ? data : new ArrayList<>();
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

    Graphics2D g2d = (Graphics2D) g.create();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

    double maxValue = 0;
    for (ChartData item : data) {
      if (item.getValue() > maxValue)
        maxValue = item.getValue();
    }
    if (maxValue == 0)
      maxValue = 1;

    int panelWidth = getWidth();
    int panelHeight = getHeight();
    int chartAreaHeight = panelHeight - bottomLabelHeight - topPadding;
    int chartAreaWidth = panelWidth - leftValueLabelWidth - rightPadding;

    int numBars = data.size();
    int barWidth = (chartAreaWidth - (numBars + 1) * barGap) / numBars;
    if (barWidth < 10)
      barWidth = 10;

    int totalBarsWidth = numBars * barWidth + (numBars - 1) * barGap;
    int currentX = leftValueLabelWidth + (chartAreaWidth - totalBarsWidth) / 2 + barGap / 2;
    if (numBars == 1)
      currentX = leftValueLabelWidth + (chartAreaWidth - barWidth) / 2;

    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    FontMetrics fmYAxis = g2d.getFontMetrics();
    int numYLabels = 5;
    for (int i = 0; i <= numYLabels; i++) {
      double val = maxValue * ((double) i / numYLabels);
      String yLabel = String.format("%,.0f", val);
      int yPos = panelHeight - bottomLabelHeight - (int) ((val / maxValue) * chartAreaHeight);

      g2d.setColor(Colors.TEXT_SECONDARY);
      g2d.drawString(yLabel, leftValueLabelWidth - fmYAxis.stringWidth(yLabel) - 5, yPos + fmYAxis.getAscent() / 2);

      g2d.setColor(new Color(220, 220, 220));
      if (i > 0) {
        g2d.drawLine(leftValueLabelWidth, yPos, panelWidth - rightPadding, yPos);
      }
    }
    g2d.setColor(Colors.TEXT_SECONDARY);
    g2d.drawLine(leftValueLabelWidth, topPadding, leftValueLabelWidth, panelHeight - bottomLabelHeight);
    g2d.drawLine(leftValueLabelWidth, panelHeight - bottomLabelHeight, panelWidth - rightPadding,
        panelHeight - bottomLabelHeight);

    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    FontMetrics fmXAxis = g2d.getFontMetrics();
    int colorIndex = 0;

    for (ChartData item : data) {
      int barActualHeight = (int) ((item.getValue() / maxValue) * chartAreaHeight);
      int yPos = panelHeight - bottomLabelHeight - barActualHeight;

      Color barFillColor = (item.getColor() != null) ? item.getColor() : chartColors[colorIndex % chartColors.length];
      g2d.setColor(barFillColor);
      g2d.fillRoundRect(currentX, yPos, barWidth, barActualHeight, 6, 6);

      g2d.setColor(Colors.TEXT_PRIMARY);
      String valueStr = String.format("%,.0f", item.getValue());
      g2d.drawString(valueStr, currentX + barWidth / 2 - fmXAxis.stringWidth(valueStr) / 2, yPos - 5);

      g2d.setColor(Colors.TEXT_SECONDARY);
      String label = item.getLabel();
      if (fmXAxis.stringWidth(label) > barWidth + barGap / 2) {
        while (fmXAxis.stringWidth(label + "...") > barWidth + barGap / 2 && label.length() > 0) {
          label = label.substring(0, label.length() - 1);
        }
        label += "...";
      }
      g2d.drawString(label, currentX + barWidth / 2 - fmXAxis.stringWidth(label) / 2,
          panelHeight - bottomLabelHeight + fmXAxis.getAscent() + 3);

      currentX += barWidth + barGap;
      colorIndex++;
    }
    g2d.dispose();
  }
}
