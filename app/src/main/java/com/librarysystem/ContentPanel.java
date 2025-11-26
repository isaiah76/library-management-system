package com.librarysystem;

import javax.swing.*;
import java.awt.*;

public class ContentPanel extends JPanel implements NavigationListener {

  private App app;
  private SidePanel sidePanel;
  private JPanel contentPanelContainer;
  private CardLayout contentCardLayout;

  private DashboardPanel dashboardPanel;
  private BookCatalogPanel bookCatalogPanel;
  private MemberManagementPanel memberManagementPanel;
  private AccountManagementPanel accountManagementPanel;
  private TransactionsPanel transactionsPanel;
  private ReportsPanel reportsPanel;
  private SettingsPanel settingsPanel;

  public ContentPanel(App app) {
    this.app = app;
    initComponents();
  }

  private void initComponents() {
    setLayout(new BorderLayout());

    sidePanel = new SidePanel(this.app, this);
    add(sidePanel, BorderLayout.WEST);

    contentCardLayout = new CardLayout();
    contentPanelContainer = new JPanel(contentCardLayout);
    contentPanelContainer.setBackground(com.librarysystem.Colors.BACKGROUND);

    dashboardPanel = new DashboardPanel();
    contentPanelContainer.add(dashboardPanel, "Dashboard");

    bookCatalogPanel = new BookCatalogPanel(this.app);
    contentPanelContainer.add(bookCatalogPanel, "Book Catalog");

    memberManagementPanel = new MemberManagementPanel(this.app);
    contentPanelContainer.add(memberManagementPanel, "Member Management");

    accountManagementPanel = new AccountManagementPanel(this.app);
    contentPanelContainer.add(accountManagementPanel, "Account Management");

    transactionsPanel = new TransactionsPanel(this.app);
    contentPanelContainer.add(transactionsPanel, "Transactions");

    reportsPanel = new ReportsPanel(this.app);
    contentPanelContainer.add(reportsPanel, "Reports");

    settingsPanel = new SettingsPanel(this.app);
    contentPanelContainer.add(settingsPanel, "Settings");

    add(contentPanelContainer, BorderLayout.CENTER);

    String defaultPanelKey = "Dashboard"; 
    if (DataManager.currentUser != -1) {
      navigateTo(defaultPanelKey);
    } else {
      System.err.println("[ContentPanel] no current user.");
      contentCardLayout.show(contentPanelContainer, defaultPanelKey);
      if (dashboardPanel != null) {
        dashboardPanel.onPanelShown();
      }
      if (sidePanel != null) {
        sidePanel.setCurrentPageInternal(defaultPanelKey);
        sidePanel.updateButtonStates();
      }
    }
  }

  @Override
  public void navigateTo(String pageName) {
    if (pageName == null || pageName.trim().isEmpty()) {
      System.err.println("[ContentPanel] pageName is null or empty.");
      pageName = "Dashboard"; 
    }
    JPanel panelToShow = null;
    boolean accessGranted = true;
    try {
      if ("Dashboard".equals(pageName)) {
        if (dashboardPanel != null)
          dashboardPanel.onPanelShown();
        panelToShow = dashboardPanel;
      } else if ("Book Catalog".equals(pageName)) {
        if (bookCatalogPanel != null)
          bookCatalogPanel.onPanelShown();
        panelToShow = bookCatalogPanel;
      } else if ("Member Management".equals(pageName)) {
        if (memberManagementPanel != null)
          memberManagementPanel.onPanelShown();
        panelToShow = memberManagementPanel;
      } else if ("Account Management".equals(pageName)) {
        if (DataManager.currentUser != -1 && DataManager.isHeadLibrarians.get(DataManager.currentUser)) {
          if (accountManagementPanel != null)
            accountManagementPanel.onPanelShown();
          panelToShow = accountManagementPanel;
        } else {
          accessGranted = false;
          JOptionPane.showMessageDialog(app, "Access Denied: Account Management requires Head Librarian privileges.",
              "Access Denied", JOptionPane.ERROR_MESSAGE,
              ImageLoader.loadScaledImage(ImageLoader.WARNING_PATH, 32, 32));
          if (sidePanel != null) {
            sidePanel.revertToPreviousPage();
            sidePanel.updateButtonStates();
          }
          return;
        }
      } else if ("Transactions".equals(pageName)) {
        if (transactionsPanel != null)
          transactionsPanel.onPanelShown();
        panelToShow = transactionsPanel;
      } else if ("Reports".equals(pageName)) {
        if (reportsPanel != null)
          reportsPanel.onPanelShown();
        panelToShow = reportsPanel;
      } else if ("Settings".equals(pageName)) {
        if (settingsPanel != null)
          settingsPanel.onPanelShown();
        panelToShow = settingsPanel;
      }

      if (panelToShow != null && accessGranted) {
        contentCardLayout.show(contentPanelContainer, pageName);
        if (sidePanel != null) {
          sidePanel.setCurrentPageInternal(pageName);
          sidePanel.updateButtonStates();
        }
      } else if (accessGranted) {
        System.err.println("[ContentPanel] ERROR: panel for page '" + pageName + "' is null.");
        if (dashboardPanel != null)
          dashboardPanel.onPanelShown();
        contentCardLayout.show(contentPanelContainer, "Dashboard");
        if (sidePanel != null) {
          sidePanel.setCurrentPageInternal("Dashboard");
          sidePanel.updateButtonStates();
        }
      }
    } catch (IllegalArgumentException e) {
      System.err
          .println("[ContentPanel] ERROR: cardLayout page name \"" + pageName + "\" does not exist. " + e.getMessage());
    } catch (Exception e) {
      System.err.println("[ContentPanel] ERROR during navigation for page \"" + pageName + "\": " + e.getMessage());
    }
  }

  public void refreshCurrentVisiblePanel() {
    for (Component comp : contentPanelContainer.getComponents()) {
      if (comp.isVisible()) {
        if (comp instanceof DashboardPanel) {
          ((DashboardPanel) comp).onPanelShown();
        } else if (comp instanceof BookCatalogPanel) {
          ((BookCatalogPanel) comp).onPanelShown();
        } else if (comp instanceof MemberManagementPanel) {
          ((MemberManagementPanel) comp).onPanelShown();
        } else if (comp instanceof AccountManagementPanel) {
          if (DataManager.currentUser != -1 && DataManager.isHeadLibrarians.get(DataManager.currentUser)) {
            ((AccountManagementPanel) comp).onPanelShown();
          } else {
            navigateTo("Dashboard"); 
          }
        } else if (comp instanceof TransactionsPanel) {
          ((TransactionsPanel) comp).onPanelShown();
        } else if (comp instanceof ReportsPanel) {
          ((ReportsPanel) comp).onPanelShown();
        } else if (comp instanceof SettingsPanel) {
          ((SettingsPanel) comp).onPanelShown();
        }
        break;
      }
    }
  }

  public void refreshSidePanelUserInfo() {
    if (sidePanel != null) {
      sidePanel.refreshUserInfo();
    }
  }

  public JPanel getContentPanelContainer() {
    return contentPanelContainer;
  }
}
