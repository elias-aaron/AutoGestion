/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.image.BufferedImage;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.NotificationDAO;
import dao.UserDAO;
import java.util.HashMap;
import java.util.Map;
import javax.swing.border.Border;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import models.User;
import services.SessionManager;
import services.NotificationService;
import java.util.Timer;
import java.util.TimerTask;

/**
 *
 * @author samsung
 */
public class DashboardFrame extends javax.swing.JFrame {
    private final DashboardListener dashboardListener;
    private String currentUserName = "";
private String currentUserEmail = "";
    private JPanel userPanel;
private boolean userPanelVisible = false;
private JPanel overlayPanel;
private JPopupMenu userPopupMenu;
private JMenuItem profileItem;
private JMenuItem settingsItem;
private JMenuItem logoutItem;
// Add this at the top with other class variables
private User currentUser;
    // Components
    private SidebarPanel sidebar;
    private JPanel mainContentPanel;
    private CardLayout contentCardLayout;
    private JPanel contentArea;
    private JLabel headerTitle;
    private JLabel headerSubtitle;
    private Map<String, JPanel> panelCache = new HashMap<>();
   private String currentPanelKey = "dashboard";
    // State

    private String activeMenuItem = "vehicles";
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(33, 99, 255); // Blue-600
    private final Color SUCCESS_COLOR = new Color(40, 167, 69); // Green for success buttons
    private final Color WARNING_COLOR = new Color(245, 158, 11); // Amber-500
    private final Color DESTRUCTIVE_COLOR = new Color(239, 68, 68); // Red-500
    private final Color BACKGROUND_COLOR = new Color(249, 250, 251); // Gray-50

    private final Color BORDER_COLOR = new Color(229, 231, 235); // Gray-200
    private final Color TEXT_COLOR = new Color(31, 41, 55); // Gray-800
    private final Color MUTED_COLOR = new Color(107, 114, 128); // Gray-500

    public interface DashboardListener {
    void onMenuItemSelected(String menuItem);
    void onLogoutRequested(); // This should close dashboard and open login
    void onExitRequested(); // Add this if you don't have it already
}
    private NotificationService notificationService;
    private NotificationPanel notificationPanel;
private Timer notificationTimer;
private JButton notificationBtn; // Add this to track the notification button
    
