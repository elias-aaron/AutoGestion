/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views;
import com.formdev.flatlaf.FlatLightLaf;
import dao.UserDAO;
import models.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.prefs.Preferences;
import java.util.concurrent.TimeUnit;
/**
 *
 * @author samsung
 */
public class ParametresPanel extends javax.swing.JPanel {
     private JFrame parentFrame;
    private DashboardFrame dashboardFrame;
    private Preferences prefs;
    private Timer updateTimer;
    private long startTime;
    private JLabel uptimeValueLabel;
    
    // Company information fields
    private JTextField txtCompanyName;
    private JTextField txtCompanyAddress;
    private JTextField txtCompanyPhone;
    private JTextField txtCompanyEmail;
    private JButton btnSaveCompanyInfo;

    public ParametresPanel(JFrame parentFrame, DashboardFrame dashboardFrame) {
        this.parentFrame = parentFrame;
        this.dashboardFrame = dashboardFrame;
        this.prefs = Preferences.userRoot().node(this.getClass().getName());
        this.startTime = System.currentTimeMillis();
        
        initCustomComponents();
        startAutoUpdateTimer();
        loadCompanyInfo();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIManager.getColor("Panel.background"));

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setOpaque(false);
        
        // Back button and title
        JPanel titlePanel = new JPanel(new BorderLayout(10, 0));
        titlePanel.setOpaque(false);
        
        JButton backButton = new JButton("← Retour");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setBorder(new EmptyBorder(5, 0, 5, 15));
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            if (dashboardFrame != null) {
                dashboardFrame.showDashboardPanel();
            }
        });
        
        JLabel titleLabel = new JLabel("Paramètres de l'Application");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        
        titlePanel.add(backButton, BorderLayout.WEST);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        
        headerPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Description
        JLabel descLabel = new JLabel("Configuration actuelle de AutoGestion");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(new Color(107, 114, 128));
        headerPanel.add(descLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);

        // Settings display panel
        JPanel settingsPanel = createSettingsDisplayPanel();
        JScrollPane scrollPane = new JScrollPane(settingsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createSettingsDisplayPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Company information section (NEW)
        panel.add(createSectionLabel("Informations de l'Entreprise (Pour Contrats)"));
        panel.add(createCompanyInfoForm());
        
        panel.add(Box.createVerticalStrut(20));

        // General settings section
        panel.add(createSectionLabel("Paramètres Généraux"));
        panel.add(createInfoRow("Langue:", "Français"));
        panel.add(createInfoRow("Devise:", "MAD - Dirham Marocain"));
        panel.add(createInfoRow("Format de date:", "DD/MM/YYYY"));
        panel.add(createInfoRow("Fuseau horaire:", "Afrique/Casablanca (GMT+1)"));

        panel.add(Box.createVerticalStrut(20));

        // Application info section
        panel.add(createSectionLabel("Informations de l'Application"));
        panel.add(createInfoRow("Version:", "AutoGestion 1.0.0"));
        panel.add(createInfoRow("Dernière mise à jour:", getLastUpdateDate()));
        panel.add(createInfoRow("Statut de la licence:", "Licence active"));
        panel.add(createInfoRow("Type de licence:", "Standard"));
        panel.add(createUptimeRow()); // Add uptime counter

        panel.add(Box.createVerticalStrut(20));

        // System info section
        panel.add(createSectionLabel("Informations Système"));
        panel.add(createInfoRow("Système d'exploitation:", System.getProperty("os.name")));
        panel.add(createInfoRow("Version Java:", System.getProperty("java.version")));
        panel.add(createInfoRow("Architecture:", System.getProperty("os.arch")));
        panel.add(createInfoRow("Mémoire totale:", formatMemory(Runtime.getRuntime().totalMemory())));
        panel.add(createInfoRow("Mémoire libre:", formatMemory(Runtime.getRuntime().freeMemory())));
        panel.add(createInfoRow("Heure système:", getCurrentSystemTime()));

        panel.add(Box.createVerticalStrut(20));

        // Database info section
        panel.add(createSectionLabel("Base de Données"));
        panel.add(createInfoRow("Type:", "MySQL"));
        panel.add(createInfoRow("Statut:", "Connecté"));
        panel.add(createInfoRow("Version:", "8.0+"));
        panel.add(createInfoRow("Dernière sauvegarde:", getLastBackupTime()));

        panel.add(Box.createVerticalStrut(20));

        // Features section
        panel.add(createSectionLabel("Fonctionnalités Activées"));
        panel.add(createFeatureRow("Gestion des véhicules", true));
        panel.add(createFeatureRow("Gestion des contrats", true));
        panel.add(createFeatureRow("Contrôle technique", true));
        panel.add(createFeatureRow("Alertes et notifications", true));
        panel.add(createFeatureRow("Rapports avancés", true));
        panel.add(createFeatureRow("Sauvegarde automatique", true));

        return panel;
    }

    // NEW: Create company information form
