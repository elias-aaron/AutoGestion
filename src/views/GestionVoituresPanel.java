/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;
import dao.VoitureDAO;
import models.Voiture;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatRoundBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
/**
 *
 * @author samsung
 */
public class GestionVoituresPanel extends javax.swing.JPanel {
     private JTable tblVoitures;
    private JTextField txtFiltrer;
    private DashboardFrame dashboardFrame;
    
    // Form fields
    private JTextField txtMarque, txtModele, txtImmat, txtAnnee, txtCouleur, txtKilometrage, txtPrixJour;
    private JComboBox<String> cbCarburant, cbStatut;
    private JTextArea txtNotes;
    private JTextField txtDernierVidange;
    
    // Color constants
    private static final Color PRIMARY_COLOR = new Color(0, 120, 215); // More modern blue
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69); // Bootstrap success green
    private static final Color WARNING_COLOR = new Color(255, 193, 7); // Amber
    private static final Color DESTRUCTIVE_COLOR = new Color(220, 53, 69); // Bootstrap danger red
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    private static final Color CARD_BG = new Color(248, 249, 250);
    private static final Color BACKGROUND_COLOR = new Color(250, 250, 250);
    
    // Current state
    private boolean isEditing = false;
    private String currentPlaque = "";
    /**
     * Creates new form GestionVoituresPanel
     */
    public GestionVoituresPanel(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
    initCustomComponents();
    loadVoitures();
    disableFormFields();
    }
    private void initCustomComponents() {
    setLayout(new BorderLayout());
    setBackground(BACKGROUND_COLOR);
    setBorder(new EmptyBorder(16, 16, 16, 16));

    // Header Panel
    JPanel headerPanel = createHeaderPanel();
    
    // Main content - split view
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
    splitPane.setBorder(null);
    splitPane.setOpaque(false);
    splitPane.setDividerSize(3); // Make divider more visible
    
    // Left panel - vehicle list
    JPanel listPanel = createListPanel();
    
    // Right panel - vehicle details form
    JPanel detailsPanel = createDetailsPanel();
    
    splitPane.setLeftComponent(listPanel);
    splitPane.setRightComponent(detailsPanel);
    
    // Set initial divider position (40% for list, 60% for details)
    splitPane.setResizeWeight(0.4);
    
    add(headerPanel, BorderLayout.NORTH);
    add(splitPane, BorderLayout.CENTER);
    
    // Set the divider location after the panel is visible
    SwingUtilities.invokeLater(() -> {
        splitPane.setDividerLocation(0.5); // 40% for left panel
        splitPane.revalidate();
        splitPane.repaint();
    });
}

    private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    panel.setBorder(new EmptyBorder(0, 0, 20, 0));
    
    // Title section with icon
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    titlePanel.setOpaque(false);
    
    // Load car icon for the title
    Icon carIcon = loadImageResource("resources/icons/car.svg", 32, 32);
    JLabel iconLabel = new JLabel();
    if (carIcon != null) {
        iconLabel.setIcon(carIcon);
    } else {
        iconLabel.setText("🚗");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
    }
    titlePanel.add(iconLabel);
    
    JLabel title = new JLabel("Gestion des Voitures");
    title.setFont(new Font("Segoe UI", Font.BOLD, 24));
    title.setForeground(new Color(33, 37, 41));
    
    JLabel subtitle = new JLabel("Gérez votre flotte de véhicules de location");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitle.setForeground(new Color(108, 117, 125));
    
    JPanel textPanel = new JPanel(new BorderLayout(0, 5));
    textPanel.setOpaque(false);
    textPanel.add(title, BorderLayout.NORTH);
    textPanel.add(subtitle, BorderLayout.SOUTH);
    
    titlePanel.add(textPanel);
    
    // Action buttons panel (Voir Alertes on left, Nouveau Véhicule on right)
    JPanel actionButtonsPanel = new JPanel(new BorderLayout(10, 0));
    actionButtonsPanel.setOpaque(false);
    
    // Left side - Voir Alertes button (using the new method)
    JButton btnViewAlerts = createHeaderButton("Voir Alertes", 
        new Color(248, 249, 250), 
        new Color(73, 80, 87), 
        "resources/icons/brake.svg");
    btnViewAlerts.addActionListener(e -> showAlerts());
    
    // Right side - Nouveau Véhicule button (using the new method)
    JButton btnNew = createHeaderButton("Nouveau Véhicule", 
        PRIMARY_COLOR, 
        WHITE, 
        "resources/icons/plus-sign.svg");
    btnNew.addActionListener(e -> showNewVehicleForm());
    
    JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    leftButtons.setOpaque(false);
    leftButtons.add(btnViewAlerts);
    
    JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    rightButtons.setOpaque(false);
    rightButtons.add(btnNew);
    
    actionButtonsPanel.add(leftButtons, BorderLayout.WEST);
    actionButtonsPanel.add(rightButtons, BorderLayout.EAST);
    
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
private void showAlerts() {
    if (dashboardFrame != null) {
        dashboardFrame.showAlertsPanel();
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
    emojiMap.put("resources/icons/car.svg", "🚗");
    emojiMap.put("resources/icons/plus.svg", "➕");
    emojiMap.put("resources/icons/alert.svg", "⚠️");
    emojiMap.put("resources/icons/search.svg", "🔍");
    emojiMap.put("resources/icons/calendar.svg", "📅");
    emojiMap.put("resources/icons/check-circle.svg", "✅");
    emojiMap.put("resources/icons/clipboard-check.svg", "📋");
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
    panel.setBorder(new EmptyBorder(0, 0, 0, 16));
    panel.setBackground(BACKGROUND_COLOR); // Set background to white
    
    // Search panel with clear functionality
    JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
    searchPanel.setOpaque(false);
    searchPanel.setBorder(new EmptyBorder(0, 0, 16, 0));
    
    txtFiltrer = new JTextField();
    txtFiltrer.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Rechercher par plaque, marque ou modèle...");
    txtFiltrer.putClientProperty(FlatClientProperties.STYLE, 
        "arc: 12; showClearButton: true; font: +1");
    txtFiltrer.setPreferredSize(new Dimension(250, 36));
    
    // Handle clear button click
    txtFiltrer.addActionListener(e -> {
        if (txtFiltrer.getText().isEmpty()) {
            refreshTable();
        }
    });
    
    // Handle manual text changes
    txtFiltrer.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            if (txtFiltrer.getText().isEmpty()) {
                refreshTable();
            }
        }
        
        @Override
        public void removeUpdate(DocumentEvent e) {
            if (txtFiltrer.getText().isEmpty()) {
                refreshTable();
            }
        }
        
        @Override
        public void changedUpdate(DocumentEvent e) {
            if (txtFiltrer.getText().isEmpty()) {
                refreshTable();
            }
        }
    });
    
    // Search button
    JButton btnSearch = createButton("Rechercher", PRIMARY_COLOR, WHITE);
    btnSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12; font: +1");
    btnSearch.addActionListener(e -> filtrerVoitures());
    
    searchPanel.add(txtFiltrer, BorderLayout.CENTER);
    searchPanel.add(btnSearch, BorderLayout.EAST);
    
    // Table setup
    tblVoitures = new JTable();
    tblVoitures.setAutoCreateRowSorter(true);
    tblVoitures.setModel(new DefaultTableModel(
        new Object[][]{},
        new String[]{"Plaque", "Marque", "Modèle", "Statut"}
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    });

    // Add selection listener to show details when row is selected
    tblVoitures.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            showVehicleDetails();
        }
    });
    
    // Table styling
    tblVoitures.setShowGrid(false);
    tblVoitures.setIntercellSpacing(new Dimension(0, 0));
    tblVoitures.setRowHeight(36);
    tblVoitures.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    tblVoitures.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tblVoitures.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
    tblVoitures.setFillsViewportHeight(true);
    
    // Custom renderer for status column only (column 3)
    tblVoitures.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String status = (String) value;
                
                if ("Disponible".equals(status)) {
                    c.setBackground(new Color(220, 237, 200));
                    c.setForeground(new Color(30, 70, 32));
                } else if ("En sortie".equals(status)) {
                    c.setBackground(new Color(187, 222, 251));
                    c.setForeground(new Color(13, 71, 161));
                } else if ("Réservé".equals(status)) {
                    c.setBackground(new Color(255, 224, 178));
                    c.setForeground(new Color(154, 80, 0));
                } else if ("En sortie/Réservé".equals(status)) {
                    c.setBackground(new Color(255, 229, 204));
                    c.setForeground(new Color(120, 60, 20));
                } else {
                    c.setBackground(table.getBackground());
                    c.setForeground(table.getForeground());
                }
            }
            
            setBorder(new EmptyBorder(0, 5, 0, 5));
            setHorizontalAlignment(JLabel.CENTER);
            return c;
        }
    });
    
    // Default renderer for other columns
    tblVoitures.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return c;
        }
    });
    
    // Scroll pane
    JScrollPane scrollPane = new JScrollPane(tblVoitures);
    scrollPane.setBorder(BorderFactory.createCompoundBorder(
        new MatteBorder(1, 1, 1, 1, BORDER_COLOR),
        new EmptyBorder(5, 5, 5, 5)
    ));
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    
    panel.add(searchPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    
    // Initial load
    SwingUtilities.invokeLater(() -> {
        loadVoitures();
        panel.revalidate();
        panel.repaint();
    });
    
    return panel;
}
    private JPanel createDetailsPanel() {
    // Main card panel with proper sizing
    JPanel cardPanel = new JPanel(new BorderLayout());
    cardPanel.setBorder(BorderFactory.createCompoundBorder(
        new MatteBorder(1, 1, 1, 1, BORDER_COLOR),
        new EmptyBorder(15, 15, 15, 15)
    ));
    cardPanel.setBackground(WHITE);
    cardPanel.setPreferredSize(new Dimension(400, 700)); // Set preferred size

    // Title with proper spacing
    JPanel titlePanel = new JPanel(new BorderLayout());
    titlePanel.setOpaque(false);
    titlePanel.setBorder(new EmptyBorder(0, 0, 15, 0));
    
    JLabel title = new JLabel("Détails du Véhicule");
    title.setFont(new Font("Segoe UI", Font.BOLD, 18));
    titlePanel.add(title, BorderLayout.NORTH);
    
    // Form panel with scroll pane to ensure all fields are visible
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setOpaque(false);
    
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Create form fields with consistent sizing
    Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
    Dimension fieldSize = new Dimension(250, 36);

    // Initialize all text fields
    txtMarque = createStyledTextField(fieldFont, fieldSize);
    txtModele = createStyledTextField(fieldFont, fieldSize);
    txtImmat = createStyledTextField(fieldFont, fieldSize);
    txtAnnee = createStyledTextField(fieldFont, fieldSize);
    txtCouleur = createStyledTextField(fieldFont, fieldSize);
    txtKilometrage = createStyledTextField(fieldFont, fieldSize);
    txtDernierVidange = createStyledTextField(fieldFont, fieldSize);
    txtPrixJour = createStyledTextField(fieldFont, fieldSize);
    
    // Initialize combo boxes with new statut options
    cbCarburant = createStyledComboBox(new String[]{"Essence", "Diesel", "Hybride", "Électrique"}, fieldFont, fieldSize);
    cbStatut = createStyledComboBox(new String[]{"Disponible", "En sortie", "Réservé", "En sortie/Réservé"}, fieldFont, fieldSize);
    
    // Initialize notes area with proper scrolling
    txtNotes = new JTextArea(4, 20);
    txtNotes.setFont(fieldFont);
    txtNotes.setLineWrap(true);
    txtNotes.setWrapStyleWord(true);
    JScrollPane notesScrollPane = new JScrollPane(txtNotes);
    notesScrollPane.setBorder(BorderFactory.createCompoundBorder(
        new MatteBorder(1, 1, 1, 1, BORDER_COLOR),
        new EmptyBorder(5, 5, 5, 5)
    ));
    notesScrollPane.setPreferredSize(new Dimension(250, 80));

    // Add fields to form with proper layout
    addFormRow(formPanel, gbc, "Marque *", txtMarque, 0);
    addFormRow(formPanel, gbc, "Modèle *", txtModele, 1);
    addFormRow(formPanel, gbc, "Immatriculation *", txtImmat, 2);
    addFormRow(formPanel, gbc, "Année", txtAnnee, 3);
    addFormRow(formPanel, gbc, "Couleur", txtCouleur, 4);
    addFormRow(formPanel, gbc, "Kilométrage", txtKilometrage, 5);
    addFormRow(formPanel, gbc, "Dernier vidange (KM)", txtDernierVidange, 6);
    addFormRow(formPanel, gbc, "Carburant", cbCarburant, 7);
    addFormRow(formPanel, gbc, "Statut", cbStatut, 8);
    addFormRow(formPanel, gbc, "Prix par jour (MAD)", txtPrixJour, 9);
    
    // Add notes label and scroll pane
    gbc.gridx = 0; gbc.gridy = 10;
    gbc.gridwidth = 2;
    formPanel.add(createLabel("Notes"), gbc);
    
    gbc.gridy = 11;
    gbc.weighty = 1.0; // Allow notes area to expand
    formPanel.add(notesScrollPane, gbc);
    gbc.weighty = 0.0; // Reset for other components

    // Put form in a scroll pane to ensure all fields are accessible
    JScrollPane formScrollPane = new JScrollPane(formPanel);
    formScrollPane.setBorder(null);
    formScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    formScrollPane.setOpaque(false);
    formScrollPane.getViewport().setOpaque(false);

    // Button panel with fixed height
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    buttonPanel.setPreferredSize(new Dimension(0, 60));
    buttonPanel.setOpaque(false);
    buttonPanel.setBorder(new EmptyBorder(5, 0, 0, 0));

    JButton btnCancel = createButton("Annuler", TEXT_MUTED, WHITE);
    btnCancel.addActionListener(e -> {
        cancelEdit();
        refreshTable();
    });

    JButton btnSave = createButton("Enregistrer", SUCCESS_COLOR, WHITE);
    btnSave.addActionListener(e -> {
        saveVehicle();
        refreshTable();
    });
    addValidationListeners();

    JButton btnEdit = createButton("Modifier", PRIMARY_COLOR, WHITE);
    btnEdit.addActionListener(e -> enableEditMode());

    JButton btnDelete = createButton("Supprimer", DESTRUCTIVE_COLOR, WHITE);
    btnDelete.addActionListener(e -> {
        supprimerVoiture();
        refreshTable();
    });

    buttonPanel.add(btnCancel);
    buttonPanel.add(btnSave);
    buttonPanel.add(btnEdit);
    buttonPanel.add(btnDelete);

    // Add components to main panel
    cardPanel.add(titlePanel, BorderLayout.NORTH);
    cardPanel.add(formScrollPane, BorderLayout.CENTER);
    cardPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    return cardPanel;
}