    /**
     * Creates new form DashboardFrame
     */
    public DashboardFrame(DashboardListener dashboardListener) {
    this.dashboardListener = dashboardListener;
    this.currentUserName = "";
    this.currentUserEmail = "";
    this.currentUser = null;
    setTaskbarIcon();
    // Initialize notification service first
    try {
        this.notificationService = new NotificationService();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Erreur d'initialisation des notifications", "Erreur", JOptionPane.ERROR_MESSAGE);
        this.notificationService = null; // Set to null if initialization fails
    }
    
    setupFrame();
    initializeComponents();
    setupLayout();
    
    // Only start scheduler if service was initialized successfully
    if (notificationService != null) {
        startNotificationScheduler();
    }
}
    private void setTaskbarIcon() {
    try {
        // Load your SVG icon (or fallback to PNG)
        ImageIcon icon = loadImageResource("resources/AutoGestion.svg", 32, 32);
        if (icon != null) {
            setIconImage(icon.getImage());
        } else {
            // Fallback: try loading PNG if SVG fails
            ImageIcon fallbackIcon = loadImageResource("resources/AutoGestion.png", 32, 32);
            if (fallbackIcon != null) {
                setIconImage(fallbackIcon.getImage());
            }
        }
    } catch (Exception e) {
        System.err.println("Failed to set taskbar icon: " + e.getMessage());
    }
}
    private void setupFrame() {
        setTitle("AutoGestion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1024, 768));
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
    // Create sidebar
    sidebar = new SidebarPanel(new SidebarPanel.SidebarListener() {
    @Override
    public void onMenuItemClicked(String menuItem) {
        if (dashboardListener != null) {
            dashboardListener.onMenuItemSelected(menuItem);
        }
        setActiveMenuItem(menuItem);
    }
    
    @Override
    public void onExitRequested() {
        // Show the exit panel instead of using JOptionPane
        setActiveMenuItem("exit");
    }
});
    
    // Create main content panel
    mainContentPanel = new JPanel(new BorderLayout());
    mainContentPanel.setBackground(BACKGROUND_COLOR);
    
    // Create header
    JPanel header = createHeader();
    mainContentPanel.add(header, BorderLayout.NORTH);
    
    // Create content area with CardLayout
    contentCardLayout = new CardLayout();
    contentArea = new JPanel(contentCardLayout);
    contentArea.setBackground(BACKGROUND_COLOR);
    
    // Create all content panels
    createContentPanels();
    
    // Wrap content area with padding
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setBorder(new EmptyBorder(24, 32, 24, 32));
    contentWrapper.setBackground(BACKGROUND_COLOR);
    contentWrapper.add(contentArea, BorderLayout.CENTER);
    
    mainContentPanel.add(contentWrapper, BorderLayout.CENTER);
    
    // Set default view to dashboard - FIXED
    contentCardLayout.show(contentArea, "dashboard");
    sidebar.setActiveMenuItem("dashboard");
    updateHeaderSubtitle("dashboard");
}
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(16, 32, 16, 32)
        ));

        // Left side - Logo and App Title
        JPanel leftPanel = createHeaderLeftSection();
        header.add(leftPanel, BorderLayout.WEST);

        // Right side - User Info
        JPanel rightPanel = createHeaderRightSection();
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createHeaderLeftSection() {
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);

        // Logo with fallback
        JLabel logoLabel = createLogoLabel();
        leftPanel.add(logoLabel);

        // App title section
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(new EmptyBorder(0, 16, 0, 0));

        headerTitle = new JLabel("AutoGestion");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerTitle.setForeground(PRIMARY_COLOR);

        headerSubtitle = new JLabel("Tableau de bord");
        headerSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        headerSubtitle.setForeground(MUTED_COLOR);

        titlePanel.add(headerTitle);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(headerSubtitle);
        
        leftPanel.add(titlePanel);
        return leftPanel;
    }

    

    private ImageIcon loadImageResource(String path, int width, int height) {
        try {

            java.net.URL imgURL = getClass().getClassLoader().getResource(path); // Match SidebarPanel's approach

            if (imgURL != null) {
                if (path.toLowerCase().endsWith(".svg")) {
                    FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);

                    return new ImageIcon(svgIcon.getImage()); // Convert to ImageIcon
                } else {
                    ImageIcon icon = new ImageIcon(imgURL);
                    if (icon.getIconWidth() != width || icon.getIconHeight() != height) {
                        Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaledImage);
                    }
                    return icon;
                }
            }

            // Fallback to PNG
            String pngPath = path.replace(".svg", ".png");
            java.net.URL pngUrl = getClass().getClassLoader().getResource(pngPath);
            if (pngUrl != null) {
                ImageIcon icon = new ImageIcon(pngUrl);
                if (icon.getIconWidth() != width || icon.getIconHeight() != height) {
                    Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
                return icon;
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
        return null;
    }

    private JLabel createLogoLabel() {
        String logoPath = "resources/AutoGestion.svg"; // Match SidebarPanel's path format
        int logoWidth = 50;
        int logoHeight = 50;
        
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = loadImageResource(logoPath, logoWidth, logoHeight);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        } else {
            logoLabel.setText("AGP");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            logoLabel.setForeground(PRIMARY_COLOR);
            logoLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2, true),
                new EmptyBorder(4, 8, 4, 8)
            ));
        }
        
        logoLabel.setBorder(new EmptyBorder(0, 0, 0, 16));
        return logoLabel;
    }

    private JPanel createHeaderRightSection() {
    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
    rightPanel.setBackground(Color.WHITE);
    rightPanel.setName("rightPanel");
    
    // Notification bell - store reference in class variable
    notificationBtn = new JButton(); // Now using class variable
    Icon bellIcon = loadImageResource("resources/icons/bell.svg", 30, 30);
    if (bellIcon != null) {
        notificationBtn.setIcon(bellIcon);
    } else {
        notificationBtn.setText("🔔");
    }
    notificationBtn.setBorder(new EmptyBorder(4, 4, 4, 4));
    notificationBtn.setContentAreaFilled(false);
    notificationBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    notificationBtn.addActionListener(e -> showNotifications());
    rightPanel.add(notificationBtn);

    // Add badge for unread notifications
    updateNotificationBadge(notificationBtn);
    
    // User icon with circular border - make it accessible for updates
    JLabel userIconLabel = createUserAvatarLabel();
    rightPanel.add(userIconLabel);

    // User name display
    JLabel userLabel = new JLabel(currentUserName.isEmpty() ? "Non connecté" : currentUserName);
    userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    userLabel.setForeground(MUTED_COLOR);
    userLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    userLabel.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            showUserPopupMenu(userLabel);
        }
    });
    rightPanel.add(userLabel);

    return rightPanel;
}
    // Create a separate method for the user avatar label with circular border
