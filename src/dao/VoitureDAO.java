/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author samsung
 */
import models.Voiture;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public class VoitureDAO {
    // In VoitureDAO.java
public static List<Voiture> getAllVoitures() throws SQLException {
    List<Voiture> voitures = new ArrayList<>();
    String sql = "SELECT * FROM voitures";
    
    try (Connection conn = DBConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        while (rs.next()) {
            Voiture v = new Voiture();
            v.setId(rs.getInt("id"));
            v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            v.setMarque(rs.getString("marque"));
            v.setModele(rs.getString("modele"));
            v.setAnnee(rs.getInt("annee"));
            v.setCouleur(rs.getString("couleur"));
            v.setKilometrage(rs.getInt("kilometrage"));
            v.setDernierVidange(rs.getInt("dernier_vidange_km"));
            v.setCarburant(rs.getString("carburant"));
            v.setStatut(rs.getString("statut"));
            v.setPrixJour(rs.getDouble("prixJour"));
            v.setNotes(rs.getString("notes"));
            // Load control technique dates - THIS IS WHAT'S MISSING
            java.sql.Date dernierControle = rs.getDate("dernier_controle_technique");
            if (!rs.wasNull()) {
                v.setDernierControleTechnique(new Date(dernierControle.getTime()));
            }
            
            java.sql.Date prochainControle = rs.getDate("prochain_controle_technique");
            if (!rs.wasNull()) {
                v.setProchainControleTechnique(new Date(prochainControle.getTime()));
            }
            
            // Load observations
            v.setObservationsControle(rs.getString("observations_controle"));
            voitures.add(v);
        }
    }
    return voitures;
}

public static void addVoiture(Voiture v) throws SQLException {
    String sql = "INSERT INTO voitures (plaque_immatriculation, marque, modele, annee, couleur, kilometrage, dernier_vidange_km, carburant, statut, prixJour, notes) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, v.getPlaqueImmatriculation());
        stmt.setString(2, v.getMarque());
        stmt.setString(3, v.getModele());
        stmt.setInt(4, v.getAnnee());
        stmt.setString(5, v.getCouleur());
        stmt.setInt(6, v.getKilometrage());
        stmt.setInt(7, v.getDernierVidange());
        stmt.setString(8, v.getCarburant());
        stmt.setString(9, v.getStatut());
        stmt.setDouble(10, v.getPrixJour());
        stmt.setString(11, v.getNotes());
        
        stmt.executeUpdate();
    }
}
    public static List<Voiture> listerVoitures() throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String sql = "SELECT * FROM voitures";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Voiture v = new Voiture();
                v.setId(rs.getInt("id"));
                v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
                v.setMarque(rs.getString("marque"));
                v.setModele(rs.getString("modele"));
                v.setAnnee(rs.getInt("annee"));
                v.setCouleur(rs.getString("couleur"));
                v.setKilometrage(rs.getInt("kilometrage"));
                v.setDernierVidange(rs.getInt("dernier_vidange_km"));
                voitures.add(v);
            }
        }
        return voitures;
    }

    // Update
    public static void modifierVoiture(String oldPlaque, Voiture newData) throws SQLException {
    String sql = "UPDATE voitures SET plaque_immatriculation=?, marque=?, modele=?, annee=?, couleur=?, " +
                 "kilometrage=?, dernier_vidange_km=?, carburant=?, statut=?, prixJour=?, notes=? " +
                 "WHERE plaque_immatriculation=?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, newData.getPlaqueImmatriculation());
        stmt.setString(2, newData.getMarque());
        stmt.setString(3, newData.getModele());
        stmt.setInt(4, newData.getAnnee());
        stmt.setString(5, newData.getCouleur());
        stmt.setInt(6, newData.getKilometrage());
        stmt.setInt(7, newData.getDernierVidange());
        stmt.setString(8, newData.getCarburant());
        stmt.setString(9, newData.getStatut());
        stmt.setDouble(10, newData.getPrixJour());
        stmt.setString(11, newData.getNotes());
        stmt.setString(12, oldPlaque);
        
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected == 0) {
            throw new SQLException("Aucune voiture modifiée. Vérifiez la plaque d'immatriculation : " + oldPlaque);
        }
    }
}
    
    
    public static List<Voiture> searchVoitures(String keyword) throws SQLException {
    List<Voiture> results = new ArrayList<>();
    String sql = "SELECT * FROM voitures WHERE plaque_immatriculation LIKE ? OR marque LIKE ? OR modele LIKE ? OR couleur LIKE ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        String likeParam = "%" + keyword + "%";
        stmt.setString(1, likeParam);
        stmt.setString(2, likeParam);
        stmt.setString(3, likeParam);
        stmt.setString(4, likeParam);
        
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            Voiture v = new Voiture();
            v.setId(rs.getInt("id"));
            v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            v.setMarque(rs.getString("marque"));
            v.setModele(rs.getString("modele"));
            v.setAnnee(rs.getInt("annee"));
            v.setCouleur(rs.getString("couleur"));
            v.setKilometrage(rs.getInt("kilometrage"));
            v.setDernierVidange(rs.getInt("dernier_vidange_km"));
            v.setCarburant(rs.getString("carburant"));
            v.setStatut(rs.getString("statut"));
            v.setPrixJour(rs.getDouble("prixJour"));
            v.setNotes(rs.getString("notes"));
            results.add(v);
        }
    }
    return results;
}
    // Delete
    public static void supprimerVoiture(String plaque) throws SQLException {
    Connection conn = null;
    try {
        conn = DBConnection.getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        // First get the car ID
        Voiture voiture = getVoitureByPlaque(plaque);
        int voitureId = voiture.getId();
        
        // Delete from related tables first (foreign key constraints)
        
        // 1. Delete from sorties (rentals/reservations)
        String deleteSortiesSql = "DELETE FROM sorties WHERE voiture_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteSortiesSql)) {
            stmt.setInt(1, voitureId);
            stmt.executeUpdate();
        }
        
        // 2. Delete from contrats (contracts)
        String deleteContratsSql = "DELETE FROM contrats WHERE voiture_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteContratsSql)) {
            stmt.setInt(1, voitureId);
            stmt.executeUpdate();
        }
        
        // 3. Finally delete the car itself from voitures
        String deleteVoitureSql = "DELETE FROM voitures WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteVoitureSql)) {
            stmt.setInt(1, voitureId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("La suppression a échoué, aucune voiture trouvée avec cette plaque");
            }
        }
        
        conn.commit(); // Commit transaction
        
    } catch (SQLException e) {
        if (conn != null) {
            conn.rollback(); // Rollback on error
        }
        throw e;
    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                // Log error
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
    private static Map<Integer, Boolean> availabilityCache = new ConcurrentHashMap<>();
    public void clearAvailabilityCache(int voitureId) {
    availabilityCache.remove(voitureId);
    System.out.println("Cleared cache for voiture ID: " + voitureId);
}
    public static Voiture getVoitureByPlaque(String plaque) throws SQLException {
    String sql = "SELECT * FROM voitures WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, plaque);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            Voiture v = new Voiture();
            v.setId(rs.getInt("id"));
            v.setPlaqueImmatriculation(plaque);
            v.setMarque(rs.getString("marque"));
            v.setModele(rs.getString("modele"));
            v.setAnnee(rs.getInt("annee"));
            v.setCouleur(rs.getString("couleur"));
            v.setKilometrage(rs.getInt("kilometrage"));
            v.setDernierVidange(rs.getInt("dernier_vidange_km"));
            v.setCarburant(rs.getString("carburant"));
            v.setStatut(rs.getString("statut"));
            v.setPrixJour(rs.getDouble("prixJour"));
            v.setNotes(rs.getString("notes"));
            return v;
        }
    }
    throw new SQLException("Véhicule non trouvé");
}

    // Search
    public static List<Voiture> rechercherVoitures(String searchText) throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String sql = "SELECT * FROM voitures WHERE plaque_immatriculation LIKE ? OR marque LIKE ? OR modele LIKE ? OR annee LIKE ? OR couleur LIKE ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeParam = "%" + searchText + "%";
            stmt.setString(1, likeParam);
            stmt.setString(2, likeParam);
            stmt.setString(3, likeParam);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Voiture v = new Voiture();
                v.setId(rs.getInt("id"));
                v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
                v.setMarque(rs.getString("marque"));
                v.setModele(rs.getString("modele"));
                v.setAnnee(rs.getInt("annee"));
                v.setCouleur(rs.getString("couleur"));
                v.setKilometrage(rs.getInt("kilometrage"));
                v.setDernierVidange(rs.getInt("dernier_vidange_km"));
                voitures.add(v);
            }
        }
        return voitures;
    }
    public static void mettreAJourVidange(String plaque) throws SQLException {
    // This updates only the dernier_vidange_km column
    // prochain_vidange_km will auto-calculate as dernier_vidange_km + 10000
    String sql = "UPDATE voitures SET dernier_vidange_km = kilometrage WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, plaque);
        stmt.executeUpdate();
    }
}
    public static List<Voiture> getAllVoituresWithDetails() throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String query = "SELECT id, plaque_immatriculation, marque, modele FROM voitures";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Voiture v = new Voiture();
                v.setId(rs.getInt("id"));
                v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
                v.setMarque(rs.getString("marque"));
                v.setModele(rs.getString("modele"));
                voitures.add(v);
            }
        }
        return voitures;
    }
    
    // Get car ID by license plate
    public static int getVoitureIdByImmatriculation(String immatriculation) throws SQLException {
        String query = "SELECT id FROM voitures WHERE plaque_immatriculation = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, immatriculation);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("id") : -1;
        }
    }