private JPanel createCompanyInfoForm() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);
    panel.setBorder(new EmptyBorder(10, 10, 10, 10));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    // Company name
    JPanel namePanel = new JPanel(new BorderLayout(10, 0));
    namePanel.setOpaque(false);
    namePanel.setBorder(new EmptyBorder(5, 0, 5, 0));
    
    JLabel nameLabel = new JLabel("Nom de l'entreprise *:");
    nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    nameLabel.setPreferredSize(new Dimension(180, 30));
    
    txtCompanyName = new JTextField();
    txtCompanyName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtCompanyName.setMaximumSize(new Dimension(300, 30));
    
    namePanel.add(nameLabel, BorderLayout.WEST);
    namePanel.add(txtCompanyName, BorderLayout.CENTER);

    // Company address
    JPanel addressPanel = new JPanel(new BorderLayout(10, 0));
    addressPanel.setOpaque(false);
    addressPanel.setBorder(new EmptyBorder(5, 0, 5, 0));
    
    JLabel addressLabel = new JLabel("Adresse:");
    addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    addressLabel.setPreferredSize(new Dimension(180, 30));
    
    txtCompanyAddress = new JTextField();
    txtCompanyAddress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtCompanyAddress.setMaximumSize(new Dimension(300, 30));
    
    addressPanel.add(addressLabel, BorderLayout.WEST);
    addressPanel.add(txtCompanyAddress, BorderLayout.CENTER);

    // Company phone
    JPanel phonePanel = new JPanel(new BorderLayout(10, 0));
    phonePanel.setOpaque(false);
    phonePanel.setBorder(new EmptyBorder(5, 0, 5, 0));
    
    JLabel phoneLabel = new JLabel("Téléphone:");
    phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    phoneLabel.setPreferredSize(new Dimension(180, 30));
    
    txtCompanyPhone = new JTextField();
    txtCompanyPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtCompanyPhone.setMaximumSize(new Dimension(300, 30));
    
    phonePanel.add(phoneLabel, BorderLayout.WEST);
    phonePanel.add(txtCompanyPhone, BorderLayout.CENTER);

    // Company email
    JPanel emailPanel = new JPanel(new BorderLayout(10, 0));
    emailPanel.setOpaque(false);
    emailPanel.setBorder(new EmptyBorder(5, 0, 5, 0));
    
    JLabel emailLabel = new JLabel("Email:");
    emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    emailLabel.setPreferredSize(new Dimension(180, 30));
    
    txtCompanyEmail = new JTextField();
    txtCompanyEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtCompanyEmail.setMaximumSize(new Dimension(300, 30));
    
    emailPanel.add(emailLabel, BorderLayout.WEST);
    emailPanel.add(txtCompanyEmail, BorderLayout.CENTER);

    // Save button
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttonPanel.setOpaque(false);
    buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
    
    btnSaveCompanyInfo = new JButton("Enregistrer les informations");
    btnSaveCompanyInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btnSaveCompanyInfo.setBackground(new Color(40, 167, 69));
    btnSaveCompanyInfo.setForeground(Color.WHITE);
    btnSaveCompanyInfo.setFocusPainted(false);
    btnSaveCompanyInfo.addActionListener(e -> saveCompanyInfo());
    
    buttonPanel.add(btnSaveCompanyInfo);

    // Add all panels to the main panel
    panel.add(namePanel);
    panel.add(addressPanel);
    panel.add(phonePanel);
    panel.add(emailPanel);
    panel.add(buttonPanel);

    return panel;
}

    // NEW: Load company information from database