private JLabel createUserAvatarLabel() {
    JLabel avatarLabel = new JLabel();
    avatarLabel.setName("headerAvatar"); // Add name for easy identification
    avatarLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    avatarLabel.setBorder(new EmptyBorder(0, 0, 0, 8));
    
    // Set larger size for the avatar (48x48 instead of 40x40)
    avatarLabel.setPreferredSize(new Dimension(48, 48));
    avatarLabel.setMinimumSize(new Dimension(48, 48));
    avatarLabel.setMaximumSize(new Dimension(48, 48));
    
    // Set initial avatar
    updateAvatarImage(avatarLabel);
    
    avatarLabel.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            showUserPopupMenu(avatarLabel);
        }
        
        // REMOVED the mouseEntered and mouseExited methods
        // This will prevent the blue border from appearing on hover
    });
    
    return avatarLabel;
}
public void updateAvatarImage(JLabel avatarLabel) {
    if (avatarLabel == null) {
        // Find the avatar label if not provided
        avatarLabel = findHeaderAvatarLabel();
        if (avatarLabel == null) return;
    }
    
    try {
        ImageIcon avatarIcon = null;
        boolean usingCustomAvatar = false;
        
        // Load avatar from database BLOB if available
        if (currentUser != null) {
            try {
                UserDAO userDAO = new UserDAO();
                byte[] avatarData = userDAO.getUserAvatar(currentUser.getId());
                
                if (avatarData != null && avatarData.length > 0) {
                    // Convert byte array to ImageIcon
                    avatarIcon = new ImageIcon(avatarData);
                    
                    // Scale and make circular
                    Image scaledImage = avatarIcon.getImage().getScaledInstance(44, 44, Image.SCALE_SMOOTH);
                    avatarIcon = new ImageIcon(scaledImage);
                    avatarIcon = createCircularImageIcon(avatarIcon, 44);
                    usingCustomAvatar = true;
                }
            } catch (Exception e) {
                System.err.println("Error loading avatar from database: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Use default icon if no custom avatar
        if (!usingCustomAvatar) {
            ImageIcon defaultIcon = loadImageResource("resources/icons/user-icon.svg", 44, 44);
            if (defaultIcon != null) {
                avatarIcon = createCircularImageIcon(defaultIcon, 44);
            } else {
                // Final fallback - circular text placeholder
                avatarIcon = createCircularTextIcon("👤", 44);
            }
        }
        
        avatarLabel.setIcon(avatarIcon);
        avatarLabel.revalidate();
        avatarLabel.repaint();
        
    } catch (Exception ex) {
        System.err.println("Error updating avatar image: " + ex.getMessage());
        ex.printStackTrace();
        
        // Fallback to default icon on error
        try {
            ImageIcon defaultIcon = loadImageResource("resources/icons/user-icon.svg", 44, 44);
            if (defaultIcon != null) {
                avatarLabel.setIcon(createCircularImageIcon(defaultIcon, 44));
            }
        } catch (Exception e) {
            // Last resort fallback
            avatarLabel.setIcon(createCircularTextIcon("👤", 44));
        }
    }
}
private ImageIcon createCircularImageIcon(ImageIcon originalIcon, int diameter) {
    int size = diameter;
    BufferedImage circularImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = circularImage.createGraphics();
    
    // Enable anti-aliasing for smooth edges
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    
    // First, create the circular mask
    java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Float(0, 0, size, size);
    
    // Draw the image with circular clipping
    g2.setClip(circle);
    
    // Draw the image properly - ensure it's loaded and valid
    if (originalIcon != null && originalIcon.getImage() != null) {
        // Draw the image to fill the circle
        g2.drawImage(originalIcon.getImage(), 0, 0, size, size, null);
    } else {
        // Fallback: draw a colored background if image is null
        g2.setColor(Color.LIGHT_GRAY);
        g2.fill(circle);
    }
    
    // Remove the clip to draw the border
    g2.setClip(null);
    
    // Draw circular border
    g2.setColor(new Color(0xE5E7EB)); // Light gray border
    g2.setStroke(new BasicStroke(2f));
    g2.draw(circle);
    
    g2.dispose();
    
    return new ImageIcon(circularImage);
}
private ImageIcon createCircularTextIcon(String text, int diameter) {
    int size = diameter;
    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = image.createGraphics();
    
    // Enable anti-aliasing
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    
    // Draw circular background
    g2.setColor(new Color(0xF3F4F6)); // Light gray background
    g2.fillOval(0, 0, size, size);
    
    // Draw circular border
    g2.setColor(new Color(0xE5E7EB)); // Light gray border
    g2.setStroke(new BasicStroke(2f));
    g2.drawOval(1, 1, size - 3, size - 3);
    
    // Draw text
    g2.setColor(new Color(0x6B7280)); // Gray text
    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20)); // Larger font
    
    FontMetrics fm = g2.getFontMetrics();
    int textWidth = fm.stringWidth(text);
    int textHeight = fm.getAscent();
    
    g2.drawString(text, (size - textWidth) / 2, (size + textHeight) / 2 - 4);
    g2.dispose();
    
    return new ImageIcon(image);
}
private JLabel findHeaderAvatarLabel() {
    // Check main content panel first
    Component[] components = mainContentPanel.getComponents();
    for (Component comp : components) {
        if (comp instanceof JPanel) {
            JPanel header = (JPanel) comp;
            JLabel avatarLabel = findAvatarLabelInPanel(header);
            if (avatarLabel != null) return avatarLabel;
        }
    }
    
    // If not found, check all components recursively
    return findAvatarLabelRecursively(this);
}
private JLabel findAvatarLabelInPanel(Container container) {
    for (Component comp : container.getComponents()) {
        if (comp instanceof JLabel && "headerAvatar".equals(comp.getName())) {
            return (JLabel) comp;
        }
        if (comp instanceof Container) {
            JLabel found = findAvatarLabelInPanel((Container) comp);
            if (found != null) return found;
        }
    }
    return null;
}

private JLabel findAvatarLabelRecursively(Container container) {
    for (Component comp : container.getComponents()) {
        if (comp instanceof JLabel && "headerAvatar".equals(comp.getName())) {
            return (JLabel) comp;
        }
        if (comp instanceof Container) {
            JLabel found = findAvatarLabelRecursively((Container) comp);
            if (found != null) return found;
        }
    }
    return null;
}

public void refreshHeaderAvatar() {
    SwingUtilities.invokeLater(() -> {
        try {
            // Reload the current user data to get updated avatar
            if (currentUser != null) {
                UserDAO userDAO = new UserDAO();
                User updatedUser = userDAO.getUserById(currentUser.getId());
                if (updatedUser != null) {
                    currentUser = updatedUser; // Update the current user object
                }
            }
            
            // Update the avatar image
            JLabel avatarLabel = findHeaderAvatarLabel();
            if (avatarLabel != null) {
                updateAvatarImage(avatarLabel);
            }
            
        } catch (Exception e) {
            System.err.println("Error refreshing header avatar: " + e.getMessage());
            e.printStackTrace();
        }
    });
}
private void updateNotificationBadge(JButton notificationBtn) {
    try {
        if (currentUser != null) {
            NotificationDAO notificationDAO = new NotificationDAO();
            int unreadCount = notificationDAO.getUnreadCount(currentUser.getId());
            
            // Always reset the button to its default state
            notificationBtn.setText("");
            notificationBtn.setBackground(null);
            notificationBtn.setOpaque(false);
            notificationBtn.setBorder(new EmptyBorder(4, 4, 4, 4));
            
            // Just restore the bell icon (no badge)
            Icon bellIcon = loadImageResource("resources/icons/bell.svg", 24, 24);
            if (bellIcon != null) {
                notificationBtn.setIcon(bellIcon);
            } else {
                notificationBtn.setText("🔔");
            }
            
            // Optional: You could change the icon color or add a tooltip instead of a badge
            if (unreadCount > 0) {
                notificationBtn.setToolTipText(unreadCount + " notifications non lues");
                // Optionally change the icon to a different color if you have one
                // Icon activeBellIcon = loadImageResource("resources/icons/bell-active.svg", 24, 24);
                // if (activeBellIcon != null) {
                //     notificationBtn.setIcon(activeBellIcon);
                // }
            } else {
                notificationBtn.setToolTipText("Aucune nouvelle notification");
            }
        }
    } catch (Exception e) {

        // Restore default icon on error
        Icon bellIcon = loadImageResource("resources/icons/bell.svg", 24, 24);
        if (bellIcon != null) {
            notificationBtn.setIcon(bellIcon);
        }
        notificationBtn.setText("");
    }
}
private void showNotifications() {
    try {
        if (currentUser == null) return;
        
        // Create notification panel if it doesn't exist
        if (notificationPanel == null) {
            notificationPanel = new NotificationPanel(currentUser, this);
        } else {
            notificationPanel.refreshNotifications();
        }
        
        // Show as popup
        notificationPanel.showPopup(notificationBtn);
        
    } catch (Exception e) {

        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "Erreur lors de l'affichage des notifications", 
            "Erreur", 
            JOptionPane.ERROR_MESSAGE);
    }
}
private void showUserPopupMenu(Component invoker) {
    if (userPopupMenu == null) {
        createUserPopupMenu();
    }
    userPopupMenu.show(invoker, 0, invoker.getHeight());
}

