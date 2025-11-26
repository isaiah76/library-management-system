package com.librarysystem;

import javax.swing.ImageIcon;
import java.io.*;
import java.nio.file.*;
import java.util.Base64;
import java.util.StringJoiner;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

public class FileManager {
  private static final String DELIMITER = "|||";

  static {
    try {
      Files.createDirectories(Paths.get("data"));
    } catch (IOException e) {
      System.err.println("Error creating data directory: " + e.getMessage());
    }
  }

  public static void saveUsers() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.USER_DATA_FILE))) {
      for (int i = 0; i < DataManager.userIds.size(); i++) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        joiner.add(DataManager.userIds.get(i));
        joiner.add(DataManager.usernames.get(i));
        joiner.add(DataManager.passwords.get(i));
        joiner.add(DataManager.isHeadLibrarians.get(i).toString());
        writer.println(joiner.toString());
      }
    } catch (IOException e) {
      System.err.println("Error saving user data: " + e.getMessage());
    }
  }

  public static void saveBooks() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.BOOK_DATA_FILE))) {
      for (int i = 0; i < DataManager.bookIds.size(); i++) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        joiner.add(DataManager.bookIds.get(i));
        joiner.add(DataManager.bookTitles.get(i));
        joiner.add(DataManager.bookAuthors.get(i));
        joiner.add(DataManager.callNumbers.get(i));
        joiner.add(DataManager.bookGenres.get(i));
        joiner.add(DataManager.bookPrices.get(i).toString());
        joiner.add(DataManager.bookAmounts.get(i).toString());
        joiner.add(DataManager.availableAmount.get(i).toString());
        String imageData = (i < DataManager.bookCovers.size() && DataManager.bookCovers.get(i) != null)
            ? encodeImageToString(DataManager.bookCovers.get(i))
            : "";
        joiner.add(imageData);
        writer.println(joiner.toString());
      }
    } catch (IOException e) {
      System.err.println("Error saving book data: " + e.getMessage());
    }
  }

  public static void saveCopies() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.COPY_DATA_FILE))) {
      for (int i = 0; i < DataManager.copyIds.size(); i++) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        joiner.add(DataManager.copyIds.get(i));
        joiner.add(DataManager.parentBookIds.get(i));
        joiner.add(DataManager.copyStatuses.get(i));
        joiner.add(DataManager.damageReasons.get(i).replace("\n", "<br>"));
        joiner.add(DataManager.timesBorrowed.get(i).toString());
        joiner.add(DataManager.currentTransactionIds.get(i));
        writer.println(joiner.toString());
      }
    } catch (IOException e) {
      System.err.println("Error saving copy data: " + e.getMessage());
    }
  }

  public static void saveMembers() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.MEMBER_DATA_FILE))) {
      for (int i = 0; i < DataManager.memberIds.size(); i++) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        joiner.add(DataManager.memberIds.get(i));
        joiner.add(DataManager.memberNames.get(i));
        joiner.add(DataManager.memberTypes.get(i));
        joiner.add(DataManager.booksBorrowedCount.get(i).toString());
        writer.println(joiner.toString());
      }
    } catch (IOException e) {
      System.err.println("Error saving member data: " + e.getMessage());
    }
  }

  public static void saveTransactions() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.TRANSACTION_DATA_FILE))) {
      for (int i = 0; i < DataManager.transactionIds.size(); i++) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        joiner.add(DataManager.transactionIds.get(i));
        joiner.add(DataManager.transactionCopyIds.get(i));
        joiner.add(DataManager.transactionMemberIds.get(i));
        joiner.add(DataManager.transactionBorrowDates.get(i));
        joiner.add(DataManager.transactionDueDates.get(i));
        joiner.add(DataManager.transactionReturnDates.get(i));
        joiner.add(DataManager.transactionStatuses.get(i));
        joiner.add(DataManager.transactionFines.get(i).toString());
        joiner.add(DataManager.finesPaid.get(i).toString());
        joiner.add(DataManager.fineReasons.get(i).replace("\n", "<br>"));
        joiner.add(DataManager.damageCompensation.get(i).toString());
        joiner.add(DataManager.lossCompensation.get(i).toString());

        Double amountPaid = (DataManager.transactionAmountPaid != null && i < DataManager.transactionAmountPaid.size())
            ? DataManager.transactionAmountPaid.get(i)
            : 0.0;
        joiner.add(amountPaid.toString());

        writer.println(joiner.toString());
      }
    } catch (IOException e) {
      System.err.println("Error saving transaction data: " + e.getMessage());
    }
  }

  public static void saveSettings() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(DataManager.SETTINGS_FILE))) {
      StringJoiner joiner = new StringJoiner(DELIMITER);
      joiner.add(String.valueOf(DataManager.studentBorrowLimit));
      joiner.add(String.valueOf(DataManager.facultyBorrowLimit));
      joiner.add(String.valueOf(DataManager.administrationBorrowLimit));
      joiner.add(String.valueOf(DataManager.studentBorrowDays));
      joiner.add(String.valueOf(DataManager.facultyBorrowDays));
      joiner.add(String.valueOf(DataManager.adminBorrowDays));
      joiner.add(String.valueOf(DataManager.overdueFinePerDay));
      joiner.add(String.valueOf(DataManager.borrowFee));
      joiner.add(String.valueOf(DataManager.maxOverdueDays));
      writer.println(joiner.toString());
    } catch (IOException e) {
      System.err.println("Error saving settings: " + e.getMessage());
    }
  }

  public static void saveAllData() {
    saveUsers();
    saveBooks();
    saveCopies();
    saveMembers();
    saveTransactions();
    saveSettings();
  }

  public static void loadUsers() {
    try {
      if (!Files.exists(Paths.get(DataManager.USER_DATA_FILE))) {
        createDefaultAdmin();
        return;
      }
      DataManager.userIds.clear();
      DataManager.usernames.clear();
      DataManager.passwords.clear();
      DataManager.isHeadLibrarians.clear();
      Files.lines(Paths.get(DataManager.USER_DATA_FILE)).forEach(line -> {
        String[] data = line.split(Pattern.quote(DELIMITER));
        if (data.length >= 4) {
          DataManager.userIds.add(data[0]);
          DataManager.usernames.add(data[1]);
          DataManager.passwords.add(data[2]);
          DataManager.isHeadLibrarians.add(Boolean.parseBoolean(data[3]));
        }
      });
      if (DataManager.userIds.isEmpty())
        createDefaultAdmin();
    } catch (IOException e) {
      System.err.println("Error loading user data: " + e.getMessage());
      createDefaultAdmin();
    }
  }

  private static void createDefaultAdmin() {

    DataManager.userIds.clear();
    DataManager.usernames.clear();
    DataManager.passwords.clear();
    DataManager.isHeadLibrarians.clear();

    DataManager.userIds.add("U0001");
    DataManager.usernames.add("admin");
    DataManager.passwords.add("admin");
    DataManager.isHeadLibrarians.add(true);
    DataManager.userIds.add("U0002");
    DataManager.usernames.add("librarian");
    DataManager.passwords.add("123");
    DataManager.isHeadLibrarians.add(false);
    saveUsers();
  }

  public static void loadBooks() {
    try {
      if (!Files.exists(Paths.get(DataManager.BOOK_DATA_FILE)))
        return;
      DataManager.bookIds.clear();
      DataManager.bookTitles.clear();
      DataManager.bookAuthors.clear();
      DataManager.callNumbers.clear();
      DataManager.bookGenres.clear();
      DataManager.bookPrices.clear();
      DataManager.bookAmounts.clear();
      DataManager.availableAmount.clear();
      DataManager.bookCovers.clear();
      Files.lines(Paths.get(DataManager.BOOK_DATA_FILE)).forEach(line -> {
        String[] data = line.split(Pattern.quote(DELIMITER));
        if (data.length >= 8) {
          DataManager.bookIds.add(data[0]);
          DataManager.bookTitles.add(data[1]);
          DataManager.bookAuthors.add(data[2]);
          DataManager.callNumbers.add(data[3]);
          DataManager.bookGenres.add(data[4]);
          try {
            DataManager.bookPrices.add(Double.parseDouble(data[5]));
          } catch (NumberFormatException e) {
            DataManager.bookPrices.add(0.0);
          }
          try {
            DataManager.bookAmounts.add(Integer.parseInt(data[6]));
          } catch (NumberFormatException e) {
            DataManager.bookAmounts.add(0);
          }
          try {
            DataManager.availableAmount.add(Integer.parseInt(data[7]));
          } catch (NumberFormatException e) {
            DataManager.availableAmount.add(0);
          }
          ImageIcon cover = (data.length > 8 && !data[8].trim().isEmpty()) ? decodeStringToImage(data[8]) : null;
          DataManager.bookCovers.add(cover);
        } else if (data.length > 0 && !data[0].trim().isEmpty())
          System.err.println("Skipping malformed line in books.txt: " + line);
      });
    } catch (IOException e) {
      System.err.println("Error loading book data: " + e.getMessage());
    }
  }

  public static void loadCopies() {
    try {
      if (!Files.exists(Paths.get(DataManager.COPY_DATA_FILE)))
        return;
      DataManager.copyIds.clear();
      DataManager.parentBookIds.clear();
      DataManager.copyStatuses.clear();
      DataManager.damageReasons.clear();
      DataManager.timesBorrowed.clear();
      DataManager.currentTransactionIds.clear();
      Files.lines(Paths.get(DataManager.COPY_DATA_FILE)).forEach(line -> {
        String[] data = line.split(Pattern.quote(DELIMITER));
        if (data.length >= 6) {
          DataManager.copyIds.add(data[0]);
          DataManager.parentBookIds.add(data[1]);
          DataManager.copyStatuses.add(data[2]);
          DataManager.damageReasons.add(data[3].replace("<br>", "\n"));
          try {
            DataManager.timesBorrowed.add(Integer.parseInt(data[4]));
          } catch (NumberFormatException e) {
            DataManager.timesBorrowed.add(0);
          }
          DataManager.currentTransactionIds.add(data[5]);
        } else if (data.length > 0 && !data[0].trim().isEmpty())
          System.err.println("Skipping malformed line in copies.txt: " + line);
      });
    } catch (IOException e) {
      System.err.println("Error loading copy data: " + e.getMessage());
    }
  }

  public static void loadMembers() {
    try {
      if (!Files.exists(Paths.get(DataManager.MEMBER_DATA_FILE)))
        return;
      DataManager.memberIds.clear();
      DataManager.memberNames.clear();
      DataManager.memberTypes.clear();
      DataManager.booksBorrowedCount.clear();
      Files.lines(Paths.get(DataManager.MEMBER_DATA_FILE)).forEach(line -> {
        String[] data = line.split(Pattern.quote(DELIMITER));
        if (data.length >= 4) {
          DataManager.memberIds.add(data[0]);
          DataManager.memberNames.add(data[1]);
          DataManager.memberTypes.add(data[2]);
          try {
            DataManager.booksBorrowedCount.add(Integer.parseInt(data[3]));
          } catch (NumberFormatException e) {
            DataManager.booksBorrowedCount.add(0);
          }
        }
      });
    } catch (IOException e) {
      System.err.println("Error loading member data: " + e.getMessage());
    }
  }

  public static void loadTransactions() {
    try {
      if (!Files.exists(Paths.get(DataManager.TRANSACTION_DATA_FILE)))
        return;

      DataManager.transactionIds.clear();
      DataManager.transactionCopyIds.clear();
      DataManager.transactionMemberIds.clear();
      DataManager.transactionBorrowDates.clear();
      DataManager.transactionDueDates.clear();
      DataManager.transactionReturnDates.clear();
      DataManager.transactionStatuses.clear();
      DataManager.transactionFines.clear();
      DataManager.finesPaid.clear();
      DataManager.transactionAmountPaid.clear();
      DataManager.fineReasons.clear();
      DataManager.damageCompensation.clear();
      DataManager.lossCompensation.clear();

      Files.lines(Paths.get(DataManager.TRANSACTION_DATA_FILE)).forEach(line -> {
        String[] data = line.split(Pattern.quote(DELIMITER));

        if (data.length >= 12) {
          DataManager.transactionIds.add(data[0]);
          DataManager.transactionCopyIds.add(data[1]);
          DataManager.transactionMemberIds.add(data[2]);
          DataManager.transactionBorrowDates.add(data[3]);
          DataManager.transactionDueDates.add(data[4]);
          DataManager.transactionReturnDates.add(data[5]);
          DataManager.transactionStatuses.add(data[6]);
          double fineAmountFromFile = 0.0;
          try {
            fineAmountFromFile = Double.parseDouble(data[7]);
          } catch (NumberFormatException e) {
            System.err.println("Error parsing transaction fine: " + data[7] + " for TX ID " + data[0]);
          }
          DataManager.transactionFines.add(fineAmountFromFile);

          boolean finesPaidFromFile = false;
          try {
            finesPaidFromFile = Boolean.parseBoolean(data[8]);
          } catch (Exception e) {
            System.err.println("Error parsing fines paid: " + data[8] + " for TX ID " + data[0]);
          }
          DataManager.finesPaid.add(finesPaidFromFile);

          DataManager.fineReasons.add(data[9].replace("<br>", "\n"));
          try {
            DataManager.damageCompensation.add(Double.parseDouble(data[10]));
          } catch (NumberFormatException e) {
            DataManager.damageCompensation.add(0.0);
          }
          try {
            DataManager.lossCompensation.add(Double.parseDouble(data[11]));
          } catch (NumberFormatException e) {
            DataManager.lossCompensation.add(0.0);
          }

          double amountPaidValue = 0.0;
          if (data.length >= 13) {
            try {
              amountPaidValue = Double.parseDouble(data[12]);
            } catch (NumberFormatException e) {
              System.err.println("Error parsing transaction amount paid: " + data[12] + " for TX ID " + data[0]);

            }
          } else {
            if (finesPaidFromFile) {
              amountPaidValue = fineAmountFromFile;
            } else {
              amountPaidValue = 0.0;
            }
            System.out.println("Migrating old transaction format (12 fields) for TX ID " + data[0]
                + ". AmountPaid set to: " + amountPaidValue);
          }
          DataManager.transactionAmountPaid.add(amountPaidValue);

        } else if (data.length > 0 && !data[0].trim().isEmpty()) {
          System.err.println("Skipping malformed line in transactions.txt: " + line);
        }
      });
    } catch (IOException e) {
      System.err.println("Error loading transaction data: " + e.getMessage());
    }
  }

  public static void loadSettings() {
    try {
      if (!Files.exists(Paths.get(DataManager.SETTINGS_FILE))) {
        applyDefaultSettingsAndSave();
        return;
      }
      String settingsData = Files.readString(Paths.get(DataManager.SETTINGS_FILE)).trim();
      String[] data = settingsData.split(Pattern.quote(DELIMITER));

      if (data.length >= 8) {
        DataManager.studentBorrowLimit = Integer.parseInt(data[0]);
        DataManager.facultyBorrowLimit = Integer.parseInt(data[1]);
        DataManager.administrationBorrowLimit = Integer.parseInt(data[2]);
        DataManager.studentBorrowDays = Integer.parseInt(data[3]);
        DataManager.facultyBorrowDays = Integer.parseInt(data[4]);
        DataManager.adminBorrowDays = Integer.parseInt(data[5]);
        DataManager.overdueFinePerDay = Double.parseDouble(data[6]);
        DataManager.borrowFee = Double.parseDouble(data[7]);

        if (data.length >= 9) {
          DataManager.maxOverdueDays = Integer.parseInt(data[8]);
        } else {
          DataManager.maxOverdueDays = 90;
          System.out
              .println("Migrating old settings format. MaxOverdueDays set to default: " + DataManager.maxOverdueDays);
        }
      } else {
        System.err
            .println("Settings file format error or insufficient fields. Applying default settings.");
        applyDefaultSettingsAndSave();
      }
    } catch (IOException | NumberFormatException e) {
      System.err.println("Error loading settings: " + e.getMessage() + ". Applying default settings.");
      applyDefaultSettingsAndSave();
    }
  }

  private static void applyDefaultSettingsAndSave() {
    DataManager.studentBorrowLimit = 2;
    DataManager.facultyBorrowLimit = 5;
    DataManager.administrationBorrowLimit = 10;
    DataManager.studentBorrowDays = 7;
    DataManager.facultyBorrowDays = 30;
    DataManager.adminBorrowDays = 30;
    DataManager.overdueFinePerDay = 10.00;
    DataManager.borrowFee = 50.00;
    DataManager.maxOverdueDays = 90;
    saveSettings();
  }

  public static void loadAllData() {
    loadUsers();
    loadBooks();
    loadCopies();
    loadMembers();
    loadTransactions();
    loadSettings();
  }

  private static String encodeImageToString(ImageIcon icon) {
    if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0)
      return "";
    try {
      BufferedImage bufferedImage = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(),
          BufferedImage.TYPE_INT_RGB);
      Graphics2D g = bufferedImage.createGraphics();
      icon.paintIcon(null, g, 0, 0);
      g.dispose();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ImageIO.write(bufferedImage, "png", baos);
      return Base64.getEncoder().encodeToString(baos.toByteArray());
    } catch (Exception e) {
      System.err.println("Error encoding image: " + e.getMessage());
      return "";
    }
  }

  private static ImageIcon decodeStringToImage(String imageString) {
    if (imageString == null || imageString.isEmpty())
      return null;
    try {
      byte[] imageBytes = Base64.getDecoder().decode(imageString);
      ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
      BufferedImage bufferedImage = ImageIO.read(bais);
      return (bufferedImage == null) ? null : new ImageIcon(bufferedImage);
    } catch (Exception e) {
      System.err.println("Error decoding image: " + e.getMessage());
      return null;
    }
  }

  public static void createBackup() {
    try {
      String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      String backupDir = "data/backup_" + timestamp;
      Files.createDirectories(Paths.get(backupDir));
      copyFileForBackup(DataManager.USER_DATA_FILE, backupDir + "/users.txt");
      copyFileForBackup(DataManager.BOOK_DATA_FILE, backupDir + "/books.txt");
      copyFileForBackup(DataManager.COPY_DATA_FILE, backupDir + "/copies.txt");
      copyFileForBackup(DataManager.MEMBER_DATA_FILE, backupDir + "/members.txt");
      copyFileForBackup(DataManager.TRANSACTION_DATA_FILE, backupDir + "/transactions.txt");
      copyFileForBackup(DataManager.SETTINGS_FILE, backupDir + "/settings.txt");
      System.out.println("Backup created successfully at: " + backupDir);
    } catch (IOException e) {
      System.err.println("Error creating backup: " + e.getMessage());
    }
  }

  private static void copyFileForBackup(String source, String destination) {
    try {
      if (Files.exists(Paths.get(source)))
        Files.copy(Paths.get(source), Paths.get(destination), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      System.err.println("Error backing up file " + source + ": " + e.getMessage());
    }
  }

  public static boolean restoreFromBackup(String backupDir) {
    try {
      if (!Files.exists(Paths.get(backupDir))) {
        System.err.println("Backup directory does not exist: " + backupDir);
        return false;
      }
      DataManager.clearAllData();
      copyFileForRestore(backupDir + "/users.txt", DataManager.USER_DATA_FILE);
      copyFileForRestore(backupDir + "/books.txt", DataManager.BOOK_DATA_FILE);
      copyFileForRestore(backupDir + "/copies.txt", DataManager.COPY_DATA_FILE);
      copyFileForRestore(backupDir + "/members.txt", DataManager.MEMBER_DATA_FILE);
      copyFileForRestore(backupDir + "/transactions.txt", DataManager.TRANSACTION_DATA_FILE);
      copyFileForRestore(backupDir + "/settings.txt", DataManager.SETTINGS_FILE);
      loadAllData();
      System.out.println("Restore completed successfully from: " + backupDir);
      return true;
    } catch (Exception e) {
      System.err.println("Error restoring from backup: " + e.getMessage());
      loadAllData();
      return false;
    }
  }

  private static void copyFileForRestore(String source, String destination) {
    try {
      if (Files.exists(Paths.get(source)))
        Files.copy(Paths.get(source), Paths.get(destination), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      System.err.println("Error restoring file " + source + " to " + destination + ": " + e.getMessage());
    }
  }
}