public void refreshTable() {
    SwingUtilities.invokeLater(() -> {
        txtFiltrer.setText(""); // Clear search field
        loadVoitures(); // Reload all data
    });
}


// Helper method to create the list panel with proper table display


// Helper methods for form creation
private JTextField createStyledTextField(Font font, Dimension size) {
    JTextField field = new JTextField();
    field.setFont(font);
    field.setPreferredSize(size);
    field.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    return field;
}

private JComboBox<String> createStyledComboBox(String[] items, Font font, Dimension size) {
    JComboBox<String> combo = new JComboBox<>(items);
    combo.setFont(font);
    combo.setPreferredSize(size);
    combo.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    return combo;
}

private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, Component field, int row) {
    gbc.gridx = 0; gbc.gridy = row;
    gbc.gridwidth = 1;
    panel.add(createLabel(labelText), gbc);
    
    gbc.gridx = 1;
    panel.add(field, gbc);
}

private JLabel createLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    return label;
}

// Fix the search functionality
private void filtrerVoitures() {
    String searchText = txtFiltrer.getText().trim();
    DefaultTableModel model = (DefaultTableModel) tblVoitures.getModel();
    model.setRowCount(0);
    
    try {
        List<Voiture> filtered = VoitureDAO.searchVoitures(searchText);
        
        for (Voiture v : filtered) {
            model.addRow(new Object[]{
                v.getPlaqueImmatriculation(),
                v.getMarque(),
                v.getModele(),
                v.getStatut() != null ? v.getStatut() : "Disponible"
            });
        }
        
        // Auto-resize columns after filtering
        if (tblVoitures.getColumnModel().getColumnCount() > 0) {
            for (int i = 0; i < tblVoitures.getColumnModel().getColumnCount(); i++) {
                tblVoitures.getColumnModel().getColumn(i).setPreferredWidth(150);
            }
        }
    } catch (SQLException e) {
        showError("Erreur de recherche", e.getMessage());
    }
}