private void createUserPopupMenu() {
    userPopupMenu = new JPopupMenu();
    userPopupMenu.setBackground(Color.WHITE);
    userPopupMenu.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
    
    updateUserPopupMenu();
}

private void updateUserPopupMenu() {
    userPopupMenu.removeAll();
    
    // User info panel
    JPanel userInfoPanel = new JPanel();
    userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
    userInfoPanel.setBackground(Color.WHITE);
    userInfoPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
    
    JLabel nameLabel = new JLabel(currentUserName);
    nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    nameLabel.setForeground(TEXT_COLOR);
    
    JLabel emailLabel = new JLabel(currentUserEmail);
    emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    emailLabel.setForeground(MUTED_COLOR);
    
    userInfoPanel.add(nameLabel);
    userInfoPanel.add(Box.createVerticalStrut(5));
    userInfoPanel.add(emailLabel);
    
    // Separator
    JSeparator separator = new JSeparator();
    separator.setForeground(BORDER_COLOR);
    
    // Create menu items using class variables
    profileItem = createPopupMenuItem("Profil", "resources/icons/user.svg");
    settingsItem = createPopupMenuItem("Paramètres", "resources/icons/setting.svg");
    logoutItem = createPopupMenuItem("Déconnexion", "resources/icons/trace.svg");
    
    logoutItem.setForeground(DESTRUCTIVE_COLOR);
    
    // Add action listeners
    profileItem.addActionListener(e -> {
        setActiveMenuItem("profile");
        userPopupMenu.setVisible(false);
    });
    
    settingsItem.addActionListener(e -> {
    setActiveMenuItem("settings");
    userPopupMenu.setVisible(false);
});
    
    logoutItem.addActionListener(e -> {
    userPopupMenu.setVisible(false);
    
    // Confirm logout
    int result = JOptionPane.showConfirmDialog(
        DashboardFrame.this,
        "Êtes-vous sûr de vouloir vous déconnecter?",
        "Confirmation de déconnexion",
        JOptionPane.YES_NO_OPTION
    );
    
    if (result == JOptionPane.YES_OPTION) {
        // Clear session data
        if (currentUser != null) {
            try {
                UserDAO userDAO = new UserDAO();
                userDAO.deleteUserSession(currentUser.getId());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        SessionManager.clearSession();
        
        // Close dashboard and open login
        DashboardFrame.this.setVisible(false);
        DashboardFrame.this.dispose();
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
});
    
    // Add to popup menu
    userPopupMenu.add(userInfoPanel);
    userPopupMenu.add(separator);
    userPopupMenu.add(profileItem);
    userPopupMenu.add(settingsItem);
    userPopupMenu.add(logoutItem);
    
    userPopupMenu.pack();
}

private JMenuItem createPopupMenuItem(String text, String iconPath) {
    JMenuItem item = new JMenuItem(text);
    item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    item.setBackground(Color.WHITE);
    item.setBorder(new EmptyBorder(8, 10, 8, 10));
    
    // Add icon if available
    ImageIcon icon = loadImageResource(iconPath, 16, 16);
    if (icon != null) {
        item.setIcon(icon);
    }
    
    // Hover effect
    item.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            item.setBackground(new Color(249, 250, 251));
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            item.setBackground(Color.WHITE);
        }
    });
    
    return item;
}


