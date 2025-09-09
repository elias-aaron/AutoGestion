/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.NotificationDAO;
import models.Notification;
import models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author samsung
 */
public class NotificationPanel extends javax.swing.JPanel {
    private NotificationDAO notificationDAO;
    private User currentUser;
    private DashboardFrame dashboardFrame;
    private JDialog popupDialog;
    
    // Colors using FlatLaf style
    private final Color BACKGROUND_COLOR = UIManager.getColor("Panel.background");
    private final Color FOREGROUND_COLOR = UIManager.getColor("Label.foreground");
    private final Color SECONDARY_COLOR = UIManager.getColor("Label.disabledForeground");
    private final Color BORDER_COLOR = UIManager.getColor("Component.borderColor");
    private final Color ACCENT_COLOR = UIManager.getColor("Component.focusColor");
    /**
     * Creates new form NotificationPanel
     */
    public NotificationPanel(User user, DashboardFrame dashboardFrame) {
        this.currentUser = user;
        this.dashboardFrame = dashboardFrame;
        
        try {
            this.notificationDAO = new NotificationDAO();
            initCustomComponents();
            loadNotifications();
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les notifications");
        }
    }
    
    
    /**
     * Show this panel as a popup relative to a component
     */
    public void showPopup(Component invoker) {
        if (popupDialog == null) {
            createPopupDialog();
        }
        
        // Position the dialog to the left of the invoker component
        Point location = invoker.getLocationOnScreen();
        int x = location.x - popupDialog.getWidth() + invoker.getWidth();
        int y = location.y + invoker.getHeight();
        
        // Ensure the popup stays on screen
        Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
        
        if (x < screenBounds.x) {
            x = screenBounds.x;
        }
        if (y + popupDialog.getHeight() > screenBounds.y + screenBounds.height) {
            y = screenBounds.y + screenBounds.height - popupDialog.getHeight();
        }
        
        popupDialog.setLocation(x, y);
        popupDialog.setVisible(true);
        loadNotifications(); // Refresh notifications when shown
    }
    
    /**
     * Hide the popup
     */
    public void hidePopup() {
        if (popupDialog != null && popupDialog.isVisible()) {
            popupDialog.setVisible(false);
        }
    }
    
    private void createPopupDialog() {
        // Create a undecorated dialog for the popup effect
        popupDialog = new JDialog(dashboardFrame, false);
        popupDialog.setUndecorated(true);
        popupDialog.getContentPane().setLayout(new BorderLayout());
        
        // Create a rounded panel wrapper
        RoundedPanel roundedPanel = new RoundedPanel(12);
        roundedPanel.setLayout(new BorderLayout());
        roundedPanel.setBackground(BACKGROUND_COLOR);
        roundedPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        
        // Add the notification panel to the rounded wrapper
        roundedPanel.add(this, BorderLayout.CENTER);
        
        // Add the rounded panel to the dialog
        popupDialog.getContentPane().add(roundedPanel, BorderLayout.CENTER);
        
        // Set size for the popup - compact and modern
        popupDialog.setSize(380, 420);
        
        // Add focus listener to close when focus is lost
        popupDialog.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                hidePopup();
            }
        });
        
        // Add escape key listener to close the popup
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
            .addKeyEventDispatcher(new KeyEventDispatcher() {
                @Override
                public boolean dispatchKeyEvent(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE && 
                        popupDialog.isVisible()) {
                        hidePopup();
                        return true;
                    }
                    return false;
                }
            });
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(0, 8));
        setBackground(BACKGROUND_COLOR);
        setPreferredSize(new Dimension(380, 420));
        setOpaque(false); // Make transparent for rounded corners
    }

    private void loadNotifications() {
    try {
        List<Notification> notifications = notificationDAO.getUserNotifications(currentUser.getId(), 15);
        
        // Sort notifications by timestamp in descending order (newest first)
        notifications.sort((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()));
        
        displayNotifications(notifications);
    } catch (SQLException e) {
        showError("Erreur", "Impossible de charger les notifications");
    }
}