// Update the cancelEdit method
private void cancelEdit() {
    if (tblVoitures.getSelectedRow() >= 0) {
        showVehicleDetails();
    } else {
        clearForm();
    }
    disableFormFields();
    isEditing = false;
    loadVoitures(); // Refresh the table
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
    return button;
}


private void loadVoitures() {
    DefaultTableModel model = (DefaultTableModel) tblVoitures.getModel();
    model.setRowCount(0);
    
    try {
        List<Voiture> voitures = VoitureDAO.getAllVoitures();
        
        for (Voiture v : voitures) {
            model.addRow(new Object[]{
                v.getPlaqueImmatriculation(),
                v.getMarque(),
                v.getModele(),
                v.getStatut() != null ? v.getStatut() : "Disponible"
            });
        }
        
        // Auto-resize columns with dynamic width based on content
        if (tblVoitures.getColumnModel().getColumnCount() > 0) {
            TableColumnModel columnModel = tblVoitures.getColumnModel();
            for (int i = 0; i < columnModel.getColumnCount(); i++) {
                TableColumn column = columnModel.getColumn(i);
                column.setPreferredWidth(150);
                column.setMinWidth(100);
                column.setMaxWidth(200);
                TableCellRenderer headerRenderer = column.getHeaderRenderer();
                if (headerRenderer == null) {
                    headerRenderer = tblVoitures.getTableHeader().getDefaultRenderer();
                }
                Component headerComp = headerRenderer.getTableCellRendererComponent(
                    tblVoitures, column.getHeaderValue(), false, false, 0, i);
                int headerWidth = headerComp.getPreferredSize().width;
                int maxContentWidth = 0;
                for (int row = 0; row < model.getRowCount(); row++) {
                    TableCellRenderer renderer = tblVoitures.getCellRenderer(row, i);
                    Component comp = renderer.getTableCellRendererComponent(
                        tblVoitures, model.getValueAt(row, i), false, false, row, i);
                    maxContentWidth = Math.max(maxContentWidth, comp.getPreferredSize().width);
                }
                int preferredWidth = Math.max(headerWidth, maxContentWidth) + 10;
                column.setPreferredWidth(Math.min(Math.max(preferredWidth, 100), 200));
            }
            tblVoitures.getTableHeader().repaint();
        }
    } catch (SQLException e) {
        showError("Erreur de base de données", "Impossible de charger les voitures : " + e.getMessage());
    }
}

    

    private void showVehicleDetails() {
    int selectedRow = tblVoitures.getSelectedRow();
    if (selectedRow >= 0) {
        String plaque = (String) tblVoitures.getValueAt(selectedRow, 0);
        try {
            Voiture voiture = VoitureDAO.getVoitureByPlaque(plaque);
            if (voiture != null) {
                currentPlaque = voiture.getPlaqueImmatriculation();
                
                // Update form fields
                txtMarque.setText(voiture.getMarque());
                txtModele.setText(voiture.getModele());
                txtImmat.setText(voiture.getPlaqueImmatriculation());
                txtAnnee.setText(voiture.getAnnee() != 0 ? String.valueOf(voiture.getAnnee()) : "");
                txtCouleur.setText(voiture.getCouleur() != null ? voiture.getCouleur() : "");
                txtKilometrage.setText(voiture.getKilometrage() != 0 ? String.valueOf(voiture.getKilometrage()) : "");
                txtDernierVidange.setText(voiture.getDernierVidange() != 0 ? String.valueOf(voiture.getDernierVidange()) : "");
                cbCarburant.setSelectedItem(voiture.getCarburant());
                cbStatut.setSelectedItem(voiture.getStatut() != null ? voiture.getStatut() : "Disponible");
                txtPrixJour.setText(voiture.getPrixJour() != 0 ? String.valueOf(voiture.getPrixJour()) : "");
                txtNotes.setText(voiture.getNotes() != null ? voiture.getNotes() : "");
                
                disableFormFields();
                isEditing = false;
            }
        } catch (SQLException ex) {
            showError("Erreur", "Impossible de charger les détails du véhicule: " + ex.getMessage());
        }
    }
}

    private void showNewVehicleForm() {
        currentPlaque = "";
        clearForm();
        enableFormFields();
        isEditing = true;
    }

    private void enableEditMode() {
        if (tblVoitures.getSelectedRow() >= 0) {
            enableFormFields();
            isEditing = true;
        }
    }

   

    private void saveVehicle() {
    // Clear previous errors
    clearFieldErrors();
    
    // Validate required fields
    if (!validateRequiredFields()) {
        return;
    }
    
    // Validate numeric fields
    if (!validateNumericFields()) {
        return;
    }
    
    try {
        // Handle empty numeric fields
        int kilometrage = 0;
        if (!txtKilometrage.getText().trim().isEmpty()) {
            kilometrage = Integer.parseInt(txtKilometrage.getText().trim());
        }
        
        int dernierVidange = 0;
        if (!txtDernierVidange.getText().trim().isEmpty()) {
            dernierVidange = Integer.parseInt(txtDernierVidange.getText().trim());
        }
        
        double prixJour = 0.0;
        if (!txtPrixJour.getText().trim().isEmpty()) {
            prixJour = Double.parseDouble(txtPrixJour.getText().trim());
        }
        
        // Create Voiture object with correct constructor parameters
        Voiture voiture = new Voiture();
        voiture.setPlaqueImmatriculation(txtImmat.getText().trim());
        voiture.setMarque(txtMarque.getText().trim());
        voiture.setModele(txtModele.getText().trim());
        try {
            voiture.setAnnee(txtAnnee.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtAnnee.getText().trim()));
        } catch (NumberFormatException e) {
            voiture.setAnnee(0);
        }
        voiture.setCouleur(txtCouleur.getText().trim().isEmpty() ? null : txtCouleur.getText().trim());
        voiture.setKilometrage(kilometrage);
        voiture.setDernierVidange(dernierVidange);
        voiture.setCarburant(cbCarburant.getSelectedItem().toString());
        voiture.setStatut(cbStatut.getSelectedItem().toString());
        voiture.setPrixJour(prixJour);
        voiture.setNotes(txtNotes.getText().trim().isEmpty() ? null : txtNotes.getText().trim());
        
        if (currentPlaque.isEmpty()) {
            // New vehicle
            VoitureDAO.addVoiture(voiture);
            showInfo("Succès", "Nouveau véhicule ajouté avec succès");
        } else {
            // Update existing - pass both the updated voiture and current plaque
            VoitureDAO.modifierVoiture(currentPlaque, voiture);
            showInfo("Succès", "Véhicule modifié avec succès");
        }
        
        loadVoitures();
        disableFormFields();
        isEditing = false;
        
    } catch (SQLException e) {
        showError("Erreur de base de données", e.getMessage());
    }
}

    private void supprimerVoiture() {
        int row = tblVoitures.getSelectedRow();
        if (row < 0) {
            showWarning("Aucune sélection", "Veuillez sélectionner un véhicule à supprimer");
            return;
        }
        
        String plaque = (String) tblVoitures.getValueAt(row, 0);
        String marque = (String) tblVoitures.getValueAt(row, 1);
        String modele = (String) tblVoitures.getValueAt(row, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment supprimer ce véhicule ?\n" +
            "Plaque: " + plaque + "\n" +
            "Marque/Modèle: " + marque + " " + modele,
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                VoitureDAO.supprimerVoiture(plaque);
                loadVoitures();
                clearForm();
                showInfo("Succès", "Véhicule supprimé avec succès");
            } catch (SQLException e) {
                showError("Erreur", e.getMessage());
            }
        }
    }

    private void clearForm() {
    txtMarque.setText("");
    txtModele.setText("");
    txtImmat.setText("");
    txtAnnee.setText("");
    txtCouleur.setText("");
    txtKilometrage.setText("");
    txtDernierVidange.setText("");
    cbCarburant.setSelectedIndex(0);
    cbStatut.setSelectedIndex(0);
    txtPrixJour.setText("");
    txtNotes.setText("");
}

    private void enableFormFields() {
    txtMarque.setEnabled(true);
    txtModele.setEnabled(true);
    txtImmat.setEnabled(!isEditing);
    txtAnnee.setEnabled(true);
    txtCouleur.setEnabled(true);
    txtKilometrage.setEnabled(true);
    txtDernierVidange.setEnabled(true);
    cbCarburant.setEnabled(true);
    cbStatut.setEnabled(false); // Statut is non-editable
    txtPrixJour.setEnabled(true);
    txtNotes.setEnabled(true);
}

    // Make sure these methods are properly implemented:
private void disableFormFields() {
    txtMarque.setEnabled(false);
    txtModele.setEnabled(false);
    txtImmat.setEnabled(false);
    txtAnnee.setEnabled(false);
    txtCouleur.setEnabled(false);
    txtKilometrage.setEnabled(false);
    txtDernierVidange.setEnabled(false);
    cbCarburant.setEnabled(false);
    cbStatut.setEnabled(false); // Statut remains non-editable
    txtPrixJour.setEnabled(false);
    txtNotes.setEnabled(false);
}



    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean validateRequiredFields() {
    // Check if required fields are empty
    if (txtMarque.getText().trim().isEmpty()) {
        showFieldError(txtMarque, "La marque est obligatoire");
        return false;
    }
    
    if (txtModele.getText().trim().isEmpty()) {
        showFieldError(txtModele, "Le modèle est obligatoire");
        return false;
    }
    
    if (txtImmat.getText().trim().isEmpty()) {
        showFieldError(txtImmat, "L'immatriculation est obligatoire");
        return false;
    }
    
    return true;
}

private boolean validateNumericFields() {
    // Validate numeric fields
    if (!txtAnnee.getText().trim().isEmpty()) {
        try {
            int annee = Integer.parseInt(txtAnnee.getText().trim());
            if (annee < 1900 || annee > java.time.Year.now().getValue() + 1) {
                showFieldError(txtAnnee, "L'année doit être entre 1900 et " + (java.time.Year.now().getValue() + 1));
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError(txtAnnee, "L'année doit être un nombre valide");
            return false;
        }
    }
    
    if (!txtKilometrage.getText().trim().isEmpty()) {
        try {
            int km = Integer.parseInt(txtKilometrage.getText().trim());
            if (km < 0) {
                showFieldError(txtKilometrage, "Le kilométrage ne peut pas être négatif");
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError(txtKilometrage, "Le kilométrage doit être un nombre valide");
            return false;
        }
    }
    
    if (!txtDernierVidange.getText().trim().isEmpty()) {
        try {
            int vidange = Integer.parseInt(txtDernierVidange.getText().trim());
            if (vidange < 0) {
                showFieldError(txtDernierVidange, "Le dernier vidange ne peut pas être négatif");
                return false;
            }
            
            // Check if vidange is greater than current kilometrage
            if (!txtKilometrage.getText().trim().isEmpty()) {
                int km = Integer.parseInt(txtKilometrage.getText().trim());
                if (vidange > km) {
                    showFieldError(txtDernierVidange, "Le dernier vidange ne peut pas être supérieur au kilométrage actuel");
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            showFieldError(txtDernierVidange, "Le dernier vidange doit être un nombre valide");
            return false;
        }
    }
    
    if (!txtPrixJour.getText().trim().isEmpty()) {
        try {
            double prix = Double.parseDouble(txtPrixJour.getText().trim());
            if (prix < 0) {
                showFieldError(txtPrixJour, "Le prix par jour ne peut pas être négatif");
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError(txtPrixJour, "Le prix par jour doit être un nombre valide");
            return false;
        }
    }
    
    return true;
}

private void showFieldError(JComponent field, String message) {
    // Highlight the field with error color
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(DESTRUCTIVE_COLOR, 2),
        new EmptyBorder(2, 5, 2, 5)
    ));
    
    // Show tooltip with error message
    field.setToolTipText(message);
    
    // Request focus to the problematic field
    field.requestFocus();
    
    // Show error message
    showError("Erreur de validation", message);
}

private void clearFieldErrors() {
    // Clear all field errors and reset borders
    Component[] fields = {
        txtMarque, txtModele, txtImmat, txtAnnee, 
        txtKilometrage, txtDernierVidange, txtPrixJour
    };
    
    for (Component field : fields) {
        if (field instanceof JComponent) {
            JComponent jField = (JComponent) field;
            jField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(5, 5, 5, 5)
            ));
            jField.setToolTipText(null);
        }
    }
}
private void addValidationListeners() {
    // Add document listeners to clear errors when user starts typing
    addDocumentListener(txtMarque);
    addDocumentListener(txtModele);
    addDocumentListener(txtImmat);
    addDocumentListener(txtAnnee);
    addDocumentListener(txtKilometrage);
    addDocumentListener(txtDernierVidange);
    addDocumentListener(txtPrixJour);
}

private void addDocumentListener(JTextField field) {
    field.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            clearFieldError(field);
        }
        
        @Override
        public void removeUpdate(DocumentEvent e) {
            clearFieldError(field);
        }
        
        @Override
        public void changedUpdate(DocumentEvent e) {
            clearFieldError(field);
        }
        
        private void clearFieldError(JTextField field) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(5, 5, 5, 5)
            ));
            field.setToolTipText(null);
        }
    });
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
