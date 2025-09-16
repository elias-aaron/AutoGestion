/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;
import dao.VoitureDAO;
import dao.SortieDAO;
import models.Voiture;
import models.SortieVoiture;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.AlerteDAO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.ui.TextAnchor;
import java.text.NumberFormat;
import java.awt.geom.Ellipse2D;
import java.awt.BasicStroke;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.labels.StandardPieToolTipGenerator;
import java.text.DecimalFormat;
import models.Alerte;
/**
 *
 * @author samsung
 */
public class DashboardPanel extends javax.swing.JPanel {
private DashboardFrame dashboardFrame;
    private VoitureDAO voitureDAO;
    private SortieDAO sortieDAO;
    
    // Color constants
    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_COLOR = new Color(31, 41, 55);
    private static final Color MUTED_COLOR = new Color(107, 114, 128);
    
    // Dashboard data
    private int totalVehicles = 0;
    private int availableVehicles = 0;
    private int rentedVehicles = 0;
    private int reservedVehicles = 0;
    private double monthlyRevenue = 0;
    private int activeContracts = 0;
    private int maintenanceAlerts = 0;
    private int expiringDocuments = 0;
    private JPanel statusPanel;
    /**
     * Creates new form DashboardPanel
     */
    public DashboardPanel(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
        this.voitureDAO = new VoitureDAO();
        this.sortieDAO = new SortieDAO();
        
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(16, 16, 16, 16));
        