public static int getCurrentKilometrage(String immatriculation) throws SQLException {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(
             "SELECT kilometrage FROM voitures WHERE plaque_immatriculation = ?")) {
        
        stmt.setString(1, immatriculation);
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getInt("kilometrage") : -1;
    }
}
// In VoitureDAO.java
public static Voiture getVoitureById(int id) throws SQLException {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(
             "SELECT * FROM voitures WHERE id = ?");
         ResultSet rs = stmt.executeQuery()) {
        
        stmt.setInt(1, id);
        
        if (rs.next()) {
            Voiture v = new Voiture();
            v.setId(id);
            v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            v.setMarque(rs.getString("marque"));
            v.setModele(rs.getString("modele"));
            v.setAnnee(rs.getInt("annee"));
            v.setCouleur(rs.getString("couleur"));
            v.setKilometrage(rs.getInt("kilometrage"));
            v.setDernierVidange(rs.getInt("dernier_vidange_km"));
            v.setCarburant(rs.getString("carburant"));
            v.setStatut(rs.getString("statut"));
            v.setPrixJour(rs.getDouble("prixJour"));
            v.setNotes(rs.getString("notes"));
            return v;
        }
        return null;
    }
}
// In VoitureDAO.java
public static Voiture getVoitureByImmatriculation(String immatriculation) throws SQLException {
    String query = "SELECT id, immatriculation FROM voitures WHERE plaque_immatriculation LIKE ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {
        
        stmt.setString(1, "%" + immatriculation + "%");
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            Voiture v = new Voiture();
            v.setId(rs.getInt("id"));
            v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            return v;
        }
        return null;
    }
}
public static void updateDernierChangementPneus(String immatriculation, java.sql.Date date) throws SQLException {
    String sql = "UPDATE voitures SET dernier_changement_pneus = ? WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setDate(1, date);
        stmt.setString(2, immatriculation);
        stmt.executeUpdate();
    }
}
public static int getProchainChangementPneusKm(String plaqueImmatriculation) throws SQLException {
    String sql = "SELECT prochain_changement_pneus_km FROM voitures WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, plaqueImmatriculation);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("prochain_changement_pneus_km");
        }
        throw new SQLException("Prochain changement pneus non trouvé");
    }
}
// When adding a new car
public static void setInitialPneusAlert(String plaque, int currentKm) throws SQLException {
    int nextChange = currentKm + 20000; // First alert at 20,000 km
    String sql = "UPDATE voitures SET prochain_changement_pneus_km = ? WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, nextChange);
        pstmt.setString(2, plaque);
        pstmt.executeUpdate();
    }
}

