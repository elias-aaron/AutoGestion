/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;

import com.formdev.flatlaf.FlatClientProperties;
import dao.ClientDAO;
import dao.ContratDAO;
import dao.DBConnection;
import dao.SortieDAO;
import models.Client;
import models.Contrat;
import models.SortieVoiture;
import services.PDFGenerator;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import com.toedter.calendar.JDateChooser;
import dao.UserDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.swing.border.Border;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import models.User;
/**
 *
 * @author samsung
 */
public class GestionDesContratsPanel extends javax.swing.JPanel {
    // Data models
    private Contrat currentContrat;
    private Client currentClient;
    private User currentUser;
    private SortieVoiture currentReservation;
    private Map<String, SortieVoiture> reservationMap = new LinkedHashMap<>();
    private java.util.List<SortieVoiture> allReservations = new ArrayList<>();
    private BufferedImage cinImage;
    private BufferedImage permisImage;

    // UI Components
    private JComboBox<String> cmbClients;
    private JComboBox<String> cmbReservations;
    private JTextField txtNom;
    private JTextField txtPrenom;
    private JTextField txtCIN;
    private JTextField txtPermis;
    private JTextField txtTele;
    private JTextArea txtAdresse;
    private JTextField txtMarque;
    private JTextField txtImmatriculation;
    private JTextField txtPrixparjour;
    private JTextField txtDuree;
    private JTextField txtTotal;
    private JTextField txtAvance;
    private JTextField txtReste;
    private JComboBox<String> cmbModePaiement;
    private JCheckBox chkSecondDriver;
    private JPanel pnlSecondDriver;
    private JTextField txtSecondNom;
    private JTextField txtSecondPrenom;
    private JTextField txtSecondCIN;
    private JTextField txtSecondPermis;
    private JTextField txtSecondTele;
    private JTextArea txtSecondAdresse;
    private JCheckBox cbCarrosserie;
private JCheckBox cbPneus;
private JCheckBox cbSieges;
private JCheckBox cbAutres;
    private JTextField txtAutres;
    private JCheckBox cbRoue;
    private JCheckBox cbCric;
    private JCheckBox cbBeBe;
    private JCheckBox cbCleRoue;
    private JRadioButton rbA;
    private JRadioButton rbB;
    private JRadioButton rbC;
    private JButton btnCin;
    private JButton btnPermis;
    private JLabel lblCinPreview;
    private JLabel lblPermisPreview;
    private JDateChooser dateExpirationCIN;
    private JDateChooser dateExpirationPermis;
    private JButton btnEnregistrer;
    private JButton btnNouveauClient;
    private JButton btnImprimer;
    private JScrollPane mainScrollPane; // Add this field
    private JToggleButton btnBlacklistToggle;
    private JTextField txtBlacklistReason;
    private ActionListener backToMenuListener;
    private DashboardFrame dashboardFrame;
    private JScrollPane scrollPane; // Add this field

    // Constants for colors and styling
    private static final Color PRIMARY_COLOR = new Color(0x1e40af);
    private static final Color SECONDARY_COLOR = new Color(0x3b82f6);
    private static final Color SUCCESS_COLOR = new Color(0x166534);
    private static final Color WARNING_COLOR = new Color(0xca8a04);
    private static final Color ERROR_COLOR = new Color(0xdc2626);
    private static final Color BACKGROUND_COLOR = new Color(0xf8fafc);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(0xe2e8f0);
    
    // Form validation
    private Map<JComponent, String> validationErrors = new HashMap<>();

    public GestionDesContratsPanel(ActionListener backToMenuListener, DashboardFrame dashboardFrame) {
        this.backToMenuListener = backToMenuListener;
        this.dashboardFrame = dashboardFrame; // Store the reference
        initCustomComponents();
        initializeComponents();
        setupEventHandlers();
    }

    private void initCustomComponents() {
    // Set FlatLaf look and feel
    try {
        UIManager.setLookAndFeel(new FlatLightLaf());
        UIManager.put("Button.arc", 999);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("Panel.background", new Color(250, 250, 250));
    } catch (Exception ex) {
        
    }

    setLayout(new BorderLayout(10, 10));
    setBackground(new Color(250, 250, 250));
    setBorder(new EmptyBorder(15, 15, 15, 15));

    // Create a scrollable panel
    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setBackground(new Color(250, 250, 250));
    
    // Header panel
    JPanel headerPanel = createHeaderPanel();
    contentPanel.add(headerPanel);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing

    // Quick actions bar
    JPanel quickActionsPanel = createQuickActionsPanel();
    contentPanel.add(quickActionsPanel);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing

    // Main form content
    JPanel formPanel = createFormPanel();
    contentPanel.add(formPanel);

    // Footer panel with action buttons
    JPanel footerPanel = createFooterPanel();
    contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing
    contentPanel.add(footerPanel);

    // Create and store the scroll pane
    mainScrollPane = new JScrollPane(contentPanel);
    mainScrollPane.setBorder(null);
    mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    
    // Enable mouse wheel scrolling for all components
    enableScrollingForAllComponents(contentPanel, mainScrollPane);
    
    add(mainScrollPane, BorderLayout.CENTER);
}
    private void scrollToTop() {
    // This method will reliably scroll to the top
    if (mainScrollPane != null) {
        // Method 1: Direct scroll bar manipulation
        JScrollBar verticalBar = mainScrollPane.getVerticalScrollBar();
        verticalBar.setValue(0);
        
        // Method 2: Viewport position reset
        JViewport viewport = mainScrollPane.getViewport();
        if (viewport != null) {
            viewport.setViewPosition(new Point(0, 0));
        }
        
        // Method 3: Force repaint to ensure visibility
        mainScrollPane.revalidate();
        mainScrollPane.repaint();
        
      
    } else {
        
    }
}

// Add this method to your class
private void enableScrollingForAllComponents(Container container, final JScrollPane scrollPane) {
    // Add mouse wheel listener to the container itself
    container.addMouseWheelListener(new MouseWheelListener() {
        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
            JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
            int units = e.getUnitsToScroll() * verticalScrollBar.getUnitIncrement();
            verticalScrollBar.setValue(verticalScrollBar.getValue() + units);
        }
    });
    
