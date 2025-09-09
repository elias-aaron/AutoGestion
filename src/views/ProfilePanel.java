/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

package views;
import dao.UserDAO;
import models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.event.ActionListener;
import java.nio.file.Files;
import services.SessionManager;
/**
 *
 * @author samsung
 */
public class ProfilePanel extends javax.swing.JPanel {
    private User currentUser;
    private boolean isEditing = false;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(59, 130, 246);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private final Color BORDER_COLOR = new Color(229, 231, 235);
    private final Color TEXT_COLOR = new Color(31, 41, 55);
    private final Color EDIT_BG_COLOR = new Color(240, 248, 255);
    
    // Components
    private JTextField txtName, txtEmail, txtPhone, txtAddress;
    private JLabel avatarLabel;
    private JButton btnEdit, btnSave, btnCancel, btnBack, btnLogout;
    private JPanel infoPanel;
    private DashboardFrame dashboardFrame;
    
    /** Creates new form ProfilePanel */
    public ProfilePanel(User user, DashboardFrame dashboardFrame) {
    this.currentUser = user;
    this.dashboardFrame = dashboardFrame; // Store reference to parent frame
    initializeComponents();
    initCustomComponents();
    setupFlatLafStyles();
}
      private void initializeComponents() {
    // Initialize all button references using the new method
    btnEdit = createButton("Modifier", PRIMARY_COLOR, Color.WHITE);
    btnSave = createButton("Enregistrer", SUCCESS_COLOR, Color.WHITE);
    btnCancel = createButton("Annuler", new Color(107, 114, 128), Color.WHITE);
    btnBack = createButton("← Retour", Color.WHITE, TEXT_COLOR);
    btnLogout = createButton("Se Déconnecter", new Color(220, 53, 69), Color.WHITE); // Red background, white text
    
    // Set basic properties
    setLayout(new BorderLayout(0, 0));
    setBackground(BACKGROUND_COLOR);
    setBorder(new EmptyBorder(20, 20, 20, 20));
}
    
