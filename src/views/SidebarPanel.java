/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.geom.RoundRectangle2D;
/**
 *
 * @author samsung
 */
public class SidebarPanel extends javax.swing.JPanel {
    private static class MenuItem {
        String id;
        String title;
        String iconPath;

        MenuItem(String id, String title, String iconPath) {
            this.id = id;
            this.title = title;
            this.iconPath = iconPath;
        }
    }

    public interface SidebarListener {
        void onMenuItemClicked(String menuItem);
        void onExitRequested(); // Add this method to handle exit requestsx
    }

    private final SidebarListener sidebarListener;
    private String activeMenuItem = "dashboard";
    private final Map<String, JButton> menuButtons = new HashMap<>();

    // Menu items
    private final List<MenuItem> mainMenuItems = new ArrayList<>();
    private final List<MenuItem> independentMenuItems = new ArrayList<>();

    // Colors - Updated for better FlatLaf integration
    private final Color sidebarColor = UIManager.getColor("Panel.background");
    private final Color accentColor = new Color(59, 130, 246); // Blue-500
    private final Color destructiveColor = new Color(239, 68, 68); // Red-500
    private final Color borderColor = new Color(229, 231, 235); // Gray-200
    private final Color foregroundColor = UIManager.getColor("Label.foreground");
    private final Color mutedColor = new Color(107, 114, 128); // Gray-500
    private final Color activeBgColor = new Color(59, 130, 246, 15); // Light blue background for active items
    private final Color hoverColor = new Color(0, 0, 0, 5); // Subtle hover effect

    public SidebarPanel(SidebarListener sidebarListener) {
        this.sidebarListener = sidebarListener;
        initializeMenuItems();
        initializeComponents();
        setupLayout();
    }

    private void initializeMenuItems() {
    mainMenuItems.add(new MenuItem("dashboard", "Tableau de bord", "resources/icons/home.svg"));
    mainMenuItems.add(new MenuItem("vehicles", "Gérer les voitures", "resources/icons/car.svg"));
    mainMenuItems.add(new MenuItem("vehicle-checkout", "Sortie des voitures", "resources/icons/car-out-of-order.svg"));
    mainMenuItems.add(new MenuItem("alertsPanel", "Alertes", "resources/icons/brake.svg")); // Changed from "alerts" to "alertsPanel"
    mainMenuItems.add(new MenuItem("controleTechnique", "Contrôles techniques", "resources/icons/diagnostic.svg"));
    independentMenuItems.add(new MenuItem("contracts", "Contrats", "resources/icons/contract.svg"));
}

    

    private void initializeComponents() {
        setBackground(sidebarColor);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(280, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, borderColor));

        // Create header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Create content
        JPanel content = createContent();
        add(content, BorderLayout.CENTER);