    // Recursively add to all child components
    for (Component comp : container.getComponents()) {
        if (comp instanceof Container) {
            enableScrollingForAllComponents((Container) comp, scrollPane);
        }
        
        comp.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                int units = e.getUnitsToScroll() * verticalScrollBar.getUnitIncrement();
                verticalScrollBar.setValue(verticalScrollBar.getValue() + units);
            }
        });
    }
}

    private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(250, 250, 250));
    panel.setBorder(new EmptyBorder(0, 0, 20, 0));

    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    titlePanel.setBackground(new Color(250, 250, 250));
    
    // Add SVG logo
    Icon logoIcon = loadImageResource("resources/icons/contract.svg", 32, 32);
    JLabel logoLabel = new JLabel(logoIcon);
    titlePanel.add(logoLabel);
    
    JLabel titleLabel = new JLabel("Gestion des Contrats");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(new Color(30, 30, 30));
    
    JLabel subtitleLabel = new JLabel("Créez et gérez les contrats de location de véhicules");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitleLabel.setForeground(new Color(100, 100, 100));
    
    JPanel textPanel = new JPanel();
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    textPanel.setBackground(new Color(250, 250, 250));
    textPanel.add(titleLabel);
    textPanel.add(subtitleLabel);
    
    titlePanel.add(textPanel);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    buttonPanel.setBackground(new Color(250, 250, 250));

    JButton btnVehicles = createHeaderButton("Voir Véhicules", new Color(248, 249, 250), 
        new Color(73, 80, 87), "resources/icons/car.svg");
    btnVehicles.addActionListener(e -> {
        if (dashboardFrame != null) {
            dashboardFrame.showGestionVoituresPanel();
        }
    });
    
    JButton btnCheckout = createHeaderButton("Gestion Sortie", new Color(248, 249, 250), 
        new Color(73, 80, 87), "resources/icons/car-out-of-order.svg");
    btnCheckout.addActionListener(e -> {
        if (dashboardFrame != null) {
            dashboardFrame.showSortieVoituresPanel();
        }
    });

    buttonPanel.add(btnVehicles);
    buttonPanel.add(btnCheckout);

    panel.add(titlePanel, BorderLayout.WEST);
    panel.add(buttonPanel, BorderLayout.EAST);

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
    emojiMap.put("icons/file-text.svg", "📄");
    emojiMap.put("icons/car.svg", "🚗");
    emojiMap.put("icons/arrow-left.svg", "⬅️");
    emojiMap.put("icons/user.svg", "👤");
    emojiMap.put("icons/upload.svg", "📤");
    emojiMap.put("icons/shield.svg", "🛡️");
    emojiMap.put("icons/settings.svg", "⚙️");
    emojiMap.put("icons/save.svg", "💾");
    emojiMap.put("icons/user-plus.svg", "👥");
    emojiMap.put("icons/printer.svg", "🖨️");
    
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


    private JPanel createQuickActionsPanel() {
    JPanel panel = createCardPanel("Sélection Rapide", "Sélectionnez un client et une réservation pour commencer");
    
    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBackground(Color.WHITE);

    JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    selectionPanel.setBackground(Color.WHITE);

    JLabel lblClient = new JLabel("Clients existants:");
    lblClient.setFont(new Font("Segoe UI", Font.BOLD, 12));
    lblClient.setForeground(new Color(0x1e40af));

    cmbClients = new JComboBox<>();
    cmbClients.setPreferredSize(new Dimension(200, 35));
    cmbClients.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    cmbClients.setBackground(Color.WHITE);
    cmbClients.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

    JLabel lblReservation = new JLabel("Réservations:");
    lblReservation.setFont(new Font("Segoe UI", Font.BOLD, 12));
    lblReservation.setForeground(new Color(0x1e40af));

    cmbReservations = new JComboBox<>();
    cmbReservations.setPreferredSize(new Dimension(300, 35));
    cmbReservations.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    cmbReservations.setBackground(Color.WHITE);
    cmbReservations.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

    selectionPanel.add(lblClient);
    selectionPanel.add(cmbClients);
    selectionPanel.add(Box.createHorizontalStrut(20));
    selectionPanel.add(lblReservation);
    selectionPanel.add(cmbReservations);

    btnImprimer = createButton("Imprimer Contrat", new Color(0x2563eb), Color.WHITE);
    btnImprimer.setIcon(loadImageResource("resources/icons/printer.svg", 16, 16));
    btnImprimer.setPreferredSize(new Dimension(200, 40));

    contentPanel.add(selectionPanel, BorderLayout.WEST);
    contentPanel.add(btnImprimer, BorderLayout.EAST);

    panel.add(contentPanel, BorderLayout.CENTER);

    return panel;
}

    private JPanel createFormPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(new Color(250, 250, 250));
    
    // Client information panel
    JPanel clientPanel = createClientPanel();
    panel.add(clientPanel);
    panel.add(Box.createVerticalStrut(15));
    
    // First horizontal row: Vehicle information and Pricing
    JPanel firstRow = new JPanel(new GridLayout(1, 2, 15, 0));
    firstRow.setBackground(new Color(250, 250, 250));
    
    JPanel vehiclePanel = createVehiclePanel();
    JPanel pricingPanel = createPricingPanel();
    
    firstRow.add(vehiclePanel);
    firstRow.add(pricingPanel);
    
    panel.add(firstRow);
    panel.add(Box.createVerticalStrut(15));
    
    // Second horizontal row: Documents and Classification
    JPanel secondRow = new JPanel(new GridLayout(1, 2, 15, 0));
    secondRow.setBackground(new Color(250, 250, 250));
    
    JPanel documentsPanel = createDocumentsPanel();
    JPanel classificationPanel = createClassificationPanel();
    
    secondRow.add(documentsPanel);
    secondRow.add(classificationPanel);
    
    panel.add(secondRow);
    panel.add(Box.createVerticalStrut(15));
    
    // Third horizontal row: Options and Vehicle State
    JPanel thirdRow = new JPanel(new GridLayout(1, 2, 15, 0));
    thirdRow.setBackground(new Color(250, 250, 250));
    
    JPanel optionsPanel = createOptionsPanel();
    JPanel vehicleStatePanel = createVehicleStatePanel();
    
    thirdRow.add(optionsPanel);
    thirdRow.add(vehicleStatePanel);
    
    panel.add(thirdRow);
    
    return panel;
}
   private JPanel createVehiclePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(CARD_BACKGROUND);
    
    Icon vehicleIcon = loadImageResource("resources/icons/car-information.svg", 24, 24);
    JLabel iconLabel = new JLabel(vehicleIcon);
    
    JLabel vehicleTitle = new JLabel("Informations Véhicule");
    vehicleTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    vehicleTitle.setForeground(PRIMARY_COLOR);
    
    JLabel vehicleSubtitle = new JLabel("Détails du véhicule à louer");
    vehicleSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    vehicleSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(CARD_BACKGROUND);
    titlePanel.add(vehicleTitle);
    titlePanel.add(vehicleSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    JPanel vehicleForm = new JPanel();
    vehicleForm.setLayout(new BoxLayout(vehicleForm, BoxLayout.Y_AXIS));
    vehicleForm.setBackground(CARD_BACKGROUND);
    vehicleForm.setBorder(new EmptyBorder(10, 10, 10, 10));

    // Marque field
    JPanel marquePanel = new JPanel(new BorderLayout(5, 5));
    marquePanel.setBackground(CARD_BACKGROUND);
    
    JLabel marqueLabel = new JLabel("Marque du véhicule *");
    marqueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    marqueLabel.setForeground(new Color(0x374151));
    
    txtMarque = new JTextField();
    txtMarque.setEditable(false);
    txtMarque.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    txtMarque.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(8, 12, 8, 12)
    ));
    txtMarque.setForeground(Color.BLACK); // Clear black text
    
    marquePanel.add(marqueLabel, BorderLayout.NORTH);
    marquePanel.add(txtMarque, BorderLayout.CENTER);
    
    vehicleForm.add(marquePanel);
    vehicleForm.add(Box.createVerticalStrut(15));

    // Immatriculation field
    JPanel immatriculationPanel = new JPanel(new BorderLayout(5, 5));
    immatriculationPanel.setBackground(CARD_BACKGROUND);
    
    JLabel immatriculationLabel = new JLabel("Plaque d'immatriculation *");
    immatriculationLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    immatriculationLabel.setForeground(new Color(0x374151));
    
    txtImmatriculation = new JTextField();
    txtImmatriculation.setEditable(false);
    txtImmatriculation.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    txtImmatriculation.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(8, 12, 8, 12)
    ));
    txtImmatriculation.setForeground(Color.BLACK); // Clear black text
    
    immatriculationPanel.add(immatriculationLabel, BorderLayout.NORTH);
    immatriculationPanel.add(txtImmatriculation, BorderLayout.CENTER);
    
    vehicleForm.add(immatriculationPanel);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(vehicleForm, BorderLayout.CENTER);

    return panel;
}

private JPanel createPricingPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(0xdcfce7));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0x86efac), 1, true),
        new EmptyBorder(15, 15, 15, 15)
    ));

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(new Color(0xdcfce7));
    
    Icon pricingIcon = loadImageResource("resources/icons/credit-card.svg", 24, 24);
    JLabel iconLabel = new JLabel(pricingIcon);
    
    JLabel pricingTitle = new JLabel("Tarification et Paiement");
    pricingTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    pricingTitle.setForeground(SUCCESS_COLOR);
    
    JLabel pricingSubtitle = new JLabel("Détails financiers du contrat");
    pricingSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    pricingSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(new Color(0xdcfce7));
    titlePanel.add(pricingTitle);
    titlePanel.add(pricingSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    // Create form panel with vertical layout
    JPanel pricingForm = new JPanel();
    pricingForm.setLayout(new BoxLayout(pricingForm, BoxLayout.Y_AXIS));
    pricingForm.setBackground(new Color(0xdcfce7));

    // Prix/Jour and Durée on the same row
    JPanel priceDurationPanel = new JPanel(new GridLayout(1, 2, 15, 0));
    priceDurationPanel.setBackground(new Color(0xdcfce7));
    
    // Prix/Jour
    JPanel prixPanel = createPricingFormField("Prix/Jour (MAD)", txtPrixparjour = new JTextField(), false);
    priceDurationPanel.add(prixPanel);
    
    // Durée
    JTextField dureeField = new JTextField("0");
    dureeField.setEditable(false);
    JPanel dureePanel = createPricingFormField("Durée (jours)", dureeField, false);
    txtDuree = dureeField;
    priceDurationPanel.add(dureePanel);
    
    pricingForm.add(priceDurationPanel);
    pricingForm.add(Box.createVerticalStrut(10));

    // Total
    JTextField totalField = new JTextField();
    totalField.setEditable(false);
    totalField.setBackground(new Color(0xd1fae5));
    JPanel totalPanel = createPricingFormField("Total (MAD)", totalField, true);
    txtTotal = totalField;
    pricingForm.add(totalPanel);
    pricingForm.add(Box.createVerticalStrut(10));

    // Avance payée
    JTextField avanceField = new JTextField("0");
    JPanel avancePanel = createPricingFormField("Avance payée (MAD)", avanceField, false);
    txtAvance = avanceField;
    pricingForm.add(avancePanel);
    pricingForm.add(Box.createVerticalStrut(10));

    // Reste à payer
    JTextField resteField = new JTextField();
    resteField.setEditable(false);
    resteField.setBackground(new Color(0xfef9c3));
    JPanel restePanel = createPricingFormField("Reste à payer (MAD)", resteField, true);
    txtReste = resteField;
    pricingForm.add(restePanel);
    pricingForm.add(Box.createVerticalStrut(15));

    // Mode de paiement
    JPanel modePanel = new JPanel(new BorderLayout());
    modePanel.setBackground(new Color(0xdcfce7));
    
    JLabel modeLabel = new JLabel("Mode de paiement");
    modeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    modeLabel.setForeground(new Color(0x475569));
    
    cmbModePaiement = new JComboBox<>(new String[]{"Espèce", "Carte Bancaire", "Chèque", "Virement"});
    cmbModePaiement.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    cmbModePaiement.setBackground(Color.WHITE);
    cmbModePaiement.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(8, 12, 8, 12)
    ));
    
    modePanel.add(modeLabel, BorderLayout.NORTH);
    modePanel.add(cmbModePaiement, BorderLayout.CENTER);
    pricingForm.add(modePanel);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(pricingForm, BorderLayout.CENTER);

    return panel;
}

// Helper method to create pricing form fields
private JPanel createPricingFormField(String labelText, JTextField textField, boolean isBoldLabel) {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBackground(new Color(0xdcfce7));
    
    JLabel label = new JLabel(labelText);
    if (isBoldLabel) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
    } else {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }
    label.setForeground(new Color(0x475569));
    
    // Style the text field
    textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    textField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(8, 12, 8, 12)
    ));
    textField.setPreferredSize(new Dimension(150, 40));
    
    panel.add(label, BorderLayout.NORTH);
    panel.add(textField, BorderLayout.CENTER);
    
    return panel;
}

private JPanel createDocumentsPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(CARD_BACKGROUND);
    
    Icon documentsIcon = loadImageResource("resources/icons/document.svg", 24, 24);
    JLabel iconLabel = new JLabel(documentsIcon);
    
    JLabel documentsTitle = new JLabel("Documents");
    documentsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    documentsTitle.setForeground(PRIMARY_COLOR);
    
    JLabel documentsSubtitle = new JLabel("Téléchargement des pièces justificatives");
    documentsSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    documentsSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(CARD_BACKGROUND);
    titlePanel.add(documentsTitle);
    titlePanel.add(documentsSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    JPanel documentsForm = new JPanel();
    documentsForm.setLayout(new BoxLayout(documentsForm, BoxLayout.Y_AXIS));
    documentsForm.setBackground(CARD_BACKGROUND);
    documentsForm.setBorder(new EmptyBorder(10, 10, 10, 10));

    // CIN/Passeport section
    JPanel cinSection = new JPanel(new BorderLayout(5, 5));
    cinSection.setBackground(CARD_BACKGROUND);
    
    JLabel cinLabel = new JLabel("CIN/Passeport");
    cinLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    cinLabel.setForeground(new Color(0x374151));
    
    JPanel cinUploadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    cinUploadPanel.setBackground(CARD_BACKGROUND);
    
    btnCin = createUploadButton("Choisir fichier", "resources/icons/upload.svg");
    lblCinPreview = new JLabel("Aucun fichier sélectionné");
    lblCinPreview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    lblCinPreview.setForeground(new Color(0x64748b));
    
    cinUploadPanel.add(btnCin);
    cinUploadPanel.add(lblCinPreview);
    
    cinSection.add(cinLabel, BorderLayout.NORTH);
    cinSection.add(cinUploadPanel, BorderLayout.CENTER);
    
    documentsForm.add(cinSection);
    documentsForm.add(Box.createVerticalStrut(20));

    // Permis de conduire section
    JPanel permisSection = new JPanel(new BorderLayout(5, 5));
    permisSection.setBackground(CARD_BACKGROUND);
    
    JLabel permisLabel = new JLabel("Permis de conduire");
    permisLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    permisLabel.setForeground(new Color(0x374151));
    
    JPanel permisUploadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    permisUploadPanel.setBackground(CARD_BACKGROUND);
    
    btnPermis = createUploadButton("Choisir fichier", "resources/icons/upload.svg");
    lblPermisPreview = new JLabel("Aucun fichier sélectionné");
    lblPermisPreview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    lblPermisPreview.setForeground(new Color(0x64748b));
    
    permisUploadPanel.add(btnPermis);
    permisUploadPanel.add(lblPermisPreview);
    
    permisSection.add(permisLabel, BorderLayout.NORTH);
    permisSection.add(permisUploadPanel, BorderLayout.CENTER);
    
    documentsForm.add(permisSection);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(documentsForm, BorderLayout.CENTER);

    return panel;
}