private JPanel createProfilePanel() {
    if (currentUser != null) {
        return new ProfilePanel(currentUser,this);
    } else {
        // Load user data if not already loaded
        try {
            UserDAO userDAO = new UserDAO();
            currentUser = userDAO.getUserByEmail(currentUserEmail);
            if (currentUser != null) {
                return new ProfilePanel(currentUser,this);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Show empty state
        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(BACKGROUND_COLOR);
        JLabel messageLabel = new JLabel("Chargement du profil...");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        messageLabel.setForeground(MUTED_COLOR);
        emptyPanel.add(messageLabel);
        return emptyPanel;
    }
}


private void updateHeaderAvatar() {
    try {
        JLabel avatarLabel = findHeaderAvatarLabel();
        if (avatarLabel != null && currentUser != null) {
            updateAvatarImage(avatarLabel);
        }
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}

private JPanel createSettingsPanel() {
    return new ParametresPanel(this, this);
}
    
    
    private void createContentPanels() {
    // Create initial panels
    contentArea.add(createDashboardPanel(), "dashboard");
    contentArea.add(createGestionVoituresPanel(), "vehicles");
    contentArea.add(createSortieVoituresPanel(), "vehicle-checkout");
    contentArea.add(createAlertsPanel(), "alertsPanel");
    contentArea.add(createControlleTechniquePanel(), "controleTechnique");
    contentArea.add(createGestionDesContratsPanel(), "contracts");
    contentArea.add(createExitPanel(), "exit");
    contentArea.add(new JPanel(), "profile"); // Empty placeholder for profile
    contentArea.add(createSettingsPanel(), "settings"); // Add settings panel
}
    // Create factory methods for each panel
    private JPanel createGestionVoituresPanel() {
        GestionVoituresPanel panel = new GestionVoituresPanel(this);
        panelCache.put("vehicles", panel);
        return panel;
    }
    
    private JPanel createSortieVoituresPanel() {
        SortieVoituresPanel panel = new SortieVoituresPanel(this);
        panelCache.put("vehicle-checkout", panel);
        return panel;
    }
    
    private JPanel createAlertsPanel() {
        AlertsPanel panel = new AlertsPanel(this);
        panelCache.put("alertsPanel", panel);
        return panel;
    }
    
    private JPanel createControlleTechniquePanel() {
        ControlleTechniquePanel panel = new ControlleTechniquePanel(this);
        panelCache.put("controleTechnique", panel);
        return panel;
    }
    
    private JPanel createGestionDesContratsPanel() {
        GestionDesContratsPanel panel = new GestionDesContratsPanel(e -> showMainMenu(), this);
        panelCache.put("contracts", panel);
        return panel;
    }
    private void showMainMenu() {
    CardLayout cl = (CardLayout) contentArea.getLayout();
    cl.show(contentArea, "mainMenu"); // Replace "mainMenu" with the actual name of your main menu panel
}
    private JPanel createDashboardPanel() {
    DashboardPanel panel = new DashboardPanel(this);
    panelCache.put("dashboard", panel);
    return panel;
}
    
    private JPanel createExitPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(BACKGROUND_COLOR);
    panel.setBorder(new EmptyBorder(40, 40, 40, 40));
    
    // Main content panel
    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setBackground(BACKGROUND_COLOR);
    contentPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
        new EmptyBorder(40, 40, 40, 40)
    ));
    contentPanel.setMaximumSize(new Dimension(500, 400));
    
    // Warning icon
    JLabel warningIcon = new JLabel();
    Icon warningSvg = loadImageResource("resources/icons/trace.svg", 64, 64);
    if (warningSvg != null) {
        warningIcon.setIcon(warningSvg);
    } else {
        warningIcon.setText("⚠️");
        warningIcon.setFont(new Font("Segoe UI", Font.PLAIN, 48));
    }
    warningIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
    warningIcon.setForeground(WARNING_COLOR);
    
    // Title
    JLabel titleLabel = new JLabel("Quitter l'application");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(TEXT_COLOR);
    titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    titleLabel.setBorder(new EmptyBorder(20, 0, 10, 0));
    
    // Message
    JLabel messageLabel = new JLabel("<html><center>Êtes-vous sûr de vouloir quitter AutoGestion ?<br>Toutes les données non enregistrées seront perdues.</center></html>");
    messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    messageLabel.setForeground(MUTED_COLOR);
    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    messageLabel.setBorder(new EmptyBorder(0, 0, 30, 0));
    
    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
    buttonPanel.setBackground(BACKGROUND_COLOR);
    buttonPanel.setMaximumSize(new Dimension(400, 60));
    
    // Create rounded borders with 10px radius
    Border roundedCancelBorder = new RoundedBorder(10, BORDER_COLOR, 1);
    Border roundedConfirmBorder = new RoundedBorder(10, DESTRUCTIVE_COLOR, 1);
    
    // Add padding to the borders
    Border paddedCancelBorder = BorderFactory.createCompoundBorder(
        roundedCancelBorder,
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    );
    
    Border paddedConfirmBorder = BorderFactory.createCompoundBorder(
        roundedConfirmBorder,
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    );
    
    // Cancel button
    JButton cancelButton = new JButton("Annuler");
    cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    cancelButton.setPreferredSize(new Dimension(120, 45));
    cancelButton.setBackground(Color.WHITE);
    cancelButton.setForeground(MUTED_COLOR);
    cancelButton.setBorder(paddedCancelBorder);
    cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    cancelButton.setOpaque(true); // Make sure it's opaque
    cancelButton.setContentAreaFilled(true); // Fill content area
    cancelButton.addActionListener(e -> {
        // Return to dashboard
        setActiveMenuItem("dashboard");
    });
    
    // Confirm button - FIXED: Make it non-opaque and use custom painting
    JButton confirmButton = new JButton("Quitter");
    confirmButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    confirmButton.setPreferredSize(new Dimension(120, 45));
    confirmButton.setForeground(Color.RED);
    confirmButton.setBorder(paddedConfirmBorder);
    confirmButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    confirmButton.setOpaque(false); // Make it non-opaque to show the border
    confirmButton.setContentAreaFilled(false); // Don't fill content area automatically
    confirmButton.addActionListener(e -> {
    // Close the application completely
    System.exit(0);
});
    
    // Custom painting for the confirm button to show background color
    confirmButton.addHierarchyListener(e -> {
        if (confirmButton.isShowing()) {
            confirmButton.repaint();
        }
    });
    
    // Add hover effects
    cancelButton.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            cancelButton.setBackground(new Color(249, 250, 251));
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            cancelButton.setBackground(Color.WHITE);
        }
    });
    
    confirmButton.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            confirmButton.repaint(); // Repaint on hover
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            confirmButton.repaint(); // Repaint on exit
        }
    });
    
    buttonPanel.add(cancelButton);
    buttonPanel.add(confirmButton);
    
    // Add components to content panel
    contentPanel.add(warningIcon);
    contentPanel.add(titleLabel);
    contentPanel.add(messageLabel);
    contentPanel.add(buttonPanel);
    
    // Center the content panel
    JPanel centerWrapper = new JPanel(new GridBagLayout());
    centerWrapper.setBackground(BACKGROUND_COLOR);
    centerWrapper.add(contentPanel);
    
    panel.add(centerWrapper, BorderLayout.CENTER);
    
    return panel;
}