// When marking tires as changed
public static void mettreAJourPneus(String plaqueImmatriculation) throws SQLException {
    // Get current mileage first
    int currentKm = getKilometrage(plaqueImmatriculation);
    
    String sql = """
        UPDATE voitures 
        SET dernier_changement_pneus_km = ?,
            prochain_changement_pneus_km = ? + 20000
        WHERE plaque_immatriculation = ?""";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, currentKm);
        pstmt.setInt(2, currentKm);
        pstmt.setString(3, plaqueImmatriculation);
        pstmt.executeUpdate();
    }
}

/**
 * Alternative method using vehicle ID instead of plate
 * @param voitureId The vehicle ID
 * @return true if update was successful
 * @throws SQLException If database error occurs
 */
public static boolean marquerPneusCommeFaits(int voitureId) throws SQLException {
    String sql = """
        UPDATE voitures 
        SET dernier_changement_pneus_km = kilometrage,
            prochain_changement_pneus_km = kilometrage + 40000
        WHERE id = ?""";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, voitureId);
        return pstmt.executeUpdate() > 0;
    }
}
public static void updateProchainChangementPneus(String immatriculation, java.sql.Date date) throws SQLException {
    String sql = "UPDATE voitures SET prochain_changement_pneus = ? WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setDate(1, date);
        stmt.setString(2, immatriculation);
        stmt.executeUpdate();
    }
}
// Get current tire change information
public static int[] getPneusInfo(String plaque) throws SQLException {
    String sql = "SELECT kilometrage, dernier_changement_pneus_km, prochain_changement_pneus_km " +
                 "FROM voitures WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, plaque);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            return new int[]{
                rs.getInt("kilometrage"),
                rs.getInt("dernier_changement_pneus_km"),
                rs.getInt("prochain_changement_pneus_km")
            };
        }
        throw new SQLException("Véhicule non trouvé");
    }
}