// Helper method to create upload buttons with icons
// Helper method to create upload buttons with icons
private JButton createUploadButton(String text, String iconPath) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    button.setBackground(new Color(0x7c3aed));
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    
    // Remove the invalid FlatLaf styling:
    // button.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
    
    // Instead, create rounded borders manually:
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0x6d28d9), 1, true),
        BorderFactory.createEmptyBorder(8, 16, 8, 16)
    ));
    
    // Add upload icon to the button
    Icon uploadIcon = loadImageResource(iconPath, 16, 16);
    if (uploadIcon != null) {
        button.setIcon(uploadIcon);
        button.setIconTextGap(8);
    }
    
    // Add hover effect
    button.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            button.setBackground(new Color(0x6d28d9));
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x5b21b6), 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
            ));
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(new Color(0x7c3aed));
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x6d28d9), 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
            ));
        }
    });
    
    return button;
}

private JPanel createClassificationPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(CARD_BACKGROUND);
    
    Icon classificationIcon = loadImageResource("resources/icons/classification.svg", 24, 24);
    JLabel iconLabel = new JLabel(classificationIcon);
    
    JLabel classificationTitle = new JLabel("Classification Client");
    classificationTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    classificationTitle.setForeground(PRIMARY_COLOR);
    
    JLabel classificationSubtitle = new JLabel("Niveau de confiance du client");
    classificationSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    classificationSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(CARD_BACKGROUND);
    titlePanel.add(classificationTitle);
    titlePanel.add(classificationSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    JPanel classificationForm = new JPanel();
    classificationForm.setLayout(new BoxLayout(classificationForm, BoxLayout.Y_AXIS));
    classificationForm.setBackground(CARD_BACKGROUND);
    classificationForm.setBorder(new EmptyBorder(10, 10, 10, 10));

    ButtonGroup classificationGroup = new ButtonGroup();
    rbA = createClassificationRadio("A - Client fiable", SUCCESS_COLOR);
    rbB = createClassificationRadio("B - Client moyen", WARNING_COLOR);
    rbC = createClassificationRadio("C - À surveiller", ERROR_COLOR);
    
    classificationGroup.add(rbA);
    classificationGroup.add(rbB);
    classificationGroup.add(rbC);
    
    classificationForm.add(rbA);
    classificationForm.add(Box.createVerticalStrut(10));
    classificationForm.add(rbB);
    classificationForm.add(Box.createVerticalStrut(10));
    classificationForm.add(rbC);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(classificationForm, BorderLayout.CENTER);

    return panel;
}

private JPanel createOptionsPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(CARD_BACKGROUND);
    
    Icon optionsIcon = loadImageResource("resources/icons/options.svg", 24, 24);
    JLabel iconLabel = new JLabel(optionsIcon);
    
    JLabel optionsTitle = new JLabel("Options Véhicule");
    optionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    optionsTitle.setForeground(PRIMARY_COLOR);
    
    JLabel optionsSubtitle = new JLabel("Équipements inclus");
    optionsSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    optionsSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(CARD_BACKGROUND);
    titlePanel.add(optionsTitle);
    titlePanel.add(optionsSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    JPanel optionsForm = new JPanel();
    optionsForm.setLayout(new BoxLayout(optionsForm, BoxLayout.Y_AXIS));
    optionsForm.setBackground(CARD_BACKGROUND);
    optionsForm.setBorder(new EmptyBorder(10, 10, 10, 10));

    cbRoue = createOptionCheckbox("Roue de secours");
    cbCric = createOptionCheckbox("Cric");
    cbBeBe = createOptionCheckbox("Siège Bébé");
    cbCleRoue = createOptionCheckbox("Clé de Roue");
    
    optionsForm.add(cbRoue);
    optionsForm.add(Box.createVerticalStrut(10));
    optionsForm.add(cbCric);
    optionsForm.add(Box.createVerticalStrut(10));
    optionsForm.add(cbBeBe);
    optionsForm.add(Box.createVerticalStrut(10));
    optionsForm.add(cbCleRoue);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(optionsForm, BorderLayout.CENTER);

    return panel;
}

private JPanel createVehicleStatePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(CARD_BACKGROUND);
    
    Icon stateIcon = loadImageResource("resources/icons/setting.svg", 24, 24);
    JLabel iconLabel = new JLabel(stateIcon);
    
    JLabel vehicleStateTitle = new JLabel("État du Véhicule");
    vehicleStateTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    vehicleStateTitle.setForeground(PRIMARY_COLOR);
    
    JLabel vehicleStateSubtitle = new JLabel("Inspection avant location");
    vehicleStateSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    vehicleStateSubtitle.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(CARD_BACKGROUND);
    titlePanel.add(vehicleStateTitle);
    titlePanel.add(vehicleStateSubtitle);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    JPanel vehicleStateForm = new JPanel();
    vehicleStateForm.setLayout(new BoxLayout(vehicleStateForm, BoxLayout.Y_AXIS));
    vehicleStateForm.setBackground(CARD_BACKGROUND);
    vehicleStateForm.setBorder(new EmptyBorder(10, 10, 10, 10));

    // Create checkboxes
    cbCarrosserie = createVehicleStateCheckbox("Carrosserie");
    cbPneus = createVehicleStateCheckbox("Pneus");
    cbSieges = createVehicleStateCheckbox("Sièges");
    cbAutres = createVehicleStateCheckbox("Autres");

    // Add checkboxes with spacing
    vehicleStateForm.add(cbCarrosserie);
    vehicleStateForm.add(Box.createVerticalStrut(10));
    vehicleStateForm.add(cbPneus);
    vehicleStateForm.add(Box.createVerticalStrut(10));
    vehicleStateForm.add(cbSieges);
    vehicleStateForm.add(Box.createVerticalStrut(15));

    // Create a panel for "Autres" checkbox and text field
    JPanel autresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 1, 0));
    autresPanel.setBackground(CARD_BACKGROUND);
    autresPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // Create text field for "Autres"
    txtAutres = new JTextField();
    txtAutres.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    txtAutres.setPreferredSize(new Dimension(150, 30));
    txtAutres.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    txtAutres.setVisible(false);

    // Add action listener for "Autres" checkbox
    cbAutres.addActionListener(e -> {
        boolean isSelected = cbAutres.isSelected();
        txtAutres.setVisible(isSelected);
        
        // Clear the text field when unchecked
        if (!isSelected) {
            txtAutres.setText("");
        }
        
        // Revalidate and repaint the panel to update layout
        autresPanel.revalidate();
        autresPanel.repaint();
    });

    autresPanel.add(cbAutres);
    autresPanel.add(txtAutres);

    // Add the Autres panel
    vehicleStateForm.add(autresPanel);

    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(vehicleStateForm, BorderLayout.CENTER);

    return panel;
}

