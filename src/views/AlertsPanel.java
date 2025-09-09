/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;

import dao.AlerteDAO;
import dao.VoitureDAO;
import models.Alerte;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author samsung
 */
public class AlertsPanel extends javax.swing.JPanel {
    private DashboardFrame dashboardFrame;
    private JTable tblAlerts;
    private JTextField txtSearch;
    private JComboBox<String> cbFilter;
    private JButton btnMarkResolved;
    
    private JTextArea txtDetails;
    private JLabel lblVehicleInfo;
    private JLabel lblDueDate;
    private JLabel lblCreatedDate;
    private JLabel lblStatus;
    private JLabel lblPriority;
    private JLabel lblAlertTitle;
    
    // Color constants
    private static final Color URGENT_COLOR = new Color(239, 68, 68);
    private static final Color WARNING_COLOR = new Color(249, 115, 22);
    private static final Color SAFE_COLOR = new Color(34, 197, 94);
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    private static final Color BACKGROUND_COLOR = new Color(250, 250, 250);
    private static final Color CARD_BACKGROUND = new Color(255, 255, 255);
    /**
     * Creates new form AlertsPanel
     */
    public AlertsPanel(DashboardFrame dashboardFrame) {
     this.dashboardFrame = dashboardFrame;
        initCustomComponents();
        loadAlerts();
}
   private void initCustomComponents() {
    setLayout(new BorderLayout());
    setBackground(BACKGROUND_COLOR);
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    
    // Header Panel
    JPanel headerPanel = createHeaderPanel();
    
    // Main content - split view
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
    splitPane.setDividerLocation(0.8);
    splitPane.setResizeWeight(0.8);
    splitPane.setContinuousLayout(true);
    splitPane.setBorder(BorderFactory.createEmptyBorder());
    splitPane.setOpaque(false);
    
    // Left panel - alerts list
    JPanel listPanel = createListPanel();
    
    // Right panel - alert details
    JPanel detailsPanel = createDetailsPanel();
    
    splitPane.setLeftComponent(listPanel);
    splitPane.setRightComponent(detailsPanel);
    
    add(headerPanel, BorderLayout.NORTH);
    add(splitPane, BorderLayout.CENTER);
}
   private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

    // Title section
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    titlePanel.setOpaque(false);
    
    // Load SVG icon with fallback - using alert icon
    Icon alertIcon = loadImageResource("resources/icons/brake.svg", 32, 32);
    JLabel iconLabel = new JLabel();
    if (alertIcon != null) {
        iconLabel.setIcon(alertIcon);
    } else {
        iconLabel.setText("⚠️");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
    }
    titlePanel.add(iconLabel);
    
    JLabel lblTitle = new JLabel("Gestion des Alertes");
    lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
    lblTitle.setForeground(new Color(33, 37, 41));
    
    JLabel lblSubtitle = new JLabel("Surveillez et gérez les alertes de votre flotte");
    lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    lblSubtitle.setForeground(new Color(108, 117, 125));
    
    JPanel textPanel = new JPanel(new BorderLayout(0, 5));
    textPanel.setOpaque(false);
    textPanel.add(lblTitle, BorderLayout.NORTH);
    textPanel.add(lblSubtitle, BorderLayout.SOUTH);
    
    titlePanel.add(textPanel);
    
    // Action buttons panel (Voir Véhicules, Contrôles Techniques)
    JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actionButtonsPanel.setOpaque(false);
    
    JButton btnViewVehicles = createHeaderButton("Voir Véhicules", new Color(248, 249, 250), 
        new Color(73, 80, 87),"resources/icons/car.svg");
    btnViewVehicles.addActionListener(e -> showVehicles());
    
    JButton btnViewInspections = createHeaderButton("Contrôles Techniques", new Color(248, 249, 250), 
        new Color(73, 80, 87),"resources/icons/diagnostic.svg");
    btnViewInspections.addActionListener(e -> showInspections());
    