private void loadCompanyInfo() {

    
    try {
        // Check if dashboard frame is available
        if (dashboardFrame == null) {

            setDefaultValues();
            return;
        }
        
        // Get current user from dashboard frame
        User currentUser = dashboardFrame.getCurrentUser();

        
        if (currentUser == null) {
          
            
            // Try to get user from session or database directly
            try {
                // Get the current user's email from session or try to find any user
                UserDAO userDAO = new UserDAO();
                
                // Try to get the first user from database as fallback
                User anyUser = userDAO.getAnyUserFromDatabase();
                if (anyUser != null) {
                    
                    loadUserCompanyInfo(anyUser.getId());
                } else {
                    
                    setDefaultValues();
                }
            } catch (Exception e) {
                
                setDefaultValues();
            }
            return;
        }
        
        // If we have a current user, load their company info
        loadUserCompanyInfo(currentUser.getId());
        
    } catch (Exception e) {
        
        e.printStackTrace();
        setDefaultValues();
    }
  
}

// Helper method to load company info for a specific user ID
private void loadUserCompanyInfo(int userId) {
    try {
        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserById(userId);
        
        if (user == null) {

            setDefaultValues();
            return;
        }
        

        
        // Set values directly to textfields
        setTextfieldValue(txtCompanyName, user.getCompanyName(), "Auto Gestion");
        setTextfieldValue(txtCompanyAddress, user.getCompanyAddress(), "Adresse AutoGestion");
        
        // For phone and email, prefer company values but fall back to user values
        String phoneValue = getPreferredValue(user.getCompanyPhone(), user.getPhone());
        String emailValue = getPreferredValue(user.getCompanyEmail(), user.getEmail());
        
        setTextfieldValue(txtCompanyPhone, phoneValue, "");
        setTextfieldValue(txtCompanyEmail, emailValue, "");
        
    } catch (Exception e) {

        setDefaultValues();
    }
}



// Helper method to set textfield value with fallback
private void setTextfieldValue(JTextField textField, String value, String defaultValue) {
    if (textField != null) {
        if (value != null && !value.trim().isEmpty()) {
            textField.setText(value.trim());
        } else {
            textField.setText(defaultValue);
        }

    }
}

// Helper method to get preferred value (first choice if available, otherwise second choice)
private String getPreferredValue(String firstChoice, String secondChoice) {
    if (firstChoice != null && !firstChoice.trim().isEmpty()) {
        return firstChoice.trim();
    } else if (secondChoice != null && !secondChoice.trim().isEmpty()) {
        return secondChoice.trim();
    }
    return "";
}

// Set default values
private void setDefaultValues() {

    if (txtCompanyName != null) txtCompanyName.setText("Auto Gestion");
    if (txtCompanyAddress != null) txtCompanyAddress.setText("Adresse AutoGestion");
    if (txtCompanyPhone != null) txtCompanyPhone.setText("");
    if (txtCompanyEmail != null) txtCompanyEmail.setText("");
}
    // NEW: Save company information to database
// NEW: Save company information to database