private JCheckBox createVehicleStateCheckbox(String text) {
    JCheckBox checkbox = new JCheckBox(text);
    checkbox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    checkbox.setBackground(CARD_BACKGROUND);
    checkbox.setFocusPainted(false);
    checkbox.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    checkbox.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    return checkbox;
}

    private JPanel createClientPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(CARD_BACKGROUND);
    panel.setBorder(createCardBorder());
    
    // Create the main form panel
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBackground(Color.WHITE);

    // Header with icon and button
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(Color.WHITE);
    
    // Left side: Icon and text
    JPanel leftHeaderPanel = new JPanel(new BorderLayout(10, 5));
    leftHeaderPanel.setBackground(Color.WHITE);
    
    Icon clientIcon = loadImageResource("resources/icons/user.svg", 24, 24);
    JLabel iconLabel = new JLabel(clientIcon);
    
    JLabel titleLabel = new JLabel("Informations Client Principal");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    titleLabel.setForeground(new Color(0x1e40af));
    
    JLabel subtitleLabel = new JLabel("Saisissez les informations du client principal");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    subtitleLabel.setForeground(new Color(0x64748b));
    
    JPanel textPanel = new JPanel();
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    textPanel.setBackground(Color.WHITE);
    textPanel.add(titleLabel);
    textPanel.add(subtitleLabel);
    
    leftHeaderPanel.add(iconLabel, BorderLayout.WEST);
    leftHeaderPanel.add(textPanel, BorderLayout.CENTER);
    
    // Right side: Nouveau Client button
    JPanel rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    rightHeaderPanel.setBackground(Color.WHITE);

    btnNouveauClient = new JButton("Nouveau Client") {
        @Override
        protected void paintComponent(Graphics g) {
            // Create rounded corners
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (getModel().isArmed()) {
                g2.setColor(new Color(0x0284c7)); // Pressed state
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0x0284c7)); // Hover state
            } else {
                g2.setColor(getBackground());
            }
            
            // Draw rounded rectangle background
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            
            // Draw text
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(getText());
            int textHeight = fm.getAscent();
            
            g2.setColor(getForeground());
            g2.drawString(getText(), (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 2);
            
            g2.dispose();
        }
        
        @Override
        protected void paintBorder(Graphics g) {
            // Draw rounded border
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0x0369a1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
        }
    };

    btnNouveauClient.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnNouveauClient.setBackground(new Color(0x0369a1));
    btnNouveauClient.setForeground(Color.WHITE);
    btnNouveauClient.setFocusPainted(false);
    btnNouveauClient.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    btnNouveauClient.setContentAreaFilled(false);
    btnNouveauClient.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Add icon if available
    Icon plusIcon = loadImageResource("resources/icons/plus-sign.svg", 16, 16);
    if (plusIcon != null) {
        btnNouveauClient.setIcon(plusIcon);
        btnNouveauClient.setIconTextGap(8);
    }

    btnNouveauClient.setEnabled(true);

    // Hover effect
    btnNouveauClient.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            if (btnNouveauClient.isEnabled()) {
                btnNouveauClient.setBackground(new Color(0x0284c7));
                btnNouveauClient.repaint();
            }
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            if (btnNouveauClient.isEnabled()) {
                btnNouveauClient.setBackground(new Color(0x0369a1));
                btnNouveauClient.repaint();
            }
        }
    });

    btnNouveauClient.addPropertyChangeListener("enabled", evt -> {
        if (!btnNouveauClient.isEnabled()) {
            btnNouveauClient.setBackground(new Color(0x9ca3af));
        } else {
            btnNouveauClient.setBackground(new Color(0x0369a1));
        }
        btnNouveauClient.repaint();
    });
    
    rightHeaderPanel.add(btnNouveauClient);
    
    // Add both sides to header
    headerPanel.add(leftHeaderPanel, BorderLayout.WEST);
    headerPanel.add(rightHeaderPanel, BorderLayout.EAST);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

    // Main client form section
    JPanel mainClientPanel = new JPanel(new GridBagLayout());
    mainClientPanel.setBackground(Color.WHITE);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 0, 8, 0);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;

    // Nom and Prénom on the same row
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    gbc.weightx = 0.5;
    
    JPanel namePanel = new JPanel(new GridLayout(1, 2, 15, 0));
    namePanel.setBackground(Color.WHITE);
    namePanel.add(createFormField("Nom *", txtNom = createTextField()));
    namePanel.add(createFormField("Prénom *", txtPrenom = createTextField()));
    gbc.gridwidth = 2;
    gbc.weightx = 1.0;
    mainClientPanel.add(namePanel, gbc);
    
    // CIN and CIN expiration date on the same row
    gbc.gridy++;
    gbc.gridwidth = 1;
    gbc.weightx = 0.5;
    
    JPanel cinPanel = new JPanel(new GridLayout(1, 2, 15, 0));
    cinPanel.setBackground(Color.WHITE);
    cinPanel.add(createFormField("CIN/Passeport *", txtCIN = createTextField()));
    
    JPanel cinDatePanel = new JPanel(new BorderLayout());
    cinDatePanel.setBackground(Color.WHITE);
    JLabel cinDateLabel = new JLabel("Date d'expiration CIN/Passeport");
    cinDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    dateExpirationCIN = new JDateChooser();
    dateExpirationCIN.setDateFormatString("dd/MM/yyyy");
    dateExpirationCIN.setPreferredSize(new Dimension(150, 35));
    dateExpirationCIN.getDateEditor().getUiComponent().putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    cinDatePanel.add(cinDateLabel, BorderLayout.NORTH);
    cinDatePanel.add(dateExpirationCIN, BorderLayout.CENTER);
    cinPanel.add(cinDatePanel);
    
    gbc.gridwidth = 2;
    gbc.weightx = 1.0;
    mainClientPanel.add(cinPanel, gbc);
    
    // Téléphone alone on its own row
    gbc.gridy++;
    gbc.gridwidth = 1;
    mainClientPanel.add(createFormField("Téléphone *", txtTele = createTextField()), gbc);
    
    // Permis and permis expiration date on the same row
    gbc.gridy++;
    gbc.gridwidth = 1;
    gbc.weightx = 0.5;
    
    JPanel permisPanel = new JPanel(new GridLayout(1, 2, 15, 0));
    permisPanel.setBackground(Color.WHITE);
    permisPanel.add(createFormField("N° Permis de conduire", txtPermis = createTextField()));
    
    JPanel permisDatePanel = new JPanel(new BorderLayout());
    permisDatePanel.setBackground(Color.WHITE);
    JLabel permisDateLabel = new JLabel("Date d'expiration du permis");
    permisDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    dateExpirationPermis = new JDateChooser();
    dateExpirationPermis.setDateFormatString("dd/MM/yyyy");
    dateExpirationPermis.setPreferredSize(new Dimension(150, 35));
    dateExpirationPermis.getDateEditor().getUiComponent().putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    permisDatePanel.add(permisDateLabel, BorderLayout.NORTH);
    permisDatePanel.add(dateExpirationPermis, BorderLayout.CENTER);
    permisPanel.add(permisDatePanel);
    
    gbc.gridwidth = 2;
    gbc.weightx = 1.0;
    mainClientPanel.add(permisPanel, gbc);
    
    // Address field
    gbc.gridy++;
    gbc.gridwidth = 2;
    
    JPanel addressPanel = new JPanel(new BorderLayout());
    addressPanel.setBackground(Color.WHITE);
    JLabel addressLabel = new JLabel("Adresse complète");
    addressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    JTextArea addressTextArea = new JTextArea(3, 20);
    addressTextArea.setLineWrap(true);
    addressTextArea.setWrapStyleWord(true);
    addressTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    JScrollPane addressScroll = new JScrollPane(addressTextArea);
    addressScroll.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    
    addressPanel.add(addressLabel, BorderLayout.NORTH);
    addressPanel.add(addressScroll, BorderLayout.CENTER);
    mainClientPanel.add(addressPanel, gbc);
    
    // Store reference to the address text area
    txtAdresse = addressTextArea;
    
    // BLACKLIST SECTION - Add after address field
    gbc.gridy++;
    gbc.gridwidth = 2;
    
    JPanel blacklistPanel = createBlacklistPanel();
    mainClientPanel.add(blacklistPanel, gbc);
    
    // Add components to form panel
    formPanel.add(headerPanel);
    formPanel.add(Box.createVerticalStrut(10));
    formPanel.add(mainClientPanel);
    formPanel.add(Box.createVerticalStrut(15));
    
    // Second driver checkbox
    chkSecondDriver = new JCheckBox("Ajouter un deuxième conducteur");
    chkSecondDriver.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    chkSecondDriver.setBackground(Color.WHITE);
    chkSecondDriver.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    formPanel.add(chkSecondDriver);

    // Second driver panel (initially hidden)
    pnlSecondDriver = createSecondDriverPanel();
    formPanel.add(pnlSecondDriver);
    pnlSecondDriver.setVisible(false);

    // Add the form panel directly (no nested scroll pane)
    panel.add(formPanel, BorderLayout.CENTER);

    return panel;
}
    private JPanel createBlacklistPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 5));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(new Color(0xdc2626), 1),
        "Statut Client",
        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
        javax.swing.border.TitledBorder.DEFAULT_POSITION,
        new Font("Segoe UI", Font.BOLD, 12),
        new Color(0xdc2626)
    ));
    
    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setBackground(Color.WHITE);
    
    // Toggle button
    btnBlacklistToggle = new JToggleButton("Client Normal");
    btnBlacklistToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnBlacklistToggle.setFocusPainted(false);
    btnBlacklistToggle.setPreferredSize(new Dimension(150, 35));
    btnBlacklistToggle.setBackground(SUCCESS_COLOR);
    btnBlacklistToggle.setForeground(Color.WHITE);
    
    // Reason components
    JLabel lblReason = new JLabel("Raison du blacklistage:");
    lblReason.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    lblReason.setVisible(false);
    
    txtBlacklistReason = new JTextField();
    txtBlacklistReason.setPreferredSize(new Dimension(300, 30));
    txtBlacklistReason.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    txtBlacklistReason.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    txtBlacklistReason.setVisible(false);
    txtBlacklistReason.setToolTipText("Entrez la raison pour laquelle ce client est blacklisté");
    
    // Action listener for toggle button
    btnBlacklistToggle.addActionListener(e -> {
        boolean isBlacklisted = btnBlacklistToggle.isSelected();
        
        if (isBlacklisted) {
            btnBlacklistToggle.setText("Blacklisté");
            btnBlacklistToggle.setBackground(ERROR_COLOR);
            lblReason.setVisible(true);
            txtBlacklistReason.setVisible(true);
        } else {
            btnBlacklistToggle.setText("Client Normal");
            btnBlacklistToggle.setBackground(SUCCESS_COLOR);
            lblReason.setVisible(false);
            txtBlacklistReason.setVisible(false);
            txtBlacklistReason.setText("");
        }
        
        // Force layout update
        panel.revalidate();
        panel.repaint();
    });
    
    // Add components to panel
    JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    togglePanel.setBackground(Color.WHITE);
    togglePanel.add(btnBlacklistToggle);
    
    JPanel reasonPanel = new JPanel(new BorderLayout(5, 5));
    reasonPanel.setBackground(Color.WHITE);
    reasonPanel.add(lblReason, BorderLayout.NORTH);
    reasonPanel.add(txtBlacklistReason, BorderLayout.CENTER);
    
    contentPanel.add(togglePanel);
    contentPanel.add(Box.createVerticalStrut(10));
    contentPanel.add(reasonPanel);
    
    panel.add(contentPanel, BorderLayout.CENTER);
    
    return panel;
}
    private void updateBlacklistButtonAppearance(JToggleButton button, boolean isBlacklisted) {
    if (isBlacklisted) {
        button.setText("Blacklisté");
        button.setBackground(ERROR_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0xb91c1c), 2));
        button.setToolTipText("Ce client est blacklisté - Cliquez pour retirer du blacklist");
    } else {
        button.setText("Client Normal");
        button.setBackground(SUCCESS_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0x15803d), 2));
        button.setToolTipText("Ce client est normal - Cliquez pour blacklister");
    }
}
    private JTextField createTextField() {
    JTextField textField = new JTextField();
    textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    textField.setPreferredSize(new Dimension(180, 36)); // Reduced width
    textField.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    return textField;
}

    
private JPanel createSecondDriverPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(new Color(0xfffbeb));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xfdba74), 2, true),
        new EmptyBorder(20, 20, 20, 20)
    ));

    // Header with icon
    JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
    headerPanel.setBackground(new Color(0xfffbeb));
    
    // Add driver icon
    Icon driverIcon = loadImageResource("resources/icons/user-plus.svg", 24, 24);
    JLabel iconLabel = new JLabel(driverIcon);
    
    JLabel titleLabel = new JLabel("Deuxième Conducteur");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    titleLabel.setForeground(new Color(0xfdba74));
    
    JLabel subtitleLabel = new JLabel("Informations du conducteur supplémentaire");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    subtitleLabel.setForeground(new Color(0x64748b));
    
    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
    titlePanel.setBackground(new Color(0xfffbeb));
    titlePanel.add(titleLabel);
    titlePanel.add(subtitleLabel);
    
    headerPanel.add(iconLabel, BorderLayout.WEST);
    headerPanel.add(titlePanel, BorderLayout.CENTER);
    
    panel.add(headerPanel);
    panel.add(Box.createVerticalStrut(20));

    // Form content
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBackground(new Color(0xfffbeb));

    // Nom et Prénom row
    JPanel nameRow = new JPanel(new GridLayout(1, 2, 15, 0));
    nameRow.setBackground(new Color(0xfffbeb));
    nameRow.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEmptyBorder(), 
        "Nom et Prénom",
        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
        javax.swing.border.TitledBorder.DEFAULT_POSITION,
        new Font("Segoe UI", Font.BOLD, 12),
        new Color(0x475569)
    ));
    
    JPanel nomPanel = createFormFieldWithLabel("Nom", txtSecondNom = createTextField());
    JPanel prenomPanel = createFormFieldWithLabel("Prénom", txtSecondPrenom = createTextField());
    
    nameRow.add(nomPanel);
    nameRow.add(prenomPanel);
    
    formPanel.add(nameRow);
    formPanel.add(Box.createVerticalStrut(15));

    // CIN/Passeport section
    JPanel cinPanel = new JPanel(new BorderLayout());
    cinPanel.setBackground(new Color(0xfffbeb));
    cinPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEmptyBorder(), 
        "CIN/Passeport",
        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
        javax.swing.border.TitledBorder.DEFAULT_POSITION,
        new Font("Segoe UI", Font.BOLD, 12),
        new Color(0x475569)
    ));
    
    JLabel cinSubtitle = new JLabel("Numéro CIN ou Passeport");
    cinSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    cinSubtitle.setForeground(new Color(0x64748b));
    
    JPanel cinFieldPanel = createFormField("", txtSecondCIN = createTextField());
    
    cinPanel.add(cinSubtitle, BorderLayout.NORTH);
    cinPanel.add(cinFieldPanel, BorderLayout.CENTER);
    
    formPanel.add(cinPanel);
    formPanel.add(Box.createVerticalStrut(15));

    // Téléphone et Permis row
    JPanel contactRow = new JPanel(new GridLayout(1, 2, 15, 0));
    contactRow.setBackground(new Color(0xfffbeb));
    contactRow.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEmptyBorder(), 
        "Coordonnées",
        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
        javax.swing.border.TitledBorder.DEFAULT_POSITION,
        new Font("Segoe UI", Font.BOLD, 12),
        new Color(0x475569)
    ));
    
    JPanel telePanel = createFormFieldWithLabel("Téléphone", txtSecondTele = createTextField());
    JPanel permisPanel = createFormFieldWithLabel("N° Permis", txtSecondPermis = createTextField());
    
    contactRow.add(telePanel);
    contactRow.add(permisPanel);
    
    formPanel.add(contactRow);
    formPanel.add(Box.createVerticalStrut(15));

    // Address section
    JPanel addressPanel = new JPanel(new BorderLayout());
    addressPanel.setBackground(new Color(0xfffbeb));
    addressPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEmptyBorder(), 
        "Adresse",
        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
        javax.swing.border.TitledBorder.DEFAULT_POSITION,
        new Font("Segoe UI", Font.BOLD, 12),
        new Color(0x475569)
    ));
    
    JLabel addressSubtitle = new JLabel("Adresse complète");
    addressSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    addressSubtitle.setForeground(new Color(0x64748b));
    
    JTextArea addressTextArea = new JTextArea(8, 40);
    addressTextArea.setLineWrap(true);
    addressTextArea.setWrapStyleWord(true);
    addressTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    JScrollPane addressScroll = new JScrollPane(addressTextArea);
    addressScroll.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    
    addressPanel.add(addressSubtitle, BorderLayout.NORTH);
    addressPanel.add(addressScroll, BorderLayout.CENTER);
    
    // Store reference to the address text area
    txtSecondAdresse = addressTextArea;

    formPanel.add(addressPanel);

    panel.add(formPanel);

    return panel;
}
private JPanel createFormFieldWithLabel(String labelText, JComponent field) {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBackground(new Color(0xfffbeb));
    
    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    label.setForeground(new Color(0x475569));
    
    panel.add(label, BorderLayout.NORTH);
    panel.add(field, BorderLayout.CENTER);
    
    return panel;
}

   

    

    private JPanel createFooterPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
    panel.setBackground(new Color(0xf1f5f9));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xe2e8f0), 1, true),
        new EmptyBorder(15, 15, 15, 15)
    ));

    btnEnregistrer = createButton("Enregistrer Contrat", new Color(0x166534), Color.WHITE);
    
    // Make the button bigger
    btnEnregistrer.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Larger font
    btnEnregistrer.setPreferredSize(new Dimension(250, 50)); // Bigger size
    //btnEnregistrer.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30)); // More padding

    panel.add(btnEnregistrer);

    return panel;
}

    private Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        );
    }

    

    private JPanel createFormField(String labelText, JComponent field) {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBackground(Color.WHITE);
    
    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    // Set proper size for text fields
    if (field instanceof JTextField) {
        JTextField textField = (JTextField) field;
        textField.setPreferredSize(new Dimension(200, 30));
        textField.setMaximumSize(new Dimension(200, 30));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
    
    panel.add(label, BorderLayout.NORTH);
    panel.add(field, BorderLayout.CENTER);
    
    return panel;
}


    private JRadioButton createClassificationRadio(String text, Color color) {
        JRadioButton radio = new JRadioButton(text);
        radio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        radio.setBackground(CARD_BACKGROUND);
        radio.setFocusPainted(false);
        radio.setForeground(color);
        radio.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return radio;
    }

    private JCheckBox createOptionCheckbox(String text) {
        JCheckBox checkbox = new JCheckBox(text);
        checkbox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        checkbox.setBackground(CARD_BACKGROUND);
        checkbox.setFocusPainted(false);
        checkbox.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return checkbox;
    }

    private void initializeComponents() {
    dateExpirationCIN.setDateFormatString("dd/MM/yyyy");
    dateExpirationPermis.setDateFormatString("dd/MM/yyyy");
    
    refreshClientComboBox();
    populateReservationComboBox();
    
    cmbModePaiement.setSelectedIndex(0);
    
    // Add input validation to price field
    addNumericInputValidation(txtPrixparjour);
    addNumericInputValidation(txtAvance);
    
    addCalculationListeners();
    addValidationListeners();
    
    // Add hover effects for radio buttons and checkboxes
    Component[] components = {rbA, rbB, rbC, cbCarrosserie, cbPneus, cbSieges, cbAutres, cbRoue, cbCric, cbBeBe, cbCleRoue};
    for (Component comp : components) {
        if (comp instanceof AbstractButton) {
            AbstractButton button = (AbstractButton) comp;
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(new Color(0xf1f5f9));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(CARD_BACKGROUND);
                }
            });
        }
    }
}

    private void addValidationListeners() {
    // Add input validation to required fields
    addRequiredFieldValidation(txtNom, "Nom");
    addRequiredFieldValidation(txtPrenom, "Prénom");
    addRequiredFieldValidation(txtCIN, "CIN/Passeport");
    addRequiredFieldValidation(txtTele, "Téléphone");
    addRequiredFieldValidation(txtPrixparjour, "Prix par jour");
    
    // Add enhanced numeric validation
    addEnhancedNumericValidation(txtPrixparjour, "Prix");
    addEnhancedNumericValidation(txtAvance, "Avance");
}

