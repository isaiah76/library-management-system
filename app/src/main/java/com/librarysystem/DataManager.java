package com.librarysystem;

import javax.swing.ImageIcon;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Calendar;

public class DataManager {

  static int currentUser = -1;
  static List<String> userIds = new ArrayList<>();
  static List<String> usernames = new ArrayList<>();
  static List<String> passwords = new ArrayList<>();
  static List<Boolean> isHeadLibrarians = new ArrayList<>();

  static List<ImageIcon> bookCovers = new ArrayList<>();
  static List<String> bookIds = new ArrayList<>();
  static List<String> bookTitles = new ArrayList<>();
  static List<String> bookAuthors = new ArrayList<>();
  static List<String> callNumbers = new ArrayList<>();
  static List<String> bookGenres = new ArrayList<>();
  static List<Double> bookPrices = new ArrayList<>();
  static List<Integer> bookAmounts = new ArrayList<>();
  static List<Integer> availableAmount = new ArrayList<>();

  static List<String> copyIds = new ArrayList<>();
  static List<String> parentBookIds = new ArrayList<>();
  static List<String> copyStatuses = new ArrayList<>();
  static List<String> damageReasons = new ArrayList<>();
  static List<Integer> timesBorrowed = new ArrayList<>();
  static List<String> currentTransactionIds = new ArrayList<>();

  static List<String> memberIds = new ArrayList<>();
  static List<String> memberNames = new ArrayList<>();
  static List<String> memberTypes = new ArrayList<>();
  static List<Integer> booksBorrowedCount = new ArrayList<>();

  static List<String> transactionIds = new ArrayList<>();
  static List<String> transactionCopyIds = new ArrayList<>();
  static List<String> transactionMemberIds = new ArrayList<>();
  static List<String> transactionBorrowDates = new ArrayList<>();
  static List<String> transactionDueDates = new ArrayList<>();
  static List<String> transactionReturnDates = new ArrayList<>();
  static List<String> transactionStatuses = new ArrayList<>();
  static List<Double> transactionFines = new ArrayList<>();
  static List<Boolean> finesPaid = new ArrayList<>();
  static List<Double> transactionAmountPaid = new ArrayList<>();
  static List<String> fineReasons = new ArrayList<>();
  static List<Double> damageCompensation = new ArrayList<>();
  static List<Double> lossCompensation = new ArrayList<>();

  static int studentBorrowLimit = 2;
  static int facultyBorrowLimit = 5;
  static int administrationBorrowLimit = 10;
  static int studentBorrowDays = 7;
  static int facultyBorrowDays = 30;
  static int adminBorrowDays = 30;
  static double overdueFinePerDay = 10.00;
  static double borrowFee = 50.00;
  static int maxOverdueDays = 90;

  static final String USER_DATA_FILE = "data/users.txt";
  static final String BOOK_DATA_FILE = "data/books.txt";
  static final String COPY_DATA_FILE = "data/copies.txt";
  static final String MEMBER_DATA_FILE = "data/members.txt";
  static final String TRANSACTION_DATA_FILE = "data/transactions.txt";
  static final String SETTINGS_FILE = "data/settings.txt";

  static int findUser(String username) {
    for (int i = 0; i < usernames.size(); i++) {
      if (usernames.get(i).equals(username))
        return i;
    }
    return -1;
  }

  static boolean authenticateUser(String username, String password) {
    int index = findUser(username);
    if (index != -1 && passwords.get(index).equals(password)) {
      currentUser = index;
      return true;
    }
    return false;
  }

  static void logoutUser() {
    currentUser = -1;
  }

  static int findBook(String bookId) {
    for (int i = 0; i < bookIds.size(); i++) {
      if (bookIds.get(i).equals(bookId))
        return i;
    }
    return -1;
  }

  static int findBookByCallNumber(String callNumber) {
    for (int i = 0; i < callNumbers.size(); i++) {
      if (callNumbers.get(i).equals(callNumber))
        return i;
    }
    return -1;
  }

  static int findCopy(String copyId) {
    for (int i = 0; i < copyIds.size(); i++) {
      if (copyIds.get(i).equals(copyId))
        return i;
    }
    return -1;
  }

  public static List<Integer> findCopiesForBook(String bookId) {
    List<Integer> copyIndices = new ArrayList<>();
    for (int i = 0; i < parentBookIds.size(); i++) {
      if (parentBookIds.get(i).equals(bookId)) {
        copyIndices.add(i);
      }
    }
    return copyIndices;
  }