        loadDashboardData();
        initializeComponents();
    }
    private void loadDashboardData() {
    try {
        // Load vehicle statistics
        List<Voiture> allVehicles = voitureDAO.getAllVoitures();
        totalVehicles = allVehicles.size();
        
        for (Voiture v : allVehicles) {
            String status = v.getStatut();
            if (status != null) {
                if (status.contains("Disponible")) availableVehicles++;
                if (status.contains("En sortie")) rentedVehicles++;
                if (status.contains("Réservé")) reservedVehicles++;
            }
        }
        
        // Load revenue data
        monthlyRevenue = sortieDAO.getMonthlyRevenue();
        
        // Load active contracts
        activeContracts = sortieDAO.getActiveContractsCount();
        
        // Load alerts - Only count URGENT alerts (not SAFE ones)
        maintenanceAlerts = AlerteDAO.getTotalAlertesCount(); // This now counts only URGENT alerts
        expiringDocuments = AlerteDAO.getControleTechniqueAlertesCount(); // Only URGENT contrôle technique alerts
        
    } catch (SQLException e) {
        showError("Erreur de chargement", "Impossible de charger les données du tableau de bord: " + e.getMessage());
    }
} 
    private void initializeComponents() {
        // Main scroll pane
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // Prevent horizontal scrolling
        
        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(0, 0, 24, 0));
        
        // Welcome header
        contentPanel.add(createWelcomeHeader());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        
        // KPI cards
        contentPanel.add(createKPICards());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        
        // Charts and quick actions row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 24, 0));
        chartsRow.setBackground(BACKGROUND_COLOR);
        chartsRow.add(createRevenueChart());
        chartsRow.add(createQuickActions());
        
        contentPanel.add(chartsRow);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        
        // Fleet status and activities
        JPanel statusRow = new JPanel(new GridLayout(1, 2, 24, 0));
        statusRow.setBackground(BACKGROUND_COLOR);
        statusRow.add(createFleetStatusPanel());
        statusRow.add(createRecentActivities());
        
        contentPanel.add(statusRow);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        
        // Alerts panel
        contentPanel.add(createAlertsPanel());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        
        // Footer stats
        contentPanel.add(createFooterStats());
        
        scrollPane.setViewportView(contentPanel);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createWelcomeHeader() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Logo
        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        Icon carIcon = loadImageResource("resources/icons/home.svg", 80, 80);
        if (carIcon != null) {
            logoLabel.setIcon(carIcon);
        } else {
            logoLabel.setText("🚗");
            logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        }
        
        // Title
        JLabel title = new JLabel("Tableau de Bord AutoGestion");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Subtitle
        JLabel subtitle = new JLabel("Votre système complet de gestion de location automobile");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(MUTED_COLOR);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Timestamp
        JLabel timestamp = new JLabel("Dernière mise à jour: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        timestamp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timestamp.setForeground(MUTED_COLOR);
        timestamp.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(logoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(subtitle);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(timestamp);
        
        return panel;
    }
    
    private JPanel createFleetStatusPanel() {
    JPanel card = createCard("État de la Flotte", "Répartition des véhicules par statut", null);
    
    // Calculate maintenance count
    int maintenance = totalVehicles - availableVehicles - rentedVehicles - reservedVehicles;
    
    // Create dataset for pie chart
    DefaultPieDataset dataset = new DefaultPieDataset();
    if (availableVehicles > 0) dataset.setValue("Disponibles", availableVehicles);
    if (rentedVehicles > 0) dataset.setValue("En location", rentedVehicles);
    if (reservedVehicles > 0) dataset.setValue("Réservés", reservedVehicles);
    if (maintenance > 0) dataset.setValue("Maintenance", maintenance);
    
    // Create pie chart
    JFreeChart chart = ChartFactory.createPieChart(
        "", // No title
        dataset,
        false, // No legend
        true, // Tooltips
        false // No URLs
    );
    
    // Customize pie chart appearance
    customizePieChartAppearance(chart);
    
    // Create chart panel with anti-aliasing
    ChartPanel chartPanel = new ChartPanel(chart) {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, 250);
        }
        
        @Override
        public void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            super.paintComponent(g2);
        }
    };
    
    chartPanel.setBackground(CARD_COLOR);
    
    card.add(chartPanel, BorderLayout.CENTER);
    
    // Add legend panel below the chart
    JPanel legendPanel = createPieChartLegend();
    card.add(legendPanel, BorderLayout.SOUTH);
    
    return card;
}
    private void customizePieChartAppearance(JFreeChart chart) {
    // Set chart background
    chart.setBackgroundPaint(CARD_COLOR);
    
    // Get pie plot
    PiePlot plot = (PiePlot) chart.getPlot();
    plot.setBackgroundPaint(CARD_COLOR);
    plot.setOutlineVisible(false);
    
    // Set colors for each category
    if (availableVehicles > 0) plot.setSectionPaint("Disponibles", SUCCESS_COLOR);
    if (rentedVehicles > 0) plot.setSectionPaint("En location", PRIMARY_COLOR);
    if (reservedVehicles > 0) plot.setSectionPaint("Réservés", WARNING_COLOR);
    if ((totalVehicles - availableVehicles - rentedVehicles - reservedVehicles) > 0) {
        plot.setSectionPaint("Maintenance", DANGER_COLOR);
    }
    
    // Customize labels
    plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
        "{0}: {1} ({2})", 
        new DecimalFormat("0"), 
        new DecimalFormat("0%")
    ));
    plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
    plot.setLabelPaint(TEXT_COLOR);
    plot.setLabelBackgroundPaint(null);
    plot.setLabelOutlinePaint(null);
    plot.setLabelShadowPaint(null);
    
    // Customize tooltips
    plot.setToolTipGenerator(new StandardPieToolTipGenerator(
        "{0}: {1} véhicules ({2})", 
        new DecimalFormat("0"), 
        new DecimalFormat("0%")
    ));
    
    // Make pie chart circular and add spacing
    plot.setCircular(true);
    plot.setInteriorGap(0.05); // Space in the center
    plot.setExplodePercent("Disponibles", 0.05); // Slight explode for better visibility
}