private void addEnhancedNumericValidation(JTextField field, String fieldName) {
    field.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) { validateNumericField(field, fieldName); }
        @Override
        public void removeUpdate(DocumentEvent e) { validateNumericField(field, fieldName); }
        @Override
        public void changedUpdate(DocumentEvent e) { validateNumericField(field, fieldName); }
        
        private void validateNumericField(JTextField field, String fieldName) {
            String text = field.getText().trim();
            if (!text.isEmpty()) {
                try {
                    // Replace comma with dot for parsing
                    String parseText = text.replace(',', '.');
                    Double.parseDouble(parseText);
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                    validationErrors.remove(field);
                } catch (NumberFormatException ex) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ERROR_COLOR, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                    validationErrors.put(field, fieldName + " doit être un nombre valide");
                }
            } else {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
                validationErrors.remove(field);
            }
        }
    });
}
    
    private void addRequiredFieldValidation(JTextField field, String fieldName) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validateField(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validateField(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validateField(); }
            
            private void validateField() {
                if (field.getText().trim().isEmpty()) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ERROR_COLOR, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                    validationErrors.put(field, fieldName + " est requis");
                } else {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                    validationErrors.remove(field);
                }
            }
        });
    }
    
    private void addNumericValidation(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validateField(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validateField(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validateField(); }
            
            private void validateField() {
                String text = field.getText().trim();
                if (!text.isEmpty()) {
                    try {
                        Double.parseDouble(text);
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
                            BorderFactory.createEmptyBorder(5, 10, 5, 10)
                        ));
                        validationErrors.remove(field);
                    } catch (NumberFormatException ex) {
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(ERROR_COLOR, 1, true),
                            BorderFactory.createEmptyBorder(5, 10, 5, 10)
                        ));
                        validationErrors.put(field, "Veuillez entrer un nombre valide");
                    }
                }
            }
        });
    }

    private void setupEventHandlers() {
    chkSecondDriver.addActionListener(e -> {
        pnlSecondDriver.setVisible(chkSecondDriver.isSelected());
        revalidate();
        repaint();
    });
    
    cmbClients.addActionListener(e -> {
    String selected = (String) cmbClients.getSelectedItem();
    if (selected != null && !selected.trim().isEmpty()) {
        try {
            String[] names = selected.trim().split("\\s+", 2);
            if (names.length >= 2) {
                Client client = ClientDAO.getClientByName(names[0], names[1]);
                if (client != null) {
                    loadClientData(client);
                    // REMOVED: btnNouveauClient.setEnabled(false); // Don't disable the button
                    clearValidationErrors();
                }
            }
        } catch (SQLException ex) {
            showErrorMessage("Erreur de chargement du client: " + ex.getMessage());
        }
    } else {
        // REMOVED: btnNouveauClient.setEnabled(true); // Button is always enabled
    }
});
    
    // Add action listener for Nouveau Client button - ONLY THIS ONE
    btnNouveauClient.addActionListener(e -> handleNewClient());
        
    cmbReservations.addActionListener(e -> {
        String selected = (String) cmbReservations.getSelectedItem();
        if (selected == null || selected.trim().isEmpty()) {
            clearReservationFields();
            return;
        }
        
        currentReservation = reservationMap.get(selected);
        if (currentReservation != null) {
            updateReservationFields(currentReservation);
        }
    });
    
    btnCin.addActionListener(e -> uploadImage("CIN"));
    btnPermis.addActionListener(e -> uploadImage("PERMIS"));
    
    btnEnregistrer.addActionListener(e -> handleSaveContract());
    // REMOVED: btnNouveauClient.addActionListener(e -> clearFormFields()); // DUPLICATE - REMOVE THIS
    
    btnImprimer.addActionListener(e -> handlePrintContract());
    
    cbAutres.addActionListener(e -> {
        txtAutres.setVisible(cbAutres.isSelected());
        revalidate();
        repaint();
    });
}
    private void clearValidationErrors() {
    // Reset all field borders to default
    txtNom.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    txtPrenom.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    txtCIN.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
    txtTele.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    ));
}
   


