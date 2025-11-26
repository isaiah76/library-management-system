package com.librarysystem;

import java.io.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
import javax.imageio.*;
import java.net.URL;

public class ImageLoader {
  private static Map<String, ImageIcon> imageCache = new HashMap<>();

  public static ImageIcon loadScaledImage(String path, int width, int height) {
    String cacheKey = path + "_" + width + "_" + height;

    if (imageCache.containsKey(cacheKey)) {
      return imageCache.get(cacheKey);
    }

    try {
      ImageIcon originalIcon = new ImageIcon(ImageLoader.class.getResource(path));

      Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
      ImageIcon scaledIcon = new ImageIcon(scaledImage);

      imageCache.put(cacheKey, scaledIcon);

      return scaledIcon;
    } catch (Exception e) {
      System.err.println("Error loading image: " + path);
      e.printStackTrace();
      return null;
    }
  }

  public static BufferedImage loadHighQualityImage(String path, int width, int height) {
    try {
      URL imageUrl = ImageLoader.class.getResource(path);
      if (imageUrl == null) {
        System.err.println("Resource not found: " + path);
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
      }

      BufferedImage originalImage = ImageIO.read(imageUrl);
      BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

      Graphics2D g2d = resizedImage.createGraphics();
      g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      g2d.drawImage(originalImage, 0, 0, width, height, null);
      g2d.dispose();

      return resizedImage;
    } catch (IOException e) {
      System.err.println("Error loading image: " + path);
      e.printStackTrace();
      return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }
  }

  public static void preloadImages() {
    loadScaledImage("/images/background.jpg", 500, 600);
    loadScaledImage("/images/eye.png", 24, 24);
    loadScaledImage("/images/eye-hide.png", 24, 24);
    loadScaledImage("/images/book2.png", 40, 40);
    loadScaledImage("/images/openbook.png", 40, 40);
    loadScaledImage("/images/home.png", 40, 40);
    loadScaledImage("/images/group.png", 40, 40);
    loadScaledImage("/images/user-cog.png", 40, 40);
    loadScaledImage("/images/user-cog2.png", 40, 40);
    loadScaledImage("/images/useradd.png", 40, 40);
    loadScaledImage("/images/userwarn.png", 40, 40);
    loadScaledImage("/images/exchange.png", 40, 40);
    loadScaledImage("/images/exchange2.png", 40, 40);
    loadScaledImage("/images/exchange3.png", 40, 40);
    loadScaledImage("/images/bar-chart.png", 40, 40);
    loadScaledImage("/images/setting.png", 40, 40);
    loadScaledImage("/images/log-out.png", 40, 40);
    loadScaledImage("/images/book.png", 40, 40);
    loadScaledImage("/images/users.png", 40, 40);
    loadScaledImage("/images/calendar.png", 40, 40);
    loadScaledImage("/images/error.png", 40, 40);
    loadScaledImage("/images/info.png", 40, 40);
    loadScaledImage("/images/success.png", 40, 40);
    loadScaledImage("/images/warning.png", 40, 40);
    loadScaledImage("/images/question.png", 40, 40);
    loadScaledImage("/images/fine.png", 40, 40);
  }

  public static final String BACKGROUND_PATH = "/images/background.jpg";
  public static final String EYE_PATH = "/images/eye.png";
  public static final String EYE_HIDE_PATH = "/images/eye-hide.png";
  public static final String BOOK2_PATH = "/images/book2.png";
  public static final String BOOK_OPEN_PATH = "/images/openbook.png";
  public static final String HOME_PATH = "/images/home.png";
  public static final String GROUP_PATH = "/images/group.png";
  public static final String USER_COG_PATH = "/images/user-cog.png";
  public static final String USER_COG2_PATH = "/images/user-cog2.png";
  public static final String USER_ADD_PATH = "/images/useradd.png";
  public static final String USERWARN_PATH = "/images/userwarn.png";
  public static final String EXCHANGE_PATH = "/images/exchange.png";
  public static final String EXCHANGE2_PATH = "/images/exchange2.png";
  public static final String EXCHANGE3_PATH = "/images/exchange3.png";
  public static final String BAR_CHART_PATH = "/images/bar-chart.png";
  public static final String SETTINGS_PATH = "/images/setting.png";
  public static final String LOGOUT_PATH = "/images/log-out.png";
  public static final String BOOK_PATH = "/images/book.png";
  public static final String USERS_PATH = "/images/users.png";
  public static final String CALENDAR_PATH = "/images/calendar.png";
  public static final String ERROR_PATH = "/images/error.png";
  public static final String INFO_PATH = "/images/info.png";
  public static final String SUCCESS_PATH = "/images/success.png";
  public static final String WARNING_PATH = "/images/warning.png";
  public static final String QUESTION_PATH = "/images/question.png";
  public static final String FINES_PATH = "/images/fine.png";
}