private void displayNotifications(List<Notification> notifications) {
    removeAll();
    
    // Header with title and mark all read button
    JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
    headerPanel.setOpaque(false);
    headerPanel.setBorder(new EmptyBorder(0, 0, 8, 0));
    
    JLabel titleLabel = new JLabel("Notifications");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabel.setForeground(FOREGROUND_COLOR);
    
    JButton markAllReadBtn = new JButton("Tout marquer comme lu");
    markAllReadBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    markAllReadBtn.setForeground(SECONDARY_COLOR);
    markAllReadBtn.setBorder(new EmptyBorder(4, 8, 4, 8));
    markAllReadBtn.setContentAreaFilled(false);
    markAllReadBtn.setFocusPainted(false);
    markAllReadBtn.addActionListener(e -> markAllAsRead());
    
    // Add hover effect manually
    markAllReadBtn.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            markAllReadBtn.setBackground(new Color(0, 0, 0, 10));
            markAllReadBtn.setOpaque(true);
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            markAllReadBtn.setBackground(null);
            markAllReadBtn.setOpaque(false);
        }
    });
    
    headerPanel.add(titleLabel, BorderLayout.WEST);
    headerPanel.add(markAllReadBtn, BorderLayout.EAST);
    
    add(headerPanel, BorderLayout.NORTH);
    
    if (notifications.isEmpty()) {
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setOpaque(false);
        
        JLabel emptyLabel = new JLabel("Aucune notification", SwingConstants.CENTER);
        emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emptyLabel.setForeground(SECONDARY_COLOR);
        emptyLabel.setBorder(new EmptyBorder(20, 0, 20, 0));
        
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);
        add(emptyPanel, BorderLayout.CENTER);
        return;
    }
    
    JPanel notificationsPanel = new JPanel();
    notificationsPanel.setLayout(new BoxLayout(notificationsPanel, BoxLayout.Y_AXIS));
    notificationsPanel.setOpaque(false);
    
    // Add notifications in sorted order (newest first)
    for (Notification notification : notifications) {
        notificationsPanel.add(createNotificationItem(notification));
        notificationsPanel.add(Box.createRigidArea(new Dimension(0, 6)));
    }
    
    // Create a wrapper panel to ensure proper scrolling
    JPanel wrapperPanel = new JPanel(new BorderLayout());
    wrapperPanel.setOpaque(false);
    wrapperPanel.add(notificationsPanel, BorderLayout.NORTH);
    
    JScrollPane scrollPane = new JScrollPane(wrapperPanel);
    scrollPane.setBorder(null);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    
    // Set scrollbar policies
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    
    add(scrollPane, BorderLayout.CENTER);
    
    revalidate();
    repaint();
    
    // Scroll to the top after components are rendered
    SwingUtilities.invokeLater(() -> {
        // Reset the scroll position to top
        scrollPane.getViewport().setViewPosition(new Point(0, 0));
        
        // Also ensure the scrollbar is at minimum
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setValue(verticalBar.getMinimum());
        
        // Force a repaint to ensure everything is visible
        scrollPane.revalidate();
        scrollPane.repaint();
    });
}

    private JPanel createNotificationItem(Notification notification) {
    // Main panel with proper opaque settings
    JPanel panel = new JPanel(new BorderLayout(10, 0));
    panel.setOpaque(true); // Changed to true for proper background handling
    panel.setBackground(BACKGROUND_COLOR); // Set initial background
    panel.setBorder(new EmptyBorder(8, 8, 8, 8));
    panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    
    // Create a content wrapper to prevent text overlay issues
    JPanel contentWrapper = new JPanel(new BorderLayout(10, 0));
    contentWrapper.setOpaque(false);
    
    // Icon based on type
    JLabel iconLabel = new JLabel();
    iconLabel.setIcon(getIconForType(notification.getType(), notification.isRead()));
    iconLabel.setBorder(new EmptyBorder(0, 0, 0, 8));
    
    // Content panel
    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setOpaque(false);
    
    // Title label
    JLabel titleLabel = new JLabel(notification.getTitle());
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    titleLabel.setForeground(notification.isRead() ? SECONDARY_COLOR : FOREGROUND_COLOR);
    
    // Message label - Using plain text with proper wrapping
    JTextArea messageArea = new JTextArea(notification.getMessage());
    messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    messageArea.setForeground(SECONDARY_COLOR);
    messageArea.setWrapStyleWord(true);
    messageArea.setLineWrap(true);
    messageArea.setOpaque(false);
    messageArea.setEditable(false);
    messageArea.setBorder(null);
    messageArea.setBackground(null);
    messageArea.setFocusable(false);
    messageArea.setRows(2); // Limit to 2 rows
    messageArea.setMaximumSize(new Dimension(260, 36)); // 2 lines * 18px height
    
    // Time label
    JLabel timeLabel = new JLabel(formatTime(notification.getCreatedAt()));
    timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    timeLabel.setForeground(SECONDARY_COLOR);
    timeLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
    
    contentPanel.add(titleLabel);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
    contentPanel.add(messageArea);
    contentPanel.add(timeLabel);
    
    contentWrapper.add(iconLabel, BorderLayout.WEST);
    contentWrapper.add(contentPanel, BorderLayout.CENTER);
    
    // Dot indicator for unread notifications
    if (!notification.isRead()) {
        JPanel indicatorPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_COLOR);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(8, 8);
            }
        };
        indicatorPanel.setOpaque(false);
        indicatorPanel.setBorder(new EmptyBorder(0, 0, 0, 4));
        
        panel.add(indicatorPanel, BorderLayout.EAST);
    }
    
    panel.add(contentWrapper, BorderLayout.CENTER);
    
    // FIXED: Simplified hover effect to prevent text overlay issues
    panel.addMouseListener(new MouseAdapter() {
        private Color originalBackground;
        
        @Override
        public void mouseEntered(MouseEvent e) {
            originalBackground = panel.getBackground();
            panel.setBackground(new Color(240, 240, 240)); // Light gray on hover
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            panel.setBackground(originalBackground != null ? originalBackground : BACKGROUND_COLOR);
        }
        
        @Override
        public void mouseClicked(MouseEvent e) {
            handleNotificationClick(notification);
        }
    });
    
    return panel;
}

    private void handleNotificationClick(Notification notification) {
        // Mark as read if unread
        if (!notification.isRead()) {
            markAsRead(notification.getId());
        }
        
        // Handle the action
        if (notification.getActionUrl() != null) {
            handleAction(notification.getActionUrl());
        }
        
        // Close the popup
        hidePopup();
    }

    private Icon getIconForType(String type, boolean isRead) {
        String iconPath;
        
        switch (type) {
            case "success": iconPath = "resources/icons/success.svg"; break;
            case "warning": iconPath = "resources/icons/warning.svg"; break;
            case "danger": iconPath = "resources/icons/danger-notif.svg"; break;
            case "info": 
            default: iconPath = "resources/icons/info.svg"; break;
        }
        
        return loadImageResource(iconPath, 18, 18);
    }

    private String formatTime(java.sql.Timestamp timestamp) {
        long diff = System.currentTimeMillis() - timestamp.getTime();
        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);
        
        if (minutes < 1) return "À l'instant";
        if (minutes < 60) return "Il y a " + minutes + " min";
        if (hours < 24) return "Il y a " + hours + " h";
        if (days < 7) return "Il y a " + days + " j";
        
        return new java.text.SimpleDateFormat("dd/MM/yy").format(timestamp);
    }

    private void markAsRead(int notificationId) {
        try {
            notificationDAO.markAsRead(notificationId);
            loadNotifications(); // Refresh the list
        } catch (SQLException e) {
            showError("Erreur", "Impossible de marquer comme lu");
        }
    }

    private void markAllAsRead() {
        try {
            notificationDAO.markAllAsRead(currentUser.getId());
            loadNotifications(); // Refresh the list
        } catch (SQLException e) {
            showError("Erreur", "Impossible de tout marquer comme lu");
        }
    }

    private void deleteNotification(int notificationId) {
        try {
            notificationDAO.deleteNotification(notificationId);
            loadNotifications(); // Refresh the list
        } catch (SQLException e) {
            showError("Erreur", "Impossible de supprimer la notification");
        }
    }

    private void handleAction(String actionUrl) {
        // Handle navigation based on action URL
        switch (actionUrl) {
            case "/vehicles": dashboardFrame.showGestionVoituresPanel(); break;
            case "/contracts": dashboardFrame.showContractsPanel(); break;
            case "/documents": dashboardFrame.showControlleTechniquePanel(); break;
            case "/reports": dashboardFrame.showDashboardPanel(); break;
        }
    }

    private Icon loadImageResource(String path, int width, int height) {
        try {
            FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
            return svgIcon;
        } catch (Exception e) {
            // Fallback to emoji
            return getEmojiFallback(path, width, height);
        }
    }

    private Icon getEmojiFallback(String path, int width, int height) {
        java.util.Map<String, String> emojiMap = new java.util.HashMap<>();
        emojiMap.put("resources/icons/success.svg", "✅");
        emojiMap.put("resources/icons/warning.svg", "⚠️");
        emojiMap.put("resources/icons/danger-notif.svg", "❌");
        emojiMap.put("resources/icons/info.svg", "ℹ️");
        
        String emoji = emojiMap.getOrDefault(path, "❓");
        
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, Math.min(width, height) - 4));
                
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(emoji);
                int textHeight = fm.getAscent();
                
                g2.drawString(emoji, x + (width - textWidth) / 2, y + (height + textHeight) / 2 - 2);
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return width; }
            
            @Override
            public int getIconHeight() { return height; }
        };
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    // Refresh method
    public void refreshNotifications() {
        loadNotifications();
    }
   // Rounded panel for the background
class RoundedPanel extends JPanel {
    private int cornerRadius;

    public RoundedPanel(int radius) {
        super();
        cornerRadius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the rounded panel with borders
        graphics.setColor(getBackground());
        graphics.fillRoundRect(0, 0, width-1, height-1, arcs.width, arcs.height);
        
        // Draw the border
        graphics.setColor(UIManager.getColor("Component.borderColor"));
        graphics.drawRoundRect(0, 0, width-1, height-1, arcs.width, arcs.height);
    }
}
// Simple full notifications panel
class FullNotificationsPanel extends JPanel {
    private NotificationDAO notificationDAO;
    private User currentUser;
    private DashboardFrame dashboardFrame;
    
    public FullNotificationsPanel(User user, DashboardFrame dashboardFrame) {
        this.currentUser = user;
        this.dashboardFrame = dashboardFrame;
        
        try {
            this.notificationDAO = new NotificationDAO();
            initComponents();
            loadNotifications();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Impossible de charger les notifications", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(UIManager.getColor("Panel.background"));
    }
    
    private void loadNotifications() {
        try {
            List<Notification> notifications = notificationDAO.getUserNotifications(currentUser.getId(), 100);
            // Implement display logic similar to NotificationPanel
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Impossible de charger les notifications", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
