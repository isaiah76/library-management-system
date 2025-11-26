package com.librarysystem;

import java.awt.Font;
import javax.swing.UIManager;

public class Fonts {

  public static final String SERIF_FAMILY = "Garamond";
  public static final String SANS_FAMILY = "Verdana";
  public static final String MONO_FAMILY = "Consolas";

  private static final String SERIF_FALLBACK = "Serif";
  private static final String SANS_FALLBACK = "SansSerif";
  private static final String MONO_FALLBACK = "Monospaced";

  public static final int SIZE_LARGE_HEADER = 24;
  public static final int SIZE_HEADER = 20;
  public static final int SIZE_SUBHEADER = 16;
  public static final int SIZE_TITLE = 14;
  public static final int SIZE_SUBTITLE = 13;
  public static final int SIZE_BODY = 12;
  public static final int SIZE_SMALL = 11;
  public static final int SIZE_CAPTION = 10;

  public static final Font LARGE_HEADER = new Font(SERIF_FAMILY, Font.BOLD, SIZE_LARGE_HEADER);
  public static final Font HEADER = new Font(SERIF_FAMILY, Font.BOLD, SIZE_HEADER);
  public static final Font SUBHEADER = new Font(SERIF_FAMILY, Font.BOLD, SIZE_SUBHEADER);

  public static final Font TITLE = new Font(SERIF_FAMILY, Font.BOLD, SIZE_TITLE);
  public static final Font TITLE_ITALIC = new Font(SERIF_FAMILY, Font.BOLD | Font.ITALIC, SIZE_TITLE);
  public static final Font SUBTITLE = new Font(SANS_FAMILY, Font.BOLD, SIZE_SUBTITLE);

  public static final Font BODY_REGULAR = new Font(SANS_FAMILY, Font.PLAIN, SIZE_BODY);
  public static final Font BODY_BOLD = new Font(SANS_FAMILY, Font.BOLD, SIZE_BODY);
  public static final Font BODY_ITALIC = new Font(SANS_FAMILY, Font.ITALIC, SIZE_BODY);

  public static final Font SMALL = new Font(SANS_FAMILY, Font.PLAIN, SIZE_SMALL);
  public static final Font SMALL_BOLD = new Font(SANS_FAMILY, Font.BOLD, SIZE_SMALL);
  public static final Font CAPTION = new Font(SANS_FAMILY, Font.PLAIN, SIZE_CAPTION);

  public static final Font BOOK_ID = new Font(MONO_FAMILY, Font.PLAIN, SIZE_BODY);
  public static final Font TABLE_HEADER = new Font(SANS_FAMILY, Font.BOLD, SIZE_SMALL);

  public static void applySystemFonts() {

    UIManager.put("Label.font", BODY_REGULAR);
    UIManager.put("TextField.font", BODY_REGULAR);
    UIManager.put("TextArea.font", BODY_REGULAR);
    UIManager.put("Button.font", BODY_BOLD);
    UIManager.put("Table.font", BODY_REGULAR);
    UIManager.put("TableHeader.font", TABLE_HEADER);
    UIManager.put("TabbedPane.font", SUBTITLE);
    UIManager.put("Menu.font", BODY_REGULAR);
    UIManager.put("MenuItem.font", BODY_REGULAR);
    UIManager.put("List.font", BODY_REGULAR);
    UIManager.put("ComboBox.font", BODY_REGULAR);
    UIManager.put("Tree.font", BODY_REGULAR);
  }
}