// Updated RoundedBorder class to support filled backgrounds
private class RoundedBorder implements Border {
    private int radius;
    private Color color;
    private int thickness;
    private boolean fill;

    public RoundedBorder(int radius, Color color, int thickness) {
        this(radius, color, thickness, false);
    }

    public RoundedBorder(int radius, Color color, int thickness, boolean fill) {
        this.radius = radius;
        this.color = color;
        this.thickness = thickness;
        this.fill = fill;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (fill && c instanceof AbstractButton) {
            AbstractButton button = (AbstractButton) c;
            // Fill the background
            g2.setColor(DESTRUCTIVE_COLOR);
            g2.fillRoundRect(x, y, width, height, radius, radius);
        }
        
        // Draw the border
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x + thickness/2, y + thickness/2, width - thickness, height - thickness, radius, radius);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(radius + thickness, radius + thickness, radius + thickness, radius + thickness);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
    
    
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);
    }
    
   // Update the setCurrentUser method to refresh the avatar
public void setCurrentUser(User user) {
    this.currentUser = user;
    this.currentUserName = user.getName();
    this.currentUserEmail = user.getEmail();
    updateUserDisplay();
    updateHeaderAvatar(); // This will update the circular avatar
    
    // Generate notifications automatically when user logs in

    // Update the settings panel if it exists in the cache
    if (panelCache.containsKey("settings")) {
        JPanel settingsPanel = panelCache.get("settings");
        if (settingsPanel instanceof ParametresPanel) {
            // Handle settings panel update if needed
        }
    }
}
   public User getCurrentUser() {
    return this.currentUser;
}
    
   public void setActiveMenuItem(String menuItem) {
    this.activeMenuItem = menuItem;
    sidebar.setActiveMenuItem(menuItem);
    updateHeaderSubtitle(menuItem);
    
    if ("profile".equals(menuItem)) {
        // Remove old panel and create new ProfilePanel
        if (panelCache.containsKey("profile")) {
            contentArea.remove(panelCache.get("profile"));
            panelCache.remove("profile");
        }
        
        JPanel profilePanel = createProfilePanel();
        contentArea.add(profilePanel, "profile");
        panelCache.put("profile", profilePanel);
        
        // Show the panel immediately
        contentCardLayout.show(contentArea, "profile");
    }
    else if (!"exit".equals(menuItem) && !"settings".equals(menuItem)) {
        // Remove the old panel from cache and content area for dynamic panels
        if (panelCache.containsKey(menuItem)) {
            contentArea.remove(panelCache.get(menuItem));
            panelCache.remove(menuItem);
        }
        
        // Create and add a fresh instance of the panel
        JPanel newPanel = createNewPanelInstance(menuItem);
        contentArea.add(newPanel, menuItem);
        panelCache.put(menuItem, newPanel);
    }
    
    // Show the panel
    contentCardLayout.show(contentArea, menuItem);
    currentPanelKey = menuItem;
    
    // Revalidate and repaint to ensure UI updates
    contentArea.revalidate();
    contentArea.repaint();
}
    private JPanel createNewPanelInstance(String menuItem) {
    switch (menuItem) {
        case "dashboard":
            return createDashboardPanel();
        case "vehicles":
            return new GestionVoituresPanel(this);
        case "vehicle-checkout":
            return new SortieVoituresPanel(this);
        case "alertsPanel":
            return new AlertsPanel(this);
        case "controleTechnique":
            return new ControlleTechniquePanel(this);
        case "contracts":
            return new GestionDesContratsPanel(e -> showMainMenu(), this);
        case "profile":
            return createProfilePanel();
        case "settings":
            return createSettingsPanel(); // This will now return the ParametresPanel
        case "exit":
            return createExitPanel();
        default:
            return createDashboardPanel();
    }
}
    public void showDashboardPanel() {
    contentCardLayout.show(contentArea, "dashboard");
    setActiveMenuItem("dashboard"); // This will update the sidebar
    
    // Refresh the dashboard data
    Component[] components = contentArea.getComponents();
    for (Component comp : components) {
        if (comp instanceof DashboardPanel) {
            ((DashboardPanel) comp).refreshDashboard();
            break;
        }
    }
}
   private void updateHeaderSubtitle(String menuItem) {
    switch (menuItem) {
        case "dashboard":
            headerSubtitle.setText("Tableau de bord");
            break;
        case "vehicles":
            headerSubtitle.setText("Gestion des Voitures");
            break;
        case "vehicle-checkout":
            headerSubtitle.setText("Gestion Sortie des Voitures");
            break;
        case "alertsPanel":
            headerSubtitle.setText("Gestion des Alertes");
            break;
        case "controleTechnique":
            headerSubtitle.setText("Gestion des Contrôles Techniques");
            break;
        case "contracts":
            headerSubtitle.setText("Gestion des Contrats");
            break;
        case "exit":
            headerSubtitle.setText("Déconnexion");
            break;
        case "profile":
            headerSubtitle.setText("Mon Profil");
            break;
        case "settings":
            headerSubtitle.setText("Paramètres"); // This will show when settings is selected
            break;
        default:
            headerSubtitle.setText("Tableau de bord");
            break;
    }
}
    
    public void reset() {
    activeMenuItem = "dashboard";
    setActiveMenuItem("dashboard");
}
    public void showAlertsPanel() {
    setActiveMenuItem("alertsPanel");
}

