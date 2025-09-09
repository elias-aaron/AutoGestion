/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

/**
 *
 * @author samsung
 */
// Core PDFBox classes
import dao.UserDAO;
import java.awt.Color;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Date;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import models.Client;
import models.Contrat;
import models.SortieVoiture;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import java.util.List;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import javax.swing.filechooser.FileSystemView;
import models.User;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import views.DashboardFrame;
import views.ParametresPanel;

public class PDFGenerator {
    private static final float COLUMN_GAP = 20f; // Space between columns
private static final float CONDITION_MARGIN = 50f; // Margin for conditions page
private ParametresPanel parametresPanel;

public File generateContractPDF(Contrat contrat, Client client, SortieVoiture reservation, User currentUser) throws IOException {
    if (contrat == null || client == null || reservation == null) {
        throw new IllegalArgumentException("Données du contrat incomplètes");
    }
    
    
    // Get company information directly from database
    String companyName = "AutoGestion"; // Default
    String companyAddress = "AutoGestion";
    String companyPhone = "AutoGestion";
    String companyEmail = "AutoGestion";
    byte[] profileImageData = null;

    try {
        UserDAO userDAO = new UserDAO();
        
        // Load the current user with company info from database
        User userWithCompanyInfo = userDAO.getUserById(currentUser.getId());
        
        if (userWithCompanyInfo != null) {
            // Get company information from database
            String dbCompanyName = userWithCompanyInfo.getCompanyName();
            String dbCompanyAddress = userWithCompanyInfo.getCompanyAddress();
            String dbCompanyPhone = userWithCompanyInfo.getCompanyPhone();
            String dbCompanyEmail = userWithCompanyInfo.getCompanyEmail();
            
            // Use company name and address from database if available
            if (dbCompanyName != null && !dbCompanyName.trim().isEmpty() && !dbCompanyName.equals("Auto Gestion")) {
                companyName = "STE " + dbCompanyName.toUpperCase() + " S.A.R.L";
            }
            if (dbCompanyAddress != null && !dbCompanyAddress.trim().isEmpty() && !dbCompanyAddress.equals("Adresse AutoGestion")) {
                companyAddress = dbCompanyAddress;
            }
            
            // For phone and email, use CURRENT USER'S personal info if company info is not set
            if (dbCompanyPhone != null && !dbCompanyPhone.trim().isEmpty()) {
                companyPhone = dbCompanyPhone; // Use company phone if set
            } else {
                // Use current user's personal phone
                companyPhone = currentUser.getPhone() != null && !currentUser.getPhone().trim().isEmpty() 
                    ? currentUser.getPhone() : "06 61 37 27 78";
            }
            
            if (dbCompanyEmail != null && !dbCompanyEmail.trim().isEmpty()) {
                companyEmail = dbCompanyEmail; // Use company email if set
            } else {
                // Use current user's personal email
                companyEmail = currentUser.getEmail() != null && !currentUser.getEmail().trim().isEmpty() 
                    ? currentUser.getEmail() : "contact@jmcars-location.com";
            }
            
            // Get profile image from CURRENT USER (not company image)
            if (currentUser.getAvatar() != null && currentUser.getAvatar().length > 0) {
            try {
                // Use the avatar BLOB data directly from the database
                byte[] avatarData = currentUser.getAvatar();

                // Check if it's a reasonable image size (not a default placeholder)
                if (avatarData.length > 1000) { // Assuming real images are >1KB
                    profileImageData = avatarData;
                    System.out.println("Loaded current user's profile image from database BLOB");
                } else {
                    System.out.println("Skipping small avatar data (likely placeholder)");
                }
            } catch (Exception e) {
                System.out.println("Could not process profile image from database: " + e.getMessage());
            }
        } else {
            System.out.println("No avatar data found in database for current user");
        }
            
            System.out.println("Using contract info:");
            System.out.println("Company Name: " + companyName);
            System.out.println("Company Address: " + companyAddress);
            System.out.println("Phone (user personal): " + companyPhone);
            System.out.println("Email (user personal): " + companyEmail);
        }
    } catch (Exception e) {
        System.out.println("Error getting company info from database: " + e.getMessage());
        e.printStackTrace();
    }
    
    try (PDDocument document = new PDDocument()) {
        // Initialize fonts and sizes
        PDType1Font titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDType1Font textFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        final float mainTitleSize = 14;
        final float sectionTitleSize = 12;
        final float textSize = 10;
        final float lineHeight = 12;
        final float margin = 50;
        final float paragraphSpacing = 20;
        
        final float conditionTitleSize = 11;
        final float conditionTextSize = 9;
        final float conditionLineHeight = 10;

        // ============ PAGE 1 ============
        PDPage page1 = new PDPage(PDRectangle.A4);
        document.addPage(page1);
        
        try (PDPageContentStream content = new PDPageContentStream(document, page1)) {
            float pageWidth = page1.getMediaBox().getWidth();
            float y = page1.getMediaBox().getHeight() - margin;
            
            if (contrat.getClientClassification() != null) {
                float x = pageWidth - margin - 20;
                float yx = page1.getMediaBox().getHeight() - margin + 20;
                
                content.setNonStrokingColor(Color.white);
                content.addRect(x - 15, yx - 15, 30, 30);
                content.fill();
                
                content.setNonStrokingColor(Color.BLACK);
                drawText(content, contrat.getClientClassification(), x - 5, yx, titleFont, 16);
            }

            // 1. Header with actual company info
            drawText(content, companyName, margin, y, titleFont, mainTitleSize);
            drawText(content, "Location de Voitures - RentCar", margin, y - lineHeight, textFont, textSize);
            
            // Center: Logo - use profile image if available and not default, otherwise use company logo
try {
    PDImageXObject logo = null;
    
    // Use profile image from database if available and not the default user icon
   if (profileImageData != null) {
    try {
        // Use the profile image data directly from the BLOB
        // No need to check file paths since we're using database BLOB
        logo = PDImageXObject.createFromByteArray(document, profileImageData, "profile_logo");
        System.out.println("Using custom profile image from database");
    } catch (Exception e) {
        System.out.println("Could not create image from profile data: " + e.getMessage());
        // Fallback to company logo if profile image fails
        try {
            InputStream logoStream = getClass().getResourceAsStream("/resources/AutoGestion.png");
            if (logoStream != null) {
                logo = PDImageXObject.createFromByteArray(document, 
                    logoStream.readAllBytes(), "company_logo");
                System.out.println("Using default company logo (profile image failed)");
            }
        } catch (Exception ex) {
            System.out.println("Could not load default logo: " + ex.getMessage());
        }
    }
}
    
    // If no custom profile image, use default company logo
    if (logo == null) {
        try {
            InputStream logoStream = getClass().getResourceAsStream("/resources/AutoGestion.png");
            if (logoStream != null) {
                logo = PDImageXObject.createFromByteArray(document, 
                    logoStream.readAllBytes(), "company_logo");
                System.out.println("Using default company logo");
            }
        } catch (Exception e) {
            System.out.println("Could not load default logo: " + e.getMessage());
        }
    }
    
    if (logo != null) {
        float logoWidth = 70;
        float logoHeight = 64;
        float logoX = (pageWidth - logoWidth) / 2;
        float logoY = y - logoHeight + 20;
        content.drawImage(logo, logoX, logoY, logoWidth, logoHeight);
    }
} catch (IOException e) {
    System.err.println("Could not load logo");
}
            
            // Right: Contact info from actual company data
            float contactX = pageWidth - margin;
            String[] contactInfo = {
                companyAddress,
                "Tél: " + companyPhone,
                "Email: " + companyEmail
            };
            for (String line : contactInfo) {
                float textWidth = textFont.getStringWidth(line) / 1000 * textSize;
                drawText(content, line, contactX - textWidth, y, textFont, textSize);
                y -= lineHeight;
            }
            y = page1.getMediaBox().getHeight() - margin - (contactInfo.length * lineHeight) - lineHeight * 2;

            // 2. Main Title
            drawCenteredText(content, "CONTRAT DE LOCATION", pageWidth, y, titleFont, mainTitleSize);
            y -= lineHeight * 2;

            // 3. Vehicle Info Section
    y = drawSectionTitle(content, "VÉHICULE ET RÉSERVATION", margin, y, titleFont, sectionTitleSize, lineHeight);
    y -= lineHeight;

    // Vehicle info in a 2-column layout
    float column1X = margin;
    float column2X = margin + 200;

    // Left column - Vehicle details
    drawText(content, "Marque: " + reservation.getMarque(), column1X, y, textFont, textSize);
    drawText(content, "Modèle: " + reservation.getModele(), column1X, y - lineHeight, textFont, textSize);
    drawText(content, "Immatriculation: " + reservation.getImmatriculation(), column1X, y - lineHeight * 2, textFont, textSize);

    // Right column - Rental dates
    drawText(content, "Durée: " + reservation.getDureeEnJours(), column2X, y, textFont, textSize);
    Date dateSortie = "Réservé".equals(reservation.getStatut()) ? 
                    reservation.getDateReservation() : 
                    reservation.getDateSortie() != null ? reservation.getDateSortie() : new Date();
    drawText(content, "Date de sortie: " + formatDate(dateSortie), column2X, y - lineHeight, textFont, textSize);
    drawText(content, "Date de retour: " + formatDate(reservation.getDateRetour()), column2X, y - lineHeight * 2, textFont, textSize);

    // Permis image (smaller and better positioned)
    if (client.getPermisImageData() != null) {
        PDImageXObject permisImage = PDImageXObject.createFromByteArray(document, client.getPermisImageData(), "permis");
        float permisWidth = 140;  // Reduced from 120
        float permisHeight = 75;   // Reduced from 90
        float permisImageX = pageWidth - margin - permisWidth;
        content.drawImage(permisImage, permisImageX, y - permisHeight, permisWidth, permisHeight);
        drawText(content, "Permis de conduire", permisImageX, y - permisHeight - 10, textFont, 8);
    }

    y -= lineHeight * 3 + 20;

    // 4. Client Info Section
    y = drawSectionTitle(content, "INFORMATIONS CLIENT", margin, y, titleFont, sectionTitleSize, lineHeight);
    y -= lineHeight;

    // Client info in a 2-column layout with CIN image
    float clientColX = margin;
    float initialClientY = y;

    // Left column - Client details
    drawText(content, "Nom: " + client.getNom(), clientColX, y, textFont, textSize);
    drawText(content, "Prénom: " + client.getPrenom(), clientColX, y - lineHeight, textFont, textSize);
    drawText(content, "CIN/Passeport: " + client.getCin(), clientColX, y - lineHeight * 2, textFont, textSize);
    drawText(content, "Date expiration: " + formatDate(client.getCinExpiration()), clientColX, y - lineHeight * 3, textFont, textSize);
    drawText(content, "Permis: " + client.getPermis(), clientColX, y - lineHeight * 4, textFont, textSize);
    drawText(content, "Date expiration: " + formatDate(client.getPermisExpiration()), clientColX, y - lineHeight * 5, textFont, textSize);
    drawText(content, "Téléphone: " + client.getTelephone(), clientColX, y - lineHeight * 6, textFont, textSize);
    drawText(content, "Adresse: " + client.getAdresse(), clientColX, y - lineHeight * 7, textFont, textSize);

    // Second driver (middle column)
    if (contrat.getSecondDriver() != null) {
        Client secondDriver = contrat.getSecondDriver();
        float secondDriverX = clientColX + 200;
        drawText(content, "DEUXIÈME CONDUCTEUR", secondDriverX, initialClientY, titleFont, sectionTitleSize - 1);
        drawText(content, "Nom: " + secondDriver.getNom(), secondDriverX, initialClientY - lineHeight * 1.5f, textFont, textSize);
        drawText(content, "Prénom: " + secondDriver.getPrenom(), secondDriverX, initialClientY - lineHeight * 2.5f, textFont, textSize);
        drawText(content, "CIN/Passeport: " + secondDriver.getCin(), secondDriverX, initialClientY - lineHeight * 3.5f, textFont, textSize);
        drawText(content, "Permis: " + secondDriver.getPermis(), secondDriverX, initialClientY - lineHeight * 4.5f, textFont, textSize);
        drawText(content, "Téléphone: " + secondDriver.getTelephone(), secondDriverX, initialClientY - lineHeight * 5.5f, textFont, textSize);
        drawText(content, "Adresse: " + secondDriver.getAdresse(), secondDriverX, initialClientY - lineHeight * 6.5f, textFont, textSize);
    }

    // CIN Image (right column, smaller)
    if (client.getCinImageData() != null) {
        PDImageXObject cinImage = PDImageXObject.createFromByteArray(document, client.getCinImageData(), "cin");
        float cinWidth = 140;   // Reduced from 120
        float cinHeight = 75;   // Reduced from 90
        float cinImageX = pageWidth - margin - cinWidth;
        content.drawImage(cinImage, cinImageX, initialClientY - cinHeight, cinWidth, cinHeight);
        drawText(content, "CIN/Passeport", cinImageX, initialClientY - cinHeight - 10, textFont, 8);
    }

    y = initialClientY - lineHeight * 8 - 10;

            // 5. Vehicle Condition Section
            y = drawSectionTitle(content, "ÉTAT DU VÉHICULE", margin, y, titleFont, sectionTitleSize, lineHeight);
            y -= paragraphSpacing;

            float imageWidth = 180;
            float imageHeight = 120;
            float imageX = pageWidth - margin - imageWidth;
            float colWidth = (pageWidth - 2 * margin) / 2;
            String[][] vehicleCondition = {
                {"[ ] Carrosserie", "[ ] Pneus"},
                {"[ ] Sièges", "[ ] Autres: " + (contrat.getAutresRemarques() != null ? contrat.getAutresRemarques() : "")}
            };

            if (contrat.isCarrosserieOk()) vehicleCondition[0][0] = "[X] Carrosserie";
            if (contrat.isPneusOk()) vehicleCondition[0][1] = "[X] Pneus";
            if (contrat.isSiegesOk()) vehicleCondition[1][0] = "[X] Sièges";

            float checkboxY = y;
            for (String[] row : vehicleCondition) {
                drawText(content, row[0], margin, checkboxY, textFont, textSize);
                drawText(content, row[1], margin + 150, checkboxY, textFont, textSize);
                checkboxY -= lineHeight;
            }

            try {
                InputStream imageStream = getClass().getResourceAsStream("/resources/car_inspection.png");
                if (imageStream != null) {
                    PDImageXObject image = PDImageXObject.createFromByteArray(document, imageStream.readAllBytes(), "car_inspection");
                    float actualY = Math.max(y - imageHeight, margin);
                    content.drawImage(image, imageX, actualY, imageWidth, imageHeight);
                }
            } catch (IOException e) {
                content.setNonStrokingColor(Color.LIGHT_GRAY);
                content.addRect(imageX, y - imageHeight, imageWidth, imageHeight);
                content.fill();
            }
            y -= paragraphSpacing;
            y -= vehicleCondition.length * lineHeight;

            // 6. Selected Options Section
            y = drawSectionTitle(content, "OPTIONS SÉLECTIONNÉES", margin, y, titleFont, sectionTitleSize, lineHeight);
            y -= paragraphSpacing;
            String[][] options = {
                {"[ ] Roue de secours", "[ ] Cric"},
                {"[ ] Siège bébé", "[ ] Clé de roue"}
            };
            if (contrat.isRoueSecours()) options[0][0] = "[X] Roue de secours";
            if (contrat.isCric()) options[0][1] = "[X] Cric";
            if (contrat.isSiegeBebe()) options[1][0] = "[X] Siège bébé";
            if (contrat.isCleRoue()) options[1][1] = "[X] Clé de roue";

            for (String[] row : options) {
                drawText(content, row[0], margin, y, textFont, textSize);
                drawText(content, row[1], margin + 150, y, textFont, textSize);
                y -= lineHeight;
            }
            y -= lineHeight;

            // 7. Pricing Section
            y = drawSectionTitle(content, "TARIFS ET PAIEMENT", margin, y, titleFont, sectionTitleSize, lineHeight);
            y -= paragraphSpacing;
            String[][] pricingInfo = {
                {"Prix journalier:", String.format("%.2f DH", contrat.getPrixJournalier())},
                {"Durée:", contrat.getDuree() + " jours"},
                {"Total:", String.format("%.2f DH", contrat.getTotal())},
                {"Avance:", String.format("%.2f DH", contrat.getAvance())},
                {"Reste à payer:", String.format("%.2f DH", contrat.getResteAPayer())},
                {"Mode de paiement:", contrat.getModePaiement()}
            };
            y = drawTable(content, margin, y, pricingInfo, textFont, textSize, lineHeight, 120);
            y -= lineHeight;

            // 8. Signatures Section
            y = drawSectionTitle(content, "SIGNATURES", margin, y, titleFont, sectionTitleSize, lineHeight);
            y -= paragraphSpacing;
            drawText(content, "Le Locataire", margin + 50, y, textFont, textSize);
            drawText(content, "Le Loueur", margin + 300, y, textFont, textSize);
            y -= lineHeight * 3;
            content.setLineWidth(1f);
            content.moveTo(margin + 50, y);
            content.lineTo(margin + 200, y);
            content.stroke();
            content.moveTo(margin + 300, y);
            content.lineTo(margin + 450, y);
            content.stroke();
            y -= lineHeight * 2;

            // 9. Observations
            y = drawSectionTitle(content, "OBSERVATIONS", margin, y, titleFont, sectionTitleSize, lineHeight);
            y -= paragraphSpacing;
            String observations = "Je reconnais avoir pris connaissance des conditions générales au verso de ce contrat et m'engage à les respecter.";
            for (String line : wrapText(observations, pageWidth - 2 * margin, textFont, textSize)) {
                drawText(content, line, margin, y, textFont, textSize);
                y -= lineHeight;
            }
        }

        // ============ PAGE 2 (Conditions) ============
        PDPage page2 = new PDPage(PDRectangle.A4);
        document.addPage(page2);
        
        try (PDPageContentStream content = new PDPageContentStream(document, page2)) {
            float y = page2.getMediaBox().getHeight() - margin;
            float columnWidth = (page2.getMediaBox().getWidth() - 3 * margin) / 2;
            
            drawCenteredText(content, "CONDITIONS GENERALES", page1.getMediaBox().getWidth(), y, titleFont, 14);
            y -= lineHeight * 2;
            y -= paragraphSpacing;
            
            float leftX = margin;
            float rightX = margin * 2 + columnWidth;
            float leftY = y;
            leftY = drawConditionArticle(content, "Article 1 - UTILISATION DE VOITURES", getArticle1Text(), leftX, leftY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            leftY = drawConditionArticle(content, "Article 2 - ÉTAT DE VOITURE", getArticle2Text(), leftX, leftY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            leftY = drawConditionArticle(content, "Article 3 - ESSENCE ET HUILES", getArticle3Text(), leftX, leftY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            leftY = drawConditionArticle(content, "Article 4 - ENTRETIEN ET RÉPARATIONS", getArticle4Text(), leftX, leftY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);

            float rightY = y;
            rightY = drawFlowingConditionArticle(content, "Article 5 - ASSURANCES", getArticle5Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight, page2);
            rightY = drawConditionArticle(content, "Article 6 - LOCATION", getArticle6Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            rightY = drawConditionArticle(content, "Article 7 - RAPATRIEMENT DE VOITURE", getArticle7Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            rightY = drawConditionArticle(content, "Article 8 - PAPIERS DE VOITURE", getArticle8Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            rightY = drawConditionArticle(content, "Article 9 - RESPONSABILITÉ", getArticle9Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            rightY = drawConditionArticle(content, "Article 10 - COMPÉTENCE", getArticle10Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
            rightY = drawConditionArticle(content, "Article 11 - DÉLAI ET CONTRAVENTIONS", getArticle11Text(), rightX, rightY, columnWidth, titleFont, textFont, conditionTitleSize, conditionTextSize, conditionLineHeight);
        }

        // ============ SAVE PDF FILE ============
    // Save PDF with company name in filename to Desktop/Contrats folder

    // Get the desktop path in a language-independent way
    String desktopPath = "";
    try {
        // Method 1: Use Java's built-in desktop directory detection
        FileSystemView filesys = FileSystemView.getFileSystemView();
        File desktopDir = filesys.getHomeDirectory();
        desktopPath = desktopDir.getAbsolutePath();
        System.out.println("Desktop path detected: " + desktopPath);
    } catch (Exception e) {
        System.out.println("Error detecting desktop path: " + e.getMessage());
        
        // Method 2: Fallback to common desktop folder names
        String userHome = System.getProperty("user.home");
        File englishDesktop = new File(userHome, "Desktop");
        File frenchDesktop = new File(userHome, "Bureau");
        
        
        // Check which desktop folder exists
        if (englishDesktop.exists()) {
            desktopPath = englishDesktop.getAbsolutePath();
        } else if (frenchDesktop.exists()) {
            desktopPath = frenchDesktop.getAbsolutePath();
        } else {
            // Method 3: Try to create the appropriate desktop folder based on locale
            String language = System.getProperty("user.language");
            File desktopFolder;
            
            if ("fr".equals(language)) {
                desktopFolder = new File(userHome, "Bureau");
            } else {
                desktopFolder = new File(userHome, "Desktop"); // Default to English
            }
            
            if (desktopFolder.mkdirs()) {
                desktopPath = desktopFolder.getAbsolutePath();
                System.out.println("Created desktop folder: " + desktopPath);
            } else {
                // Final fallback: use user home directory
                desktopPath = userHome;
                System.out.println("Using user home directory: " + desktopPath);
            }
        }
    }

    String contratsFolderPath = desktopPath + "/Contrats";

    // Create the Contrats folder if it doesn't exist
    File contratsFolder = new File(contratsFolderPath);
    if (!contratsFolder.exists()) {
        if (contratsFolder.mkdirs()) {
            System.out.println("Created Contrats folder: " + contratsFolderPath);
        } else {
            System.out.println("Could not create Contrats folder, using desktop instead");
            contratsFolderPath = desktopPath;
        }
    }

    // Generate filename with company name
    String cleanCompanyName = companyName.replace("STE ", "").replace(" S.A.R.L", "").replace(" ", "_");
    String fileName = "Contrat_" + cleanCompanyName + "_" + 
                     client.getNom() + "_" + client.getPrenom() + "_" +
                     LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".pdf";

    File pdfFile = new File(contratsFolderPath, fileName);
    document.save(pdfFile);
    
    return pdfFile;
    }
}
// Helper method to check if avatar is default user icon
private boolean isDefaultUserIcon(String avatarUrl) {
    if (avatarUrl == null || avatarUrl.isEmpty()) {
        return true;
    }
    
    // Check for various patterns that might indicate default user icon
    String[] defaultPatterns = {
        "user-icon.svg",
        "resources/icons/user-icon.svg",
        "/icons/user-icon.svg",
        "user-icon",
        "default-avatar",
        "placeholder",
        "default",
        "icon"
    };
    
    String lowerUrl = avatarUrl.toLowerCase();
    for (String pattern : defaultPatterns) {
        if (lowerUrl.contains(pattern)) {
            return true;
        }
    }
    
    // Also check if it's a common default path
    if (lowerUrl.endsWith(".svg") && (lowerUrl.contains("user") || lowerUrl.contains("icon"))) {
        return true;
    }
    
    return false;
}
   private User getCurrentUserFromSession() {
    try {
        // Try to get the current user from your session management
        // This will depend on how your application handles sessions
        DashboardFrame dashboard = getDashboardFrameInstance();
        if (dashboard != null) {
            return dashboard.getCurrentUser();
        }
    } catch (Exception e) {
        System.out.println("Could not get current user: " + e.getMessage());
    }
    return null;
}
   private DashboardFrame getDashboardFrameInstance() {
    // This depends on your application structure
    // You might need to pass the dashboard frame to the PDFGenerator
    // or use a different method to access it
    return null;
}

private float drawSectionTitle(PDPageContentStream content, String title, 
                             float x, float y, PDFont font, float size, float lineHeight) throws IOException {
    y -= lineHeight * 0.5f; // Space before title
    drawText(content, title, x, y, font, size);
    return y - lineHeight; // Space after title
}

// Helper methods
private float drawConditionArticle(PDPageContentStream content, String title, String text,
                                 float x, float y, float width,
                                 PDFont titleFont, PDFont textFont,
                                 float titleSize, float textSize,
                                 float lineHeight) throws IOException {
    // Draw title
    drawText(content, title, x, y, titleFont, titleSize);
    y -= lineHeight;
    
    // Draw text with proper wrapping
    List<String> lines = wrapText(text, width, textFont, textSize);
    for (String line : lines) {
        drawText(content, line, x, y, textFont, textSize);
        y -= lineHeight;
    }
    
    // Add space after article
    y -= lineHeight/2;
    return y;
}
private void drawText(PDPageContentStream content, String text, float x, float y, 
                     PDFont font, float size) throws IOException {
    content.beginText();
    content.setFont(font, size);
    content.newLineAtOffset(x, y);
    content.showText(text);
    content.endText();
}

private void drawCenteredText(PDPageContentStream content, String text, 
                            float pageWidth, float y, PDFont font, float size) throws IOException {
    float textWidth = font.getStringWidth(text)/1000*size;
    float x = (pageWidth - textWidth)/2;
    drawText(content, text, x, y, font, size);
}


private float drawTable(PDPageContentStream content, float x, float y,
                      String[][] data, PDFont font, float size, float lineHeight, float labelWidth) throws IOException {
    for (String[] row : data) {
        drawText(content, row[0], x, y, font, size);
        drawText(content, row[1], x + labelWidth, y, font, size);
        y -= lineHeight;
    }
    return y;
}


// Helper methods remain the same as previous example
// Helper methods
private void drawText(PDPageContentStream content, String text, float x, float y, PDFont font, int size) throws IOException {
    content.beginText();
    content.setFont(font, size);
    content.newLineAtOffset(x, y);
    content.showText(text);
    content.endText();
}




private List<String> wrapText(String text, float width, PDFont font, float size) throws IOException {
    List<String> lines = new ArrayList<>();
    
    if (text == null || text.isEmpty()) {
        return lines;
    }

    // Replace newlines with spaces to avoid U+000A error
    String cleanedText = text.replace("\n", " ").replace("\r", " ");
    String[] words = cleanedText.split(" ");
    StringBuilder line = new StringBuilder();

    for (String word : words) {
        if (word.isEmpty()) {
            continue; // Skip empty words from multiple spaces
        }

        String testLine = line.length() > 0 ? line + " " + word : word;
        
        try {
            float testWidth = font.getStringWidth(testLine) / 1000 * size;
            
            if (testWidth <= width) {
                line.append(line.length() > 0 ? " " + word : word);
            } else {
                if (line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    // Break very long words into chunks
                    String remainingWord = word;
                    while (!remainingWord.isEmpty()) {
                        int chunkSize = estimateChunkSize(remainingWord, width, font, size);
                        lines.add(remainingWord.substring(0, chunkSize));
                        remainingWord = remainingWord.substring(chunkSize);
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            // Fallback: Replace problematic characters
            word = sanitizeText(word);
            line.append(line.length() > 0 ? " " + word : word);
        }
    }

    if (line.length() > 0) {
        lines.add(line.toString());
    }

    return lines;
}

private int estimateChunkSize(String word, float maxWidth, PDFont font, float size) throws IOException {
    // Estimate how many characters can fit in the width
    int estimatedLength = (int) (maxWidth * 1000 / (font.getStringWidth("X") / size));
    return Math.min(Math.max(1, estimatedLength), word.length());
}

private String sanitizeText(String text) {
    // Replace control characters and non-ANSI chars
    return text.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "?");
}

private String formatDate(Date date) {
    if (date == null) return "N/A";
    return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
}
private float drawFlowingConditionArticle(PDPageContentStream content, 
                                        String title, String text,
                                        float startX, float y,
                                        float columnWidth, 
                                        PDFont titleFont, PDFont textFont,
                                        float titleSize, float textSize, 
                                        float lineHeight,
                                        PDPage page) throws IOException {
    
    float currentX = startX;
    float pageHeight = page.getMediaBox().getHeight();
    float bottomMargin = CONDITION_MARGIN;
    
    // Draw article title
    drawText(content, title, currentX, y, titleFont, titleSize);
    y -= lineHeight * 1.5f;
    
    // Split text into paragraphs
    String[] paragraphs = text.split("\n\n");
    
    for (String paragraph : paragraphs) {
        List<String> lines = wrapText(paragraph, columnWidth, textFont, textSize);
        
        for (String line : lines) {
            // Check if we need to switch columns or pages
            if (y < bottomMargin) {
                if (currentX == startX) {
                    // Move to right column
                    currentX = startX + columnWidth + COLUMN_GAP;
                    y = pageHeight - CONDITION_MARGIN - lineHeight*2; // Reset Y with some space
                } else {
                    // Would need to create new page here if implementing multi-page conditions
                    break; // For now just stop drawing
                }
            }
            
            drawText(content, line, currentX, y, textFont, textSize);
            y -= lineHeight;
        }
        
        // Add paragraph spacing
        y -= lineHeight * 0.5f;
    }
    
    return y;
}
private String getArticle1Text() {
    return "Le locataire s'engage à ne pas laisser conduire la voiture par d'autres personnes que lui-même ou celles agrées par la loueur et dont il se porte garant,\n" +
"et à n'utiliser le véhicule que pour ses besoins personnels. Il est interdit de faire la piste, de conduire en état d'ivresse, de participer à toute compétition, qu'elle soit, et d'utiliser le véhicule des fins illicites ou des transports de marchandises, le locataire s'engage à ne pas solliciter directement des documents douaniers il est interdit au locataire de surcharger le véhicule loué entranspor- tant un nombre de passagers supérieur à celui porté sur le contrat sous peine d'être déchu de l'assurance.";
}private String getArticle2Text() {
    return "La voiture est livrée en parfait état de marche et de propreté. Les compteurs et leurs prises sont plombés et les plombs ne pourront être enlevés ou violés sous peine de devoir payer la location sur la base de 500km/jour. La voiture sera rendue dans le même état de propreté. À défaut, le locataire devra acquitter le montant des nettoyages et remise en état. Les 5 pneus sont en bon état, sans coupure, l'usure est normale. En cas de détérioration de l'un d'eux pour une cause autre que l'usure normale, le locataire s'engage à le remplacer immédiatement par un pneu de même dimension et d'usure sensiblement égale ou de payer le montant.";
}private String getArticle3Text() {
    return " L'Essence est à la charge du client le locataire doit vérifier en permanence les niveaux d'huile et d'eau, et vérifier les niveaux de la boite de vitesse et du pont arrière tous les 1000 Kilomètres.Il justifiera de ses travaux par des factures correspondantes (qui lui seront remboursées) sous peine d'avoir à payer une indemnité pour usure anormale. ";
}private String getArticle4Text() {
    return "L'usure mécanique normale est à la charge du loueur. Toutes les réparations provenant soit d'une usure anormale, soit d'une négligence de la part d'un loca- taire ou d'une cause accidentelle, seront à sa charge et exécutées par nos soins Dans le cas ou le véhicule serait immobilisé en dehors de la région, les réparations qu'elle soient dues à l'usure normale ou à une cause accidentelle, ne seront exécutées qu'après accord télégraphique du loueur ou par l'agence régionale de la marque du véhicule. Elles devront faire l'objet d'une facture acquittée et très détaillée, les pièces défectueuses remplacées devront être présentées avec la facture acquitée. En aucun cas et en aucun circonstance, le locataire ne pourra réclamer des dommages et intérêts, soit pour retard de la remise de la voiture ou annulation de la location, soit pour l'immobilisation dans le cas de réparations nécessitées par l'usure normale et effectuée au cours de la location, la responsabilité du loueur ne pourra jamais être invoquée, même en cas d'accident de personnes ou de choses ayant pu résulter de vis ou de défauts de construction ou de réparations antérieurs.";
}/*private String getArticle5Text() {
    return "Le locataire est assuré pour les risques\n" +
"suivants:\n" +
"-Le vol et incendie du véhicule loué, à l'exclusion des vêtements et\n" +
"une\n" +
"- Le locataire s'engage à déclarer au loueur, dans les 48 heures et incendie, même partiel sous peine d'être déchu du bénéfice de immédiatement aux autorités de police, tout accidents, vol ou l'assurance. Sa déclaration devra obligatoirement mentionner les circonstances, la date, le lieu, l'heure, le numéro ou le nom de l'agent le nom et l'adresse des témoins ainsi que le numéro de la voiture de l'adversaire. s'il ya lieu il joindre à cette déclaration tout rapport de police, de gendarmerie ou constat d'huissier, s'il en à été établi, il ne devra en aucun cas discuter la responsabilité ni traiter ou transiger avec des tiers relativement à l'accident, il paiera somme de 200 dhs par jour indemnité de chômage de la voiture pendant toute la durée de location, passé ce délai le loueur décline toute responsabilité pour les accidents que le locataire aurait pu causer et dont il devra faire son affaire personnelle. Enfin il n y'a pas d'assurance pour tout conducteur non muni d'un permis en état de validité ou d'un permis datant de moins de six mois. le loueur décline toute responsabilité pour les accidents aux tiers ou dégât de la voiture que le locataire pourrait causer pendant la période de location si le locataire a délibérément fourni au loueur des informations fausses concernant son identité son adresse ou la validité de son permis de conduire.";
}*/
private String getArticle6Text() {
    return "Les prix de location, ainsi la caution, sont déterminées par les tarifs en vigueur et payable d'avance. la caution ne pourra servir en aucun une prolongation de location, Afin d'éviter toute contestation et pour le cas ou le locataire voudrait conserver la voiture pour un temps supérieur à celui indiqué sur le contrat, devra aprés avoir obtenu l'accord duloueur faire parvenirlemontant de la locationsup- plémentaire 48 heures avant l'expiratio de la location en cours sous peine de s'exposer à des poursuites pour détournement de voiture compte de 0 heure à 24 heures et toute journée commencée est dûé en entier.";
}private String getArticle7Text() {
    return "Le locataire s'interdit formellement d'abandonner le véhicule.\n" +
"En cas d'impossibilité matérielle celle ci sera rapatriée aux frais et par soins du locataire, la location restant dûe jusqu'au retour du véhicule.";
}private String getArticle8Text() {
    return "Le locataire remettra, dés la fin de la location et à la rentrée de la voiture la carte grise et tous les papiers nécessaires à sa circulation faute de quoi, ces pièces étant indispensables à de nouvelles locations. la location continuera à être facturée aux prix initial jusqu'à leur remise à la société. En cas de perte de ses papiers le locataire devra acquitter le montant des frais du duplicata.";
}private String getArticle9Text() {
    return "Le locataire demeure seul responsable des amendes, contravention et procès-verbaux établis contre lui et de toute personnelle.";
}private String getArticle10Text() {
    return "De convention expresse et en cas de contestation quelconque,letribunalrégional d'Agadirseraseul compé- tant, les frais de timbre et d'enregistrement restant à la charge du locataire.";
}
private String getArticle11Text() {
    return "Pendant la durée de la location, le locataire sera responsable de tous délai ou contravention relevés à son encontre.";
}
private String getArticle5Text() {
    return "Le locataire est assuré pour les risques suivants:\n\n" +
           "- Le vol et incendie du véhicule loué, à l'exclusion des vêtements et objets personnels\n" +
           "- Les dommages causés aux tiers\n\n" +
           "Le locataire s'engage à déclarer au loueur, dans les 48 heures, tout accident, vol ou incendie, même partiel, sous peine d'être déchu du bénéfice de l'assurance. Sa déclaration doit mentionner:\n" +
           "- Les circonstances\n- La date, le lieu et l'heure\n- Le numéro et nom de l'agent\n- Les coordonnées des témoins\n\n" +
           "Il devra joindre à cette déclaration tout rapport de police ou constat d'huissier. Il ne devra en aucun cas discuter la responsabilité ni traiter directement avec des tiers.\n\n" +
           "En cas d'immobilisation du véhicule, une indemnité de 200 DH par jour sera due après le délai initial de location. Le loueur décline toute responsabilité pour les accidents causés par un conducteur sans permis valide ou avec un permis de moins de 6 mois.";
}
}