  static int findMember(String memberId) {
    if (memberId == null)
      return -1;
    String searchTerm = memberId.trim();
    for (int i = 0; i < memberIds.size(); i++) {
      if (memberIds.get(i).equalsIgnoreCase(searchTerm)) {
        return i;
      }
    }
    return -1;
  }

  static int findTransaction(String transactionId) {
    for (int i = 0; i < transactionIds.size(); i++) {
      if (transactionIds.get(i).equals(transactionId))
        return i;
    }
    return -1;
  }

  static int findActiveTransactionForCopy(String copyId) {
    for (int i = 0; i < transactionCopyIds.size(); i++) {
      if (transactionCopyIds.get(i).equals(copyId) &&
          (transactionStatuses.get(i).equals("Borrowed") || transactionStatuses.get(i).equals("Overdue"))) {
        return i;
      }
    }
    return -1;
  }

  static String generateId(String prefix, List<String> existingIds) {
    int max = 0;
    for (String id : existingIds) {
      if (id.startsWith(prefix)) {
        try {
          int num = Integer.parseInt(id.substring(prefix.length()));
          if (num > max)
            max = num;
        } catch (NumberFormatException e) {

        }
      }
    }
    return prefix + String.format("%04d", max + 1);
  }

  static void clearAllData() {
    currentUser = -1;
    userIds.clear();
    usernames.clear();
    passwords.clear();
    isHeadLibrarians.clear();

    bookCovers.clear();
    bookIds.clear();
    bookTitles.clear();
    bookAuthors.clear();
    callNumbers.clear();
    bookGenres.clear();
    bookPrices.clear();
    bookAmounts.clear();
    availableAmount.clear();

    copyIds.clear();
    parentBookIds.clear();
    copyStatuses.clear();
    damageReasons.clear();
    timesBorrowed.clear();
    currentTransactionIds.clear();

    memberIds.clear();
    memberNames.clear();
    memberTypes.clear();
    booksBorrowedCount.clear();

    transactionIds.clear();
    transactionCopyIds.clear();
    transactionMemberIds.clear();
    transactionBorrowDates.clear();
    transactionDueDates.clear();
    transactionReturnDates.clear();
    transactionStatuses.clear();
    transactionFines.clear();
    finesPaid.clear();
    transactionAmountPaid.clear();
    fineReasons.clear();
    damageCompensation.clear();
    lossCompensation.clear();
  }

  public static boolean updateOverdueStatusesGlobally() {
    boolean changed = false;

    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Date today = null;

    try {

      Calendar calToday = Calendar.getInstance();
      calToday.set(Calendar.HOUR_OF_DAY, 0);
      calToday.set(Calendar.MINUTE, 0);
      calToday.set(Calendar.SECOND, 0);
      calToday.set(Calendar.MILLISECOND, 0);
      today = calToday.getTime();
    } catch (Exception e) {

      System.err.println("Error getting current date for overdue status update: " + e.getMessage());
      e.printStackTrace();
      return false;
    }

    for (int i = 0; i < transactionIds.size(); i++) {

      if ("Borrowed".equals(transactionStatuses.get(i))) {
        String dueDateStr = transactionDueDates.get(i);
        if (dueDateStr != null && !dueDateStr.equalsIgnoreCase("N/A") && !dueDateStr.trim().isEmpty()) {
          try {
            Date dueDate = dateFormat.parse(dueDateStr);

            Calendar calDue = Calendar.getInstance();
            calDue.setTime(dueDate);
            calDue.set(Calendar.HOUR_OF_DAY, 0);
            calDue.set(Calendar.MINUTE, 0);
            calDue.set(Calendar.SECOND, 0);
            calDue.set(Calendar.MILLISECOND, 0);
            Date normalizedDueDate = calDue.getTime();

            if (today.after(normalizedDueDate)) {
              transactionStatuses.set(i, "Overdue");
              changed = true;
            }
          } catch (ParseException e) {
            System.err.println("Could not parse due date for TX ID " + transactionIds.get(i)
                + ": '" + dueDateStr + "'. Error: " + e.getMessage());
          }
        } else {

        }
      }
    }

    if (changed) {
      System.out.println("Overdue statuses updated. Saving transactions.");
      FileManager.saveTransactions();
    }
    return changed;
  }
}
