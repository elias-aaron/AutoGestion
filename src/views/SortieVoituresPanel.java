/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.SortieDAO;
import dao.VoitureDAO;
import models.SortieVoiture;
import models.Voiture;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import views.DashboardFrame;
/**
 *
 * @author samsung
 */
public class SortieVoituresPanel extends javax.swing.JPanel {
     // Constants
    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private static final Color RENTED_COLOR = new Color(225, 245, 254); // Light blue
    private static final Color RESERVED_COLOR = new Color(255, 243, 224); // Light orange
    private static final Color AVAILABLE_COLOR = new Color(232, 245, 233); // Light green
    private static final int MIN_RENTAL_DAYS = 2;
    
    // DAOs and formatters
    private final VoitureDAO voitureDAO = new VoitureDAO();
    private final SortieDAO sortieDAO = new SortieDAO();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
    
    // UI Components
    private JTable TabledeDonnees;
    private JTextField NomClt;
    private JTextField txtTele;
    private JTextField Avance;
    private JTextField Resteapayer;
    private JTextField LieuArrivee;
    private JTextField LieuRetour;
    private JTextField HeureArrivee;
    private JTextField HeureRetour;
    private JButton BTN_ESortie;
    private JButton BTN_ERetour;
    private JButton BTN_Prolonger;
    private JButton BTN_Annuler;
    private JButton BTN_Init;
    private JButton BTN_Retour;
    private com.toedter.calendar.JDateChooser DateDebut;
    private com.toedter.calendar.JDateChooser DateRetour;
    private com.toedter.calendar.JDateChooser Date_Prolongation;
    
    // State variables
    private SortieVoiture currentRecord;
    private double originalResteApayer;
    private boolean valueChanged = false;
    private SortieVoiture currentEditingRecord;
    private boolean isInitializing = false;
    
    private DashboardFrame dashboardFrame;
    /**
     * Creates new form SortieVoituresPanel
     */
    public SortieVoituresPanel(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
        initilizeComponents();
        setupPanel();
        initCustomComponents();
        startStatusUpdater();
    }
    private void initilizeComponents() {
    // Create a scrollable panel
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
    
    // Vehicles Table Card - wider
    JPanel tableCard = createCardPanel("État de la Flotte", 
            "Cliquez sur un véhicule pour le sélectionner et gérer sa sortie/retour");
    tableCard.add(createTablePanel());
    contentPanel.add(tableCard);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing
    
    // Checkout Form Card - wider
    JPanel formCard = createCardPanel("Informations de Sortie/Retour", 
            "Saisissez les informations du client et les détails de la location");
    formCard.add(createFormPanel());
    contentPanel.add(formCard);
    
    // Add content panel to scroll pane - remove horizontal scrollbar
    JScrollPane scrollPane = new JScrollPane(contentPanel);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // Remove horizontal scrollbar
    add(scrollPane, BorderLayout.CENTER);
}
    
    private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(new Color(250, 250, 250));
    
    // Title panel with logo
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    titlePanel.setBackground(new Color(250, 250, 250));
    
    // Add SVG logo
    Icon logoIcon = loadImageResource("resources/icons/car-out-of-order.svg", 32, 32);
    JLabel logoLabel = new JLabel(logoIcon);
    titlePanel.add(logoLabel);
    
    // Title text
    JLabel titleLabel = new JLabel("Gestion Sortie des Voitures");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(new Color(30, 30, 30));
    
    // Subtitle
    JLabel subtitleLabel = new JLabel("Gérez les sorties et retours de véhicules de votre flotte");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitleLabel.setForeground(new Color(100, 100, 100));
    
    // Create a panel for text to stack title and subtitle vertically
    JPanel textPanel = new JPanel();
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    textPanel.setBackground(new Color(250, 250, 250));
    textPanel.add(titleLabel);
    textPanel.add(subtitleLabel);
    
    titlePanel.add(textPanel);
    
    // Navigation buttons - using createHeaderButton with icons
    JPanel navButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    navButtonPanel.setBackground(new Color(250, 250, 250));
    
    // Use your createHeaderButton method with icon paths
    JButton vehiclesButton = createHeaderButton("Voir Véhicules", new Color(248, 249, 250), 
        new Color(73, 80, 87), "resources/icons/car.svg");
    vehiclesButton.addActionListener(e -> showGestionVoituresPanel());
    
    JButton contractsButton = createHeaderButton("Voir Contrats", new Color(248, 249, 250), 
        new Color(73, 80, 87), "resources/icons/contract.svg");
    contractsButton.addActionListener(e -> showContratsPanel());
    
    navButtonPanel.add(vehiclesButton);
    navButtonPanel.add(contractsButton);
    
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
    private Icon loadImageResource(String path, int width, int height) {
    try {
        // Try to load from classpath using FlatSVGIcon's built-in classpath support
        try {
            FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
            return svgIcon;
        } catch (Exception e) {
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
        }
        
    } catch (Exception e) {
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
    
    private JPanel createTablePanel() {
    JPanel tablePanel = new JPanel(new BorderLayout());
    tablePanel.setBackground(Color.WHITE);
    
    // Set up table model
    String[] columnNames = {"ID", "Plaque", "Marque", "Modéle", "Statut", "Date Sortie", "Date Retour", "Date Reservation"};
    DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) return Integer.class;
            return Object.class;
        }
    };
    
    TabledeDonnees = new JTable(model);
    TabledeDonnees.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    TabledeDonnees.setRowHeight(30);
    TabledeDonnees.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    TabledeDonnees.setCursor(new Cursor(Cursor.HAND_CURSOR));
    
    // Column widths - make them wider
    int[] columnWidths = {60, 120, 120, 120, 150, 120, 120, 150};
    for (int i = 0; i < columnWidths.length; i++) {
        TabledeDonnees.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
    }
    
    JScrollPane scrollPane = new JScrollPane(TabledeDonnees);
    scrollPane.setPreferredSize(new Dimension(1000, 250));
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    
    tablePanel.add(scrollPane, BorderLayout.CENTER);
    