// Update tire change information
public static void updatePneus(String plaque) throws SQLException {
    int[] info = getPneusInfo(plaque);
    int currentKm = info[0];
    int nextChangeKm = currentKm + 40000; // Next change in 20,000 km
    
    String sql = "UPDATE voitures SET " +
                 "dernier_changement_pneus_km = ?, " +
                 "prochain_changement_pneus_km = ? " +
                 "WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, currentKm);
        pstmt.setInt(2, nextChangeKm);
        pstmt.setString(3, plaque);
        
        int updated = pstmt.executeUpdate();
        if (updated == 0) {
            throw new SQLException("Échec de la mise à jour");
        }
    }
}
//-----------------------------------
public static boolean vehicleExists(String plaque) throws SQLException {
    String sql = "SELECT COUNT(*) FROM voitures WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, plaque);
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }
}
public static int getKilometrage(String plaque) throws SQLException {
    String sql = "SELECT kilometrage FROM voitures WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, plaque);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("kilometrage");
        }
        throw new SQLException("Véhicule non trouvé pour la plaque: " + plaque);
    }
}

public static int getProchainVidangeKm(String plaque) throws SQLException {
    String sql = "SELECT prochain_vidange_km FROM voitures WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, plaque);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("prochain_vidange_km");
        }
        throw new SQLException("Véhicule non trouvé");
    }
}
public static int getVehicleIdByPlate(String plaque) throws SQLException {
    String sql = "SELECT id FROM voitures WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, plaque);
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getInt("id") : -1;
    }
}
//-------------SortieVoiture----------------

// In VoitureDAO.java
// In VoitureDAO.java
public static void updateControleTechnique(String plaque, Date controleDate) throws SQLException {
    String sql = "UPDATE voitures " +
                 "SET dernier_controle_technique = ?, " +
                 "prochain_controle_technique = DATE_ADD(?, INTERVAL 6 MONTH) " +
                 "WHERE immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setDate(1, new java.sql.Date(controleDate.getTime()));
        stmt.setDate(2, new java.sql.Date(controleDate.getTime()));
        stmt.setString(3, plaque);
        stmt.executeUpdate();
    }
}
public boolean isAvailableForRental(int voitureId, Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? AND " +
                     "((date_debut <= ? AND date_retour >= ?) OR " +
                     "(date_debut BETWEEN ? AND ?) OR " +
                     "(date_retour BETWEEN ? AND ?)) AND " +
                     "is_reservation = false";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, voitureId);
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            stmt.setTimestamp(3, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(4, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(5, new Timestamp(endDate.getTime()));
            stmt.setTimestamp(6, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(7, new Timestamp(endDate.getTime()));
            
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) == 0;
        }
    }