    actionButtonsPanel.add(btnViewVehicles);
    actionButtonsPanel.add(btnViewInspections);
    
    panel.add(titlePanel, BorderLayout.WEST);
    panel.add(actionButtonsPanel, BorderLayout.EAST);

    return panel;
}
   private JButton createHeaderButton(String text, Color bgColor, Color fgColor, String iconPath) {
    JButton button = new JButton(text);
    button.setFocusPainted(false);
    button.setBackground(bgColor);
    button.setForeground(fgColor);
    button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    button.putClientProperty(FlatClientProperties.BUTTON_TYPE, 
        FlatClientProperties.BUTTON_TYPE_BORDERLESS);
    button.putClientProperty(FlatClientProperties.STYLE, "arc: 20; borderWidth: 0");
    
    
    // Add icon if provided
    if (iconPath != null && !iconPath.isEmpty()) {
        Icon icon = loadImageResource(iconPath, 16, 16);
        if (icon != null) {
            button.setIcon(icon);
            button.setIconTextGap(8);
        }
    }
    
    return button;
}
   // Custom border class for rounded corners
class RoundBorder extends AbstractBorder {
    private Color color;
    private int radius;
    
    public RoundBorder(Color color, int radius) {
        this.color = color;
        this.radius = radius;
    }
    
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2.dispose();
    }
    
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(radius/2, radius/2, radius/2, radius/2);
    }
    
    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.right = radius/2;
        insets.top = insets.bottom = radius/2;
        return insets;
    }
}
   private Icon loadImageResource(String path, int width, int height) {
    try {
        // Try to load from classpath using FlatSVGIcon's built-in classpath support
        try {
            FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
            return svgIcon;
        } catch (Exception e) {
            System.err.println("FlatSVGIcon loading failed: " + e.getMessage());
        }
        
        // Alternative: Try using URL-based loading with proper dimensions
        try {
            java.net.URL resourceUrl = getClass().getResource(path);
            if (resourceUrl != null) {
                FlatSVGIcon svgIcon = new FlatSVGIcon(resourceUrl);
                Image image = svgIcon.getImage();
                if (image != null) {
                    Image scaledImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
                return svgIcon;
            }
        } catch (Exception e) {
            System.err.println("URL-based loading failed: " + e.getMessage());
        }
        
    } catch (Exception e) {
        System.err.println("[ERROR] Failed to load resource: " + path);
        e.printStackTrace();
    }
    
    // Fallback to emoji
    return getEmojiFallback(path, width, height);
}

private Icon getEmojiFallback(String path, int width, int height) {
    // Map SVG paths to emoji fallbacks
    java.util.Map<String, String> emojiMap = new java.util.HashMap<>();
    emojiMap.put("resources/icons/clipboard-check.svg", "📋");
    emojiMap.put("resources/icons/search.svg", "🔍");
    emojiMap.put("resources/icons/calendar.svg", "📅");
    emojiMap.put("resources/icons/check-circle.svg", "✅");
    emojiMap.put("resources/icons/car.svg", "🚗");
    emojiMap.put("resources/icons/alert.svg", "⚠️");
    emojiMap.put("resources/icons/brake.svg", "⚠️");
    emojiMap.put("resources/icons/diagnostic.svg", "🔧");
    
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

    private JPanel createListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        
        // Search and filter panel
        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        
        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Rechercher une alerte...");
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterAlerts();
            }
        });
        
        cbFilter = new JComboBox<>(new String[]{"Toutes les alertes", "Vidange", "Pneus", "Contrôle Technique"});
        cbFilter.setRenderer(new RoundedComboBoxRenderer());
        cbFilter.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        cbFilter.addActionListener(e -> loadAlerts());
        
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(cbFilter, BorderLayout.EAST);
        
        // Table
        tblAlerts = new JTable();
        tblAlerts.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Type", "Véhicule", "Statut"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        
        // Custom renderers
        tblAlerts.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());
        
        // Table styling
        tblAlerts.setShowGrid(false);
        tblAlerts.setRowHeight(48);
        tblAlerts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Header styling
        JTableHeader header = tblAlerts.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(245, 245, 245));
        header.setBorder(BorderFactory.createEmptyBorder());
        
        tblAlerts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showAlertDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblAlerts);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        lblAlertTitle = new JLabel("Détails de l'Alerte");
        lblAlertTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        statusPanel.setOpaque(false);
        lblPriority = createRoundedBadge("", Color.LIGHT_GRAY);
        lblStatus = createRoundedBadge("", Color.LIGHT_GRAY);
        statusPanel.add(lblPriority);
        statusPanel.add(lblStatus);
        
        titlePanel.add(lblAlertTitle, BorderLayout.WEST);
        titlePanel.add(statusPanel, BorderLayout.EAST);
        
        // Details content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        // Vehicle info
        JPanel vehiclePanel = createDetailItemPanel("Véhicule Concerné");
        lblVehicleInfo = new JLabel("Sélectionnez une alerte dans la liste");
        lblVehicleInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        vehiclePanel.add(lblVehicleInfo);
        
        // Dates
        JPanel datesPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        datesPanel.setOpaque(false);
        
        JPanel dueDatePanel = createDetailItemPanel("Km Restant"); 
        lblDueDate = new JLabel("-");
        lblDueDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dueDatePanel.add(lblDueDate);
        
        JPanel createdDatePanel = createDetailItemPanel("Jours Restant");
        lblCreatedDate = new JLabel("-");
        lblCreatedDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        createdDatePanel.add(lblCreatedDate);
        
        datesPanel.add(dueDatePanel);
        datesPanel.add(createdDatePanel);
        
        // Description
        JPanel descPanel = createDetailItemPanel("Description");
        txtDetails = new JTextArea(3, 20);
        txtDetails.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);
        txtDetails.setEditable(false);
        txtDetails.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        descPanel.add(new JScrollPane(txtDetails));
        
        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionPanel.setOpaque(false);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        
        
        
        btnMarkResolved = createRoundedButton("Marquer Résolu", SAFE_COLOR);
        btnMarkResolved.addActionListener(e -> markResolved());
        
        
        actionPanel.add(btnMarkResolved);
        
        // Add components
        contentPanel.add(vehiclePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        contentPanel.add(datesPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        contentPanel.add(descPanel);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        
        showEmptyState();
        
        return panel;
    }

    private void loadAlerts() {
    DefaultTableModel model = (DefaultTableModel) tblAlerts.getModel();
    model.setRowCount(0);
    
    String filterType = (String) cbFilter.getSelectedItem();
    
    try {
        List<Alerte> alertes = new ArrayList<>();
        
        if (filterType.equals("Toutes les alertes") || filterType.equals("Vidange")) {
            alertes.addAll(AlerteDAO.getAlertesVidange());
        }
        if (filterType.equals("Toutes les alertes") || filterType.equals("Pneus")) {
            alertes.addAll(AlerteDAO.getAlertesPneus());
        }
        if (filterType.equals("Toutes les alertes") || filterType.equals("Contrôle Technique")) {
            alertes.addAll(AlerteDAO.getAlertesControleTechnique());
        }
        
        if (alertes.isEmpty()) {
            model.addRow(new Object[]{"", "Aucune alerte trouvée", ""});
        } else {
            // Sort by priority (urgent first)
            alertes.sort(Comparator.comparingInt(a -> getPriorityLevel(a.getStatut())));
            
            // Add to table (only 3 columns now)
            for (Alerte alerte : alertes) {
                model.addRow(new Object[]{
                    alerte.getType(),
                    alerte.getVehiculeInfo(),
                    alerte.getStatut()
                    // Removed: alerte.getKmJoursRestants() and alerte.getDetails()
                });
            }
        }
    } catch (SQLException e) {
        model.addRow(new Object[]{
            "Erreur", 
            "", 
            "Échec du chargement"
        });
        e.printStackTrace();
    }
}

    private void showAlertDetails() {
    int selectedRow = tblAlerts.getSelectedRow();
    if (selectedRow < 0) {
        showEmptyState();
        return;
    }

    try {
        // Get basic info from table
        String type = (String) tblAlerts.getValueAt(selectedRow, 0);
        String vehicleInfo = (String) tblAlerts.getValueAt(selectedRow, 1);
        String status = (String) tblAlerts.getValueAt(selectedRow, 2);

        // Get plaque to fetch complete alert details
        String plaque = extractPlaque(vehicleInfo);
        
        // Get the complete alert details
        List<Alerte> allAlertes = new ArrayList<>();
        allAlertes.addAll(AlerteDAO.getAlertesVidange());
        allAlertes.addAll(AlerteDAO.getAlertesPneus());
        allAlertes.addAll(AlerteDAO.getAlertesControleTechnique());
        
        // Find the matching alert
        Alerte alert = null;
        for (Alerte a : allAlertes) {
            if (a.getVehiculeInfo().contains(plaque) && a.getType().equals(type)) {
                alert = a;
                break;
            }
        }

        if (alert == null) {
            showEmptyState();
            return;
        }

        // Update UI - Main info
        lblAlertTitle.setText(type);
        lblVehicleInfo.setText(vehicleInfo);
        
        // Parse Jours/Km restant information
        String joursKmRestant = alert.getKmJoursRestants();
        String[] parts = joursKmRestant.split("/");
        String joursRestant = parts.length > 0 ? parts[0].trim() : "N/A";
        String kmRestant = parts.length > 1 ? parts[1].trim() : "N/A";
        
        // Show Jours Restant and Km Restant in their fields
        lblDueDate.setText(joursRestant);  // Now shows "Jours Restant"
        lblCreatedDate.setText(kmRestant); // Now shows "Km Restant"
        
        // Show other details in text area
        txtDetails.setText(alert.getDetails() != null ? alert.getDetails() : "Aucune description supplémentaire");

        // Set priority and status badges
        String priorityText = status.equals("URGENT") ? "Urgent" : 
                            status.equals("ATTENTION") ? "Moyen" : "Faible";
        Color priorityColor = priorityText.equals("Urgent") ? URGENT_COLOR :
                            priorityText.equals("Moyen") ? WARNING_COLOR : SAFE_COLOR;
        
        lblPriority.setText(priorityText);
        lblPriority.setBackground(priorityColor);
        
        String statusText = status.equals("URGENT") ? "Critique" :
                          status.equals("ATTENTION") ? "En attente" : "Résolu";
        Color statusColor = status.equals("URGENT") ? URGENT_COLOR :
                          status.equals("ATTENTION") ? WARNING_COLOR : SAFE_COLOR;
        
        lblStatus.setText(statusText);
        lblStatus.setBackground(statusColor);
        
        // Enable/disable buttons
        boolean isResolved = status.equals("SAFE");
        btnMarkResolved.setEnabled(!isResolved);
        

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Erreur de base de données: " + ex.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE);
        showEmptyState();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Erreur: " + ex.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE);
        showEmptyState();
    }
}


    private void markResolved() {
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow >= 0) {
            try {
                String type = (String) tblAlerts.getValueAt(selectedRow, 0);
                String vehicleInfo = (String) tblAlerts.getValueAt(selectedRow, 1);
                String plaque = extractPlaque(vehicleInfo);
                
                switch (type) {
                    case "Vidange":
                        VoitureDAO.mettreAJourVidange(plaque);
                        break;
                    case "Pneus":
                        VoitureDAO.updatePneus(plaque);
                        break;
                    case "Contrôle Technique":
                        VoitureDAO.mettreAJourControleTechnique(plaque);
                        break;
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Alerte marquée comme résolue avec succès", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                loadAlerts();
                showEmptyState();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la mise à jour: " + ex.getMessage(), 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void processAlert() {
        JOptionPane.showMessageDialog(this,
            "Alerte en cours de traitement",
            "Information",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void postponeAlert() {
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow >= 0) {
            String daysString = JOptionPane.showInputDialog(this, 
                "Combien de jours reporter cette alerte?", "7");
            
            if (daysString != null && !daysString.isEmpty()) {
                try {
                    int days = Integer.parseInt(daysString);
                    JOptionPane.showMessageDialog(this,
                        "Alerte reportée de " + days + " jours",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                        "Veuillez entrer un nombre valide",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }
    }

    private void showEmptyState() {
        lblAlertTitle.setText("Détails de l'Alerte");
        lblVehicleInfo.setText("Sélectionnez une alerte dans la liste");
        lblDueDate.setText("-");
        lblCreatedDate.setText("-");
        txtDetails.setText("");
        lblPriority.setText("");
        lblPriority.setBackground(Color.LIGHT_GRAY);
        lblStatus.setText("");
        lblStatus.setBackground(Color.LIGHT_GRAY);
        btnMarkResolved.setEnabled(false);
        
    }

    private void filterAlerts() {
        String searchText = txtSearch.getText().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) tblAlerts.getModel());
        tblAlerts.setRowSorter(sorter);
        
        if (!searchText.isEmpty()) {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText));
        } else {
            sorter.setRowFilter(null);
        }
    }

    private String extractPlaque(String vehicleInfo) {
        if (vehicleInfo == null || vehicleInfo.trim().isEmpty()) {
            return "";
        }

        String normalized = vehicleInfo.replaceAll("[^a-zA-Z0-9]", " ").trim().toUpperCase();
        Pattern platePattern = Pattern.compile("(\\d{2,4}[A-Z]\\d{4,6})|([A-Z]{2,3}\\d{5,6})");
        
        Matcher matcher = platePattern.matcher(normalized);
        if (matcher.find()) {
            return matcher.group().replaceAll("\\s", "");
        }
        
        String[] parts = normalized.split("\\s+");
        for (String part : parts) {
            if (part.length() >= 6) {
                return part;
            }
        }
        
        return "";
    }

    private int getPriorityLevel(String statut) {
        return switch (statut) {
            case "URGENT" -> 1;
            case "ATTENTION" -> 2;
            case "SAFE" -> 3;
            default -> 4;
        };
    }

    // Helper methods
private String getStatusText(String status) {
    return status.equals("URGENT") ? "Critique" :
           status.equals("ATTENTION") ? "En attente" : "Résolu";
}

private Color getStatusColor(String status) {
    return status.equals("URGENT") ? URGENT_COLOR :
           status.equals("ATTENTION") ? WARNING_COLOR : SAFE_COLOR;
}

    private void showVehicles() {
    if (dashboardFrame != null) {
        dashboardFrame.showGestionVoituresPanel();
    }
}

private void showInspections() {
    if (dashboardFrame != null) {
        dashboardFrame.showControlleTechniquePanel();
    }
}

    // Helper methods for UI components
    private JButton createRoundedButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // No border
            }
        };
        
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 16, 36));
        return button;
    }

    private JLabel createRoundedBadge(String text, Color bgColor) {
        JLabel badge = new JLabel(text, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setPreferredSize(new Dimension(80, 24));
        badge.setMinimumSize(new Dimension(80, 24));
        return badge;
    }

    private JPanel createDetailItemPanel(String label) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lbl, BorderLayout.NORTH);
        
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setOpaque(false);
        panel.add(valuePanel, BorderLayout.CENTER);
        
        return panel;
    }

    // Custom cell renderers
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = (String) value;
            
            setBackground(getStatusColor(status));
            setForeground(Color.WHITE);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            
            if (value != null) {
                setText(getStatusText(status));
            }
            
            return this;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            Rectangle2D r = fm.getStringBounds(getText(), g2);
            int x = (getWidth() - (int) r.getWidth()) / 2;
            int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    private class RoundedComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            return this;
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