private JPanel createPieChartLegend() {
    JPanel legendPanel = new JPanel(new GridLayout(0, 2, 10, 5));
    legendPanel.setOpaque(false);
    legendPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
    
    int maintenance = totalVehicles - availableVehicles - rentedVehicles - reservedVehicles;
    
    Color[] colors = {SUCCESS_COLOR, PRIMARY_COLOR, WARNING_COLOR, DANGER_COLOR};
    String[] labels = {"Disponibles", "En location", "Réservés", "Maintenance"};
    int[] values = {availableVehicles, rentedVehicles, reservedVehicles, maintenance};
    
    for (int i = 0; i < labels.length; i++) {
        if (values[i] > 0) {
            // Color indicator
            JPanel colorPanel = new JPanel();
            colorPanel.setPreferredSize(new Dimension(16, 16));
            colorPanel.setBackground(colors[i]);
            colorPanel.setBorder(new LineBorder(colors[i].darker(), 1));
            
            // Label with count
            JLabel label = new JLabel(labels[i] + ": " + values[i]);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            label.setForeground(TEXT_COLOR);
            
            legendPanel.add(colorPanel);
            legendPanel.add(label);
        }
    }
    
    return legendPanel;
}
    
    private JPanel createKPICards() {
    JPanel panel = new JPanel(new GridLayout(1, 4, 16, 0));
    panel.setBackground(BACKGROUND_COLOR);
    
    panel.add(createKPICard("Flotte Totale", String.valueOf(totalVehicles), "véhicules", 
        PRIMARY_COLOR, "resources/icons/arrow.svg"));
    
    panel.add(createKPICard("Disponibles", String.valueOf(availableVehicles), "prêts à louer", 
        SUCCESS_COLOR, "resources/icons/available.svg"));
    
    // Use real revenue comparison instead of static text
    String revenueDescription = calculateRevenueComparison();
    panel.add(createKPICard("Revenus Mensuel", String.format("%,.0f", monthlyRevenue) + " MAD", revenueDescription, 
        new Color(147, 51, 234), "resources/icons/dollar_1.svg"));
    
    panel.add(createKPICard("Alertes", String.valueOf(maintenanceAlerts), "à traiter", 
        WARNING_COLOR, "resources/icons/danger.svg"));
    
    return panel;
}
    private String calculateRevenueComparison() {
    try {
        Map<String, Double> revenueData = sortieDAO.getMonthlyRevenueData();
        
        if (revenueData.size() < 2) {
            return "Données insuffisantes pour comparaison";
        }
        
        // Get the last two months
        List<String> months = new ArrayList<>(revenueData.keySet());
        Collections.sort(months); // Sort chronologically
        
        String currentMonth = months.get(months.size() - 1);
        String previousMonth = months.get(months.size() - 2);
        
        double currentRevenue = revenueData.get(currentMonth);
        double previousRevenue = revenueData.get(previousMonth);
        
        if (previousRevenue == 0) {
            return "Nouveau revenu ce mois";
        }
        
        double difference = currentRevenue - previousRevenue;
        double percentage = (difference / previousRevenue) * 100;
        
        String trend = difference >= 0 ? "↑" : "↓";
        String direction = difference >= 0 ? "hausse" : "baisse";
        
        return String.format("%s%.1f%% vs %s (%+.0f MAD)", 
            trend, Math.abs(percentage), previousMonth, difference);
            
    } catch (SQLException e) {
        return "Erreur de calcul";
    }
}