public boolean hasOnlyFutureReservations(int voitureId, Date startDate, Date endDate) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? AND " +
               "((date_retour > ? AND date_debut < ?) AND " +
               "(is_reservation = true AND date_debut > ?))";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, voitureId);
        pstmt.setDate(2, new java.sql.Date(startDate.getTime()));
        pstmt.setDate(3, new java.sql.Date(endDate.getTime()));
        pstmt.setDate(4, new java.sql.Date(new Date().getTime()));
        
        ResultSet rs = pstmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }
}
public boolean hasActiveRental(int voitureId, Date startDate, Date endDate) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? " +
               "AND is_reservation = false " +
               "AND est_annule = false " +  // Exclude canceled rentals
               "AND (" +
               // Case 1: Existing rental completely contains new period
               "(date_sortie <= ? AND (date_retour IS NULL OR date_retour >= ?)) OR " +
               // Case 2: New period completely contains existing rental
               "(date_sortie >= ? AND date_retour <= ?) OR " +
               // Case 3: Existing rental starts before but ends during new period
               "(date_sortie <= ? AND date_retour > ?) OR " +
               // Case 4: Existing rental starts during but ends after new period
               "(date_sortie < ? AND date_retour >= ?)" +
               ")";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, voitureId);
        
        // Parameters for all cases
        pstmt.setDate(2, new java.sql.Date(startDate.getTime()));  // Case 1 start
        pstmt.setDate(3, new java.sql.Date(endDate.getTime()));    // Case 1 end
        pstmt.setDate(4, new java.sql.Date(startDate.getTime()));  // Case 2 start
        pstmt.setDate(5, new java.sql.Date(endDate.getTime()));    // Case 2 end
        pstmt.setDate(6, new java.sql.Date(startDate.getTime()));  // Case 3 start
        pstmt.setDate(7, new java.sql.Date(startDate.getTime()));  // Case 3 end
        pstmt.setDate(8, new java.sql.Date(endDate.getTime()));    // Case 4 start
        pstmt.setDate(9, new java.sql.Date(endDate.getTime()));    // Case 4 end
        
        ResultSet rs = pstmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }
}
public boolean hasOverlappingReservation(int voitureId, Date startDate, Date endDate) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? AND is_reservation = true " +
                 "AND ((date_debut BETWEEN ? AND ?) OR (date_retour BETWEEN ? AND ?) " +
                 "OR (date_debut <= ? AND date_retour >= ?))";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, voitureId);
        stmt.setTimestamp(2, new Timestamp(startDate.getTime()));
        stmt.setTimestamp(3, new Timestamp(endDate.getTime()));
        stmt.setTimestamp(4, new Timestamp(startDate.getTime()));
        stmt.setTimestamp(5, new Timestamp(endDate.getTime()));
        stmt.setTimestamp(6, new Timestamp(startDate.getTime()));
        stmt.setTimestamp(7, new Timestamp(endDate.getTime()));
        
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }
}
public boolean isBeforeAllReservations(int voitureId, Date endDate) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? " +
               "AND is_reservation = true " +
               "AND date_debut <= ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, voitureId);
        pstmt.setDate(2, new java.sql.Date(endDate.getTime()));
        
        ResultSet rs = pstmt.executeQuery();
        return rs.next() && rs.getInt(1) == 0;
    }
}
 public boolean isAvailableForReservation(int voitureId, Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? AND " +
                     "((date_debut <= ? AND date_retour >= ?) OR " +
                     "(date_debut BETWEEN ? AND ?) OR " +
                     "(date_retour BETWEEN ? AND ?))";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, voitureId);
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            stmt.setTimestamp(3, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(4, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(5, new Timestamp(endDate.getTime()));
            stmt.setTimestamp(6, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(7, new Timestamp(endDate.getTime()));
            
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) == 0;
        }
    }


