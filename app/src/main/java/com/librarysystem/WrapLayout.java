package com.librarysystem;

import java.awt.*;
import javax.swing.*;

public class WrapLayout extends FlowLayout {
  public WrapLayout() {
    super(FlowLayout.LEADING, 10, 10);
  }

  public WrapLayout(int align) {
    super(align, 10, 10);
  }

  public WrapLayout(int align, int hgap, int vgap) {
    super(align, hgap, vgap);
  }

  @Override
  public Dimension preferredLayoutSize(Container target) {
    return layoutSize(target, true);
  }

  @Override
  public Dimension minimumLayoutSize(Container target) {
    Dimension minimum = layoutSize(target, false);
    minimum.width -= (getHgap() + 1);
    return minimum;
  }

  private Dimension layoutSize(Container target, boolean preferred) {
    synchronized (target.getTreeLock()) {
      int targetWidth = target.getSize().width;

      if (targetWidth == 0 && target.getParent() != null) {
        if (target.getParent() instanceof JViewport) {
          targetWidth = target.getParent().getSize().width;
        } else if (target.getParent().getParent() instanceof JViewport) {
          targetWidth = target.getParent().getParent().getSize().width;
        } else {
          targetWidth = target.getParent().getSize().width;
        }
      }
      if (targetWidth == 0)
        targetWidth = Integer.MAX_VALUE;

      int hgap = getHgap();
      int vgap = getVgap();
      Insets insets = target.getInsets();
      int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
      int maxWidth = Math.max(0, targetWidth - horizontalInsetsAndGap);

      Dimension dim = new Dimension(0, 0);
      int rowWidth = 0;
      int rowHeight = 0;
      int nmembers = target.getComponentCount();

      for (int i = 0; i < nmembers; i++) {
        Component m = target.getComponent(i);
        if (m.isVisible()) {
          Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
          if (d == null)
            d = new Dimension(0, 0);

          if ((rowWidth + d.width > maxWidth && rowWidth > 0)
              || (rowWidth == 0 && d.width > maxWidth && i > 0 && nmembers > 1)) {
            dim.width = Math.max(dim.width, rowWidth);
            dim.height += rowHeight + vgap;
            rowWidth = 0;
            rowHeight = 0;
          }
          rowWidth += d.width + hgap;
          rowHeight = Math.max(rowHeight, d.height);
        }
      }
      dim.width = Math.max(dim.width, rowWidth);
      dim.height += rowHeight + vgap;
      dim.width += horizontalInsetsAndGap;

      dim.height += insets.top + insets.bottom + (nmembers > 0 ? vgap : 0);

      return dim;
    }
  }
}