private String getRevenueTrendDescription() {
    try {
        Map<String, Double> revenueData = sortieDAO.getMonthlyRevenueData();
        
        if (revenueData.size() < 2) {
            return "Données insuffisantes pour l'analyse";
        }
        
        List<String> months = new ArrayList<>(revenueData.keySet());
        Collections.sort(months);
        
        String currentMonth = months.get(months.size() - 1);
        String previousMonth = months.get(months.size() - 2);
        
        double currentRevenue = revenueData.get(currentMonth);
        double previousRevenue = revenueData.get(previousMonth);
        double difference = currentRevenue - previousRevenue;
        
        if (difference > 0) {
            return String.format("Forte performance ce mois avec une hausse de %+.0f MAD par rapport à %s", 
                difference, previousMonth);
        } else if (difference < 0) {
            return String.format("Baisse de %+.0f MAD par rapport à %s - analyse recommandée", 
                difference, previousMonth);
        } else {
            return "Revenu stable par rapport au mois précédent";
        }
        
    } catch (SQLException e) {
        return "Impossible d'analyser les tendances";
    }
}
    
    private JPanel createKPICard(String title, String value, String description, Color color, String iconPath) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        // Text content
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color.darker());
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(color);
        
        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        textPanel.add(valueLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        textPanel.add(descLabel);
        
        // Icon
        JLabel iconLabel = new JLabel();
        Icon icon = loadImageResource(iconPath, 32, 32);
        if (icon != null) {
            iconLabel.setIcon(icon);
        }
        
        card.add(textPanel, BorderLayout.CENTER);
        card.add(iconLabel, BorderLayout.EAST);
        
        return card;
    }
    
    private JPanel createRevenueChart() {
    JPanel card = createCard("Évolution des Revenus", "Revenus et nombre de locations par mois", null);
    
    try {
        // Get revenue data from database
        Map<String, Double> revenueData = sortieDAO.getMonthlyRevenueData();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (Map.Entry<String, Double> entry : revenueData.entrySet()) {
            dataset.addValue(entry.getValue(), "Revenus", entry.getKey());
        }
        
        JFreeChart chart = ChartFactory.createLineChart(
            "", "Mois", "Revenus (MAD)", dataset,
            PlotOrientation.VERTICAL, false, true, false
        );
        
        // Apply FlatLaf styling to the chart
        customizeChartAppearance(chart);
        
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(400, 300);
            }
            
            // Enable anti-aliasing for better quality
            @Override
            public void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                super.paintComponent(g2);
            }
        };
        
        chartPanel.setBackground(CARD_COLOR);
        chartPanel.setMaximumDrawWidth(2000); // Higher resolution
        chartPanel.setMaximumDrawHeight(2000);
        
        // Add interactivity
        addChartInteractivity(chartPanel);
        
        card.add(chartPanel, BorderLayout.CENTER);
        
    } catch (SQLException e) {
        JLabel errorLabel = new JLabel("Données non disponibles");
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        errorLabel.setForeground(MUTED_COLOR);
        card.add(errorLabel, BorderLayout.CENTER);
    }
    
    return card;
}
    
    private void customizeChartAppearance(JFreeChart chart) {
    // Set chart background
    chart.setBackgroundPaint(CARD_COLOR);
    
    // Customize plot
    CategoryPlot plot = chart.getCategoryPlot();
    plot.setBackgroundPaint(CARD_COLOR);
    plot.setDomainGridlinePaint(BORDER_COLOR);
    plot.setRangeGridlinePaint(BORDER_COLOR);
    plot.setOutlineVisible(false);
    
    // Customize renderer
    LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
    renderer.setSeriesPaint(0, PRIMARY_COLOR);
    renderer.setSeriesStroke(0, new BasicStroke(2.5f));
    renderer.setSeriesShapesVisible(0, true);
    renderer.setSeriesShape(0, new Ellipse2D.Double(-3, -3, 6, 6));
    
    // Fill shapes with color for better visibility
    
    
    // Create custom MAD currency format
    NumberFormat madFormat = new NumberFormat() {
        private final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
        
        @Override
        public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
            StringBuffer buffer = decimalFormat.format(number, toAppendTo, pos);
            return buffer.append(" MAD");
        }
        
        @Override
        public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
            StringBuffer buffer = decimalFormat.format(number, toAppendTo, pos);
            return buffer.append(" MAD");
        }
        
        @Override
        public Number parse(String source, ParsePosition parsePosition) {
            // Remove " MAD" suffix if present for parsing
            if (source.endsWith(" MAD")) {
                source = source.substring(0, source.length() - 4).trim();
            }
            return decimalFormat.parse(source, parsePosition);
        }
    };
    
    // Enable item labels with MAD format
    renderer.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", madFormat));
    renderer.setBaseItemLabelsVisible(true);
    renderer.setBaseItemLabelFont(new Font("Segoe UI", Font.BOLD, 11));
    renderer.setBaseItemLabelPaint(TEXT_COLOR);
    renderer.setBasePositiveItemLabelPosition(new ItemLabelPosition(ItemLabelAnchor.OUTSIDE12, TextAnchor.BOTTOM_CENTER));
    
    // Customize domain axis (x-axis)
    CategoryAxis domainAxis = plot.getDomainAxis();
    domainAxis.setAxisLinePaint(BORDER_COLOR);
    domainAxis.setTickMarkPaint(BORDER_COLOR);
    domainAxis.setLabelPaint(TEXT_COLOR);
    domainAxis.setTickLabelPaint(MUTED_COLOR);
    domainAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
    
    // Customize range axis (y-axis) with MAD format
    NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
    rangeAxis.setAxisLinePaint(BORDER_COLOR);
    rangeAxis.setTickMarkPaint(BORDER_COLOR);
    rangeAxis.setLabelPaint(TEXT_COLOR);
    rangeAxis.setTickLabelPaint(MUTED_COLOR);
    rangeAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
    rangeAxis.setNumberFormatOverride(madFormat);
    
    // Remove legend
    chart.removeLegend();
}

