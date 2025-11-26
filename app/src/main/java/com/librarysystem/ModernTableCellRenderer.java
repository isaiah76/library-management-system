package com.librarysystem;

import javax.swing.*;
import java.awt.*;

public class ModernTableCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
  private Color color1;
  private Color color2;
  private Insets cellPadding = new Insets(0, 8, 0, 8);

  public ModernTableCellRenderer(Color color1, Color color2) {
    this.color1 = color1;
    this.color2 = color2;
    setOpaque(true);
  }

  @Override
  public Component getTableCellRendererComponent(JTable table, Object value,
      boolean isSelected, boolean hasFocus,
      int row, int column) {
    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

    if (!isSelected) {
      setBackground(row % 2 == 0 ? color1 : color2);
      setForeground(Colors.TEXT_PRIMARY);
    } else {
      setBackground(table.getSelectionBackground());
      setForeground(table.getSelectionForeground());
    }
    setBorder(
        BorderFactory.createEmptyBorder(cellPadding.top, cellPadding.left, cellPadding.bottom, cellPadding.right));
    return this;
  }
}