public Date getFirstReservationDate(int voitureId) throws SQLException {
    String sql = "SELECT MIN(date_debut) FROM sorties WHERE voiture_id = ? AND is_reservation = true AND date_debut > ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, voitureId);
        stmt.setTimestamp(2, new Timestamp(new Date().getTime()));
        
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getTimestamp(1) : null;
    }
}
public boolean isAvailable(int voitureId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties WHERE voiture_id = ? "
               + "AND (date_retour > NOW() OR is_reservation = true)";
    
    try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, voitureId);
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) == 0;
    }
}
public static void updateControleTechnique(Voiture voiture) throws SQLException {
    String sql = "UPDATE voitures SET dernier_controle_technique = ?, prochain_controle_technique = ?, observations_controle = ? WHERE id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        // Set dernier_controle_technique
        if (voiture.getDernierControleTechnique() != null) {
            stmt.setDate(1, new java.sql.Date(voiture.getDernierControleTechnique().getTime()));
        } else {
            stmt.setNull(1, java.sql.Types.DATE);
        }
        
        // Set prochain_controle_technique
        if (voiture.getProchainControleTechnique() != null) {
            stmt.setDate(2, new java.sql.Date(voiture.getProchainControleTechnique().getTime()));
        } else {
            stmt.setNull(2, java.sql.Types.DATE);
        }
        
        // Set observations_controle (handle null values)
        if (voiture.getObservationsControle() != null && !voiture.getObservationsControle().isEmpty()) {
            stmt.setString(3, voiture.getObservationsControle());
        } else {
            stmt.setNull(3, java.sql.Types.VARCHAR);
        }
        
        stmt.setInt(4, voiture.getId());
        stmt.executeUpdate();
    }
}
//for controll
public Voiture getVoitureByIdControll(int id) throws SQLException {
    String sql = "SELECT id, plaque_immatriculation, marque, modele, dernier_controle_technique,observations_controle FROM voitures WHERE id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            Voiture v = new Voiture();
            v.setId(rs.getInt("id"));
            v.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));  // Correct column name
            v.setMarque(rs.getString("marque"));
            v.setModele(rs.getString("modele"));
            v.setDernierControleTechnique(rs.getDate("dernier_controle_technique"));
            v.setObservationsControle(rs.getString("observations_controle"));
            return v;
        }
    }
    return null;
}
public static void mettreAJourControleTechnique(String plaqueImmatriculation) throws SQLException {
    String sql = """
        UPDATE voitures 
        SET dernier_controle_technique = prochain_controle_technique,
            prochain_controle_technique = DATE_ADD(prochain_controle_technique, INTERVAL 6 MONTH)
        WHERE plaque_immatriculation = ?""";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, plaqueImmatriculation);
        pstmt.executeUpdate();
    }
}
public static Date getProchainControleTechnique(String plaqueImmatriculation) throws SQLException {
    String sql = "SELECT prochain_controle_technique FROM voitures WHERE plaque_immatriculation = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, plaqueImmatriculation);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDate("prochain_controle_technique");
            }
        }
    }
    throw new SQLException("Véhicule non trouvé ou date de contrôle technique non définie");
}
//contrats frame
public static List<Voiture> getAvailableVoitures() throws SQLException {
    String sql = "SELECT * FROM voitures";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        List<Voiture> voitures = new ArrayList<>();
        while (rs.next()) {
            Voiture voiture = new Voiture();
            voiture.setId(rs.getInt("id"));
            voiture.setMarque(rs.getString("marque"));
            voiture.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            // Add other fields as needed
            voitures.add(voiture);
        }
        return voitures;
    }
}

public static Voiture getVoitureByImmatriculation2(String immatriculation) throws SQLException {
    String sql = "SELECT * FROM voitures WHERE plaque_immatriculation = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, immatriculation);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                Voiture voiture = new Voiture();
                voiture.setId(rs.getInt("id"));
                voiture.setMarque(rs.getString("marque"));
                voiture.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
                return voiture;
            }
        }
    }
    return null;
}
public boolean isCarAvailableForRental(int voitureId, Date startDate, Date endDate) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sorties " +
                 "WHERE voiture_id = ? " +
                 "AND est_annule = false " +
                 "AND ((is_reservation = false AND date_retour IS NULL) OR " + // Active rentals
                 "(date_debut <= ? AND date_retour >= ?))"; // Reservations overlapping period
    
    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        
        statement.setInt(1, voitureId);
        statement.setTimestamp(2, new Timestamp(endDate.getTime()));
        statement.setTimestamp(3, new Timestamp(startDate.getTime()));
        
        try (ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) == 0; // Available if no conflicting records found
            }
        }
    }
    return true; // Default to available if no records found
}
//for the dashboard
// Add these methods to your VoitureDAO class

public int getMaintenanceAlertsCount() throws SQLException {
    String sql = "SELECT COUNT(*) as alert_count " +
                 "FROM voitures " +
                 "WHERE (prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY) " +
                 "OR dernier_vidange_km + 10000 <= kilometrage " +
                 "OR (prochain_changement_pneus_km IS NOT NULL AND prochain_changement_pneus_km <= kilometrage)) " +
                 "AND (prochain_controle_technique IS NOT NULL OR dernier_vidange_km IS NOT NULL)";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getInt("alert_count");
        }
        return 0;
    }
}

public int getExpiringDocumentsCount() throws SQLException {
    String sql = "SELECT COUNT(*) as expiring_count " +
                 "FROM voitures " +
                 "WHERE prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY) " +
                 "AND prochain_controle_technique IS NOT NULL";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getInt("expiring_count");
        }
        return 0;
    }
}