    private void setupFlatLafStyles() {
        // Apply FlatLaf specific styling - use proper properties
        try {
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 6);
            UIManager.put("TextComponent.arc", 6);
        } catch (Exception e) {
            System.err.println("FlatLaf styling properties not available: " + e.getMessage());
            // Fallback: We'll use our custom RoundBorder instead
        }
    }
    
    private void initCustomComponents() {
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Main content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        
        // Left panel - Avatar
        contentPanel.add(createAvatarCard(), gbc);
        
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Right panel - User info
        contentPanel.add(createUserInfoCard(), gbc);
        
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(BACKGROUND_COLOR);
    panel.setBorder(new EmptyBorder(0, 0, 20, 0));
    
    // Configure back button
    btnBack.setText("← Retour");
    btnBack.putClientProperty(FlatClientProperties.STYLE, "borderWidth: 0; arc: 8");
    btnBack.setBorder(new EmptyBorder(5, 0, 5, 10));
    btnBack.addActionListener(e -> {
        if (dashboardFrame != null) {
            dashboardFrame.showDashboardPanel();
        }
    });

    // Title container
    JPanel titleContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    titleContainer.setBackground(BACKGROUND_COLOR);
    
    // Title
    JLabel titleLabel = new JLabel("Profil Utilisateur");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(TEXT_COLOR);
    
    JLabel subtitleLabel = new JLabel("Gérez vos informations personnelles");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitleLabel.setForeground(new Color(107, 114, 128));
    subtitleLabel.setBorder(new EmptyBorder(2, 0, 0, 0));
    
    JPanel titleWrapper = new JPanel();
    titleWrapper.setLayout(new BoxLayout(titleWrapper, BoxLayout.Y_AXIS));
    titleWrapper.setBackground(BACKGROUND_COLOR);
    titleWrapper.add(titleLabel);
    titleWrapper.add(subtitleLabel);
    
    titleContainer.add(titleWrapper);
    
    // Action buttons
    JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actionPanel.setBackground(BACKGROUND_COLOR);
    
    // Add action listeners
    btnEdit.addActionListener(e -> toggleEditMode(true));
    btnSave.addActionListener(e -> saveProfile());
    btnCancel.addActionListener(e -> toggleEditMode(false));
    
    btnSave.setVisible(false);
    btnCancel.setVisible(false);
    
    actionPanel.add(btnCancel);
    actionPanel.add(btnSave);
    actionPanel.add(btnEdit);
    
    panel.add(btnBack, BorderLayout.WEST);
    panel.add(titleContainer, BorderLayout.CENTER);
    panel.add(actionPanel, BorderLayout.EAST);
    
    return panel;
}

    private JPanel createAvatarCard() {
    JPanel panel = createCard();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setPreferredSize(new Dimension(280, 400));
    
    // Title
    JLabel titleLabel = new JLabel("Photo de Profil", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    titleLabel.setForeground(TEXT_COLOR);
    titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
    panel.add(titleLabel);
    
    // Avatar container with circular shape
    JPanel avatarContainer = new JPanel(new GridBagLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Draw circular border
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(2, 2, getWidth() - 5, getHeight() - 5);
            g2.dispose();
        }
    };
    avatarContainer.setBackground(Color.WHITE);
    avatarContainer.setPreferredSize(new Dimension(120, 120));
    avatarContainer.setMaximumSize(new Dimension(120, 120));
    avatarContainer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    
    // Add hover effect to avatar container
    avatarContainer.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            avatarContainer.setBackground(new Color(240, 240, 240));
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            avatarContainer.setBackground(Color.WHITE);
        }
        
        @Override
        public void mouseClicked(MouseEvent e) {
            uploadAvatar();
        }
    });
    
    avatarLabel = new JLabel() {
        @Override
        public void paintComponent(Graphics g) {
            // Make the avatar image circular
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Create circular clip
            Ellipse2D.Double circle = new Ellipse2D.Double(0, 0, getWidth(), getHeight());
            g2.setClip(circle);
            
            // Draw the image
            if (getIcon() != null) {
                getIcon().paintIcon(this, g2, 0, 0);
            }
            
            g2.dispose();
        }
    };
    avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
    avatarLabel.setVerticalAlignment(SwingConstants.CENTER);
    avatarLabel.setPreferredSize(new Dimension(110, 110));
    updateAvatarImage();
    
    avatarContainer.add(avatarLabel);
    panel.add(avatarContainer);
    panel.add(Box.createVerticalStrut(20));
    
    // User name
    JLabel userNameLabel = new JLabel(currentUser.getName());
    userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    userNameLabel.setForeground(TEXT_COLOR);
    userNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    panel.add(userNameLabel);
    
    // Role badge
    JLabel roleLabel = new JLabel(currentUser.getRole());
    roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    roleLabel.setForeground(new Color(107, 114, 128));
    roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    roleLabel.setBorder(new EmptyBorder(5, 0, 20, 0));
    panel.add(roleLabel);
    
    // Change photo button - ALWAYS VISIBLE UNDER THE PROFILE
    JButton changePhotoButton = new JButton("Changer la photo");
    changePhotoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    changePhotoButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    changePhotoButton.setForeground(PRIMARY_COLOR);
    changePhotoButton.setBackground(Color.WHITE);
    changePhotoButton.setBorder(BorderFactory.createCompoundBorder(
        new RoundBorder(PRIMARY_COLOR, 6),
        new EmptyBorder(6, 12, 6, 12)
    ));
    changePhotoButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    changePhotoButton.setFocusPainted(false);
    
    // Hover effect for the button
    changePhotoButton.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            changePhotoButton.setBackground(new Color(240, 245, 255));
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            changePhotoButton.setBackground(Color.WHITE);
        }
    });
    
    // Add action listener to open file chooser and save to DB
    changePhotoButton.addActionListener(e -> {
        uploadAvatar();
    });
    
    panel.add(changePhotoButton);
    
    return panel;
}

    private JPanel createUserInfoCard() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("Informations Personnelles");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Info panel
        infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        // Create info fields
        infoPanel.add(createInfoField("Nom Complet", currentUser.getName(), "name"));
        infoPanel.add(Box.createVerticalStrut(15));
        infoPanel.add(createInfoField("Email", currentUser.getEmail(), "email"));
        infoPanel.add(Box.createVerticalStrut(15));
        infoPanel.add(createInfoField("Téléphone", 
            currentUser.getPhone() != null ? currentUser.getPhone() : "", "phone"));
     
        
        panel.add(infoPanel, BorderLayout.CENTER);
        
         // Logout button - configure properly
    JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    footerPanel.setBackground(Color.WHITE);
    footerPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
    
    // Add icon to logout button and set action listener
    Icon logoutIcon = loadSVGIconSafe("resources/icons/logOut.svg", 16, 16);
    if (logoutIcon != null) {
        btnLogout.setIcon(logoutIcon);
    }
    btnLogout.addActionListener(e -> logout());
    
    // Add some spacing between icon and text
    btnLogout.setIconTextGap(8);
    
    footerPanel.add(btnLogout);
    panel.add(footerPanel, BorderLayout.SOUTH);
    
    return panel;
    }

    private JPanel createInfoField(String label, String value, String fieldName) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        // Label
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setForeground(new Color(75, 85, 99));
        fieldLabel.setPreferredSize(new Dimension(100, 25));
        
        // Text field with smaller size and rounded corners
        JTextField textField = new JTextField(value);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textField.setPreferredSize(new Dimension(200, 28)); // Smaller height
        textField.setMaximumSize(new Dimension(200, 28));   // Smaller height
        textField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 6),
            new EmptyBorder(4, 8, 4, 8)  // Reduced padding
        ));
        textField.setBackground(Color.WHITE);
        textField.setForeground(TEXT_COLOR);
        textField.setOpaque(true);
        textField.setEditable(false);
        
        // Store reference to text fields
        switch (fieldName) {
            case "name": txtName = textField; break;
            case "email": txtEmail = textField; break;
            case "phone": txtPhone = textField; break;

        }
        
        panel.add(fieldLabel, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 12),
            new EmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }

    // Helper methods to configure buttons
    private void configurePrimaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(6, 12, 6, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(37, 99, 235));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
    }

    private void configureDangerButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(220, 53, 69));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(6, 12, 6, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(200, 35, 51));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(220, 53, 69));
            }
        });
    }

    private void configureSecondaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setForeground(new Color(107, 114, 128));
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR, 8),
            new EmptyBorder(6, 12, 6, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(249, 250, 251));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
            }
        });
    }

    private JButton createTextButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setForeground(PRIMARY_COLOR);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(37, 99, 235));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }

    // Safe SVG icon loading with fallback
    private Icon loadSVGIconSafe(String path, int width, int height) {
        try {
            FlatSVGIcon icon = new FlatSVGIcon(path, width, height);
            return icon;
        } catch (Exception e) {
            System.err.println("SVG icon not found: " + path + ", using fallback");
            // Fallback to text or empty icon
            return new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    // Empty icon as fallback
                }
                
                @Override
                public int getIconWidth() { return width; }
                
                @Override
                public int getIconHeight() { return height; }
            };
        }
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

    private void updateAvatarImage() {
    try {
        UserDAO userDAO = new UserDAO();
        byte[] avatarData = userDAO.getUserAvatar(currentUser.getId());
        
        if (avatarData != null && avatarData.length > 0) {
            // Convert byte array to ImageIcon
            ImageIcon avatarIcon = new ImageIcon(avatarData);
            Image scaledImage = avatarIcon.getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledImage));
        } else {
            // Use default avatar if no custom avatar exists
            avatarLabel.setIcon(createDefaultAvatarIcon(currentUser.getName(), 110));
        }
    } catch (Exception e) {
        System.err.println("Error loading avatar from database: " + e.getMessage());
        // Fallback to default avatar
        avatarLabel.setIcon(createDefaultAvatarIcon(currentUser.getName(), 110));
    }
}


