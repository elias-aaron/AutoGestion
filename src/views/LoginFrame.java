/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatTextFieldUI;
import dao.DBConnection;
import dao.UserDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.net.URL;
import java.sql.*;
import java.util.Random;
import java.util.regex.*;
import models.User;
import services.SessionManager;
import views.DashboardFrame.DashboardListener;

/**
 *
 * @author samsung
 */
public class LoginFrame extends javax.swing.JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JButton loginTab;
    private JButton registerTab;
    private static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
    private static final Pattern pattern = Pattern.compile(PASSWORD_PATTERN);
    /**
     * Creates new form LoginFrame
     */
    public LoginFrame() {
        setTitle("AutoGestion - Connexion");
        setSize(450, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        
        initUI();
        setTaskbarIcon();
        loginTab.setBackground(new Color(33, 99, 255));
        loginTab.setForeground(Color.WHITE);
        System.out.println("About to check existing session...");
    checkExistingSession();
    System.out.println("Finished checking session");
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
     private void initUI() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(new Color(245, 247, 250));

        // Main card panel
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBounds(50, 30, 350, 580);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        card.setLayout(null);

        // Logo - using SVG loading method
        ImageIcon logoIcon = loadImageResource("resources/AutoGestion.svg", 100, 100); // Match SidebarPanel path format
        JLabel logo = new JLabel();
        logo.setBounds(125, 10, 100, 100);
        if (logoIcon != null) {
            logo.setIcon(logoIcon);
        } else {
            logo.setText("AGP"); // Fallback
            logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
            logo.setForeground(new Color(33, 99, 255)); // Match primary color
            logo.setHorizontalAlignment(SwingConstants.CENTER);
        }
        card.add(logo);

        // App title
        JLabel appTitle = new JLabel("AutoGestion", SwingConstants.CENTER);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setBounds(0, 90, 350, 60);
        card.add(appTitle);

        // Subtitle
        JLabel subTitle = new JLabel("Système de gestion de location automobile", SwingConstants.CENTER);
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitle.setForeground(new Color(100, 100, 100));
        subTitle.setBounds(0, 120, 350, 40);
        card.add(subTitle);

        // Tab panel with rounded buttons
        JPanel tabPanel = new JPanel(null);
        tabPanel.setBounds(25, 160, 300, 40);
        tabPanel.setOpaque(false);
        tabPanel.setBorder(BorderFactory.createEmptyBorder());

        loginTab = new JButton("CONNEXION");
        loginTab.setBounds(0, 0, 150, 40);
        loginTab.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginTab.setFocusPainted(false);
        loginTab.setBackground(new Color(240, 240, 240));
        loginTab.putClientProperty("JButton.arc", 999); // Fully rounded
        loginTab.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        loginTab.addActionListener(this::switchPanels);

        registerTab = new JButton("INSCRIPTION");
        registerTab.setBounds(150, 0, 150, 40);
        registerTab.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registerTab.setFocusPainted(false);
        registerTab.setBackground(new Color(240, 240, 240));
        registerTab.putClientProperty("JButton.arc", 999); // Fully rounded
        registerTab.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        registerTab.addActionListener(this::switchPanels);

        tabPanel.add(loginTab);
        tabPanel.add(registerTab);
        card.add(tabPanel);

        // Card Panel for switching views
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBounds(25, 180, 300, 350);
        cardPanel.setOpaque(false);

        // Login Panel
        JPanel loginPanel = createLoginPanel();
        cardPanel.add(loginPanel, "login");

        // Register Panel
        JPanel registerPanel = createRegisterPanel();
        cardPanel.add(registerPanel, "register");

        // Password Reset Panel
        JPanel resetPanel = createPasswordResetPanel();
        cardPanel.add(resetPanel, "reset");

        card.add(cardPanel);
        container.setLayout(null);
        container.add(card);
        add(container);
    }

    
    private JPanel createLoginPanel() {
    JPanel panel = new JPanel(null);
    panel.setOpaque(false);

    JTextField emailField = new JTextField();
    emailField.setBounds(0, 30, 300, 45);
    emailField.putClientProperty("JTextField.placeholderText", "votre.email@entreprise.com");
    emailField.putClientProperty("JTextField.showClearButton", false);
    emailField.putClientProperty("JComponent.arc", 8);
    emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    
    // Pre-fill email if remembered
    if (SessionManager.shouldRememberMe()) {
        emailField.setText(SessionManager.getSavedEmail());
    }
    
    panel.add(emailField);

    JPasswordField passwordField = createPasswordFieldWithToggle("Mot de passe");
    passwordField.setBounds(0, 90, 300, 45); 
    panel.add(passwordField);

    // Add Remember Me checkbox
    JCheckBox rememberMeCheckbox = new JCheckBox("Se souvenir de moi");
    rememberMeCheckbox.setBounds(0, 140, 150, 20);
    rememberMeCheckbox.setOpaque(false);
    rememberMeCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    rememberMeCheckbox.setSelected(SessionManager.shouldRememberMe());
    panel.add(rememberMeCheckbox);

    JButton forgot = new JButton("Mot de passe oublié ?");
    forgot.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    forgot.setForeground(new Color(33, 99, 255));
    forgot.setContentAreaFilled(false);
    forgot.setBorderPainted(false);
    forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    forgot.setBounds(150, 140, 150, 20);
    forgot.addActionListener(e -> {
        loginTab.setBackground(new Color(240, 240, 240));
        loginTab.setForeground(Color.BLACK);
        registerTab.setBackground(new Color(240, 240, 240));
        registerTab.setForeground(Color.BLACK);
        cardLayout.show(cardPanel, "reset");
    });
    panel.add(forgot);

    JButton loginButton = new JButton("SE CONNECTER");
    loginButton.setBounds(0, 165, 300, 45);
    loginButton.setBackground(new Color(33, 99, 255));
    loginButton.setForeground(Color.WHITE);
    loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    loginButton.setFocusPainted(false);
    loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    loginButton.putClientProperty("JButton.arc", 8);
    
    // SIMPLIFIED login action listener
    loginButton.addActionListener(e -> {
    String email = emailField.getText();
    String password = new String(passwordField.getPassword());
    boolean rememberMe = rememberMeCheckbox.isSelected();
    
    if (email.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    try {
        UserDAO userDAO = new UserDAO();
        User user = userDAO.authenticate(email, password);
        
        if (user != null) {
            // Save session if "Remember Me" is checked
            if (rememberMe) {
                String sessionToken = SessionManager.generateSessionToken();
                Timestamp expiration = SessionManager.getSessionExpiration();
                userDAO.saveUserSession(user.getId(), sessionToken, expiration);
                SessionManager.saveSession(sessionToken, email, true);  // Save with rememberMe = true
            } else {
                // Clear any existing session if "Remember Me" is not checked
                SessionManager.clearSession();
            }
                
                // SIMPLIFIED dashboard creation
                DashboardFrame dashboard = new DashboardFrame(new DashboardListener() {
                    public void onMenuItemSelected(String menuItem) {
                        System.out.println("Selected: " + menuItem);
                    }
                    public void onLogoutRequested() {
                        // Clear session on logout
                        try {
                            userDAO.deleteUserSession(user.getId());
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                        SessionManager.clearSession();
                        dispose();
                        new LoginFrame().setVisible(true);
                    }
                    @Override
                    public void onExitRequested() {
                        System.exit(0);
                    }
                });
                dashboard.setCurrentUser(user);
                dashboard.setVisible(true);
                dispose();
                
            } else {
                JOptionPane.showMessageDialog(this, "Email ou mot de passe incorrect", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur de connexion à la base de données", "Erreur", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    });
    panel.add(loginButton);

    JLabel termsLabel = new JLabel("<html><div style='text-align: center; width: 230px;'>En utilisant ce service, vous acceptez nos Conditions d'utilisation et notre Politique de confidentialité</div></html>");
    termsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    termsLabel.setForeground(new Color(150, 150, 150));
    termsLabel.setBounds(0, 220, 300, 40);
    panel.add(termsLabel);

    return panel;
}

    private JPanel createRegisterPanel() {
    JPanel panel = new JPanel(null);
    panel.setOpaque(false);

    JTextField nameField = new JTextField();
    nameField.setBounds(0, 30, 300, 45);
    nameField.putClientProperty("JTextField.placeholderText", "Votre nom complet");
    nameField.putClientProperty("JTextField.showClearButton", true);
    nameField.putClientProperty("JComponent.arc", 8);
    nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panel.add(nameField);

    JTextField emailField = new JTextField();
    emailField.setBounds(0, 90, 300, 45);
    emailField.putClientProperty("JTextField.placeholderText", "votre.email@entreprise.com");
    emailField.putClientProperty("JTextField.showClearButton", false);
    emailField.putClientProperty("JComponent.arc", 8);
    emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panel.add(emailField);

    JPasswordField passwordField = createPasswordFieldWithToggle("Créez un mot de passe");
    passwordField.setBounds(0, 150, 300, 45); 
    panel.add(passwordField);

    JPasswordField confirmPasswordField = createPasswordFieldWithToggle("Confirmez le mot de passe");
    confirmPasswordField.setBounds(0, 210, 300, 45); 
    panel.add(confirmPasswordField);

    JButton registerButton = new JButton("S'INSCRIRE");
    registerButton.setBounds(0, 270, 300, 45);
    registerButton.setBackground(new Color(33, 99, 255));
    registerButton.setForeground(Color.WHITE);
    registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    registerButton.setFocusPainted(false);
    registerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    registerButton.putClientProperty("JButton.arc", 8);
    registerButton.addActionListener(e -> {
    String name = nameField.getText();
    String email = emailField.getText();
    String password = new String(passwordField.getPassword());
    String confirmPassword = new String(confirmPasswordField.getPassword());
    
    
    if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    if (!password.equals(confirmPassword)) {
        JOptionPane.showMessageDialog(this, "Les mots de passe ne correspondent pas", "Erreur", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    if (!isValidPassword(password)) {
        JOptionPane.showMessageDialog(this, 
            "<html>Le mot de passe doit contenir:<br>- 8 caractères minimum<br>- 1 majuscule<br>- 1 minuscule<br>- 1 chiffre<br>- 1 caractère spécial</html>", 
            "Mot de passe faible", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    try {
        UserDAO userDAO = new UserDAO();
        
        boolean emailExists = userDAO.emailExists(email);

        
        if (emailExists) {
            JOptionPane.showMessageDialog(this, "Cet email est déjà utilisé", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create user - DON'T use setPassword() as it would hash
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(password); // Store plain password temporarily
        
        boolean registrationSuccess = userDAO.register(newUser);

        
        if (registrationSuccess) {
            // Verify the user can be authenticated immediately
            User verifiedUser = userDAO.authenticate(email, password);

            
            if (verifiedUser != null) {
                JOptionPane.showMessageDialog(this, "Inscription réussie!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(cardPanel, "login");
                loginTab.setBackground(new Color(33, 99, 255));
                loginTab.setForeground(Color.WHITE);
                registerTab.setBackground(new Color(240, 240, 240));
                registerTab.setForeground(Color.BLACK);
                nameField.setText("");
                emailField.setText("");
                passwordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de l'authentification après inscription", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'inscription", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Erreur de base de données: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}); 
    
    panel.add(registerButton);

    JLabel termsLabel = new JLabel("<html><div style='text-align: center; width: 230px;'>En utilisant ce service, vous acceptez nos Conditions d'utilisation et notre Politique de confidentialité</div></html>");
    termsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    termsLabel.setForeground(new Color(150, 150, 150));
    termsLabel.setBounds(0, 320, 300, 40);
    panel.add(termsLabel);

    return panel;
}
    private JPasswordField createPasswordFieldWithToggle(String placeholder) {
        // Create the password field with all FlatLaf properties
        JPasswordField passwordField = new JPasswordField() {
            private JButton toggleButton;
            
            @Override
            public void setBounds(int x, int y, int width, int height) {
                super.setBounds(x, y, width - 40, height);
                if (toggleButton != null) {
                    toggleButton.setBounds(x + width - 40, y, 40, height);
                }
            }
            
            @Override
            public void addNotify() {
                super.addNotify();
                Container parent = getParent();
                if (parent != null && toggleButton == null) {
                    toggleButton = new JButton();
                    toggleButton.setSize(40, getHeight());
                    toggleButton.setLocation(getX() + getWidth(), getY());
                    toggleButton.setMargin(new Insets(0, 0, 0, 0));
                    toggleButton.setContentAreaFilled(false);
                    toggleButton.setBorderPainted(false);
                    toggleButton.setFocusPainted(false);
                    
                    // Load eye icons with final variables
                    ImageIcon visibleIconTemp = loadImageResource("resources/eye-open.svg", 30, 30);
                    final ImageIcon visibleIcon = (visibleIconTemp != null) ? visibleIconTemp : loadImageResource("resources/eye-open.png", 20, 20);
                    ImageIcon hiddenIconTemp = loadImageResource("resources/eye-closed.svg", 30, 30);
                    final ImageIcon hiddenIcon = (hiddenIconTemp != null) ? hiddenIconTemp : loadImageResource("resources/eye-closed.png", 20, 20);
                    
                    toggleButton.setIcon(hiddenIcon != null ? hiddenIcon : new ImageIcon());
                    
                    toggleButton.addActionListener(e -> {
                        if (getEchoChar() == 0) {
                            setEchoChar('•');
                            toggleButton.setIcon(hiddenIcon != null ? hiddenIcon : new ImageIcon());
                        } else {
                            setEchoChar((char)0);
                            toggleButton.setIcon(visibleIcon != null ? visibleIcon : new ImageIcon());
                        }
                    });
                    
                    parent.add(toggleButton);
                }
            }
        };
        
        passwordField.putClientProperty("JComponent.arc", 8);
        passwordField.putClientProperty("JTextField.placeholderText", placeholder);
        passwordField.putClientProperty("FlatLaf.style", "borderWidth: 1; focusWidth: 1; arc: 8");
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        return passwordField;
    }

    private ImageIcon loadImageResource(String path, int width, int height) {
        try {
            System.out.println("Attempting to load resource: " + path);
            java.net.URL imgURL = getClass().getClassLoader().getResource(path);
            System.out.println("Resource URL: " + imgURL);
            if (imgURL != null) {
                if (path.toLowerCase().endsWith(".svg")) {
                    FlatSVGIcon svgIcon = new FlatSVGIcon(path, width, height);
                    System.out.println("SVGIcon created: " + (svgIcon != null));
                    return new ImageIcon(svgIcon.getImage());
                } else {
                    ImageIcon icon = new ImageIcon(imgURL);
                    if (icon.getIconWidth() != width || icon.getIconHeight() != height) {
                        Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaledImage);
                    }
                    return icon;
                }
            }
            System.err.println("[WARNING] Resource not found: " + path);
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
            System.err.println("[WARNING] PNG fallback not found for: " + path);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to load resource: " + path);
            e.printStackTrace();
        }
        return null;
    }



    private boolean isValidPassword(String password) {
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }

    private JPanel createPasswordResetPanel() {
    JPanel panel = new JPanel(null);
    panel.setOpaque(false);
    panel.setPreferredSize(new Dimension(300, 350));

    // Stockage temporaire des données de réinitialisation
    final String[] emailActuel = {null};
    final String[] codeActuel = {null};
    final long[] expirationCode = {0};

    // Conteneur principal des étapes
    JPanel panelEtapes = new JPanel(new CardLayout());
    panelEtapes.setBounds(0, 0, 300, 300); // Keep original height
    panelEtapes.setOpaque(false);
    panel.add(panelEtapes);

    /* Étape 1 : Vérification par email */
    JPanel panelEmail = new JPanel(null);
    panelEmail.setOpaque(false);
    
    JLabel titre = new JLabel("Réinitialisation du mot de passe", SwingConstants.CENTER);
    titre.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titre.setBounds(0, 15, 300, 30); // Keep y=15
    panelEmail.add(titre);

    JLabel instructions = new JLabel("<html><center>Entrez votre email pour recevoir un code de vérification</center></html>");
    instructions.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    instructions.setForeground(new Color(100, 100, 100));
    instructions.setBounds(0, 50, 300, 40); // Adjusted to 50 (15 + 35)
    panelEmail.add(instructions);

    JTextField champEmail = new JTextField();
    champEmail.setBounds(0, 95, 300, 45); // Adjusted to 95 (50 + 45)
    champEmail.putClientProperty("JComponent.arc", 8);
    champEmail.putClientProperty("JTextField.placeholderText", "votre.email@entreprise.com");
    champEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panelEmail.add(champEmail);

    JButton boutonEnvoyer = new JButton("ENVOYER LE CODE");
    boutonEnvoyer.setBounds(0, 145, 300, 45); // Adjusted to 145 (95 + 50)
    boutonEnvoyer.putClientProperty("JButton.arc", 8);
    boutonEnvoyer.setBackground(new Color(33, 99, 255));
    boutonEnvoyer.setForeground(Color.WHITE);
    boutonEnvoyer.addActionListener(e -> {
        String email = champEmail.getText().trim();
        
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, 
                "Format d'email invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT id FROM users WHERE email = ?");
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Email non enregistré", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            emailActuel[0] = email;
            codeActuel[0] = String.format("%06d", new Random().nextInt(999999));
            expirationCode[0] = System.currentTimeMillis() + (15 * 60 * 1000);
            
            JOptionPane.showMessageDialog(this,
                "MODE DÉMO :\nVotre code de vérification : " + codeActuel[0] + 
                "\n\n(En production, ce code serait envoyé à votre email)",
                "Code de Vérification", JOptionPane.INFORMATION_MESSAGE);
                
            ((CardLayout)panelEtapes.getLayout()).show(panelEtapes, "verification");
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur de base de données", "Erreur", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    });
    panelEmail.add(boutonEnvoyer);

    /* Étape 2 : Vérification du code et nouveau mot de passe */
    JPanel panelVerification = new JPanel(null);
    panelVerification.setOpaque(false);
    
    JLabel titreVerif = new JLabel("Entrez le code de vérification", SwingConstants.CENTER);
    titreVerif.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titreVerif.setBounds(0, 15, 300, 30); // Keep y=15
    panelVerification.add(titreVerif);

    JTextField champCode = new JTextField();
    champCode.setBounds(0, 50, 300, 45); // Adjusted to 50 (15 + 35)
    champCode.putClientProperty("JComponent.arc", 8);
    champCode.putClientProperty("JTextField.placeholderText", "Code à 6 chiffres");
    champCode.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panelVerification.add(champCode);

    JPasswordField champNouveauMdp = createPasswordFieldWithToggle("Nouveau mot de passe");
    champNouveauMdp.setBounds(0, 100, 300, 45); // Adjusted to 100 (50 + 50)
    panelVerification.add(champNouveauMdp);

    JPasswordField champConfirmerMdp = createPasswordFieldWithToggle("Confirmer le mot de passe");
    champConfirmerMdp.setBounds(0, 150, 300, 45); // Adjusted to 150 (100 + 50)
    panelVerification.add(champConfirmerMdp);

    JButton boutonReinit = new JButton("RÉINITIALISER");
    boutonReinit.setBounds(0, 200, 300, 45); // Adjusted to 200 (150 + 50)
    boutonReinit.putClientProperty("JButton.arc", 8);
    boutonReinit.setBackground(new Color(33, 99, 255));
    boutonReinit.setForeground(Color.WHITE);
    boutonReinit.addActionListener(e -> {
        if (!champCode.getText().equals(codeActuel[0])) {
            JOptionPane.showMessageDialog(this, 
                "Code de vérification incorrect", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (System.currentTimeMillis() > expirationCode[0]) {
            JOptionPane.showMessageDialog(this, 
                "Le code a expiré", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String nouveauMdp = new String(champNouveauMdp.getPassword());
        String confirmerMdp = new String(champConfirmerMdp.getPassword());
        
        if (!nouveauMdp.equals(confirmerMdp)) {
            JOptionPane.showMessageDialog(this, 
                "Les mots de passe ne correspondent pas", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!isValidPassword(nouveauMdp)) {
            JOptionPane.showMessageDialog(this, 
                "<html>Le mot de passe doit contenir :<br>- 8 caractères minimum<br>- 1 majuscule<br>- 1 minuscule<br>- 1 chiffre<br>- 1 caractère spécial</html>", 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE email = ?");
            stmt.setString(1, nouveauMdp);
            stmt.setString(2, emailActuel[0]);
            
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Mot de passe réinitialisé avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(cardPanel, "login");
                
                // Reset tab colors
                loginTab.setBackground(new Color(33, 99, 255));
                loginTab.setForeground(Color.WHITE);
                registerTab.setBackground(new Color(240, 240, 240));
                registerTab.setForeground(Color.BLACK);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur de base de données", "Erreur", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    });
    panelVerification.add(boutonReinit);

    // Ajouter les étapes
    panelEtapes.add(panelEmail, "email");
    panelEtapes.add(panelVerification, "verification");

    // Bouton Retour - positioned at bottom
    JButton boutonRetour = new JButton("← Retour à la connexion");
    boutonRetour.setBounds(50, 310, 200, 30); // Keep original position
    boutonRetour.setContentAreaFilled(false);
    boutonRetour.setBorderPainted(false);
    boutonRetour.setForeground(new Color(33, 99, 255));
    boutonRetour.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    boutonRetour.setHorizontalAlignment(SwingConstants.CENTER);
    boutonRetour.addActionListener(e -> {
        cardLayout.show(cardPanel, "login");
        // Reset tab colors
        loginTab.setBackground(new Color(33, 99, 255));
        loginTab.setForeground(Color.WHITE);
        registerTab.setBackground(new Color(240, 240, 240));
        registerTab.setForeground(Color.BLACK);
    });
    panel.add(boutonRetour);

    return panel;
}

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    }

    

    private void switchPanels(ActionEvent e) {
        // Reset both buttons
        loginTab.setBackground(new Color(240, 240, 240));
        loginTab.setForeground(Color.BLACK);
        registerTab.setBackground(new Color(240, 240, 240));
        registerTab.setForeground(Color.BLACK);
        
        // Highlight active button
        if (e.getSource() == loginTab) {
            cardLayout.show(cardPanel, "login");
            loginTab.setBackground(new Color(33, 99, 255));
            loginTab.setForeground(Color.WHITE);
        } else {
            cardLayout.show(cardPanel, "register");
            registerTab.setBackground(new Color(33, 99, 255));
            registerTab.setForeground(Color.WHITE);
        }
    }
    private void checkExistingSession() {
        System.out.println("Checking existing session...");
    System.out.println("Session token: " + SessionManager.getSavedSessionToken());
    System.out.println("Remember me: " + SessionManager.shouldRememberMe());
    System.out.println("Should auto-login: " + SessionManager.shouldAutoLogin());
    if (SessionManager.shouldAutoLogin()) {  // Changed from hasValidSession() to shouldAutoLogin()
        
       
        String sessionToken = SessionManager.getSavedSessionToken();
         System.out.println("Attempting auto-login with token: " + sessionToken);
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                try {
                    UserDAO userDAO = new UserDAO();
                    userDAO.cleanupExpiredSessions(); // Clean up old sessions
                    return userDAO.getUserBySessionToken(sessionToken);
                } catch (SQLException e) {
                    return null;
                }
            }
            
            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        // Auto-login successful
                        DashboardFrame dashboard = new DashboardFrame(new DashboardListener() {
                            public void onMenuItemSelected(String menuItem) {
                                System.out.println("Selected: " + menuItem);
                            }
                            public void onLogoutRequested() {
                                try {
                                    new UserDAO().deleteUserSession(user.getId());
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                                SessionManager.clearSession();
                                dispose();
                                new LoginFrame().setVisible(true);
                            }
                            @Override
                            public void onExitRequested() {
                                System.exit(0);
                            }
                        });
                        
                        dashboard.setCurrentUser(user);
                        dashboard.setVisible(true);
                        dispose();
                    } else {
                        // Session is invalid, clear it
                        SessionManager.clearSession();
                    }
                } catch (Exception e) {
                    SessionManager.clearSession();
                }
            }
        };
        
        worker.execute();
    }}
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
         try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("TextFieldUI", FlatTextFieldUI.class.getName());
            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("TextField.placeholderForeground", new Color(150, 150, 150));
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.focusedBackground", new Color(245, 248, 255));
            UIManager.put("TextField.hoverBackground", new Color(250, 250, 250));
            UIManager.put("TextField.borderColor", new Color(200, 200, 200));
            UIManager.put("TextField.focusedBorderColor", new Color(33, 99, 255));
            UIManager.put("TextField.selectionBackground", new Color(33, 99, 255));
            UIManager.put("TextField.selectionForeground", Color.WHITE);
            UIManager.put("TextField.margin", new Insets(10, 12, 10, 12));
            UIManager.put("Button.hoverBackground", new Color(25, 89, 235));
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf");
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
