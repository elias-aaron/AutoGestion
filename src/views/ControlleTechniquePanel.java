/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import dao.VoitureDAO;
import models.Voiture;
import java.util.Date;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.toedter.calendar.JDateChooser;
import com.formdev.flatlaf.FlatClientProperties;
/**
 *
 * @author samsung
 */
public class ControlleTechniquePanel extends javax.swing.JPanel {
   private VoitureDAO voitureDAO;
    private List<Voiture> vehicles;
    private JComboBox<String> vehicleCombo;
    private JDateChooser dateControleField;
    private JLabel lblNextControll;
    private JButton btnSave, btnCancel, btnViewVehicles, btnViewAlerts;
    private JTextField searchField;
    private JList<Voiture> vehicleList;
    private DefaultListModel<Voiture> listModel;
    private JLabel lblTitle, lblSubtitle;
    private JPanel detailsPanel;
    private JTextArea observationsArea;

    // Color constants
    private static final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color WARNING_COLOR = new Color(255, 193, 7);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT_BG = new Color(248, 249, 250);
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(108, 117, 125);

    private DashboardFrame dashboardFrame;
    
    /**
     * Creates new form ControlleTechniquePanel
     */
    public ControlleTechniquePanel(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
        initilizeComponents();
        initCustomComponents();
        loadVehicles();
    }
    
    private void initilizeComponents() {
        // Set FlatLaf look and feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }

        setLayout(new BorderLayout());
        setBackground(new Color(250, 250, 250));
        
        // Main content panel that will be scrollable
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(250, 250, 250));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header panel
        JPanel headerPanel = createHeaderPanel();
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing

        // Main content with split pane
        JSplitPane splitPane = createSplitPane();
        JPanel splitPaneContainer = new JPanel(new BorderLayout());
        splitPaneContainer.setBackground(LIGHT_BG);
        splitPaneContainer.add(splitPane, BorderLayout.CENTER);
        
        JPanel card = createCardPanel("Gestion des Contrôles Techniques", 
            "Suivez et gérez les contrôles techniques de votre flotte");
        card.add(splitPaneContainer);
        contentPanel.add(card);
        
        // Add content panel to scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createCardPanel(String title, String description) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Card header
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(Color.WHITE);
        
        JLabel cardTitle = new JLabel(title);
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        cardTitle.setForeground(new Color(30, 30, 30));
        
        JLabel cardDesc = new JLabel(description);
        cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cardDesc.setForeground(new Color(100, 100, 100));
        
        cardHeader.add(cardTitle, BorderLayout.NORTH);
        cardHeader.add(cardDesc, BorderLayout.SOUTH);
        