private ImageIcon createDefaultAvatarIcon(String userName, int size) {
    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = image.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    
    // Draw circular background with gradient
    GradientPaint gradient = new GradientPaint(0, 0, new Color(59, 130, 246), size, size, new Color(37, 99, 235));
    g2.setPaint(gradient);
    g2.fillOval(0, 0, size, size);
    
    // Draw circular border
    g2.setColor(new Color(229, 231, 235));
    g2.setStroke(new BasicStroke(2f));
    g2.drawOval(1, 1, size - 3, size - 3);
    
    // Draw user initials
    g2.setColor(Color.WHITE);
    g2.setFont(new Font("Segoe UI", Font.BOLD, size / 3));
    
    String initials = getUserInitials(userName);
    FontMetrics fm = g2.getFontMetrics();
    int textWidth = fm.stringWidth(initials);
    int textHeight = fm.getAscent();
    
    int x = (size - textWidth) / 2;
    int y = (size - fm.getHeight()) / 2 + fm.getAscent();
    
    g2.drawString(initials, x, y);
    g2.dispose();
    
    return new ImageIcon(image);
}

    private ImageIcon loadImageResource(String path, int width, int height) {
    try {
        // Try to load from classpath
        java.net.URL resourceUrl = getClass().getClassLoader().getResource(path);
        if (resourceUrl != null) {
            ImageIcon icon = new ImageIcon(resourceUrl);
            Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        }
        
        // Try to load as file
        File file = new File(path);
        if (file.exists()) {
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        }
        
        System.err.println("Image resource not found: " + path);
    } catch (Exception e) {
        System.err.println("Error loading image resource: " + path + " - " + e.getMessage());
    }
    return null;
}

    private Image makeCircularImage(Image image, int size) {
        BufferedImage circularImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = circularImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Create a circular clip
        Ellipse2D.Double circle = new Ellipse2D.Double(0, 0, size, size);
        g2.setClip(circle);
        
        // Draw the image
        g2.drawImage(image, 0, 0, size, size, null);
        
        // Draw a border
        g2.setClip(null);
        g2.setColor(BORDER_COLOR);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(0, 0, size - 1, size - 1);
        
        g2.dispose();
        
        return circularImage;
    }

    

    private String getUserInitials(String name) {
    if (name == null || name.trim().isEmpty()) {
        return "U"; // Single letter fallback
    }
    
    String cleanName = name.trim();
    if (cleanName.length() == 1) {
        return cleanName.substring(0, 1).toUpperCase();
    }
    
    String[] parts = cleanName.split("\\s+");
    if (parts.length == 1) {
        return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
    }
    
    // Get first letter of first name and first letter of last name
    char firstInitial = parts[0].charAt(0);
    char lastInitial = parts[parts.length - 1].charAt(0);
    
    return (firstInitial + "" + lastInitial).toUpperCase();
}

    private void uploadAvatar() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Choisir une image de profil");
    fileChooser.setAcceptAllFileFilterUsed(false);
    fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
        "Images", "jpg", "jpeg", "png", "gif", "bmp"));
    
    int returnValue = fileChooser.showOpenDialog(this);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        try {
            // Read the file into a byte array
            byte[] avatarData = Files.readAllBytes(selectedFile.toPath());
            
            // Update the user's avatar data
            currentUser.setAvatar(avatarData);
            
            // Save to database
            UserDAO userDAO = new UserDAO();
            boolean success = userDAO.updateUserAvatar(currentUser.getId(), avatarData);
            
            if (success) {
                // Update the avatar display
                updateAvatarImage();
                
                // Refresh the header avatar in dashboard
                if (dashboardFrame != null) {
                    dashboardFrame.refreshHeaderAvatar();
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Photo de profil changée avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la sauvegarde de la photo", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur: " + ex.getMessage(), 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
    private String getFileExtension(String fileName) {
    int dotIndex = fileName.lastIndexOf(".");
    if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
        return fileName.substring(dotIndex);
    }
    return ".jpg"; // Default extension
}

    private void toggleEditMode(boolean edit) {
        isEditing = edit;
        
        // Update button visibility
        btnEdit.setVisible(!edit);
        btnSave.setVisible(edit);
        btnCancel.setVisible(edit);
        
        // Update field editability
        txtName.setEditable(edit);
        txtEmail.setEditable(edit);
        txtPhone.setEditable(edit);

        
        // Change field appearance based on edit mode
        Color bgColor = edit ? EDIT_BG_COLOR : Color.WHITE;
        txtName.setBackground(bgColor);
        txtEmail.setBackground(bgColor);
        txtPhone.setBackground(bgColor);

        
        // Repaint the panel
        revalidate();
        repaint();
    }
    
    private void saveProfile() {
    try {
        UserDAO userDAO = new UserDAO();
        String oldName = currentUser.getName(); // Store old name for comparison
        currentUser.setName(txtName.getText());
        currentUser.setEmail(txtEmail.getText());
        currentUser.setPhone(txtPhone.getText());
        
        boolean success = userDAO.updateUserProfile(currentUser);
        
        if (success) {
            JOptionPane.showMessageDialog(this, 
                "Profil mis à jour avec succès!", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
            toggleEditMode(false);
            
            // ✅ CRITICAL: Update the header name in DashboardFrame
            if (dashboardFrame != null) {
                // Check if name actually changed
                if (!oldName.equals(currentUser.getName())) {
                    dashboardFrame.updateUserName(currentUser.getName());
                }
                
                // Also refresh the entire user data to ensure everything is synchronized
                dashboardFrame.refreshUserData();
            }
        } else {
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de la mise à jour", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Erreur de base de données: " + ex.getMessage(), 
            "Erreur", 
            JOptionPane.ERROR_MESSAGE);
    }
}
    
    private void logout() {
    // Confirm logout with the same dialog style as DashboardFrame
    int result = JOptionPane.showConfirmDialog(
        this,
        "Êtes-vous sûr de vouloir vous déconnecter?",
        "Confirmation de déconnexion",
        JOptionPane.YES_NO_OPTION
    );
    
    if (result == JOptionPane.YES_OPTION) {
        // Clear session data (same as DashboardFrame)
        if (currentUser != null) {
            try {
                UserDAO userDAO = new UserDAO();
                userDAO.deleteUserSession(currentUser.getId());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        SessionManager.clearSession();
        
        // Close dashboard and open login (same as DashboardFrame)
        if (dashboardFrame != null) {
            dashboardFrame.setVisible(false);
            dashboardFrame.dispose();
            
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}

    public void setUser(User user) {
        this.currentUser = user;
        updateAvatarImage();
        if (txtName != null) txtName.setText(user.getName());
        if (txtEmail != null) txtEmail.setText(user.getEmail());
        if (txtPhone != null) txtPhone.setText(user.getPhone() != null ? user.getPhone() : "");
    }
    
    public void setBackButtonAction(ActionListener listener) {
        btnBack.addActionListener(listener);
    }
    
    public void setLogoutButtonAction(ActionListener listener) {
        btnLogout.addActionListener(listener);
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

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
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