public List<Voiture> getVehiclesWithAlerts() throws SQLException {
    List<Voiture> alertVehicles = new ArrayList<>();
    String sql = "SELECT * FROM voitures " +
                 "WHERE (prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY) " +
                 "OR dernier_vidange_km + 10000 <= kilometrage " +
                 "OR (prochain_changement_pneus_km IS NOT NULL AND prochain_changement_pneus_km <= kilometrage)) " +
                 "AND (prochain_controle_technique IS NOT NULL OR dernier_vidange_km IS NOT NULL) " +
                 "ORDER BY prochain_controle_technique ASC, kilometrage - dernier_vidange_km DESC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Voiture vehicle = new Voiture();
            vehicle.setId(rs.getInt("id"));
            vehicle.setPlaqueImmatriculation(rs.getString("plaque_immatriculation"));
            vehicle.setMarque(rs.getString("marque"));
            vehicle.setModele(rs.getString("modele"));
            vehicle.setKilometrage(rs.getInt("kilometrage"));
            vehicle.setDernierVidange(rs.getInt("dernier_vidange_km"));
            vehicle.setProchainControleTechnique(rs.getDate("prochain_controle_technique"));
            
            alertVehicles.add(vehicle);
        }
    }
    return alertVehicles;
}

// Helper method to get prochain_changement_pneus_km (add this if not exists)
public int getProchainChangementPneusKm(int voitureId) throws SQLException {
    String sql = "SELECT prochain_changement_pneus_km FROM voitures WHERE id = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, voitureId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("prochain_changement_pneus_km");
        }
        return 0;
    }
}

// Add this setter method to your Voiture class if it doesn't exist
public void setProchainChangementPneusKm(int km) {
    // Add this field to your Voiture model class
    // private int prochainChangementPneusKm;
    // Then create getter and setter
}
public int getVehicleCountByStatus(String status) throws SQLException {
    String sql = "SELECT COUNT(*) as count FROM voitures WHERE statut = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, status);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("count");
        }
        return 0;
    }
}

public Map<String, Integer> getVehicleStatusDistribution() throws SQLException {
    Map<String, Integer> distribution = new HashMap<>();
    String sql = "SELECT statut, COUNT(*) as count FROM voitures GROUP BY statut";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            distribution.put(rs.getString("statut"), rs.getInt("count"));
        }
    }
    return distribution;
}
//for notifications
/**
 * Get document expiry alerts with SQL date calculation - MOST RELIABLE
 */
public List<String> getDocumentExpiryAlertsSQL() throws SQLException {
    List<String> alerts = new ArrayList<>();
    String sql = "SELECT plaque_immatriculation, marque, modele, prochain_controle_technique, " +
                "DATEDIFF(prochain_controle_technique, CURDATE()) as days_remaining " +
                "FROM voitures " +
                "WHERE prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY) " +
                "AND prochain_controle_technique IS NOT NULL " +
                "ORDER BY prochain_controle_technique ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            String plaque = rs.getString("plaque_immatriculation");
            String marque = rs.getString("marque");
            String modele = rs.getString("modele");
            int daysRemaining = rs.getInt("days_remaining");
            
            String alert = String.format("%s %s (%s) - Contrôle technique expire dans %d jours",
                marque, modele, plaque, daysRemaining);
            
            alerts.add(alert);
        }
    }
    return alerts;
}

/**
 * Get maintenance alerts with SQL date calculation - MOST RELIABLE
 */