    // Selected vehicle info panel
    JPanel selectedInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    selectedInfoPanel.setBackground(new Color(240, 240, 240));
    selectedInfoPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    selectedInfoPanel.setVisible(false);
    
    JLabel selectedLabel = new JLabel("Véhicule sélectionné:");
    selectedLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    
    JLabel vehicleInfo = new JLabel();
    vehicleInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    selectedInfoPanel.add(selectedLabel);
    selectedInfoPanel.add(vehicleInfo);
    
    tablePanel.add(selectedInfoPanel, BorderLayout.SOUTH);
    
    // Add selection listener
    TabledeDonnees.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            int selectedRow = TabledeDonnees.getSelectedRow();
            if (selectedRow >= 0) {
                String marque = (String) TabledeDonnees.getValueAt(selectedRow, 2);
                String modele = (String) TabledeDonnees.getValueAt(selectedRow, 3);
                String plaque = (String) TabledeDonnees.getValueAt(selectedRow, 1);
                String statut = (String) TabledeDonnees.getValueAt(selectedRow, 4);
                
                vehicleInfo.setText(marque + " " + modele + " (" + plaque + ") - Statut: " + statut);
                selectedInfoPanel.setVisible(true);
            } else {
                selectedInfoPanel.setVisible(false);
            }
        }
    });
    
    return tablePanel;
}
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Client Information Row
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Nom de Client *", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 1;
        NomClt = createTextField();
        formPanel.add(NomClt, gbc);
        
        gbc.gridx = 2;
        formPanel.add(createLabel("Téléphone *", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 3;
        txtTele = createTextField();
        formPanel.add(txtTele, gbc);
        
        gbc.gridx = 4;
        formPanel.add(createLabel("Avance (MAD)", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 5;
        Avance = createTextField();
        Avance.setText("0.00");
        formPanel.add(Avance, gbc);
        
        // Payment Row
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Reste à Payer (MAD)", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 1;
        Resteapayer = createTextField();
        Resteapayer.setText("0.00");
        formPanel.add(Resteapayer, gbc);
        
        // Location Row
        gbc.gridx = 2;
        formPanel.add(createLabel("Lieu Arrivée", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 3;
        LieuArrivee = createTextField();
        formPanel.add(LieuArrivee, gbc);
        
        gbc.gridx = 4;
        formPanel.add(createLabel("Lieu Retour", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 5;
        LieuRetour = createTextField();
        formPanel.add(LieuRetour, gbc);
        
        // Time Row
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Heure Arrivée", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 1;
        HeureArrivee = createTextField();
        HeureArrivee.setText("00:00");
        formPanel.add(HeureArrivee, gbc);
        
        gbc.gridx = 2;
        formPanel.add(createLabel("Heure Retour", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 3;
        HeureRetour = createTextField();
        HeureRetour.setText("00:00");
        formPanel.add(HeureRetour, gbc);
        
        // Dates Row
        gbc.gridx = 4;
        formPanel.add(createLabel("Date Début", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 5;
        DateDebut = createDateChooser();
        formPanel.add(DateDebut, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Date Retour", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 1;
        DateRetour = createDateChooser();
        formPanel.add(DateRetour, gbc);
        
        gbc.gridx = 2;
        formPanel.add(createLabel("Date Prolongation", new Color(30, 30, 30)), gbc);
        
        gbc.gridx = 3;
        Date_Prolongation = createDateChooser();
        formPanel.add(Date_Prolongation, gbc);
        
        // Action Buttons - Moved down with proper spacing
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 6;
        gbc.insets = new Insets(20, 8, 8, 8); // Added top margin to push buttons down
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        BTN_ESortie = createButton("Enregistrer", new Color(76, 175, 80), Color.WHITE);
        BTN_ERetour = createButton("Enregistrer Retour", new Color(33, 150, 243), Color.WHITE);
        BTN_Prolonger = createButton("Prolonger", new Color(255, 152, 0), Color.WHITE);
        BTN_Annuler = createButton("Annuler", new Color(244, 67, 54), Color.WHITE);
        BTN_Init = createButton("Initialiser", new Color(96, 125, 139), Color.WHITE);
        
        
        buttonPanel.add(BTN_ESortie);
        buttonPanel.add(BTN_ERetour);
        buttonPanel.add(BTN_Prolonger);
        buttonPanel.add(BTN_Annuler);
        buttonPanel.add(BTN_Init);
        
        
        formPanel.add(buttonPanel, gbc);
        
        return formPanel;
    }
    private com.toedter.calendar.JDateChooser createDateChooser() {
    com.toedter.calendar.JDateChooser dateChooser = new com.toedter.calendar.JDateChooser();
    dateChooser.setDateFormatString(DATE_FORMAT);
    dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    dateChooser.setPreferredSize(new Dimension(180, 36));
    
    // Apply rounded corners to the date editor text field
    JTextField dateEditor = (JTextField) dateChooser.getDateEditor();
    dateEditor.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    
    return dateChooser;
}
    private JLabel createLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(color);
        return label;
    }
    
    private JTextField createTextField() {
    JTextField textField = new JTextField();
    textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    textField.setPreferredSize(new Dimension(180, 36));
    
    // Apply the same styling as in GestionVoituresPanel
    textField.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    
    return textField;
}
    
    private void setupPanel() {
        setupDatePickers();
        setupTable();
        setupButtons();
        setupInputValidation();
        applyTableColoring();
        updateButtonStates();
        refreshTableData();
        setupResteApayerAutoSave();
    }
    
    private void setupResteApayerAutoSave() {
        javax.swing.Timer timer = new javax.swing.Timer(500, null);
        timer.setRepeats(false);
        
        Resteapayer.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }
        });
        
        timer.addActionListener(e -> saveResteApayer());
    }
    
    private void saveResteApayer() {
        if (currentRecord == null || isInitializing) {
            return; // Skip during initialization or if no record
        }

        try {
            String textValue = Resteapayer.getText().trim();
            double newValue = textValue.isEmpty() || textValue.equals("0.00") ? 0.0 : Double.parseDouble(textValue);
            
            // Only save if the value has actually changed from the original
            if (Math.abs(newValue - originalResteApayer) > 0.001) {
                boolean success = sortieDAO.updateResteApayer(currentRecord.getId(), newValue);
                
                if (success) {
                    currentRecord.setResteAPayer(newValue);
                    originalResteApayer = newValue; // Update original value
                    showSaveSuccess();
                } else {
                    revertToOriginalValue();
                    showSaveError();
                }
            }
        } catch (NumberFormatException e) {
            revertToOriginalValue();
            showSaveError();
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            revertToOriginalValue();
            showSaveError();
        }
    }

    private void revertToOriginalValue() {
        if (originalResteApayer == 0.0) {
            Resteapayer.setText(""); // Show empty for zero values
        } else {
            Resteapayer.setText(String.format("%.2f", originalResteApayer));
        }
    }

    private void showSaveSuccess() {
        Resteapayer.setBackground(new Color(200, 255, 200)); // Light green
        new javax.swing.Timer(1000, e -> Resteapayer.setBackground(Color.WHITE)).start();
    }

    private void showSaveError() {
        Resteapayer.setBackground(new Color(255, 200, 200)); // Light red
        new javax.swing.Timer(1000, e -> Resteapayer.setBackground(Color.WHITE)).start();
    }
    
    private void setupDatePickers() {
        Date today = new Date();
        DateDebut.setDate(today);
        DateDebut.setDateFormatString(DATE_FORMAT);
        
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, MIN_RENTAL_DAYS);
        Date defaultReturnDate = cal.getTime();
        
        DateRetour.setDate(defaultReturnDate);
        DateRetour.setDateFormatString(DATE_FORMAT);
        
        Date_Prolongation.setDate(defaultReturnDate);
        Date_Prolongation.setDateFormatString(DATE_FORMAT);
        
        // Date change listeners
        DateDebut.addPropertyChangeListener("date", evt -> updateReturnDates());
        DateRetour.addPropertyChangeListener("date", evt -> {
            if (DateRetour.getDate() != null) {
                Date_Prolongation.setDate(DateRetour.getDate());
            }
        });
    }
    
    private void updateReturnDates() {
        Date startDate = DateDebut.getDate();
        if (startDate != null) {
            Calendar minCal = Calendar.getInstance();
            minCal.setTime(startDate);
            minCal.add(Calendar.DAY_OF_MONTH, MIN_RENTAL_DAYS);
            
            if (DateRetour.getDate() == null || DateRetour.getDate().before(minCal.getTime())) {
                DateRetour.setDate(minCal.getTime());
            }
            Date_Prolongation.setDate(DateRetour.getDate());
        }
    }
    
    private void setupTable() {
        // Mouse listeners
        TabledeDonnees.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int selectedRow = TabledeDonnees.rowAtPoint(evt.getPoint());
                if (selectedRow < 0) return;

                if (evt.getClickCount() == 2) {
                    handleCarDoubleClick();
                } else if (evt.getClickCount() == 1) {
                    confirmClearFields();
                }
            }
        });
    }
    
    private void confirmClearFields() {
        if (!NomClt.getText().trim().isEmpty() || !txtTele.getText().trim().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Les champs contiennent des données. Voulez-vous les effacer pour une nouvelle réservation ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) return;
        }
        clearClientFields();
        updateButtonStates();
    }
    
    private void setupButtons() {
        BTN_ESortie.addActionListener(e -> enregistrerSortie());
        BTN_ERetour.addActionListener(e -> {
            try {
                enregistrerRetour();
            } catch (Exception ex) {
                Logger.getLogger(SortieVoituresPanel.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        BTN_Prolonger.addActionListener(e -> prolongerLocation());
        BTN_Annuler.addActionListener(e -> {
            try {
                annulerLocationOuReservation();
            } catch (Exception ex) {
                Logger.getLogger(SortieVoituresPanel.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        BTN_Init.addActionListener(e -> {
            try {
                int selectedRow = TabledeDonnees.getSelectedRow();
                if (selectedRow == -1) {
                    showMessage("Veuillez sélectionner une voiture", "Information");
                    return;
                }

                int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
                String plaque = (String) TabledeDonnees.getValueAt(selectedRow, 1);

                // Strong confirmation
                int confirm = JOptionPane.showConfirmDialog(
                    SortieVoituresPanel.this,
                    "ATTENTION: Cela va SUPPRIMER TOUTES les réservations de cette voiture.\n" +
                    "Êtes-vous absolument sûr?",
                    "Confirmation de suppression",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // ACTUALLY DELETE the reservations
                int deletedCount = sortieDAO.deleteAllReservationsForCar(voitureId);
                
                // Force refresh from database
                refreshTableData();
                
                // Verify the car is now available
                String newStatus = (String) TabledeDonnees.getValueAt(selectedRow, 4);
                if (!"Disponible".equals(newStatus)) {
                    // If still not available, update manually
                    TabledeDonnees.setValueAt("Disponible", selectedRow, 4);
                    TabledeDonnees.setValueAt("", selectedRow, 7); // Clear reservation dates
                    showSuccess("Forcé à disponible. " + deletedCount + " réservations supprimées.");
                } else {
                    showSuccess(deletedCount + " réservations supprimées. Voiture maintenant disponible.");
                }
                
            } catch (SQLException ex) {
                showError("ERREUR: Échec de suppression: " + ex.getMessage());
                ex.printStackTrace(); // Print full stack trace for debugging
            }
        });
        
    }

    private void setupInputValidation() {
        // Numeric validation for advance payment
        Avance.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE || c == '.')) {
                    e.consume();
                }
            }
        });
        
        // ResteAPayer validation
        Resteapayer.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE || c == '.')) {
                    e.consume();
                }
            }
        });
        
        // Phone number validation
        txtTele.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c)){
                    e.consume();
                }
            }
        });
        
        // Time validation for HeureArrivee
        HeureArrivee.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                String text = HeureArrivee.getText();
                char c = e.getKeyChar();
                
                // Only allow digits and colon
                if (!(Character.isDigit(c) || c == ':' || c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE)) {
                    e.consume();
                    return;
                }
                
                // Auto-insert colon after 2 digits
                if (Character.isDigit(c) && text.length() == 2 && HeureArrivee.getSelectedText() == null) {
                    HeureArrivee.setText(text + ":");
                    HeureArrivee.setCaretPosition(3);
                }
                
                // Limit to 5 characters (HH:MM)
                if (text.length() >= 5 && HeureArrivee.getSelectedText() == null) {
                    e.consume();
                }
            }
        });
        
        // Time validation for HeureRetour
        HeureRetour.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                String text = HeureRetour.getText();
                char c = e.getKeyChar();
                
                // Only allow digits and colon
                if (!(Character.isDigit(c) || c == ':' || c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE)) {
                    e.consume();
                    return;
                }
                
                // Auto-insert colon after 2 digits
                if (Character.isDigit(c) && text.length() == 2 && HeureRetour.getSelectedText() == null) {
                    HeureRetour.setText(text + ":");
                    HeureRetour.setCaretPosition(3);
                }
                
                // Limit to 5 characters (HH:MM)
                if (text.length() >= 5 && HeureRetour.getSelectedText() == null) {
                    e.consume();
                }
            }
        });
    }
    
    private void startStatusUpdater() {
        javax.swing.Timer timer = new javax.swing.Timer(60000, e -> updateRentalStatuses());
        timer.setInitialDelay(0);
        timer.start();
    }
    
    private void updateRentalStatuses() {
        try {
            int updatedCount = sortieDAO.activateEligibleReservations();
            if (updatedCount > 0) {
                refreshTableData();
               
            }
        } catch (SQLException ex) {
            showError("Erreur de mise à jour: " + ex.getMessage());
        }
    }
    
    private void initCustomComponents() {
        // Already called in setupPanel()
    }
    
    private void handleCarDoubleClick() {
        int selectedRow = TabledeDonnees.getSelectedRow();
        if (selectedRow < 0) {
            showMessage("Aucune ligne sélectionnée", "Information");
            return;
        }

        int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
        String status = (String) TabledeDonnees.getValueAt(selectedRow, 4);

        if ("Disponible".equals(status)) {
            clearClientFields();
            return;
        }

        try {
            List<SortieVoiture> activeRecords = loadActiveRecords(voitureId);
            if (activeRecords.isEmpty()) {
                clearClientFields();
                showMessage("Aucune location ou réservation active trouvée", "Information");
                return;
            }

            SortieVoiture selectedRecord = selectRecordFromMultiple(activeRecords);
            if (selectedRecord != null) {
                populateFormFields(selectedRecord);
            }
        } catch (SQLException ex) {
            showError("Erreur de base de données: " + ex.getMessage());
        }
    }

    private List<SortieVoiture> loadActiveRecords(int voitureId) throws SQLException {
        List<SortieVoiture> activeRecords = new ArrayList<>();
        
        // Active rental
        sortieDAO.getSortiesActives().stream()
            .filter(s -> s.getVoitureId() == voitureId)
            .filter(s -> !s.isReservation())
            .filter(s -> !s.isAnnule())
            .findFirst()
            .ifPresent(activeRecords::add);

        // Active reservations
        activeRecords.addAll(sortieDAO.getReservationsByVoiture(voitureId).stream()
            .filter(r -> !r.isAnnule())
            .collect(Collectors.toList()));

        return activeRecords;
    }
    
    private SortieVoiture selectRecordFromMultiple(List<SortieVoiture> records) {
        if (records.size() == 1) return records.get(0);
        
        String[] options = records.stream()
            .map(r -> String.format("%s - %s (%s)",
                r.isReservation() ? "Réservation" : "Location",
                r.getClient() != null ? r.getClient() : "N/A",
                r.getTelephone() != null ? r.getTelephone() : "N/A"))
            .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Sélectionnez une entrée à afficher:",
            "Choix des données",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);

        return selected != null ? records.get(Arrays.asList(options).indexOf(selected)) : null;
    }
    
    private void populateFormFields(SortieVoiture record) {
        // Set initialization flag
        isInitializing = true;
        
        try {
            // Set up new record
            this.currentRecord = record;
            this.currentEditingRecord = record;
            this.originalResteApayer = record.getResteAPayer();
            this.valueChanged = false;
            
            // Set all fields
            NomClt.setText(record.getClient() != null ? record.getClient() : "");
            txtTele.setText(record.getTelephone() != null ? record.getTelephone() : "");
            Avance.setText(String.format("%.2f", record.getAvance()));
            
            // Show 0.00 for zero values, otherwise the actual value
            Resteapayer.setText(record.getResteAPayer() == 0 ? "0.00" : String.format("%.2f", record.getResteAPayer()));
            
            // Set the new fields
            LieuArrivee.setText(record.getLieuArrivee() != null ? record.getLieuArrivee() : "");
            LieuRetour.setText(record.getLieuRetour() != null ? record.getLieuRetour() : "");
            HeureArrivee.setText(record.getHeureArrivee() != null ? record.getHeureArrivee() : "00:00");
            HeureRetour.setText(record.getHeureRetour() != null ? record.getHeureRetour() : "00:00");
            
            DateDebut.setDate(record.getDateDebut());
            DateRetour.setDate(record.getDateRetour());
        } finally {
            // Always reset initialization flag
            isInitializing = false;
        }
    }
    
    private void clearClientFields() {
        isInitializing = true;
        try {
            NomClt.setText("");
            txtTele.setText("");
            Avance.setText("0.00");
            Resteapayer.setText("0.00"); // Show 0.00 instead of empty
            LieuArrivee.setText("");
            LieuRetour.setText("");
            HeureArrivee.setText("00:00");
            HeureRetour.setText("00:00");
            DateDebut.setDate(new Date());
            
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DATE, MIN_RENTAL_DAYS);
            DateRetour.setDate(cal.getTime());
            Date_Prolongation.setDate(cal.getTime());
            
            currentRecord = null;
            currentEditingRecord = null;
            valueChanged = false;
            originalResteApayer = 0.0;
        } finally {
            isInitializing = false;
        }
    }

    // Enhanced refreshTableData method
    private void refreshTableData() {
    DefaultTableModel model = (DefaultTableModel) TabledeDonnees.getModel();
    model.setRowCount(0);
    
    try {
        Date now = new Date();
        
        for (Voiture voiture : voitureDAO.getAllVoitures()) {
            List<SortieVoiture> allSorties = sortieDAO.getSortiesByVoiture(voiture.getId());
            
            // Determine current status
            String status = "Disponible";
            String dateSortie = "";
            String dateRetour = "";
            String reservationDates = "";
            
            // Check for active rentals (currently out)
            Optional<SortieVoiture> activeRental = allSorties.stream()
                .filter(s -> !s.isReservation())
                .filter(s -> !s.isAnnule())
                .filter(s -> s.getDateSortie() != null && s.getDateSortie().before(now))
                .filter(s -> s.getDateRetour() == null || s.getDateRetour().after(now))
                .findFirst();
            
            // Check for future reservations
            List<SortieVoiture> activeReservations = allSorties.stream()
                .filter(SortieVoiture::isReservation)
                .filter(s -> !s.isAnnule())
                .filter(s -> s.getDateRetour().after(now))
                .sorted(Comparator.comparing(SortieVoiture::getDateDebut))
                .collect(Collectors.toList());

            // Status determination logic
            if (activeRental.isPresent()) {
                SortieVoiture rental = activeRental.get();
                status = "En sortie";
                dateSortie = dateFormat.format(rental.getDateSortie());
                dateRetour = rental.getDateRetour() != null ? 
                    dateFormat.format(rental.getDateRetour()) : "";
                
                if (!activeReservations.isEmpty()) {
                    status = "En sortie/Réservé";
                    reservationDates = activeReservations.stream()
                        .map(r -> dateFormat.format(r.getDateDebut()) + " - " + dateFormat.format(r.getDateRetour()))
                        .collect(Collectors.joining(", "));
                }
            } else if (!activeReservations.isEmpty()) {
                status = "Réservé";
                reservationDates = activeReservations.stream()
                    .map(r -> dateFormat.format(r.getDateDebut()) + " - " + dateFormat.format(r.getDateRetour()))
                    .collect(Collectors.joining(", "));
            }
            
            // Update statut in voitures table with null check
            String currentStatut = voiture.getStatut();
            if (currentStatut == null || !currentStatut.equals(status)) {
                voiture.setStatut(status);
                voitureDAO.modifierVoiture(voiture.getPlaqueImmatriculation(), voiture);
            }
            
            model.addRow(new Object[]{
                voiture.getId(),
                voiture.getPlaqueImmatriculation(),
                voiture.getMarque(),
                voiture.getModele(),
                status,
                dateSortie,
                dateRetour,
                reservationDates
            });
        }
        
        applyTableColoring();
        updateButtonStates();
        
    } catch (SQLException ex) {
        showError("Erreur de chargement: " + ex.getMessage());
    }
}
     
    private void applyTableColoring() {
        TabledeDonnees.setDefaultRenderer(Object.class, new StatusCellRenderer());
    }
    
    private void updateButtonStates() {
        int selectedRow = TabledeDonnees.getSelectedRow();
        boolean hasSelection = selectedRow >= 0;
        String status = hasSelection ? (String) TabledeDonnees.getValueAt(selectedRow, 4) : null;

        BTN_ESortie.setEnabled(true);
        BTN_ERetour.setEnabled(hasSelection && (status != null && status.contains("En sortie")));
        
        boolean canProlongOrCancel = hasSelection && 
            (status != null && (status.contains("En sortie") || status.contains("Réservé")));
        
        BTN_Prolonger.setEnabled(canProlongOrCancel);
        BTN_Annuler.setEnabled(canProlongOrCancel);
    }

    private void annulerLocationOuReservation() throws Exception {
        try {
            int selectedRow = validateCancellationSelection();
            int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
            String currentStatus = (String) TabledeDonnees.getValueAt(selectedRow, 4);

            List<SortieVoiture> activeRecords = loadActiveRecordsForCancellation(voitureId);
            
            if (activeRecords.isEmpty()) {
                if (!currentStatus.equals("Disponible")) {
                    refreshTableData();
                    showMessage("Cette voiture est déjà disponible", "Information");
                } else {
                    showMessage("Aucune location/réservation active trouvée", "Information");
                }
                return;
            }

            if (activeRecords.size() == 1) {
                confirmAndCancelRecord(activeRecords.get(0));
            } else {
                showCancellationSelectionDialog(activeRecords);
            }

            refreshTableData();
            clearClientFields();
        } catch (SQLException e) {
            showError("Erreur de base de données: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private int validateCancellationSelection() throws Exception {
        int selectedRow = TabledeDonnees.getSelectedRow();
        if (selectedRow == -1) {
            throw new Exception("Veuillez sélectionner une voiture");
        }
        return selectedRow;
    }
    
    private List<SortieVoiture> loadActiveRecordsForCancellation(int voitureId) throws SQLException {
        List<SortieVoiture> activeRecords = new ArrayList<>();
        
        // Get all records for this car
        List<SortieVoiture> allRecords = sortieDAO.getSortiesByVoiture(voitureId);
        
        Date now = new Date();
        
        for (SortieVoiture record : allRecords) {
            // Skip canceled records
            if (record.isAnnule()) {
                continue;
            }
            
            // Check if it's an active rental or reservation
            if (!record.isReservation()) {
                // For rentals: check if date_sortie exists and date_retour is in future or null
                if (record.getDateSortie() != null && 
                    (record.getDateRetour() == null || record.getDateRetour().after(now))) {
                    activeRecords.add(record);
                }
            } else {
                // For reservations: check if date_retour is in future
                if (record.getDateRetour() != null && record.getDateRetour().after(now)) {
                    activeRecords.add(record);
                }
            }
        }
        
        return activeRecords;
    }
    
    private void confirmAndCancelRecord(SortieVoiture record) {
        // Safely format dates
        String dateDebutStr = record.getDateDebut() != null ? 
            dateFormat.format(record.getDateDebut()) : "N/A";
        String dateRetourStr = record.getDateRetour() != null ? 
            dateFormat.format(record.getDateRetour()) : "N/A";

        String message = String.format(
            "Confirmez-vous l'annulation de cette %s?\n\n" +
            "Client: %s\n" +
            "Téléphone: %s\n" +
            "Période: %s à %s",
            record.isReservation() ? "réservation" : "location",
            record.getClient() != null ? record.getClient() : "N/A",
            record.getTelephone() != null ? record.getTelephone() : "N/A",
            dateDebutStr,
            dateRetourStr
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            message,
            "Confirmation d'annulation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = record.isReservation() 
                    ? sortieDAO.annulerReservation(record.getId())
                    : sortieDAO.annulerLocation(record.getId());

                if (success) {
                    showMessage("Opération annulée avec succès", "Succès");
                    clearClientFields();
                    refreshTableData();
                } else {
                    showError("Échec de l'annulation");
                }
            } catch (SQLException ex) {
                showError("Erreur lors de l'annulation: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
    
    private void showCancellationSelectionDialog(List<SortieVoiture> records) {
        String[] options = records.stream()
            .map(r -> {
                String type = r.isReservation() ? "Réservation" : "Location active";
                String debut = r.getDateDebut() != null ? 
                    dateFormat.format(r.getDateDebut()) : "Date inconnue";
                String retour = r.getDateRetour() != null ? 
                    dateFormat.format(r.getDateRetour()) : "Date inconnue";
                return String.format("%s - Client: %s (%s à %s)", 
                    type, r.getClient(), debut, retour);
            })
            .toArray(String[]::new);
        
        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Cette voiture a plusieurs locations/réservations.\nVoulez-vous sélectionner celle à annuler:",
            "Annulation de location",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        if (selected != null) {
            confirmAndCancelRecord(records.get(Arrays.asList(options).indexOf(selected)));
        }
    }

    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void prolongerLocation() {
        try {
            int selectedRow = validateProlongationSelection();
            Date nouvelleDate = validateProlongationDate();
            int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
            
            Optional<SortieVoiture> activeRental = sortieDAO.getSortiesActives().stream()
                .filter(s -> s.getVoitureId() == voitureId)
                .findFirst();

            if (!activeRental.isPresent()) {
                showError("Aucune location active trouvée");
                return;
            }

            if (sortieDAO.prolongerLocation(activeRental.get().getId(), nouvelleDate)) {
                updateUIAfterProlongation(selectedRow, nouvelleDate);
                showSuccess("Location prolongée jusqu'au " + dateFormat.format(nouvelleDate));
            } else {
                showError("Échec de la prolongation");
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
    
    private int validateProlongationSelection() throws Exception {
        int selectedRow = TabledeDonnees.getSelectedRow();
        if (selectedRow == -1) {
            throw new Exception("Veuillez sélectionner une voiture");
        }
        return selectedRow;
    }
    
    private Date validateProlongationDate() throws Exception {
        Date nouvelleDate = Date_Prolongation.getDate();
        if (nouvelleDate == null) {
            throw new Exception("Veuillez sélectionner une date valide");
        }
        
        Date currentReturnDate = DateRetour.getDate();
        if (nouvelleDate.equals(currentReturnDate)) {
            throw new Exception("La date de prolongation doit être après la date de retour actuelle");
        }
        
        return nouvelleDate;
    }
    
    private void updateUIAfterProlongation(int selectedRow, Date newDate) {
        DateRetour.setDate(newDate);
        TabledeDonnees.setValueAt(dateFormat.format(newDate), selectedRow, 6);
    }
    
    private void enregistrerSortie() {
        try {
            validateInputs();
            
            int selectedRow = TabledeDonnees.getSelectedRow();
            int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
            String plaque = TabledeDonnees.getValueAt(selectedRow, 1).toString();
            String currentStatus = (String) TabledeDonnees.getValueAt(selectedRow, 4);
            
            // Prepare rental/reservation record
            SortieVoiture sortie = createSortieRecord(voitureId, plaque);
            
            // Check availability with override option for rentals
            boolean isOverrideNeeded = false;
            if (!isVehicleAvailableForRental(sortie) && !sortie.isReservation() && "Réservé".equals(currentStatus)) {
                // Prompt to override reservation for a rental
                List<SortieVoiture> reservations = sortieDAO.getReservationsByVoiture(voitureId).stream()
                    .filter(r -> r.getDateDebut().after(new Date()) && !r.isAnnule())
                    .collect(Collectors.toList());
                if (!reservations.isEmpty()) {
                    int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Cette voiture est réservée. Voulez-vous la louer maintenant, en ignorant la réservation ?\n" +
                        "Réservation: " + reservations.get(0).getClient() + " (" +
                        dateFormat.format(reservations.get(0).getDateDebut()) + " - " +
                        dateFormat.format(reservations.get(0).getDateRetour()) + ")\n" +
                        "La réservation restera valide après le retour.",
                        "Confirmation de location",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        isOverrideNeeded = true;
                    } else {
                        return;
                    }
                }
            } else if (!isVehicleAvailableForReservation(sortie) && sortie.isReservation()) {
                // Show error for duplicate reservation
                List<SortieVoiture> overlappingReservations = sortieDAO.getReservationsByVoiture(voitureId).stream()
                    .filter(r -> !r.isAnnule())
                    .filter(r -> {
                        Date rStart = r.getDateDebut();
                        Date rEnd = r.getDateRetour();
                        Date sStart = sortie.getDateDebut();
                        Date sEnd = sortie.getDateRetour();
                        return (sStart.before(rEnd) && sEnd.after(rStart)); // Overlap check
                    })
                    .collect(Collectors.toList());
                if (!overlappingReservations.isEmpty()) {
                    showError("Erreur : Réservation en double détectée pour cette période.\n" +
                             "Réservation existante: " + overlappingReservations.get(0).getClient() + " (" +
                             dateFormat.format(overlappingReservations.get(0).getDateDebut()) + " - " +
                             dateFormat.format(overlappingReservations.get(0).getDateRetour()) + ")");
                    return;
                }
            }

            if (!isOverrideNeeded && !isVehicleAvailableForRental(sortie) && !isVehicleAvailableForReservation(sortie)) {
                showError("La voiture n'est pas disponible pour cette période");
                return;
            }

            if (!sortie.isReservation()) {
                sortie.setDateSortie(new Date()); // Set current date for rental
            }
            
            if (sortieDAO.enregistrerSortie(sortie)) {
                refreshTableData();
                clearClientFields();
                showSuccess(sortie.isReservation() ? 
                    "Réservation enregistrée" : 
                    "Sortie enregistrée - Retour prévu le " + dateFormat.format(sortie.getDateRetour()));
            } else {
                showError("Échec de l'enregistrement");
            }
        } catch (Exception e) {
            handleRegistrationError(e);
        }
    }
    
    private void validateInputs() throws Exception {
        if (TabledeDonnees.getSelectedRow() == -1) {
            throw new Exception("Veuillez sélectionner une voiture");
        }
        
        if (NomClt.getText().trim().isEmpty()) {
            NomClt.requestFocus();
            throw new Exception("Le nom du client est requis");
        }
        
        if (txtTele.getText().trim().isEmpty()) {
            txtTele.requestFocus();
            throw new Exception("Le numéro de téléphone est requis");
        }
        
        try {
            double avance = Double.parseDouble(Avance.getText());
            if (avance < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Avance.requestFocus();
            throw new Exception("Montant d'avance invalide");
        }
        
        try {
            double resteAPayer = Double.parseDouble(Resteapayer.getText());
            if (resteAPayer < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Resteapayer.requestFocus();
            throw new Exception("Montant du reste à payer invalide");
        }
        
        // Validate time format if not empty
        String heureArriveeText = HeureArrivee.getText().trim();
        if (!heureArriveeText.isEmpty() && !heureArriveeText.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            HeureArrivee.requestFocus();
            throw new Exception("Format d'heure d'arrivée invalide. Utilisez HH:MM (ex: 14:30)");
        }
        
        String heureRetourText = HeureRetour.getText().trim();
        if (!heureRetourText.isEmpty() && !heureRetourText.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            HeureRetour.requestFocus();
            throw new Exception("Format d'heure de retour invalide. Utilisez HH:MM (ex: 14:30)");
        }
        
        validateDates();
    }
    
    private void validateDates() throws Exception {
        Date dateDebut = DateDebut.getDate();
        Date dateRetour = DateRetour.getDate();
        
        if (dateRetour == null || dateDebut == null) {
            throw new Exception("Veuillez sélectionner des dates valides");
        }
        
        Calendar minCal = Calendar.getInstance();
        minCal.setTime(dateDebut);
        minCal.add(Calendar.DAY_OF_MONTH, MIN_RENTAL_DAYS);
        Date minReturnDate = minCal.getTime();
        
        if (dateRetour.before(minReturnDate)) {
            throw new Exception("La durée minimum de location est " + MIN_RENTAL_DAYS + " jours");
        }
        
        if (dateRetour.before(dateDebut)) {
            throw new Exception("La date de retour doit être après la date de début");
        }
    }
    
    private SortieVoiture createSortieRecord(int voitureId, String plaque) throws ParseException {
    SortieVoiture sortie = new SortieVoiture();
    sortie.setVoitureId(voitureId);
    sortie.setPlaque(plaque);
    sortie.setClient(NomClt.getText().trim());
    sortie.setTelephone(txtTele.getText().trim());
    sortie.setAvance(Double.parseDouble(Avance.getText()));
    sortie.setResteAPayer(Double.parseDouble(Resteapayer.getText()));
    sortie.setDateDebut(DateDebut.getDate());
    sortie.setDateRetour(DateRetour.getDate());
    
    // Set the new fields
    sortie.setLieuArrivee(LieuArrivee.getText().trim());
    sortie.setLieuRetour(LieuRetour.getText().trim());
    
    // Add heure validation and setting
    String heureArriveeText = HeureArrivee.getText().trim();
    if (!heureArriveeText.isEmpty()) {
        if (!heureArriveeText.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new ParseException("Format d'heure d'arrivée invalide. Utilisez HH:MM", 0);
        }
        sortie.setHeureArrivee(heureArriveeText);
    } else {
        sortie.setHeureArrivee(null);
    }
    
    String heureRetourText = HeureRetour.getText().trim();
    if (!heureRetourText.isEmpty()) {
        if (!heureRetourText.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new ParseException("Format d'heure de retour invalide. Utilisez HH:MM", 0);
        }
        sortie.setHeureRetour(heureRetourText);
    } else {
        sortie.setHeureRetour(null);
    }

    // Determine if this is a reservation
    SimpleDateFormat dateOnly = new SimpleDateFormat("yyyy-MM-dd");
    Date dateDebutTruncated = dateOnly.parse(dateOnly.format(DateDebut.getDate()));
    Date nowTruncated = dateOnly.parse(dateOnly.format(new Date()));
    boolean isReservation = !dateDebutTruncated.before(nowTruncated);
    
    sortie.setReservation(isReservation);
    sortie.setProlongee(false);
    sortie.setStatut(isReservation ? "Réservé" : "En sortie");
    
    if (!isReservation) {
        sortie.setDateSortie(new Date());
    }
    
    // FIXED: Removed the problematic status update that was causing the error
    // The status should be updated by the DAO method, not here
    // This was the source of the "No value specified for parameter 1" error
    
    return sortie;
}
    
    private boolean isVehicleAvailableForRental(SortieVoiture sortie) throws SQLException {
        if (sortie.isReservation()) {
            return voitureDAO.isAvailableForReservation(
                sortie.getVoitureId(), 
                sortie.getDateDebut(), 
                sortie.getDateRetour());
        } else {
            return !voitureDAO.hasActiveRental(sortie.getVoitureId(), sortie.getDateDebut(), sortie.getDateRetour()) &&
                   !voitureDAO.hasOverlappingReservation(sortie.getVoitureId(), sortie.getDateDebut(), sortie.getDateRetour());
        }
    }
    
    private boolean isVehicleAvailableForReservation(SortieVoiture sortie) throws SQLException {
        if (!sortie.isReservation()) {
            return false;
        }
        
        // Check for active rentals
        if (voitureDAO.hasActiveRental(sortie.getVoitureId(), sortie.getDateDebut(), sortie.getDateRetour())) {
            return false;
        }
        
        // Check for overlapping non-canceled reservations
        List<SortieVoiture> existingReservations = sortieDAO.getReservationsByVoiture(sortie.getVoitureId()).stream()
            .filter(r -> !r.isAnnule())
            .filter(r -> {
                Date rStart = r.getDateDebut();
                Date rEnd = r.getDateRetour();
                Date sStart = sortie.getDateDebut();
                Date sEnd = sortie.getDateRetour();
                return (sStart.before(rEnd) && sEnd.after(rStart));
            })
            .collect(Collectors.toList());
        
        return existingReservations.isEmpty();
    }
    
    private void handleRegistrationError(Exception e) {
        if (e.getMessage() != null && !e.getMessage().isEmpty()) {
            showError(e.getMessage());
        } else {
            showError("Erreur inattendue: " + e.getClass().getSimpleName());
        }
        e.printStackTrace();
    }
    
    private void enregistrerRetour() throws Exception {
        try {
            int selectedRow = validateReturnSelection();
            int voitureId = (int) TabledeDonnees.getValueAt(selectedRow, 0);
            String currentStatus = (String) TabledeDonnees.getValueAt(selectedRow, 4); // Column 4 is status
            
            
            // Fetch the active rental for this car
            Optional<SortieVoiture> activeRental = sortieDAO.getSortiesActives().stream()
                .filter(s -> s.getVoitureId() == voitureId && !s.isReservation())
                .findFirst();

            if (!activeRental.isPresent()) {
              
                showError("Aucune location active trouvée pour cette voiture");
                return;
            }

            SortieVoiture rental = activeRental.get();
       
            
            if (sortieDAO.enregistrerRetour(rental.getId())) {
                updateUIAfterReturn(selectedRow, voitureId);
                showSuccess("Retour enregistré avec succès");
                refreshTableData(); // Ensure table reflects the change
            } else {
                showError("Échec de l'enregistrement du retour. Vérifiez les logs pour plus de détails.");
            }
        } catch (SQLException e) {
            showError("Erreur de base de données: " + e.getMessage());
        }
    }
    
    private int validateReturnSelection() throws Exception {
        int selectedRow = TabledeDonnees.getSelectedRow();
        if (selectedRow == -1) {
            throw new Exception("Veuillez sélectionner une voiture à retourner");
        }
        
        String currentStatus = (String) TabledeDonnees.getValueAt(selectedRow, 4);
        if (!currentStatus.contains("En sortie")) {
            throw new Exception("Cette voiture n'est pas actuellement en location");
        }
        
        return selectedRow;
    }

    private void updateUIAfterReturn(int selectedRow, int voitureId) throws SQLException {
        DefaultTableModel model = (DefaultTableModel) TabledeDonnees.getModel();
        
        // Check for future reservations
        List<SortieVoiture> reservations = sortieDAO.getReservationsByVoiture(voitureId).stream()
            .filter(r -> r.getDateDebut().after(new Date()))
            .filter(r -> !r.isAnnule())
            .collect(Collectors.toList());
        
        if (!reservations.isEmpty()) {
            model.setValueAt("Réservé", selectedRow, 4); // Set to "Réservé" only
            model.setValueAt("", selectedRow, 5); // Clear date_sortie
            model.setValueAt("", selectedRow, 6); // Clear date_retour
            model.setValueAt(
                reservations.stream()
                    .map(r -> dateFormat.format(r.getDateDebut()) + " - " + dateFormat.format(r.getDateRetour()))
                    .collect(Collectors.joining(", ")),
                selectedRow, 7
            );
        } else {
            model.setValueAt("Disponible", selectedRow, 4);
            model.setValueAt("", selectedRow, 5);
            model.setValueAt("", selectedRow, 6);
            model.setValueAt("", selectedRow, 7);
        }
        applyTableColoring();
    }
    
    // Helper methods
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (isSelected) return c;
            
            String status = (String) table.getValueAt(row, 4);
            if (status == null) status = "";
            
            if (status.contains("En sortie")) {
                c.setBackground(RENTED_COLOR);
            } else if (status.contains("Réservé") || status.contains("reserve")) {
                c.setBackground(RESERVED_COLOR);
            } else if (status.contains("Disponible")) {
                c.setBackground(AVAILABLE_COLOR);
            } else if (status.contains("Annulé") || status.contains("annule")) {
                c.setBackground(new Color(255, 220, 220));
                c.setForeground(Color.GRAY);
            } else {
                c.setBackground(Color.WHITE);
            }
            
            return c;
        }
    }
    private void showGestionVoituresPanel() {
    if (dashboardFrame != null) {
            dashboardFrame.showGestionVoituresPanel();
        }
}

private void showContratsPanel() {
    if (dashboardFrame != null) {
            dashboardFrame.showContractsPanel(); // You'll need to add this method to DashboardFrame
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