private void addChartInteractivity(ChartPanel chartPanel) {
    chartPanel.setMouseWheelEnabled(true);
    chartPanel.setDomainZoomable(true);
    chartPanel.setRangeZoomable(true);
    
    // Create MAD format for tooltips
    NumberFormat madFormat = new NumberFormat() {
        private final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
        
        @Override
        public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
            StringBuffer buffer = decimalFormat.format(number, toAppendTo, pos);
            return buffer.append(" MAD");
        }
        
        @Override
        public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
            StringBuffer buffer = decimalFormat.format(number, toAppendTo, pos);
            return buffer.append(" MAD");
        }
        
        @Override
        public Number parse(String source, ParsePosition parsePosition) {
            if (source.endsWith(" MAD")) {
                source = source.substring(0, source.length() - 4).trim();
            }
            return decimalFormat.parse(source, parsePosition);
        }
    };
    
    // Add tooltip generator with MAD format
    CategoryPlot plot = (CategoryPlot) chartPanel.getChart().getPlot();
    LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
    renderer.setBaseToolTipGenerator(new StandardCategoryToolTipGenerator(
        "Mois: {1}<br>Revenu: {2}", 
        madFormat
    ));
}
    
    private JPanel createQuickActions() {
        JPanel card = createCard("Actions Rapides", "Accès direct aux fonctionnalités principales", null);
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setOpaque(false);
        
        QuickAction[] actions = {
            new QuickAction("Nouveau Contrat", "Créer un contrat de location", 
                "resources/icons/contract.svg", () -> dashboardFrame.showContractsPanel()),
            new QuickAction("Sortie Véhicule", "Enregistrer une sortie", 
                "resources/icons/car-out-of-order.svg", () -> dashboardFrame.showSortieVoituresPanel()),
            new QuickAction("Voir Alertes", "Consulter les alertes", 
                "resources/icons/brake.svg", () -> dashboardFrame.showAlertsPanel()),
            new QuickAction("Gérer Flotte", "Administrer les véhicules", 
                "resources/icons/car.svg", () -> dashboardFrame.showGestionVoituresPanel())
        };
        
        for (QuickAction action : actions) {
            actionsPanel.add(createQuickActionButton(action));
            actionsPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        
        card.add(actionsPanel, BorderLayout.CENTER);
        return card;
    }
    
    private JButton createQuickActionButton(QuickAction action) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout(12, 0));
        button.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        button.setBackground(CARD_COLOR);
        button.addActionListener(e -> action.action.run());
        
        // Icon
        JLabel iconLabel = new JLabel();
        Icon icon = loadImageResource(action.iconPath, 24, 24);
        if (icon != null) {
            iconLabel.setIcon(icon);
        }
        
        // Text
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(action.title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel descLabel = new JLabel(action.description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(MUTED_COLOR);
        
        textPanel.add(titleLabel);
        textPanel.add(descLabel);
        
        // Arrow
        JLabel arrowLabel = new JLabel("→");
        arrowLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        arrowLabel.setForeground(MUTED_COLOR);
        
        button.add(iconLabel, BorderLayout.WEST);
        button.add(textPanel, BorderLayout.CENTER);
        button.add(arrowLabel, BorderLayout.EAST);
        
        return button;
    }
    
    private JPanel createFleetStatus() {
        JPanel card = createCard("État de la Flotte", "Répartition des véhicules par statut", null);
        
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Disponibles", availableVehicles);
        dataset.setValue("En location", rentedVehicles);
        dataset.setValue("Réservés", reservedVehicles);
        dataset.setValue("Maintenance", totalVehicles - availableVehicles - rentedVehicles - reservedVehicles);
        
        JFreeChart chart = ChartFactory.createPieChart("", dataset, false, true, false);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(300, 250));
        
        card.add(chartPanel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createRecentActivities() {
        JPanel card = createCard("Activités Récentes", "Dernières actions effectuées dans le système", null);
        JPanel activitiesPanel = new JPanel();
        activitiesPanel.setLayout(new BoxLayout(activitiesPanel, BoxLayout.Y_AXIS));
        activitiesPanel.setOpaque(false);
        
        try {
            List<SortieVoiture> recentActivities = sortieDAO.getRecentActivities(5);
            for (SortieVoiture activity : recentActivities) {
                activitiesPanel.add(createActivityItem(activity));
                activitiesPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        } catch (SQLException e) {
            activitiesPanel.add(new JLabel("Aucune activité récente"));
        }
        
        card.add(activitiesPanel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createActivityItem(SortieVoiture activity) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(new Color(243, 244, 246));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        
        // Icon
        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(loadImageResource("resources/icons/activity.svg", 20, 20));
        
        // Text
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel messageLabel = new JLabel(activity.getClient() + " - " + activity.getPlaque());
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JLabel timeLabel = new JLabel(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(activity.getDateSortie()));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(MUTED_COLOR);
        
        textPanel.add(messageLabel);
        textPanel.add(timeLabel);
        
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAlertsPanel() {
    JPanel card = createCard("Alertes et Notifications", "Éléments nécessitant votre attention", null);
    card.setBackground(new Color(254, 252, 232));
    card.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(WARNING_COLOR, 1, true),
        new EmptyBorder(12, 12, 12, 12)  // Reduced padding
    ));
    
    JPanel alertsPanel = new JPanel();
    alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
    alertsPanel.setOpaque(false);
    
    try {
        // Get all types of alerts
        List<Alerte> vidangeAlerts = AlerteDAO.getAlertesVidange();
        List<Alerte> pneusAlerts = AlerteDAO.getAlertesPneus();
        List<Alerte> controleTechniqueAlerts = AlerteDAO.getAlertesControleTechnique();
        
        // Combine all alerts
        List<Alerte> allAlerts = new ArrayList<>();
        allAlerts.addAll(vidangeAlerts);
        allAlerts.addAll(pneusAlerts);
        allAlerts.addAll(controleTechniqueAlerts);
        
        // Sort by priority (urgent first)
        allAlerts.sort(Comparator.comparingInt(a -> getPriorityLevel(a.getStatut())));
        
        // Show top 5 alerts
        int maxAlerts = Math.min(5, allAlerts.size());
        for (int i = 0; i < maxAlerts; i++) {
            Alerte alert = allAlerts.get(i);
            alertsPanel.add(createAlertItem(alert));
            if (i < maxAlerts - 1) {
                alertsPanel.add(Box.createRigidArea(new Dimension(0, 6)));  // Reduced spacing
            }
        }
        
        if (allAlerts.isEmpty()) {
            JLabel noAlerts = new JLabel("Aucune alerte en cours");
            noAlerts.setFont(new Font("Segoe UI", Font.PLAIN, 12));  // Smaller font
            alertsPanel.add(noAlerts);
        }
        
    } catch (SQLException e) {
        JLabel error = new JLabel("Erreur de chargement");
        error.setFont(new Font("Segoe UI", Font.PLAIN, 12));  // Smaller font
        alertsPanel.add(error);
    }
    
    card.add(alertsPanel, BorderLayout.CENTER);
    
    // Add a button to view all alerts
    JButton viewAllButton = new JButton("Voir toutes les alertes");
    viewAllButton.addActionListener(e -> dashboardFrame.showAlertsPanel());
    viewAllButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    viewAllButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));  // Smaller font
    viewAllButton.setMargin(new Insets(4, 8, 4, 8));  // Smaller button padding
    
    JPanel buttonPanel = new JPanel();
    buttonPanel.setOpaque(false);
    buttonPanel.add(viewAllButton);
    
    card.add(buttonPanel, BorderLayout.SOUTH);
    
    return card;
}
    
    private JPanel createAlertItem(Alerte alert) {
    JPanel panel = new JPanel(new BorderLayout(12, 0));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(WARNING_COLOR, 1, true),
        new EmptyBorder(12, 12, 12, 12)
    ));
    
    // SVG icon
    JLabel iconLabel = new JLabel();
    Icon warningIcon = loadImageResource("resources/icons/danger.svg", 20, 20);
    if (warningIcon != null) {
        iconLabel.setIcon(warningIcon);
    } else {
        iconLabel.setText("⚠️");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    }
    
    // Create appropriate message based on alert type
    String message = "";
    if (alert.getType().equals("Vidange")) {
        message = alert.getVehiculeInfo() + " - Vidange nécessaire";
    } else if (alert.getType().equals("Pneus")) {
        message = alert.getVehiculeInfo() + " - Pneus à changer";
    } else if (alert.getType().equals("Contrôle Technique")) {
        message = alert.getVehiculeInfo() + " - Contrôle technique à renouveler";
    } else {
        message = alert.getVehiculeInfo() + " - " + alert.getType();
    }
    
    JLabel textLabel = new JLabel(message);
    textLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    
    // Add priority badge
    JLabel priorityLabel = createPriorityBadge(alert.getStatut());
    
    panel.add(iconLabel, BorderLayout.WEST);
    panel.add(textLabel, BorderLayout.CENTER);
    panel.add(priorityLabel, BorderLayout.EAST);
    
    return panel;
}
    private JLabel createPriorityBadge(String status) {
    String priorityText = status.equals("URGENT") ? "Urgent" : 
                        status.equals("ATTENTION") ? "Moyen" : "Faible";
    Color priorityColor = status.equals("URGENT") ? DANGER_COLOR :
                        status.equals("ATTENTION") ? WARNING_COLOR : SUCCESS_COLOR;
    
    JLabel badge = new JLabel(priorityText, JLabel.CENTER);
    badge.setOpaque(true);
    badge.setBackground(priorityColor);
    badge.setForeground(Color.WHITE);
    badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
    badge.setBorder(new EmptyBorder(2, 6, 2, 6));
    badge.setPreferredSize(new Dimension(50, 20));
    
    return badge;
}

