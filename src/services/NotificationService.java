/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;
import dao.NotificationDAO;
import dao.VoitureDAO;
import dao.SortieDAO;
import models.Notification;
import models.User;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import services.SoundPlayer;
/**
 *
 * @author samsung
 */
public class NotificationService {
    private NotificationDAO notificationDAO;
    private VoitureDAO voitureDAO;
    private SortieDAO sortieDAO;
    private boolean soundEnabled = true;

    public NotificationService() throws SQLException {
        this.notificationDAO = new NotificationDAO();
        this.voitureDAO = new VoitureDAO();
        this.sortieDAO = new SortieDAO();
        
        
    }
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        System.out.println("Notification sounds " + (enabled ? "enabled" : "disabled"));
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    private void playNotificationSoundIfEnabled() {
        if (soundEnabled) {
            SoundPlayer.playNotificationSound();
        }
    }
    
    // Generate notifications based on various triggers
    public void generateMaintenanceNotifications(int userId) throws SQLException {
        List<String> maintenanceAlerts = voitureDAO.getMaintenanceAlertsSQL();
        
        boolean hasNotifications = !maintenanceAlerts.isEmpty();
        
        for (String alert : maintenanceAlerts) {
            Notification notification = new Notification(
                userId,
                "Maintenance Requise",
                alert,
                "warning"
            );
            notification.setActionUrl("/vehicles");
            notificationDAO.createNotification(notification);
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    public void generateDocumentExpiryNotifications(int userId) throws SQLException {
        List<String> expiryAlerts = voitureDAO.getDocumentExpiryAlertsSQL();
        
        boolean hasNotifications = !expiryAlerts.isEmpty();
        
        for (String alert : expiryAlerts) {
            Notification notification = new Notification(
                userId,
                "Document Expirant",
                alert,
                "danger"
            );
            notification.setActionUrl("/contracts");
            notificationDAO.createNotification(notification);
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    public void generateContractNotifications(int userId) throws SQLException {
        List<String> contractAlerts = sortieDAO.getContractAlerts();
        
        boolean hasNotifications = !contractAlerts.isEmpty();
        
        for (String alert : contractAlerts) {
            Notification notification = new Notification(
                userId,
                "Contrat Important",
                alert,
                "info"
            );
            notification.setActionUrl("/contracts");
            notificationDAO.createNotification(notification);
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    public void generateRevenueNotifications(int userId) throws SQLException {
        double monthlyRevenue = sortieDAO.getMonthlyRevenue();
        double previousRevenue = sortieDAO.getPreviousMonthRevenue();
        
        boolean hasNotifications = false;
        
        // Avoid division by zero and handle first month scenario
        if (previousRevenue > 0 && monthlyRevenue > previousRevenue * 1.2) {
            double increasePercentage = ((monthlyRevenue - previousRevenue) / previousRevenue) * 100;
            Notification notification = new Notification(
                userId,
                "Revenu Exceptionnel",
                "Vos revenus ont augmenté de " + 
                String.format("%.1f", increasePercentage) + 
                "% ce mois ! Revenu actuel: " + String.format("%.2f", monthlyRevenue) +
                " vs précédent: " + String.format("%.2f", previousRevenue),
                "success"
            );
            notification.setActionUrl("/alerts");
            notificationDAO.createNotification(notification);
            hasNotifications = true;
            
        } else if (previousRevenue == 0 && monthlyRevenue > 0) {
            // First month with revenue
            Notification notification = new Notification(
                userId,
                "Premier Revenu",
                "Premier mois de revenus enregistré: " + 
                String.format("%.2f", monthlyRevenue),
                "success"
            );
            notification.setActionUrl("/alerts");
            notificationDAO.createNotification(notification);
            hasNotifications = true;
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    // Add this method to test notifications
    public void testNotificationGeneration(int userId) throws SQLException {
        boolean hasNotifications = false;
        
        // Test all notification types
        List<String> maintenanceAlerts = voitureDAO.getMaintenanceAlertsSQL();
        if (!maintenanceAlerts.isEmpty()) hasNotifications = true;
        generateMaintenanceNotifications(userId);
        
        List<String> expiryAlerts = voitureDAO.getDocumentExpiryAlertsSQL();
        if (!expiryAlerts.isEmpty()) hasNotifications = true;
        generateDocumentExpiryNotifications(userId);
        
        List<String> contractAlerts = sortieDAO.getContractAlerts();
        if (!contractAlerts.isEmpty()) hasNotifications = true;
        generateContractNotifications(userId);
        
        double monthlyRevenue = sortieDAO.getMonthlyRevenue();
        double previousRevenue = sortieDAO.getPreviousMonthRevenue();
        if ((previousRevenue > 0 && monthlyRevenue > previousRevenue * 1.2) || 
            (previousRevenue == 0 && monthlyRevenue > 0)) {
            hasNotifications = true;
        }
        generateRevenueNotifications(userId);
        
        generateDailySummaryNotification(userId);
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    public void generateDailySummaryNotification(int userId) throws SQLException {
        int activeContracts = sortieDAO.getActiveContractsCount();
        int maintenanceCount = voitureDAO.getMaintenanceAlertsCount();
        int unreadNotifications = notificationDAO.getUnreadCount(userId);
        
        String summaryMessage = String.format(
            "Aujourd'hui: %d contrats actifs, %d alertes maintenance, %d notifications non lues",
            activeContracts, maintenanceCount, unreadNotifications
        );
        
        // Delete any existing daily summary to avoid duplicates
        notificationDAO.deleteNotificationsByTitle(userId, "Résumé Quotidien");
        
        Notification notification = new Notification(
            userId,
            "Résumé Quotidien",
            summaryMessage,
            "info"
        );
        notification.setActionUrl("/dashboard");
        notificationDAO.createNotification(notification);
        
        // Always play sound for daily summary as it's always created
        playNotificationSoundIfEnabled();
    }

    // System-wide notifications
    public void createSystemNotification(String title, String message, String type) throws SQLException {
        Notification notification = new Notification(
            0, // 0 could represent system/user for all users
            title,
            message,
            type
        );
        notificationDAO.createNotification(notification);
        
        // Play notification sound
        playNotificationSoundIfEnabled();
    }
    
    // User-specific notifications
    public void createUserNotification(int userId, String title, String message, String type, String actionUrl) throws SQLException {
        Notification notification = new Notification(
            userId,
            title,
            message,
            type
        );
        notification.setActionUrl(actionUrl);
        notificationDAO.createNotification(notification);
        
        // Play notification sound
        playNotificationSoundIfEnabled();
    }
    
    ////-----------------
    public void generateDashboardSummaryNotifications(int userId) throws SQLException {
        notificationDAO.deleteSummaryNotifications(userId);
        
        boolean hasNotifications = false;
        
        // Check if any notifications will be created
        int rentedVehicles = sortieDAO.getRentedVehiclesCount();
        int reservedVehicles = sortieDAO.getReservedVehiclesCount();
        int availableVehicles = sortieDAO.getAvailableVehiclesCount();
        int maintenanceAlerts = voitureDAO.getMaintenanceAlertsCount();
        int expiringDocuments = voitureDAO.getExpiringDocumentsCount();
        double monthlyRevenue = sortieDAO.getMonthlyRevenue();
        
        if (rentedVehicles > 0 || reservedVehicles > 0 || availableVehicles > 0 || 
            maintenanceAlerts > 0 || expiringDocuments > 0 || monthlyRevenue > 0) {
            hasNotifications = true;
        }
        
        generateVehicleStatusSummary(userId);
        generateMaintenanceAlertsSummary(userId);
        generateRevenueSummary(userId);
        generateDailySummaryNotification(userId);
        generateUpcomingReservationsNotifications(userId);
        generateUpcomingReturnsNotifications(userId);
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
        
        // Debug output
        List<Notification> notifications = notificationDAO.getUserNotifications(userId, 10);
    }

    private void generateVehicleStatusSummary(int userId) throws SQLException {
        // Get vehicle counts from DashboardPanel data
        int rentedVehicles = sortieDAO.getRentedVehiclesCount();
        int reservedVehicles = sortieDAO.getReservedVehiclesCount();
        int availableVehicles = sortieDAO.getAvailableVehiclesCount();
        
        // Create notifications for rented vehicles
        if (rentedVehicles > 0) {
            createSummaryNotification(userId, "location ", rentedVehicles, 
                "véhicules actuellement en location");
        }
        
        // Create notifications for reserved vehicles
        if (reservedVehicles > 0) {
            createSummaryNotification(userId, "réservation", reservedVehicles, 
                "véhicules réservés");
        }
        
        // Create notification for available vehicles (optional)
        if (availableVehicles > 0) {
            createSummaryNotification(userId, "disponible", availableVehicles, 
                "véhicules disponibles à la location");
        }
    }

    private void generateMaintenanceAlertsSummary(int userId) throws SQLException {
        // Get maintenance alerts count
        int maintenanceAlerts = voitureDAO.getMaintenanceAlertsCount();
        int expiringDocuments = voitureDAO.getExpiringDocumentsCount();
        
        // Create maintenance alerts notification
        if (maintenanceAlerts > 0) {
            createSummaryNotification(userId, "maintenance", maintenanceAlerts, 
                "alertes de maintenance nécessitent attention");
        }
        
        // Create document expiry notification
        if (expiringDocuments > 0) {
            createSummaryNotification(userId, "documents", expiringDocuments, 
                "documents expirent bientôt");
        }
    }

    private void generateRevenueSummary(int userId) throws SQLException {
        // Get revenue data
        double monthlyRevenue = sortieDAO.getMonthlyRevenue();
        int activeContracts = sortieDAO.getActiveContractsCount();
        
        // Create revenue notification
        if (monthlyRevenue > 0) {
            String revenueMessage = String.format("Revenu mensuel: %.0f MAD (%d contrats actifs)", 
                monthlyRevenue, activeContracts);
            createRevenueNotification(userId, revenueMessage);
        }
    }
    
    private void createSummaryNotification(int userId, String type, int count, String message) {
        String title = getTitleForType(type);
        String fullMessage = count + " " + message;
        
        Notification notification = new Notification(userId, title, fullMessage, getNotificationType(type));
        notification.setActionUrl(getActionUrlForType(type));
        
        try {
            notificationDAO.createNotification(notification);
        } catch (SQLException e) {
            System.err.println("Error creating summary notification: " + e.getMessage());
        }
    }

    private void createRevenueNotification(int userId, String message) {
        Notification notification = new Notification(
            userId,
            "Revenus Mensuels",
            message,
            "success"
        );
        notification.setActionUrl("/dashboard");
        
        try {
            notificationDAO.createNotification(notification);
        } catch (SQLException e) {
            System.err.println("Error creating revenue notification: " + e.getMessage());
        }
    }

    private String getTitleForType(String type) {
        switch (type) {
            case "location": return "Véhicules en Location";
            case "réservation": return "Véhicules Réservés";
            case "disponible": return "Véhicules Disponibles";
            case "maintenance": return "Alertes Maintenance";
            case "documents": return "Documents Expirants";
            case "reservation_imminente": return "Réservation Imminente";
            case "retour_imminent": return "Retour Imminent";
            case "revenue": return "Revenus Mensuels";
            default: return "Information";
        }
    }

    private String getNotificationType(String type) {
        switch (type) {
            case "maintenance": return "warning";
            case "documents": return "danger";
            default: return "info";
        }
    }

    private String getActionUrlForType(String type) {
        switch (type) {
            case "location": case "réservation": case "disponible": return "/vehicles";
            case "maintenance": return "/alerts";
            case "documents": return "/contrats";
            default: return "/dashboard";
        }
    }

    private void generateUpcomingReservationsNotifications(int userId) throws SQLException {
        // Get reservations starting in the next 24-48 hours
        List<Map<String, Object>> upcomingReservations = sortieDAO.getReservationsStartingSoon();
        
        boolean hasNotifications = !upcomingReservations.isEmpty();
        
        for (Map<String, Object> reservation : upcomingReservations) {
            String client = (String) reservation.get("client");
            String plaque = (String) reservation.get("plaque");
            String marque = (String) reservation.get("marque");
            String modele = (String) reservation.get("modele");
            Date dateDebut = (Date) reservation.get("date_debut");
            int hoursUntil = (Integer) reservation.get("hours_until");
            
            String message;
            if (hoursUntil <= 24) {
                message = String.format("Réservation de %s commence DEMAIN (%s %s - %s)",
                    client, marque, modele, plaque);
            } else {
                message = String.format("Réservation de %s commence dans %d heures (%s %s - %s)",
                    client, hoursUntil, marque, modele, plaque);
            }
            
            createReservationNotification(userId, message, dateDebut);
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }
    
    private void generateUpcomingReturnsNotifications(int userId) throws SQLException {
        // Get vehicles returning in the next 24-48 hours
        List<Map<String, Object>> upcomingReturns = sortieDAO.getVehiclesReturningSoon();
        
        boolean hasNotifications = !upcomingReturns.isEmpty();
        
        for (Map<String, Object> rental : upcomingReturns) {
            String client = (String) rental.get("client");
            String plaque = (String) rental.get("plaque");
            String marque = (String) rental.get("marque");
            String modele = (String) rental.get("modele");
            Date dateRetour = (Date) rental.get("date_retour");
            int hoursUntil = (Integer) rental.get("hours_until");
            
            String message;
            if (hoursUntil <= 24) {
                message = String.format("Véhicule de %s doit retourner DEMAIN (%s %s - %s)",
                    client, marque, modele, plaque);
            } else {
                message = String.format("Véhicule de %s doit retourner dans %d heures (%s %s - %s)",
                    client, hoursUntil, marque, modele, plaque);
            }
            
            createReturnNotification(userId, message, dateRetour);
        }
        
        // Play sound only if there were notifications created
        if (hasNotifications) {
            playNotificationSoundIfEnabled();
        }
    }

    private void createReservationNotification(int userId, String message, Date startDate) {
        Notification notification = new Notification(
            userId,
            getTitleForType("reservation_imminente"),
            message,
            "warning"
        );
        notification.setActionUrl("/sorties");
        
        try {
            notificationDAO.createNotification(notification);
        } catch (SQLException e) {
            System.err.println("Error creating reservation notification: " + e.getMessage());
        }
    }

    private void createReturnNotification(int userId, String message, Date returnDate) {
        Notification notification = new Notification(
            userId,
            getTitleForType("retour_imminent"),
            message,
            "danger"
        );
        notification.setActionUrl("/contracts");
        
        try {
            notificationDAO.createNotification(notification);
        } catch (SQLException e) {
            System.err.println("Error creating return notification: " + e.getMessage());
        }
    }
    
    // Add a method to test sound only
    public void testSound() {
        playNotificationSoundIfEnabled();
    }
}