        card.add(cardHeader, BorderLayout.NORTH);
        return card;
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
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(250, 250, 250));
        
        // Title panel with logo
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(new Color(250, 250, 250));
        
        // Add SVG logo
        Icon logoIcon = loadImageResource("resources/icons/diagnostic.svg", 32, 32);
        JLabel logoLabel = new JLabel(logoIcon);
        titlePanel.add(logoLabel);
        
        // Title text
        JLabel titleLabel = new JLabel("Contrôles Techniques");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 30, 30));
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Gérez les contrôles techniques de votre flotte");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        
        // Create a panel for text to stack title and subtitle vertically
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(new Color(250, 250, 250));
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        titlePanel.add(textPanel);
        
        // Navigation buttons
        JPanel navButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navButtonPanel.setBackground(new Color(250, 250, 250));
        
        btnViewVehicles = createHeaderButton("Voir Véhicules", new Color(248, 249, 250), 
            new Color(73, 80, 87), "resources/icons/car.svg");
        btnViewAlerts = createHeaderButton("Voir Alertes", 
            new Color(248, 249, 250), 
            new Color(73, 80, 87), 
            "resources/icons/brake.svg");
        
        btnViewVehicles.addActionListener(e -> showGestionVoituresPanel());
        btnViewAlerts.addActionListener(e -> showAlertsPanel());
        
        navButtonPanel.add(btnViewVehicles);
        navButtonPanel.add(btnViewAlerts);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(navButtonPanel, BorderLayout.EAST);
        
        return headerPanel;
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

    private JSplitPane createSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setDividerSize(1);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setBackground(LIGHT_BG);
        
        // Left panel - vehicle list
        JPanel leftPanel = createVehicleListPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Right panel - details form
        detailsPanel = createDetailsPanel();
        splitPane.setRightComponent(detailsPanel);
        
        return splitPane;
    }

    private JPanel createVehicleListPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBorder(new EmptyBorder(0, 0, 0, 16));
        panel.setOpaque(false);
        
        // Card styling
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 12),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        // Title
        JLabel title = new JLabel("Liste des Véhicules");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(title, BorderLayout.NORTH);
        
        // Search field - Compact version matching SortieVoituresPanel
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(0, 0, 12, 0));
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 6),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Rechercher...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, 
            loadImageResource("resources/icons/search.svg", 14, 14));
        searchField.setPreferredSize(new Dimension(200, 32));
        
        // Add search listener
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterVehicles();
            }
        });
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        card.add(searchPanel, BorderLayout.CENTER);
        
        // Vehicle list
        listModel = new DefaultListModel<>();
        vehicleList = new JList<>(listModel);
        vehicleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vehicleList.setCellRenderer(new VehicleListRenderer());
        vehicleList.setBackground(CARD_BG);
        vehicleList.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        JScrollPane scrollPane = new JScrollPane(vehicleList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
            new EmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setPreferredSize(new Dimension(300, 400));
        
        card.add(scrollPane, BorderLayout.SOUTH);
        
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Card styling
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 12),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        // Header with title
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BG);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel title = new JLabel("Détails du Contrôle");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JLabel subtitle = new JLabel("Informations du contrôle technique");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(SECONDARY_COLOR);
        
        JPanel titlePanel = new JPanel(new BorderLayout(0, 5));
        titlePanel.setBackground(CARD_BG);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        card.add(headerPanel, BorderLayout.NORTH);
        
        // Form content
        JPanel formPanel = createFormPanel();
        card.add(formPanel, BorderLayout.CENTER);
        
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Vehicle selection
        JLabel vehicleLabel = new JLabel("Véhicule *");
        vehicleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        panel.add(vehicleLabel, gbc);

        vehicleCombo = new JComboBox<>();
        vehicleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        vehicleCombo.setBackground(CARD_BG);
        vehicleCombo.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(8, 12, 8, 12)
        ));
        vehicleCombo.setPreferredSize(new Dimension(250, 38));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(vehicleCombo, gbc);

        // Control date
        JLabel dateLabel = new JLabel("Date du Contrôle");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        panel.add(dateLabel, gbc);

        dateControleField = new JDateChooser();
        dateControleField.setDateFormatString("dd-MM-yyyy");
        dateControleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateControleField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(4, 12, 4, 4)
        ));
        
        // Style the calendar button
        JButton calendarButton = dateControleField.getCalendarButton();
        calendarButton.setBackground(PRIMARY_COLOR);
        calendarButton.setForeground(WHITE);
        calendarButton.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        calendarButton.setFocusPainted(false);
        calendarButton.putClientProperty("JButton.buttonType", "roundRect");
        
        Icon calendarIcon = loadImageResource("resources/icons/calendar.svg", 16, 16);
        if (calendarIcon != null) {
            calendarButton.setIcon(calendarIcon);
        } else {
            calendarButton.setText("📅");
        }
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(dateControleField, gbc);

        // Next control date
        JLabel nextControlLabel = new JLabel("Date d'Échéance *");
        nextControlLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        panel.add(nextControlLabel, gbc);

        lblNextControll = new JLabel("");
        lblNextControll.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNextControll.setForeground(PRIMARY_COLOR);
        lblNextControll.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(8, 12, 8, 12)
        ));
        lblNextControll.setOpaque(true);
        lblNextControll.setBackground(new Color(248, 249, 250));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(lblNextControll, gbc);
        
        // Observations
        JLabel obsLabel = new JLabel("Observations");
        obsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(obsLabel, gbc);

        observationsArea = new JTextArea(4, 20);
        observationsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        observationsArea.setLineWrap(true);
        observationsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(observationsArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(5, 5, 5, 5)
        ));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(scrollPane, gbc);
        
        // Reset fill for buttons
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        
        // Buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(WHITE);
        
        btnSave = createButton("Enregistrer", SUCCESS_COLOR, WHITE);
        btnCancel = createButton("Annuler", WHITE, TEXT_MUTED);
        
        buttonsPanel.add(btnCancel);
        buttonsPanel.add(btnSave);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(10, 0, 0, 0);
        panel.add(buttonsPanel, gbc);

        return panel;
    }

    private JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE, 
            FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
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

    private void initCustomComponents() {
        voitureDAO = new VoitureDAO();
        dateControleField.setDateFormatString("dd-MM-yyyy");
        
        // Add listeners
        vehicleCombo.addActionListener(e -> loadVehicleData());
        dateControleField.addPropertyChangeListener("date", e -> updateNextControlDate());
        btnSave.addActionListener(e -> saveControl());
        btnCancel.addActionListener(e -> {
            clearForm();
            vehicleList.clearSelection(); // Unselect the selected item
        });
        
        // Add action listeners for the header buttons
        btnViewVehicles.addActionListener(e -> showGestionVoituresPanel());
        btnViewAlerts.addActionListener(e -> showAlertsPanel());
        
        // List selection listener
        vehicleList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Voiture selected = vehicleList.getSelectedValue();
                if (selected != null) {
                    // Update the combo box to match the selected vehicle
                    for (int i = 0; i < vehicleCombo.getItemCount(); i++) {
                        if (vehicleCombo.getItemAt(i).contains(selected.getPlaqueImmatriculation())) {
                            vehicleCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });
    }

    private void showGestionVoituresPanel() {
        if (dashboardFrame != null) {
            dashboardFrame.showGestionVoituresPanel();
        }
    }

    private void showAlertsPanel() {
        if (dashboardFrame != null) {
            dashboardFrame.showAlertsPanel();
        }
    }

    private void loadVehicles() {
        try {
            vehicles = voitureDAO.getAllVoitures();
            
            if (vehicles.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Aucun véhicule trouvé dans la base de données",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Populate both the combo box and the list
            DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>();
            listModel.clear();
            
            for (Voiture v : vehicles) {
                comboModel.addElement(formatVehicleDisplay(v));
                listModel.addElement(v);
            }
            
            vehicleCombo.setModel(comboModel);
            
            if (vehicleCombo.getItemCount() > 0) {
                vehicleCombo.setSelectedIndex(0);
            }
            
        } catch (SQLException e) {
            showError("Erreur de base de données", 
                     "Impossible de charger les véhicules: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void filterVehicles() {
        String searchText = searchField.getText().toLowerCase();
        listModel.clear();
        
        for (Voiture v : vehicles) {
            if (formatVehicleDisplay(v).toLowerCase().contains(searchText) ||
                v.getPlaqueImmatriculation().toLowerCase().contains(searchText)) {
                listModel.addElement(v);
            }
        }
        
        // If search is empty, show all vehicles
        if (searchText.isEmpty()) {
            for (Voiture v : vehicles) {
                listModel.addElement(v);
            }
        }
    }

    private String formatVehicleDisplay(Voiture v) {
        return v.getMarque() + " " + v.getModele();
    }

    private Voiture getSelectedVoiture() {
        int selectedIndex = vehicleCombo.getSelectedIndex();
        if (selectedIndex >= 0) {
            String selectedText = (String) vehicleCombo.getSelectedItem();
            for (Voiture v : vehicles) {
                if (formatVehicleDisplay(v).equals(selectedText)) {
                    return v;
                }
            }
        }
        return null;
    }

    private void loadVehicleData() {
        Voiture selected = getSelectedVoiture();
        if (selected == null) return;

        try {
            Voiture voiture = voitureDAO.getVoitureByIdControll(selected.getId());
            
            if (voiture == null) {
                showError("Erreur", "Véhicule non trouvé dans la base de données");
                return;
            }

            // Only set date if it exists in database, otherwise keep empty
            dateControleField.setDate(voiture.getDernierControleTechnique());
            
            // Load observations
            observationsArea.setText(voiture.getObservationsControle() != null ? 
                voiture.getObservationsControle() : "");
            
            // Update next control date only if current date exists
            if (voiture.getDernierControleTechnique() != null) {
                updateNextControlDate();
            } else {
                lblNextControll.setText(""); // Clear next control date
            }
            
        } catch (SQLException e) {
            showError("Erreur de base de données",
                     "Impossible de charger les détails du véhicule: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateNextControlDate() {
        Date current = dateControleField.getDate();
        if (current != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(current);
            cal.add(Calendar.MONTH, 6);
            lblNextControll.setText(new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime()));
        } else {
            lblNextControll.setText(""); // Clear if no date selected
        }
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveControl() {
        Voiture selectedVehicle = getSelectedVoiture();
        if (selectedVehicle == null) {
            showError("Erreur", "Aucun véhicule sélectionné");
            return;
        }

        if (dateControleField.getDate() == null) {
            showError("Erreur", "Veuillez sélectionner une date valide");
            return;
        }

        try {
            // Update vehicle dates
            selectedVehicle.setDernierControleTechnique(dateControleField.getDate());
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(dateControleField.getDate());
            cal.add(Calendar.MONTH, 6);
            selectedVehicle.setProchainControleTechnique(cal.getTime());
            
            // Save observations
            selectedVehicle.setObservationsControle(observationsArea.getText());
            
            // Save to database
            voitureDAO.updateControleTechnique(selectedVehicle);
            
            showSuccess("Succès", "Contrôle technique enregistré pour: " + 
                       formatVehicleDisplay(selectedVehicle));
            
            // Refresh the list to update status badges
            loadVehicles();
            
            // Select the updated vehicle in the list
            selectVehicleInList(selectedVehicle);
            
        } catch (SQLException e) {
            showError("Erreur DB", "Échec de sauvegarde: " + e.getMessage());
        }
    }

    private void selectVehicleInList(Voiture vehicle) {
        for (int i = 0; i < listModel.size(); i++) {
            Voiture v = listModel.getElementAt(i);
            if (v.getId() == vehicle.getId()) {
                vehicleList.setSelectedIndex(i);
                vehicleList.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    private void clearForm() {
        dateControleField.setDate(null);
        lblNextControll.setText("");
        observationsArea.setText("");
        if (vehicleCombo.getItemCount() > 0) {
            vehicleCombo.setSelectedIndex(0);
        }
    }

    // Custom renderer for the vehicle list
    class VehicleListRenderer extends JPanel implements ListCellRenderer<Voiture> {
        private JLabel mainLabel = new JLabel();
        private JLabel detailLabel = new JLabel();
        private JLabel badgeLabel = new JLabel();
        
        public VehicleListRenderer() {
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            setOpaque(true);
            
            JPanel textPanel = new JPanel(new BorderLayout(0, 4));
            textPanel.setOpaque(false);
            
            mainLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            detailLabel.setForeground(SECONDARY_COLOR);
            
            badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badgeLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
            badgeLabel.setOpaque(true);
            badgeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            badgeLabel.setPreferredSize(new Dimension(70, 24));
            
            textPanel.add(mainLabel, BorderLayout.NORTH);
            textPanel.add(detailLabel, BorderLayout.CENTER);
            
            add(textPanel, BorderLayout.CENTER);
            add(badgeLabel, BorderLayout.EAST);
        }
        
        @Override
        public Component getListCellRendererComponent(JList<? extends Voiture> list, Voiture voiture, 
                int index, boolean isSelected, boolean cellHasFocus) {
            
            mainLabel.setText(voiture.getMarque() + " " + voiture.getModele());
            detailLabel.setText(voiture.getPlaqueImmatriculation());
            
            // Set badge based on control status - SIMPLIFIED LOGIC
            // Since alerts are working, we know the data is in database
            // Just check if prochain_controle_technique exists
            if (voiture.getProchainControleTechnique() != null) {
                Date nextControlDate = voiture.getProchainControleTechnique();
                Date today = new Date();
                
                if (today.after(nextControlDate)) {
                    badgeLabel.setText("Expiré");
                    badgeLabel.setBackground(new Color(255, 235, 238));
                    badgeLabel.setForeground(DANGER_COLOR);
                } else if (daysBetween(today, nextControlDate) <= 30) {
                    badgeLabel.setText("Bientôt");
                    badgeLabel.setBackground(new Color(255, 243, 224));
                    badgeLabel.setForeground(WARNING_COLOR);
                } else {
                    badgeLabel.setText("Valide");
                    badgeLabel.setBackground(new Color(232, 245, 233));
                    badgeLabel.setForeground(SUCCESS_COLOR);
                }
            } else {
                // Only show N/A if no control date is set at all
                badgeLabel.setText("N/A");
                badgeLabel.setBackground(new Color(248, 249, 250));
                badgeLabel.setForeground(SECONDARY_COLOR);
            }
            
            if (isSelected) {
                setBackground(new Color(220, 240, 255));
                mainLabel.setForeground(PRIMARY_COLOR);
            } else {
                setBackground(index % 2 == 0 ? new Color(252, 252, 253) : CARD_BG);
        mainLabel.setForeground(new Color(33, 37, 41));
    }
    
    return this;
}
    
    private long daysBetween(Date d1, Date d2) {
        return Math.round((d2.getTime() - d1.getTime()) / (double) (1000 * 60 * 60 * 24));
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