private int getPriorityLevel(String statut) {
    return switch (statut) {
        case "URGENT" -> 1;
        case "ATTENTION" -> 2;
        case "SAFE" -> 3;
        default -> 4;
    };
}
    
    private JPanel createFooterStats() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 16, 0));
        panel.setBackground(new Color(243, 244, 246));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        
        panel.add(createStatItem(String.valueOf(activeContracts), "Contrats Actifs", PRIMARY_COLOR));
        panel.add(createStatItem(String.valueOf(rentedVehicles), "Véhicules Loués", SUCCESS_COLOR));
        panel.add(createStatItem(String.valueOf(reservedVehicles), "Réservations", WARNING_COLOR));
        panel.add(createStatItem("98%", "Taux Satisfaction", new Color(147, 51, 234)));
        
        return panel;
    }
    
    private JPanel createStatItem(String value, String label, Color color) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelLabel.setForeground(MUTED_COLOR);
        labelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(valueLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(labelLabel);
        
        return panel;
    }
    
    private JPanel createCard(String title, String subtitle, String badge) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(MUTED_COLOR);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 4)));
        titlePanel.add(subtitleLabel);
        
        header.add(titlePanel, BorderLayout.WEST);
        
        if (badge != null) {
            JLabel badgeLabel = new JLabel(badge);
            badgeLabel.setOpaque(true);
            badgeLabel.setBackground(PRIMARY_COLOR);
            badgeLabel.setForeground(Color.WHITE);
            badgeLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
            badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            header.add(badgeLabel, BorderLayout.EAST);
        }
        
        card.add(header, BorderLayout.NORTH);
        return card;
    }
    
    private Icon loadImageResource(String path, int width, int height) {
        try {
            FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
            return svgIcon;
        } catch (Exception e) {
            return null;
        }
    }
    
    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    // Helper class for quick actions
    private class QuickAction {
        String title;
        String description;
        String iconPath;
        Runnable action;
        
        QuickAction(String title, String description, String iconPath, Runnable action) {
            this.title = title;
            this.description = description;
            this.iconPath = iconPath;
            this.action = action;
        }
    }
    
    // Refresh method to update dashboard data
    public void refreshDashboard() {
        loadDashboardData();
        removeAll();
        initializeComponents();
        revalidate();
        repaint();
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