        // Create footer
        JPanel footer = createFooter();
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(sidebarColor);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            new EmptyBorder(24, 24, 24, 24)
        ));

        JPanel logoContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoContainer.setBackground(sidebarColor);
        
        // Logo with rounded background
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(activeBgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                super.paintComponent(g2);
            }
        };
        logoPanel.setPreferredSize(new Dimension(60, 60));
        logoPanel.setLayout(new BorderLayout());
        logoPanel.setOpaque(false);
        
        JLabel logoLabel = createImageLabel("resources/AutoGestion.svg", 65, 65);
        if (logoLabel.getIcon() == null) {
            logoLabel.setText("AGP");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            logoLabel.setForeground(accentColor);
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
        logoPanel.add(logoLabel, BorderLayout.CENTER);

        logoContainer.add(logoPanel);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(sidebarColor);
        titlePanel.setBorder(new EmptyBorder(0, 16, 0, 0));

        JLabel titleLabel = new JLabel("AutoGestion");
        titleLabel.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 18));
        titleLabel.setForeground(foregroundColor);

        JLabel subtitleLabel = new JLabel("Système de location");
        subtitleLabel.setFont(UIManager.getFont("Label.font").deriveFont(12f));
        subtitleLabel.setForeground(mutedColor);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 4)));
        titlePanel.add(subtitleLabel);

        JPanel headerContent = new JPanel(new BorderLayout());
        headerContent.setBackground(sidebarColor);
        headerContent.add(logoContainer, BorderLayout.WEST);
        headerContent.add(titlePanel, BorderLayout.CENTER);

        header.add(headerContent, BorderLayout.CENTER);

        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(sidebarColor);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        content.add(createSectionLabel("NAVIGATION PRINCIPALE"));
        content.add(Box.createVerticalStrut(12));

        for (MenuItem item : mainMenuItems) {
            JButton menuButton = createMenuButton(item);
            menuButtons.put(item.id, menuButton);
            content.add(menuButton);
            content.add(Box.createVerticalStrut(4));
        }

        content.add(Box.createVerticalStrut(24));

        JSeparator separator = new JSeparator();
        separator.setForeground(borderColor);
        separator.setBackground(borderColor);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        content.add(separator);

        content.add(Box.createVerticalStrut(24));

        content.add(createSectionLabel("FONCTIONS INDÉPENDANTES"));
        content.add(Box.createVerticalStrut(12));

        for (MenuItem item : independentMenuItems) {
            JButton menuButton = createMenuButton(item);
            menuButtons.put(item.id, menuButton);
            content.add(menuButton);
            content.add(Box.createVerticalStrut(4));
        }

        content.add(Box.createVerticalGlue());

        return content;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 11));
        label.setForeground(new Color(mutedColor.getRed(), mutedColor.getGreen(), mutedColor.getBlue(), 200));
        label.setBorder(new EmptyBorder(0, 12, 0, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createMenuButton(MenuItem item) {
        JButton button = new JButton();
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        button.setLayout(new BorderLayout(12, 0));
        button.setBorder(new EmptyBorder(12, 16, 12, 16));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);

        // Create icon label with proper styling
        JLabel iconLabel = createImageLabel(item.iconPath, 20, 20);
        if (iconLabel.getIcon() == null) {
            iconLabel.setText("•");
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            iconLabel.setForeground(mutedColor);
        }
        iconLabel.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Create text label
        JLabel textLabel = new JLabel(item.title);
        textLabel.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 14));
        textLabel.setBorder(new EmptyBorder(0, 12, 0, 0));

        // Add components to button
        button.add(iconLabel, BorderLayout.WEST);
        button.add(textLabel, BorderLayout.CENTER);

        // Set initial style
        updateButtonStyle(button, item.id.equals(activeMenuItem));

        // Add action listener
        button.addActionListener(e -> {
            setActiveMenuItem(item.id);
            if (sidebarListener != null) {
                sidebarListener.onMenuItemClicked(item.id);
            }
        });

        // Add hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!item.id.equals(activeMenuItem)) {
                    button.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                updateButtonStyle(button, item.id.equals(activeMenuItem));
            }
        });

        return button;
    }

    private void updateButtonStyle(JButton button, boolean isActive) {
        if (isActive) {
            button.setBackground(activeBgColor);
            button.putClientProperty(FlatClientProperties.STYLE, "" +
                "border: 4,4,4,4,shade(@accentColor,10%),,12;" +
                "background: tint(@accentColor,92%);" +
                "foreground: @accentColor;");
            
            // Update icon and text colors
            Component[] components = button.getComponents();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getIcon() == null && label.getText().equals("•")) {
                        label.setForeground(accentColor);
                    } else {
                        label.setForeground(accentColor);
                    }
                }
            }
        } else {
            button.setBackground(sidebarColor);
            button.putClientProperty(FlatClientProperties.STYLE, "");
            
            // Reset icon and text colors
            Component[] components = button.getComponents();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getIcon() == null && label.getText().equals("•")) {
                        label.setForeground(mutedColor);
                    } else {
                        label.setForeground(foregroundColor);
                    }
                }
            }
        }
        button.setOpaque(true);
        button.repaint();
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(sidebarColor);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
            new EmptyBorder(16, 16, 24, 16)
        ));

        JButton exitButton = new JButton();
        exitButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        exitButton.setLayout(new BorderLayout(12, 0));
        exitButton.setBorder(new EmptyBorder(12, 16, 12, 16));
        exitButton.setFocusPainted(false);
        exitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        exitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel exitIcon = createImageLabel("resources/icons/trace.svg", 20, 20);
        if (exitIcon.getIcon() == null) {
            exitIcon.setText("•");
            exitIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
            exitIcon.setForeground(destructiveColor);
        }

        JLabel exitText = new JLabel("Quitter l'application");
        exitText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        exitText.setBorder(new EmptyBorder(0, 12, 0, 0));
        exitText.setForeground(destructiveColor);

        exitButton.add(exitIcon, BorderLayout.WEST);
        exitButton.add(exitText, BorderLayout.CENTER);

        // Modified action listener to use the DashboardFrame's exit panel
        exitButton.addActionListener(e -> {
            if (sidebarListener != null) {
                sidebarListener.onExitRequested(); // Notify DashboardFrame to show exit panel
            }
        });

        exitButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                exitButton.setBackground(new Color(destructiveColor.getRed(), destructiveColor.getGreen(), destructiveColor.getBlue(), 10));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                exitButton.setBackground(sidebarColor);
            }
        });

        footer.add(exitButton, BorderLayout.CENTER);

        return footer;
    }

    private void setupLayout() {
        // Layout is already set up in initializeComponents
    }

    public void setActiveMenuItem(String menuItem) {
        this.activeMenuItem = menuItem;

        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            updateButtonStyle(entry.getValue(), entry.getKey().equals(activeMenuItem));
        }
    }

    private JLabel createImageLabel(String imagePath, int width, int height) {
        JLabel label = new JLabel();
        Icon icon = loadImageResource(imagePath, width, height);
        if (icon != null) {
            label.setIcon(icon);
        }
        return label;
    }

    private Icon loadImageResource(String path, int width, int height) {
        try {
            FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
            return svgIcon;
        } catch (Exception e) {
            System.err.println("[WARNING] Failed to load SVG: " + path);
            return null;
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