private void handleNewClient() {
    // Clear the client combo box selection first
    cmbClients.setSelectedIndex(0);
    
    // Then clear all form fields
    clearFormFields();
    
    showInfoMessage("Prêt à créer un nouveau client - Veuillez remplir les informations");
    
    // Focus on the first field
    txtNom.requestFocus();
}


    private void refreshClientComboBox() {
        try {
            java.util.List<Client> clients = ClientDAO.getAllClients();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("");
            for (Client client : clients) {
                model.addElement(client.getNom() + " " + client.getPrenom());
            }
            cmbClients.setModel(model);
        } catch (SQLException e) {
            showErrorMessage("Erreur de chargement des clients: " + e.getMessage());
        }
    }
    
    private void populateReservationComboBox() {
        try {
            reservationMap.clear();
            allReservations.clear();

            java.util.List<SortieVoiture> activeReservations = SortieDAO.getActiveReservationsWithVehicles();
            activeReservations = activeReservations.stream()
                .filter(r -> !r.isAnnule())
                .filter(r -> r.getDateRetour() != null && r.getDateRetour().after(new Date()))
                .collect(Collectors.toList());

            allReservations.addAll(activeReservations);
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("");

            for (SortieVoiture reservation : allReservations) {
                if (reservation.isAnnule()) continue;
                String displayText = buildReservationDisplayText(reservation);
                model.addElement(displayText);
                reservationMap.put(displayText, reservation);
            }

            cmbReservations.setModel(model);

            if (model.getSize() == 1) {
                showWarningMessage("Aucune réservation active trouvée.");
            }
        } catch (SQLException e) {
            showErrorMessage("Erreur de chargement des réservations: " + e.getMessage());
        }
    }
    
    private String buildReservationDisplayText(SortieVoiture reservation) {
        StringBuilder sb = new StringBuilder();
        sb.append(reservation.getClient() != null ? reservation.getClient() : "Client inconnu");
        if (reservation.getMarque() != null || reservation.getImmatriculation() != null) {
            sb.append(" - ");
            if (reservation.getMarque() != null) {
                sb.append(reservation.getMarque());
                if (reservation.getModele() != null) {
                    sb.append(" ").append(reservation.getModele());
                }
            }
            if (reservation.getImmatriculation() != null) {
                sb.append(" (").append(reservation.getImmatriculation()).append(")");
            }
        }
        sb.append(" - Tel: ").append(reservation.getTelephone() != null ? reservation.getTelephone() : "N/A");
        if (reservation.getDateDebut() != null && reservation.getDateRetour() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");
            sb.append(" (").append(sdf.format(reservation.getDateDebut()))
              .append("-").append(sdf.format(reservation.getDateRetour()))
              .append(")");
        }
        return sb.toString().trim();
    }
    
    private void loadClientData(Client client) {
    if (client == null) {
        return;
    }

    // Set text fields with client data, handling null values
    txtNom.setText(client.getNom() != null ? client.getNom() : "");
    txtPrenom.setText(client.getPrenom() != null ? client.getPrenom() : "");
    txtCIN.setText(client.getCin() != null ? client.getCin() : "");
    txtPermis.setText(client.getPermis() != null ? client.getPermis() : "");
    txtTele.setText(client.getTelephone() != null ? client.getTelephone() : "");
    txtAdresse.setText(client.getAdresse() != null ? client.getAdresse() : "");
    dateExpirationCIN.setDate(client.getCinExpiration());
    dateExpirationPermis.setDate(client.getPermisExpiration());

    // Load blacklist status
    if (btnBlacklistToggle != null) {
        btnBlacklistToggle.setSelected(client.isBlacklisted());
        updateBlacklistButtonAppearance(btnBlacklistToggle, client.isBlacklisted());
    }
    
    if (txtBlacklistReason != null) {
        txtBlacklistReason.setText(client.getBlacklistReason() != null ? client.getBlacklistReason() : "");
        txtBlacklistReason.setVisible(client.isBlacklisted());
    }
    
    // Clear any validation errors
    clearValidationErrors();

    // Handle CIN image
    if (client.getCinImageData() != null && client.getCinImageData().length > 0) {
        String cinFilename = client.getCinFilename() != null 
            ? client.getCinFilename() 
            : "CIN_" + (client.getCin() != null ? client.getCin() : "unknown") + ".jpg";
        lblCinPreview.setText("<html><span style='color: green'>" + cinFilename + "</span></html>");
        try {
            cinImage = javax.imageio.ImageIO.read(new ByteArrayInputStream(client.getCinImageData()));
            if (cinImage == null) {
                throw new IOException("Failed to load CIN image");
            }
        } catch (IOException e) {
            lblCinPreview.setText("<html><span style='color: red'>Image corrompue</span></html>");
            cinImage = null;
            showErrorMessage("Erreur lors du chargement de l'image CIN: " + e.getMessage());
        }
    } else {
        lblCinPreview.setText("Aucun fichier sélectionné");
        cinImage = null;
    }

    // Handle Permis image
    if (client.getPermisImageData() != null && client.getPermisImageData().length > 0) {
        String permisFilename = client.getPermisFilename() != null 
            ? client.getPermisFilename() 
            : "Permis_" + (client.getCin() != null ? client.getCin() : "unknown") + ".jpg";
        lblPermisPreview.setText("<html><span style='color: green'>" + permisFilename + "</span></html>");
        try {
            permisImage = javax.imageio.ImageIO.read(new ByteArrayInputStream(client.getPermisImageData()));
            if (permisImage == null) {
                throw new IOException("Failed to load Permis image");
            }
        } catch (IOException e) {
            lblPermisPreview.setText("<html><span style='color: red'>Image corrompue</span></html>");
            permisImage = null;
            showErrorMessage("Erreur lors du chargement de l'image Permis: " + e.getMessage());
        }
    } else {
        lblPermisPreview.setText("Aucun fichier sélectionné");
        permisImage = null;
    }
}
    
    private BufferedImage bytesToImage(byte[] imageData) {
        if (imageData == null || imageData.length == 0) return null;
        
        try (ByteArrayInputStream bais = new ByteArrayInputStream(imageData)) {
            BufferedImage originalImage = javax.imageio.ImageIO.read(bais);
            if (originalImage == null) return null;
            
            BufferedImage convertedImage = new BufferedImage(
                originalImage.getWidth(), 
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB);
            
            Graphics2D g = convertedImage.createGraphics();
            try {
                g.drawImage(originalImage, 0, 0, null);
            } finally {
                g.dispose();
            }
            
            return convertedImage;
        } catch (IOException e) {
            return null;
        }
    }
    
    private void updateReservationFields(SortieVoiture reservation) {
    txtMarque.setText(reservation.getMarqueModele() != null ? 
        reservation.getMarqueModele() : "");
    txtImmatriculation.setText(reservation.getImmatriculation() != null ? 
        reservation.getImmatriculation() : "");
    
    String duration = calculateDuree(reservation);
    txtDuree.setText(duration);
    
    double avance = reservation.getAvance() > 0 ? reservation.getAvance() : 0.0;
    txtAvance.setText(String.format("%.2f", avance));
    
    // Get price from database and set it in the field
    try {
        double prixJournalier = SortieDAO.getPrixJournalierByVoitureId(reservation.getVoitureId());
        txtPrixparjour.setText(String.format("%.2f", prixJournalier));
        txtPrixparjour.setEditable(true); // Make it editable for discounts
    } catch (SQLException e) {
        showErrorMessage("Erreur de chargement du prix: " + e.getMessage());
        txtPrixparjour.setText("0.00");
    }
    
    // Calculate contract values if price is available
    if (!txtPrixparjour.getText().trim().isEmpty()) {
        calculateContractValues();
    }
}
    
    private String calculateDuree(SortieVoiture reservation) {
    if (reservation == null) return "0 jours";
    
    try {
        Date startDate = reservation.getDateDebut();
        Date endDate = reservation.getDateRetour();
        
        if (startDate == null || endDate == null) {
            
            return "0 jours";
        }
        
        
        
        // Calculate difference in days
        long diffMillis = endDate.getTime() - startDate.getTime();
        long days = TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
        
        // Add 1 day to include both start and end dates
        days = Math.max(1, days);
        
        
        return days + " jours";
        
    } catch (Exception e) {
        return "0 jours";
    }
}
    
    private void clearReservationFields() {
        txtMarque.setText("");
        txtImmatriculation.setText("");
        txtDuree.setText("0 jours");
        txtAvance.setText("0.00");
        txtTotal.setText("");
        txtReste.setText("");
    }
    
    private void addCalculationListeners() {
        DocumentListener docListener = new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calculate(); }
            public void removeUpdate(DocumentEvent e) { calculate(); }
            public void insertUpdate(DocumentEvent e) { calculate(); }
            
            private void calculate() {
                if (!txtPrixparjour.getText().trim().isEmpty()) {
                    calculateContractValues();
                }
            }
        };
        
        txtPrixparjour.getDocument().addDocumentListener(docListener);
        txtAvance.getDocument().addDocumentListener(docListener);
    }
    
    private void calculateContractValues() {
    try {
        // Get price from field
        String prixText = txtPrixparjour.getText().trim();
        if (prixText.isEmpty()) {
            txtTotal.setText("");
            txtReste.setText("");
            return;
        }
        
        // Handle both comma and dot as decimal separators
        prixText = prixText.replace(',', '.');
        double prixJournalier = Double.parseDouble(prixText);
        
        // Validate that price is positive
        if (prixJournalier < 0) {
            showWarningMessage("Le prix ne peut pas être négatif");
            txtPrixparjour.setText("");
            txtTotal.setText("");
            txtReste.setText("");
            return;
        }
        
        String dureeText = txtDuree.getText().replaceAll("[^0-9]", "");
        int duree = dureeText.isEmpty() ? 0 : Integer.parseInt(dureeText);
        
        // Handle advance payment
        String avanceText = txtAvance.getText().trim();
        double avance = 0;
        if (!avanceText.isEmpty()) {
            avanceText = avanceText.replace(',', '.');
            avance = Double.parseDouble(avanceText);
            
            // Validate that advance is not negative
            if (avance < 0) {
                showWarningMessage("L'avance ne peut pas être négative");
                txtAvance.setText("");
                avance = 0;
            }
        }
        
        double total = prixJournalier * duree;
        double resteAPayer = Math.max(0, total - avance); // Ensure non-negative
        
        txtTotal.setText(String.format("%.2f", total));
        txtReste.setText(String.format("%.2f", resteAPayer));
        
    } catch (NumberFormatException e) {
        // Don't show error message for partial input, just clear calculations
        txtTotal.setText("");
        txtReste.setText("");
    }
}
    
    private void uploadImage(String type) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select File");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setAcceptAllFileFilterUsed(false);
        
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            if (selectedFile != null) {
                try {
                    BufferedImage image = javax.imageio.ImageIO.read(selectedFile);
                    if (image == null) {
                        throw new IOException("Unsupported image format");
                    }
                    
                    BufferedImage convertedImage = convertToStandardRGB(image);
                    
                    if (type.equals("CIN")) {
                        cinImage = convertedImage;
                        lblCinPreview.setText("<html><span style='color: green'>" + selectedFile.getName() + "</span></html>");
                        showSuccessMessage("CIN/Passeport téléchargé avec succès");
                    } else {
                        permisImage = convertedImage;
                        lblPermisPreview.setText("<html><span style='color: green'>" + selectedFile.getName() + "</span></html>");
                        showSuccessMessage("Permis téléchargé avec succès");
                    }
                } catch (Exception ex) {
                    showErrorMessage("Erreur de chargement d'image: " + ex.getMessage());
                }
            }
        }
    }
    
    private BufferedImage convertToStandardRGB(BufferedImage image) {
        if (image == null) return null;
        
        BufferedImage newImage = new BufferedImage(
            image.getWidth(), 
            image.getHeight(),
            BufferedImage.TYPE_INT_RGB);
        
        Graphics2D g = newImage.createGraphics();
        try {
            g.drawImage(image, 0, 0, null);
        } finally {
            g.dispose();
        }
        return newImage;
    }
    
    private void handleSaveContract() {
        if (!validateInputs()) return;
        
        try {
            Client client = validateAndRegisterClient();
            if (client == null) return;

            Client secondDriver = null;
            if (chkSecondDriver.isSelected()) {
                if (!validateSecondDriverInputs()) return;
                
                secondDriver = new Client();
                secondDriver.setNom(txtSecondNom.getText());
                secondDriver.setPrenom(txtSecondPrenom.getText());
                secondDriver.setCin(txtSecondCIN.getText());
                secondDriver.setPermis(txtSecondPermis.getText());
                secondDriver.setTelephone(txtSecondTele.getText());
                secondDriver.setAdresse(txtSecondAdresse.getText());
            }

            Contrat contrat = createAndValidateContract(client.getId());
            if (contrat == null) return;

            if (secondDriver != null) {
                contrat.setSecondDriver(secondDriver);
            }

            saveContractWithTransaction(contrat);
            updateUIAfterSave(client);

        } catch (SQLException ex) {
            showErrorMessage("Erreur lors de la sauvegarde: " + ex.getMessage());
        }
    }
    
    private boolean validateInputs() {
    // Clear previous validation errors
    validationErrors.clear();
    
    if (txtNom.getText().trim().isEmpty()) {
        showFieldError("Nom", "Veuillez entrer le nom du client");
        txtNom.requestFocus();
        return false;
    }
    
    if (txtPrenom.getText().trim().isEmpty()) {
        showFieldError("Prénom", "Veuillez entrer le prénom du client");
        txtPrenom.requestFocus();
        return false;
    }
    
    if (txtCIN.getText().trim().isEmpty()) {
        showFieldError("CIN/Passeport", "Ce document d'identité est obligatoire");
        txtCIN.requestFocus();
        return false;
    }

    if (txtMarque.getText().trim().isEmpty()) {
        showFieldError("Marque", "Veuillez sélectionner un véhicule");
        cmbReservations.requestFocus();
        return false;
    }

    if (txtPrixparjour.getText().trim().isEmpty()) {
        showFieldError("Prix/Jour", "Veuillez entrer le prix journalier");
        txtPrixparjour.requestFocus();
        return false;
    }
    
    try {
        Double.parseDouble(txtPrixparjour.getText().trim());
    } catch (NumberFormatException e) {
        showFieldError("Prix/Jour", "Veuillez entrer un montant valide");
        txtPrixparjour.requestFocus();
        return false;
    }

    if (txtDuree.getText().trim().isEmpty()) {
        showFieldError("Durée", "Veuillez spécifier la durée de location");
        txtDuree.requestFocus();
        return false;
    }
    
    if (dateExpirationCIN.getDate() == null) {
        showFieldError("Date expiration CIN", "Veuillez sélectionner une date d'expiration");
        return false;
    }
    
    if (dateExpirationPermis.getDate() == null) {
        showFieldError("Date expiration permis", "Veuillez sélectionner une date d'expiration");
        return false;
    }
    
    if (cmbModePaiement.getSelectedItem() == null) {
        showFieldError("Mode de paiement", "Veuillez sélectionner un mode de paiement");
        cmbModePaiement.requestFocus();
        return false;
    }
    
    if (lblCinPreview.getText().contains("Aucun fichier sélectionné")) {
        showFieldError("CIN/Passeport", "Veuillez uploader une image de CIN/Passeport");
        btnCin.requestFocus();
        return false;
    }
    
    if (lblPermisPreview.getText().contains("Aucun fichier sélectionné")) {
        showFieldError("Permis", "Veuillez uploader une image de Permis");
        btnPermis.requestFocus();
        return false;
    }
    
    // Check if client is blacklisted and show warning
    if (btnBlacklistToggle != null && btnBlacklistToggle.isSelected()) {
        int choice = JOptionPane.showConfirmDialog(this,
            "⚠️ Ce client est blacklisté. Voulez-vous vraiment créer un contrat?\n\n" +
            "Raison: " + (txtBlacklistReason.getText().isEmpty() ? "Aucune raison spécifiée" : txtBlacklistReason.getText()),
            "Client Blacklisté - Attention",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (choice != JOptionPane.YES_OPTION) {
            return false;
        }
    }
    
    return true;
}
    
    private boolean validateSecondDriverInputs() {
        if (txtSecondNom.getText().trim().isEmpty()) {
            showFieldError("Nom (2nd conducteur)", "Veuillez entrer le nom du deuxième conducteur");
            txtSecondNom.requestFocus();
            return false;
        }
        return true;
    }
    
    private Client validateAndRegisterClient() {
    if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty() || txtCIN.getText().trim().isEmpty()) {
        showErrorMessage("Nom, Prénom et CIN sont obligatoires");
        return null;
    }
    
    try {
        Client client = new Client();
        client.setNom(txtNom.getText().trim());
        client.setPrenom(txtPrenom.getText().trim());
        client.setCin(txtCIN.getText().trim());
        client.setPermis(txtPermis.getText().trim());
        client.setTelephone(txtTele.getText().trim());
        client.setAdresse(txtAdresse.getText().trim());
        client.setCinExpiration(dateExpirationCIN.getDate());
        client.setPermisExpiration(dateExpirationPermis.getDate());
        
        // Set blacklist status
        if (btnBlacklistToggle != null) {
            client.setBlacklisted(btnBlacklistToggle.isSelected());
            client.setBlacklistReason(btnBlacklistToggle.isSelected() ? 
                txtBlacklistReason.getText().trim() : null);
        }
    
        if (cinImage != null) {
            byte[] cinData = imageToBytes(cinImage);
            client.setCinImageData(cinData);
            client.setCinFilename(lblCinPreview.getText().replaceAll("<[^>]+>", ""));
        }
        
        if (permisImage != null) {
            byte[] permisData = imageToBytes(permisImage);
            client.setPermisImageData(permisData);
            client.setPermisFilename(lblPermisPreview.getText().replaceAll("<[^>]+>", ""));
        }
    
        Client existing = ClientDAO.getClientByCIN(client.getCin());
        if (existing != null) {
            existing.setNom(client.getNom());
            existing.setPrenom(client.getPrenom());
            existing.setPermis(client.getPermis());
            existing.setTelephone(client.getTelephone());
            existing.setAdresse(client.getAdresse());
            existing.setCinExpiration(client.getCinExpiration());
            existing.setPermisExpiration(client.getPermisExpiration());
            existing.setBlacklisted(client.isBlacklisted());
            existing.setBlacklistReason(client.getBlacklistReason());
            
            if (client.getCinImageData() != null) {
                existing.setCinImageData(client.getCinImageData());
                existing.setCinFilename(client.getCinFilename());
            }
            if (client.getPermisImageData() != null) {
                existing.setPermisImageData(client.getPermisImageData());
                existing.setPermisFilename(client.getPermisFilename());
            }
            
            if (ClientDAO.updateClient(existing)) {
                return existing;
            }
        } else {
            int clientId = ClientDAO.addClient(client);
            if (clientId > 0) {
                client.setId(clientId);
                return client;
            }
        }
    } catch (Exception ex) {
        showErrorMessage("Erreur lors de l'enregistrement du client: " + ex.getMessage());
    }
    return null;
}
    
    private byte[] imageToBytes(BufferedImage image) throws IOException {
        if (image == null) return null;
        
        BufferedImage rgbImage = convertToStandardRGB(image);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            javax.imageio.ImageIO.write(rgbImage, "jpg", baos);
            return baos.toByteArray();
        } finally {
            baos.close();
        }
    }
    
    private Contrat createAndValidateContract(int clientId) {
    try {
        if (txtPrixparjour.getText().trim().isEmpty() || 
            txtDuree.getText().trim().isEmpty()) {
            showWarningMessage("Prix et durée sont obligatoires");
            return null;
        }
        
        Contrat contrat = new Contrat();
        contrat.setClientId(clientId);
        
        if (!setVehicleInfoFromReservation(contrat)) {
            return null;
        }
        
        String dureeText = txtDuree.getText().replaceAll("[^0-9]", "");
        if (dureeText.isEmpty() || Integer.parseInt(dureeText) <= 0) {
            showWarningMessage("La durée doit être d'au moins 1 jour");
            return null;
        }
        contrat.setDuree(Integer.parseInt(dureeText));
        
        // Use the potentially modified price from the field (handle both , and .)
        String prixText = txtPrixparjour.getText().trim().replace(',', '.');
        contrat.setPrixJournalier(Double.parseDouble(prixText));
        
        // Handle advance payment (can be empty)
        String avanceText = txtAvance.getText().trim();
        double avance = 0;
        if (!avanceText.isEmpty()) {
            avanceText = avanceText.replace(',', '.');
            avance = Double.parseDouble(avanceText);
        }
        contrat.setAvance(avance);
        
        contrat.setModePaiement(cmbModePaiement.getSelectedItem().toString());
        
        setVehicleCondition(contrat);
        setRentalOptions(contrat);
        
        contrat.calculateTotal();
        contrat.calculateResteAPayer();
        
        return contrat;
        
    } catch (NumberFormatException e) {
        showWarningMessage("Veuillez entrer des valeurs numériques valides");
        return null;
    }
}
    
    private boolean setVehicleInfoFromReservation(Contrat contrat) {
        if (currentReservation == null) {
            showWarningMessage("Veuillez sélectionner une réservation");
            return false;
        }
        
        String marque = currentReservation.getMarque() != null ? currentReservation.getMarque() : "";
        String immatriculation = currentReservation.getImmatriculation() != null ? currentReservation.getImmatriculation() : "";
        
        if (marque.isEmpty() || immatriculation.isEmpty()) {
            showWarningMessage("Informations du véhicule incomplètes pour la réservation");
            return false;
        }
        
        contrat.setVoitureId(currentReservation.getVoitureId());
        txtMarque.setText(marque);
        txtImmatriculation.setText(immatriculation);
        
        return true;
    }
    
    private void setVehicleCondition(Contrat contrat) {
        contrat.setCarrosserieOk(cbCarrosserie.isSelected());
        contrat.setPneusOk(cbPneus.isSelected());
        contrat.setSiegesOk(cbSieges.isSelected());
        
        if (cbAutres.isSelected() && !txtAutres.getText().trim().isEmpty()) {
            contrat.setAutresRemarques(txtAutres.getText().trim());
        } else {
            contrat.setAutresRemarques(null);
        }
    }
    
    private void setRentalOptions(Contrat contrat) {
        contrat.setRoueSecours(cbRoue.isSelected());
        contrat.setCric(cbCric.isSelected());
        contrat.setSiegeBebe(cbBeBe.isSelected());
        contrat.setCleRoue(cbCleRoue.isSelected());
    }
    
    private void saveContractWithTransaction(Contrat contrat) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            Client primaryClient = validateAndRegisterClient();
            if (primaryClient == null) {
                conn.rollback();
                return;
            }
            contrat.setClientId(primaryClient.getId());
            
            int contratId = ContratDAO.createContrat(contrat);
            contrat.setId(contratId);
            
            if (chkSecondDriver.isSelected()) {
                Client secondDriver = new Client(txtSecondNom.getText(), txtSecondPrenom.getText(), txtSecondCIN.getText());
                secondDriver.setPermis(txtSecondPermis.getText());
                secondDriver.setTelephone(txtSecondTele.getText());
                secondDriver.setAdresse(txtSecondAdresse.getText());
                int secondDriverId = ClientDAO.addClient(secondDriver);
                secondDriver.setId(secondDriverId);
                contrat.setSecondDriver(secondDriver);
            }
            
            conn.commit();
            currentContrat = contrat;
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    private void updateUIAfterSave(Client client) {
    currentClient = client;
    refreshClientComboBox();
    clearFormFields();
    showSuccessMessage("Votre contrat a été enregistré avec succès!");
    
    // Scroll to the top after successful registration
    scrollToTop();
}
private void handlePrintContract() {
    try {
        if (currentContrat == null || currentClient == null || currentReservation == null) {
            showErrorMessage("Veuillez d'abord enregistrer le contrat avant d'imprimer");
            return;
        }
        
        if (currentReservation.getStatut().equalsIgnoreCase("Réservé")) {
            if (currentReservation.getDateDebut() == null) {
                showErrorMessage("La date de début de réservation est manquante");
                return;
            }
        } else if (currentReservation.getStatut().equalsIgnoreCase("En sortie")) {
            if (currentReservation.getDateSortie() == null) {
                currentReservation.setDateSortie(new Date());
            }
        }
        
        String classification = getSelectedClassification();
        if (classification != null && !classification.isEmpty()) {
            Contrat.setClientClassification(classification);
        }
        
        // Get the current user from dashboard frame
        User currentUser = null;
        if (dashboardFrame != null) {
            currentUser = dashboardFrame.getCurrentUser();
        }
        
        if (currentUser == null) {
            // Fallback: try to get any user from database
            try {
                UserDAO userDAO = new UserDAO();
                currentUser = userDAO.getUserById(1); // Try to get first user
            } catch (Exception e) {
                showErrorMessage("Erreur: Impossible de récupérer les informations utilisateur");
                return;
            }
        }
        
        PDFGenerator generator = new PDFGenerator();
        File pdfFile = generator.generateContractPDF(currentContrat, currentClient, currentReservation, currentUser);
        
        if (pdfFile.exists()) {
            java.awt.Desktop.getDesktop().open(pdfFile);
            removeReservationFromComboBox(currentReservation);
            showSuccessMessage("Le contrat a été généré avec succès");
        }
    } catch (Exception e) {
        showErrorMessage("Erreur lors de la génération du PDF: " + e.getMessage());
        e.printStackTrace();
    }
}
    private String getSelectedClassification() {
        if (rbA.isSelected()) return "A";
        if (rbB.isSelected()) return "B";
        if (rbC.isSelected()) return "C";
        return "";
    }
    
    private void removeReservationFromComboBox(SortieVoiture reservation) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cmbReservations.getModel();
        
        for (int i = 0; i < model.getSize(); i++) {
            String item = model.getElementAt(i);
            if (item.contains(reservation.getImmatriculation())) {
                model.removeElementAt(i);
                break;
            }
        }
        
        currentReservation = null;
        txtMarque.setText("");
        txtImmatriculation.setText("");
    }
    
    private void clearFormFields() {
    txtNom.setText("");
    txtPrenom.setText("");
    txtCIN.setText("");
    txtPermis.setText("");
    txtTele.setText("");
    txtAdresse.setText("");
    txtMarque.setText("");
    txtImmatriculation.setText("");
    dateExpirationCIN.setDate(null);
    dateExpirationPermis.setDate(null);
    
    // Clear blacklist fields
    if (btnBlacklistToggle != null) {
        btnBlacklistToggle.setSelected(false);
        updateBlacklistButtonAppearance(btnBlacklistToggle, false);
    }
    
    if (txtBlacklistReason != null) {
        txtBlacklistReason.setText("");
        txtBlacklistReason.setVisible(false);
    }
    
    txtPrixparjour.setText("");
    txtDuree.setText("");
    txtAvance.setText("");
    txtTotal.setText("");
    txtReste.setText("");
    cmbModePaiement.setSelectedIndex(0);
    
    cbCarrosserie.setSelected(false);
    cbPneus.setSelected(false);
    cbSieges.setSelected(false);
    cbAutres.setSelected(false);
    txtAutres.setText("");
    txtAutres.setVisible(false);
    
    cbRoue.setSelected(false);
    cbCric.setSelected(false);
    cbBeBe.setSelected(false);
    cbCleRoue.setSelected(false);
    
    cmbClients.setSelectedIndex(0); // Ensure combo box is cleared
    cmbReservations.setSelectedIndex(0);
    
    txtSecondNom.setText("");
    txtSecondPrenom.setText("");
    txtSecondCIN.setText("");
    txtSecondPermis.setText("");
    txtSecondTele.setText("");
    txtSecondAdresse.setText("");
    
    lblCinPreview.setText("Aucun fichier sélectionné");
    lblPermisPreview.setText("Aucun fichier sélectionné");
    cinImage = null;
    permisImage = null;
    
    chkSecondDriver.setSelected(false);
    pnlSecondDriver.setVisible(false);
    
    rbA.setSelected(false);
    rbB.setSelected(false);
    rbC.setSelected(false);
    
    // Button should remain enabled
    btnNouveauClient.setEnabled(true);
    
    // Clear validation errors
    clearValidationErrors();
    
    txtNom.requestFocus();
    
    showInfoMessage("Nouveau formulaire client initialisé");
}
    
    private void showFieldError(String fieldName, String message) {
        showErrorMessage("<html>Champ <b>" + fieldName + "</b>: " + message + "</html>");
    }
    
    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Avertissement", JOptionPane.WARNING_MESSAGE);
    }
    
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showInfoMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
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
    // Add this method to your class