public List<String> getMaintenanceAlertsSQL() throws SQLException {
    List<String> alerts = new ArrayList<>();
    String sql = "SELECT plaque_immatriculation, marque, modele, " +
                "kilometrage, dernier_vidange_km, prochain_controle_technique, " +
                "prochain_changement_pneus_km, " +
                "DATEDIFF(prochain_controle_technique, CURDATE()) as days_until_control " +
                "FROM voitures " +
                "WHERE (prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY) " +
                "OR (dernier_vidange_km + 10000) <= kilometrage " +
                "OR (prochain_changement_pneus_km IS NOT NULL AND prochain_changement_pneus_km <= kilometrage)) " +
                "AND (prochain_controle_technique IS NOT NULL OR dernier_vidange_km IS NOT NULL) " +
                "ORDER BY prochain_controle_technique ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            StringBuilder alert = new StringBuilder();
            String plaque = rs.getString("plaque_immatriculation");
            String marque = rs.getString("marque");
            String modele = rs.getString("modele");
            
            alert.append(marque).append(" ").append(modele).append(" (").append(plaque).append(") - ");
            
            // Check control technique - using SQL calculated value
            int daysUntilControle = rs.getInt("days_until_control");
            if (daysUntilControle <= 30) {
                alert.append("Contrôle technique dans ").append(daysUntilControle).append(" jours. ");
            }
            
            // Check oil change
            int dernierVidange = rs.getInt("dernier_vidange_km");
            int kilometrage = rs.getInt("kilometrage");
            if (dernierVidange > 0 && (kilometrage - dernierVidange) >= 10000) {
                alert.append("Vidange nécessaire (").append(kilometrage - dernierVidange).append(" km depuis dernier). ");
            }
            
            // Check tire change
            int prochainPneus = rs.getInt("prochain_changement_pneus_km");
            if (prochainPneus > 0 && kilometrage >= prochainPneus) {
                alert.append("Changement pneus nécessaire (").append(kilometrage - prochainPneus).append(" km dépassés). ");
            }
            
            alerts.add(alert.toString());
        }
    }
    return alerts;
}

/**
 * Get vehicles needing immediate attention (within 7 days)
 */
public List<Map<String, Object>> getUrgentMaintenanceAlerts() throws SQLException {
    List<Map<String, Object>> alerts = new ArrayList<>();
    String sql = "SELECT id, plaque_immatriculation, marque, modele, " +
                "prochain_controle_technique, kilometrage, dernier_vidange_km, " +
                "prochain_changement_pneus_km " +
                "FROM voitures " +
                "WHERE (prochain_controle_technique <= DATE_ADD(CURRENT_DATE(), INTERVAL 7 DAY) " +
                "OR (kilometrage - dernier_vidange_km) >= 9500 " +
                "OR (prochain_changement_pneus_km IS NOT NULL AND kilometrage >= (prochain_changement_pneus_km - 500))) " +
                "AND est_annule = false " +
                "ORDER BY prochain_controle_technique ASC, (kilometrage - dernier_vidange_km) DESC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("id", rs.getInt("id"));
            alert.put("plaque", rs.getString("plaque_immatriculation"));
            alert.put("marque", rs.getString("marque"));
            alert.put("modele", rs.getString("modele"));
            alert.put("prochain_controle", rs.getDate("prochain_controle_technique"));
            alert.put("kilometrage", rs.getInt("kilometrage"));
            alert.put("dernier_vidange", rs.getInt("dernier_vidange_km"));
            alert.put("prochain_pneus", rs.getInt("prochain_changement_pneus_km"));
            
            alerts.add(alert);
        }
    }
    return alerts;
}

/**
 * Get vehicles with expired documents
 */
public List<Map<String, Object>> getExpiredDocuments() throws SQLException {
    List<Map<String, Object>> expired = new ArrayList<>();
    String sql = "SELECT id, plaque_immatriculation, marque, modele, prochain_controle_technique " +
                "FROM voitures " +
                "WHERE prochain_controle_technique < CURRENT_DATE() " +
                "AND prochain_controle_technique IS NOT NULL " +
                "ORDER BY prochain_controle_technique ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> vehicle = new HashMap<>();
            vehicle.put("id", rs.getInt("id"));
            vehicle.put("plaque", rs.getString("plaque_immatriculation"));
            vehicle.put("marque", rs.getString("marque"));
            vehicle.put("modele", rs.getString("modele"));
            vehicle.put("prochain_controle", rs.getDate("prochain_controle_technique"));
            
            expired.add(vehicle);
        }
    }
    return expired;
}

/**
 * Update maintenance status after notification is handled
 */
public boolean updateMaintenanceStatus(int voitureId, String maintenanceType) throws SQLException {
    String sql = "";
    
    switch (maintenanceType.toLowerCase()) {
        case "vidange":
            sql = "UPDATE voitures SET dernier_vidange_km = kilometrage WHERE id = ?";
            break;
        case "controle":
            sql = "UPDATE voitures SET prochain_controle_technique = DATE_ADD(prochain_controle_technique, INTERVAL 6 MONTH) WHERE id = ?";
            break;
        case "pneus":
            sql = "UPDATE voitures SET prochain_changement_pneus_km = kilometrage + 40000 WHERE id = ?";
            break;
        default:
            return false;
    }
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, voitureId);
        return stmt.executeUpdate() > 0;
    }
}
}