public void showVehiclesPanel() {
    setActiveMenuItem("vehicles");
}

public void showInspectionsPanel() {
    setActiveMenuItem("controleTechnique");
}
public void showGestionVoituresPanel() {
    contentCardLayout.show(contentArea, "vehicles");
    setActiveMenuItem("vehicles"); // This will update the sidebar
    // Refresh the GestionVoituresPanel table
    Component[] components = contentArea.getComponents();
    for (Component comp : components) {
        if (comp instanceof GestionVoituresPanel) {
            ((GestionVoituresPanel) comp).refreshTable();
            break;
        }
    }
}

public void showAlertsPanel2() {
    contentCardLayout.show(contentArea, "alertsPanel");
    setActiveMenuItem("alertsPanel"); // This will update the sidebar
}
public void showControlleTechniquePanel() {
        contentCardLayout.show(contentArea, "controleTechnique");
    setActiveMenuItem("controleTechnique"); // This will update the sidebar
    }
    public void showContractsPanel() {
    contentCardLayout.show(contentArea, "contracts");
    setActiveMenuItem("contracts");
}       
    public void showSortieVoituresPanel() {
    contentCardLayout.show(contentArea, "vehicle-checkout");
    setActiveMenuItem("vehicle-checkout");
    
}
    
    private void updateUserDisplay() {
    // Update the user label in header
    Component[] components = mainContentPanel.getComponents();
    for (Component comp : components) {
        if (comp instanceof JPanel) {
            JPanel header = (JPanel) comp;
            Component[] headerComps = header.getComponents();
            for (Component headerComp : headerComps) {
                if (headerComp instanceof JPanel && "rightPanel".equals(headerComp.getName())) {
                    JPanel rightPanel = (JPanel) headerComp;
                    Component[] rightComps = rightPanel.getComponents();
                    for (Component rightComp : rightComps) {
                        if (rightComp instanceof JLabel && !(rightComp instanceof JLabel && ((JLabel) rightComp).getIcon() != null)) {
                            ((JLabel) rightComp).setText(currentUserName);
                            break;
                        }
                    }
                    break;
                }
            }
            break;
        }
    }
    
    // Update user popup menu if it exists
    if (userPopupMenu != null) {
        updateUserPopupMenu();
    }
}
    // In DashboardFrame class, add this method:
public DashboardListener getDashboardListener() {
    return this.dashboardListener;
}
// Call this method whenever a backup operation is completed
public void logBackupOperation() {
    ParametresPanel.logBackup();
    JOptionPane.showMessageDialog(this, 
        "Sauvegarde effectuée avec succès à " + new SimpleDateFormat("HH:mm").format(new Date()),
        "Sauvegarde", 
        JOptionPane.INFORMATION_MESSAGE);
}

// Call this method whenever an update is installed
public void logApplicationUpdate() {
    ParametresPanel.logUpdate();
    JOptionPane.showMessageDialog(this, 
        "Mise à jour appliquée avec succès", 
        "Mise à jour", 
        JOptionPane.INFORMATION_MESSAGE);
}
private void startNotificationScheduler() {
    notificationTimer = new Timer(true); // Use daemon thread
    
    // Schedule daily notifications at 9:00 AM
    TimerTask dailyTask = new TimerTask() {
        @Override
        public void run() {
            generateAllNotifications();
        }
    };
    
    // Schedule immediate generation on startup, then daily at 9:00 AM
    notificationTimer.schedule(dailyTask, 0, 24 * 60 * 60 * 1000); // Run now, then every 24 hours
    
    // Also schedule every 30 minutes for real-time updates
    TimerTask realtimeTask = new TimerTask() {
        @Override
        public void run() {
            checkRealTimeNotifications();
        }
    };
    notificationTimer.schedule(realtimeTask, 0, 30 * 60 * 1000); // Every 30 minutes
}
private void generateAllNotifications() {
    if (currentUser != null && notificationService != null) {
        try {
            // ✅ Use the NEW method that gets data from dashboard
            notificationService.generateDashboardSummaryNotifications(currentUser.getId());
            
            // Update badge count
            SwingUtilities.invokeLater(() -> {
                updateNotificationBadge(notificationBtn);
            });
            
        } catch (Exception e) {

        }
    }
}

private void checkRealTimeNotifications() {
    if (currentUser != null && notificationService != null) {
        try {
            // Check for urgent notifications (contracts expiring today)
            notificationService.generateContractNotifications(currentUser.getId());
            
            // Update badge count
            SwingUtilities.invokeLater(() -> {
                updateNotificationBadge(notificationBtn);
            });
            
        } catch (Exception e) {

        }
    }
}
public void updateUserName(String newName) {
    this.currentUserName = newName;
    this.currentUser.setName(newName); // Also update the user object
    
    // Update the header display
    updateUserDisplay();
    
    // Update the popup menu if it exists
    if (userPopupMenu != null) {
        updateUserPopupMenu();
    }
}
public void refreshUserData() {
    try {
        if (currentUser != null) {
            UserDAO userDAO = new UserDAO();
            User updatedUser = userDAO.getUserById(currentUser.getId());
            if (updatedUser != null) {
                currentUser = updatedUser;
                currentUserName = updatedUser.getName();
                currentUserEmail = updatedUser.getEmail();
                
                // Update all user-related displays
                updateUserDisplay();
                updateHeaderAvatar();
                
                if (userPopupMenu != null) {
                    updateUserPopupMenu();
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    /**
     * @param args the command line arguments
     */
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // Set FlatLaf look and feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {

        }
        
        SwingUtilities.invokeLater(() -> {
            DashboardFrame frame = new DashboardFrame(new DashboardListener() {
                @Override
                public void onMenuItemSelected(String menuItem) {

                }
                
                @Override
                public void onLogoutRequested() {

                    System.exit(0);
                }
                @Override
            public void onExitRequested() {
                System.exit(0);
            }
            });
            
            frame.setVisible(true);
        });
    }

    // Variables declaration - do not modify                     
    // End of variables declaration                   
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