private void saveCompanyInfo() {
    String companyName = txtCompanyName.getText().trim();
    String companyAddress = txtCompanyAddress.getText().trim();
    String companyPhone = txtCompanyPhone.getText().trim();
    String companyEmail = txtCompanyEmail.getText().trim();
    
    // Validate required field
    if (companyName.isEmpty()) {
        JOptionPane.showMessageDialog(this, 
            "Le nom de l'entreprise est obligatoire", 
            "Erreur de validation", 
            JOptionPane.ERROR_MESSAGE);
        txtCompanyName.requestFocus();
        return;
    }
    
    try {
        UserDAO userDAO = new UserDAO();
        User currentUser = dashboardFrame.getCurrentUser();
        
        if (currentUser != null) {
            // Get current user info to check if values match personal info
            User user = userDAO.getUserById(currentUser.getId());
            
            String phoneToSave = companyPhone;
            String emailToSave = companyEmail;
            
            if (user != null) {

                
                // If phone matches user's personal phone, save as NULL to use default
                if (companyPhone.equals(user.getPhone())) {
                    phoneToSave = null;

                }
                
                // If email matches user's personal email, save as NULL to use default  
                if (companyEmail.equals(user.getEmail())) {
                    emailToSave = null;

                }
            }

            
            // Update user with company information
            userDAO.updateCompanyInfo(
                currentUser.getId(), 
                companyName, 
                companyAddress, 
                phoneToSave, 
                emailToSave
            );
            
            JOptionPane.showMessageDialog(this, 
                "Informations de l'entreprise enregistrées avec succès", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Reload to confirm changes
            loadCompanyInfo();
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erreur lors de l'enregistrement: " + e.getMessage(), 
            "Erreur", 
            JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
    private JPanel createUptimeRow() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(8, 0, 8, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel labelComp = new JLabel("Temps de fonctionnement:");
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelComp.setPreferredSize(new Dimension(180, 30));
        
        uptimeValueLabel = new JLabel(formatUptime(0));
        uptimeValueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        uptimeValueLabel.setForeground(new Color(75, 85, 99));
        
        panel.add(labelComp, BorderLayout.WEST);
        panel.add(uptimeValueLabel, BorderLayout.CENTER);
        
        return panel;
    }

    private String formatUptime(long milliseconds) {
        long days = TimeUnit.MILLISECONDS.toDays(milliseconds);
        long hours = TimeUnit.MILLISECONDS.toHours(milliseconds) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60;
        
        if (days > 0) {
            return String.format("%dj %02dh %02dm %02ds", days, hours, minutes, seconds);
        } else if (hours > 0) {
            return String.format("%02dh %02dm %02ds", hours, minutes, seconds);
        } else if (minutes > 0) {
            return String.format("%02dm %02ds", minutes, seconds);
        } else {
            return String.format("%02ds", seconds);
        }
    }

    private String getLastUpdateDate() {
        // Get the last update date from preferences or use current month
        String lastUpdate = prefs.get("lastUpdate", "");
        if (lastUpdate.isEmpty()) {
            // Set initial value to current month
            SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy");
            lastUpdate = monthFormat.format(new Date());
            prefs.put("lastUpdate", lastUpdate);
        }
        return lastUpdate;
    }

    private String getLastBackupTime() {
        // Get the last backup time from preferences or use current time
        String lastBackup = prefs.get("lastBackup", "");
        if (lastBackup.isEmpty()) {
            // Set initial value to current time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            lastBackup = dateFormat.format(new Date());
            prefs.put("lastBackup", lastBackup);
        }
        return lastBackup;
    }

    private String getCurrentSystemTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return dateFormat.format(new Date());
    }

    // Call this method whenever a backup is performed
    public static void logBackup() {
        Preferences prefs = Preferences.userRoot().node(ParametresPanel.class.getName());
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String currentTime = dateFormat.format(new Date());
        prefs.put("lastBackup", currentTime);
    }

    // Call this method whenever an update is performed
    public static void logUpdate() {
        Preferences prefs = Preferences.userRoot().node(ParametresPanel.class.getName());
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy");
        String currentMonth = monthFormat.format(new Date());
        prefs.put("lastUpdate", currentMonth);
    }

    private void startAutoUpdateTimer() {
        // Update the system time and uptime every second
        updateTimer = new Timer(1000, e -> {
            // Update uptime
            long currentTime = System.currentTimeMillis();
            long uptime = currentTime - startTime;
            if (uptimeValueLabel != null) {
                uptimeValueLabel.setText(formatUptime(uptime));
            }
            
            // Find and update the system time label
            Component[] components = getComponents();
            for (Component comp : components) {
                if (comp instanceof JScrollPane) {
                    updateSystemTimeInPanel((JScrollPane) comp);
                }
            }
        });
        updateTimer.start();
    }

    private void updateSystemTimeInPanel(JScrollPane scrollPane) {
        JViewport viewport = scrollPane.getViewport();
        Component view = viewport.getView();
        if (view instanceof JPanel) {
            updateSystemTimeInPanel((JPanel) view);
        }
    }

    private void updateSystemTimeInPanel(JPanel panel) {
        Component[] components = panel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel rowPanel = (JPanel) comp;
                Component[] rowComponents = rowPanel.getComponents();
                for (Component rowComp : rowComponents) {
                    if (rowComp instanceof JLabel) {
                        JLabel label = (JLabel) rowComp;
                        if ("Heure système:".equals(label.getText())) {
                            // Found the system time label, now find the value label
                            for (Component valueComp : rowComponents) {
                                if (valueComp instanceof JLabel && valueComp != label) {
                                    ((JLabel) valueComp).setText(getCurrentSystemTime());
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(0, 102, 204));
        label.setBorder(new EmptyBorder(15, 0, 10, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(8, 0, 8, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelComp.setPreferredSize(new Dimension(180, 30));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        valueComp.setForeground(new Color(75, 85, 99));
        
        panel.add(labelComp, BorderLayout.WEST);
        panel.add(valueComp, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createFeatureRow(String feature, boolean enabled) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 0, 6, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel featureLabel = new JLabel(feature);
        featureLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel statusLabel = new JLabel(enabled ? "✓ Activé" : "✗ Désactivé");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(enabled ? new Color(40, 167, 69) : new Color(220, 53, 69));
        
        panel.add(featureLabel, BorderLayout.WEST);
        panel.add(statusLabel, BorderLayout.EAST);
        
        return panel;
    }

    private String formatMemory(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp-1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        // Stop the timer when the panel is removed
        if (updateTimer != null) {
            updateTimer.stop();
        }
    }
    
    // Method to get current uptime (can be called from other classes)
    public String getCurrentUptime() {
        long uptime = System.currentTimeMillis() - startTime;
        return formatUptime(uptime);
    }

    // Method to get company information for contracts
    public String getCompanyName() {
        return txtCompanyName.getText().trim();
    }
    
    public String getCompanyAddress() {
        return txtCompanyAddress.getText().trim();
    }
    
    // Method to get company phone (returns user's phone if company phone is null)
public String getCompanyPhone() {
    String companyPhone = txtCompanyPhone.getText().trim();
    if (companyPhone.isEmpty()) {
        try {
            if (dashboardFrame != null) {
                User currentUser = dashboardFrame.getCurrentUser();
                if (currentUser != null) {
                    return currentUser.getPhone() != null ? currentUser.getPhone() : "06 61 37 27 78";
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting user phone: " + e.getMessage());
        }
        return " "; // Default
    }
    return companyPhone;
}

// Method to get company email (returns default if dashboardFrame is null)
public String getCompanyEmail() {
    String companyEmail = txtCompanyEmail.getText().trim();
    if (companyEmail.isEmpty()) {
        try {
            if (dashboardFrame != null) {
                User currentUser = dashboardFrame.getCurrentUser();
                if (currentUser != null) {
                    return currentUser.getEmail() != null ? currentUser.getEmail() : "contact@jmcars-location.com";
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting user email: " + e.getMessage());
        }
        return " "; // Default
    }
    return companyEmail;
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