private void addNumericInputValidation(JTextField textField) {
    textField.setDocument(new PlainDocument() {
        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            // Allow only numbers and decimal point
            if (str == null) return;
            
            String currentText = getText(0, getLength());
            String newText = currentText.substring(0, offs) + str + currentText.substring(offs);
            
            // Check if the new text is a valid number
            if (newText.isEmpty() || isValidNumber(newText)) {
                super.insertString(offs, str, a);
            } else {
                // Show error tooltip
                showInputErrorTooltip(textField, "Veuillez entrer un nombre valide (ex: 250 ou 250.50)");
            }
        }
        
        private boolean isValidNumber(String text) {
            if (text.isEmpty()) return true;
            
            // Allow empty string, numbers, and one decimal point
            if (text.equals(".")) return true; // Allow starting with decimal
            
            try {
                // Try to parse as double to validate
                Double.parseDouble(text);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    });
    
    // Add focus listener to validate on focus loss
    textField.addFocusListener(new FocusAdapter() {
        @Override
        public void focusLost(FocusEvent e) {
            validateNumericField(textField);
        }
    });
}

private void validateNumericField(JTextField field) {
    String text = field.getText().trim();
    if (!text.isEmpty()) {
        try {
            Double.parseDouble(text);
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xd1d5db), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        } catch (NumberFormatException e) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ERROR_COLOR, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            showInputErrorTooltip(field, "Veuillez entrer un nombre valide");
        }
    }
}

private void showInputErrorTooltip(JComponent component, String message) {
    // Create a tooltip with error message
    JToolTip tooltip = component.createToolTip();
    tooltip.setTipText(message);
    tooltip.setBackground(ERROR_COLOR);
    tooltip.setForeground(Color.WHITE);
    
    // Show tooltip near the component
    Point location = component.getLocationOnScreen();
    tooltip.setLocation(location.x, location.y + component.getHeight());
    ToolTipManager.sharedInstance().mouseMoved(
        new MouseEvent(component, MouseEvent.MOUSE_MOVED, 
                      System.currentTimeMillis(), 0, 
                      location.x, location.y, 0, false)
    );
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
