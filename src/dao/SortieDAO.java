    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;


import models.SortieVoiture;
import java.sql.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author samsung
 */
public class SortieDAO {
   
public static List<SortieVoiture> getAllSorties() throws SQLException {
    List<SortieVoiture> sorties = new ArrayList<>();
    
    // First, dynamically build the query based on available columns
    String baseSql = "SELECT id, voiture_id, plaque, client, avance, resteApayer, " +
                    "lieu_arrivee, lieu_retour, heure_arrivee, heure_retour, " +
                    "date_sortie, date_retour, is_reservation, date_debut, prolongee, est_annule";
    
    // Check if telephone column exists
    boolean hasTelephone = false;
    try (Connection conn = DBConnection.getConnection();
         ResultSet rs = conn.getMetaData().getColumns(null, null, "sorties", "telephone")) {
        hasTelephone = rs.next();
    }
    
    // Build final query with filter for non-canceled records
    String sql = baseSql + (hasTelephone ? ", telephone" : "") + 
                " FROM sorties WHERE est_annule = 0 ORDER BY date_debut DESC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        // Get column metadata to handle case sensitivity
        ResultSetMetaData meta = rs.getMetaData();
        Map<String, Integer> columnMap = new HashMap<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            columnMap.put(meta.getColumnName(i).toLowerCase(), i);
        }

        while (rs.next()) {
            SortieVoiture sortie = new SortieVoiture();
            sortie.setId(rs.getInt("id"));
            sortie.setVoitureId(rs.getInt("voiture_id"));
            sortie.setPlaque(rs.getString("plaque"));
            sortie.setClient(rs.getString("client"));
            sortie.setAvance(rs.getDouble("avance"));
            sortie.setResteAPayer(rs.getDouble("resteApayer"));
            sortie.setLieuArrivee(rs.getString("lieu_arrivee"));
            sortie.setLieuRetour(rs.getString("lieu_retour"));
            sortie.setHeureArrivee(rs.getString("heure_arrivee"));
            sortie.setHeureRetour(rs.getString("heure_retour"));
            
            // Handle telephone column
            if (hasTelephone) {
                try {
                    int colIndex = columnMap.getOrDefault("telephone", -1);
                    if (colIndex > 0) {
                        sortie.setTelephone(rs.getString(colIndex));
                    } else {
                        sortie.setTelephone("");
                    }
                } catch (SQLException e) {
                    
                    sortie.setTelephone("");
                }
            } else {
                sortie.setTelephone("");
            }

            // Handle dates
            sortie.setDateSortie(rs.getDate("date_sortie") != null ? 
                new Date(rs.getDate("date_sortie").getTime()) : null);
            sortie.setDateRetour(rs.getDate("date_retour") != null ? 
                new Date(rs.getDate("date_retour").getTime()) : null);
            sortie.setDateDebut(rs.getDate("date_debut") != null ? 
                new Date(rs.getDate("date_debut").getTime()) : null);
            
            sortie.setReservation(rs.getBoolean("is_reservation"));
            sortie.setProlongee(rs.getBoolean("prolongee"));
            sortie.setAnnule(rs.getBoolean("est_annule"));
            
            sorties.add(sortie);
        }
    } catch (SQLException e) {
        
        throw e;
    }
    
    return sorties;
}
  public boolean enregistrerSortie(SortieVoiture sortie) throws SQLException {
    String sql = "INSERT INTO sorties (voiture_id, plaque, client, telephone, avance, resteApayer, " +
               "lieu_arrivee, lieu_retour, heure_arrivee, heure_retour, " +
               "date_sortie, date_retour, is_reservation, date_debut, prolongee) " +
               "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";  // 15 parameters
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, sortie.getVoitureId());
        pstmt.setString(2, sortie.getPlaque());
        pstmt.setString(3, sortie.getClient());
        pstmt.setString(4, sortie.getTelephone());
        pstmt.setDouble(5, sortie.getAvance());
        pstmt.setDouble(6, sortie.getResteAPayer());
        pstmt.setString(7, sortie.getLieuArrivee());
        pstmt.setString(8, sortie.getLieuRetour());
        pstmt.setString(9, sortie.getHeureArrivee());
        pstmt.setString(10, sortie.getHeureRetour());
        
        // Handle date_sortie (can be null for reservations)
        if (sortie.getDateSortie() != null) {
            pstmt.setDate(11, new java.sql.Date(sortie.getDateSortie().getTime()));
        } else {
            pstmt.setNull(11, Types.DATE);
        }
        
        // date_retour should never be null
        pstmt.setDate(12, new java.sql.Date(sortie.getDateRetour().getTime()));
        
        pstmt.setBoolean(13, sortie.isReservation());
        
        // date_debut should never be null
        pstmt.setDate(14, new java.sql.Date(sortie.getDateDebut().getTime()));
        
        pstmt.setBoolean(15, sortie.isProlongee());
        
        return pstmt.executeUpdate() > 0;
    }
}
   public boolean enregistrerRetour(int sortieId) throws SQLException {
    String checkSql = "SELECT date_retour, is_reservation FROM sorties WHERE id = ?";
    String updateSql = "UPDATE sorties SET date_retour = ? WHERE id = ? AND NOT is_reservation AND (date_retour IS NULL OR date_retour > NOW())";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement checkStmt = conn.prepareStatement(checkSql);
         PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
        
        // Check the current state
        checkStmt.setInt(1, sortieId);
        try (ResultSet rs = checkStmt.executeQuery()) {
            if (rs.next()) {
                Timestamp dateRetour = rs.getTimestamp("date_retour");
                boolean isReservation = rs.getBoolean("is_reservation");
                
                if (isReservation) {
                    
                    return false;
                }
                if (dateRetour != null && dateRetour.before(new Timestamp(new Date().getTime()))) {
                   
                    return false;
                }
            } else {
                
                return false;
            }
        }
        
        // Perform the update with the current timestamp
        updateStmt.setTimestamp(1, new Timestamp(new Date().getTime()));
        updateStmt.setInt(2, sortieId);
        int rowsAffected = updateStmt.executeUpdate();
        
        if (rowsAffected > 0) {
           
            try {
                String statutSql = "UPDATE sorties SET statut = 'Retourné' WHERE id = ?";
                try (PreparedStatement statutStmt = conn.prepareStatement(statutSql)) {
                    statutStmt.setInt(1, sortieId);
                    statutStmt.executeUpdate();
                }
            } catch (SQLException e) {
                
            }
            return true;
        } else {
            
            return false;
        }
    }
}
    // In SortieDAO.java
public boolean annulerLocation(int sortieId) throws SQLException {
    // This handles both cases - whether car was picked up or not
    String sql = "UPDATE sorties SET est_annule = true, date_retour = ? WHERE id = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        // Set return date to current date if car was picked up (date_sortie exists)
        // Otherwise set to null (reservation that wasn't picked up)
        stmt.setTimestamp(1, 
            isCarPickedUp(sortieId) ? new Timestamp(new Date().getTime()) : null);
        stmt.setInt(2, sortieId);
        
        return stmt.executeUpdate() > 0;
    }
}

private boolean isCarPickedUp(int sortieId) throws SQLException {
    String sql = "SELECT date_sortie FROM sorties WHERE id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, sortieId);
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getTimestamp("date_sortie") != null;
    }
}

public boolean annulerReservation(int reservationId) throws SQLException {
    String sql = "UPDATE sorties SET est_annule = true WHERE id = ? AND is_reservation = true";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, reservationId);
        return stmt.executeUpdate() > 0;
    }
}

/**
 * Marks a rental as cancelled (without date_annulation)
 */


/**
 * Verifies if a reservation is truly cancelled
 */
public boolean isReservationCancelled(int reservationId) throws SQLException {
    String sql = "SELECT est_annule FROM sorties WHERE id = ? AND is_reservation = true";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, reservationId);
        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next() && rs.getBoolean("est_annule");
        }
    }
}
public List<SortieVoiture> getSortiesActives() throws SQLException {
    List<SortieVoiture> sorties = new ArrayList<>();
    String query = "SELECT id, voiture_id, plaque, client, telephone, avance, resteApayer, " +
                   "lieu_arrivee, lieu_retour, heure_arrivee, heure_retour, " +
                   "date_debut, date_retour, date_sortie, is_reservation, prolongee, est_annule " +
                   "FROM sorties " +
                   "WHERE est_annule = false AND date_sortie IS NOT NULL AND NOT is_reservation " +
                   "AND (date_retour IS NULL OR date_retour > NOW())";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query);
         ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
            SortieVoiture sortie = extractSortieFromResultSet(rs);
            sorties.add(sortie);
        }
    }
    return sorties;
}
    public boolean prolongerLocation(int sortieId, java.util.Date nouvelleDateRetour) throws SQLException {
    String query = "UPDATE sorties SET date_retour = ?, prolongee = TRUE WHERE id = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {
        
        // Convert java.util.Date to java.sql.Date safely
        java.sql.Date sqlDate = new java.sql.Date(nouvelleDateRetour.getTime());
        stmt.setDate(1, sqlDate);
        stmt.setInt(2, sortieId);
        
        return stmt.executeUpdate() > 0;
    }
}  
    // Updates reservations to active when their start date arrives
public void updateReservationStatuses() throws SQLException {
    Date now = new Date();
    
    // 1. Activate reservations whose start date has arrived
    String activateSql = "UPDATE sorties SET is_reservation = false, date_sortie = ? " +
                       "WHERE is_reservation = true AND date_debut <= ?";
    
    // 2. Mark overdue rentals
    String overdueSql = "UPDATE sorties SET is_overdue = true " +
                      "WHERE is_reservation = false AND date_retour < ? AND date_retour_effectif IS NULL";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement activateStmt = conn.prepareStatement(activateSql);
         PreparedStatement overdueStmt = conn.prepareStatement(overdueSql)) {
        
        // Activate reservations
        activateStmt.setTimestamp(1, new Timestamp(now.getTime()));
        activateStmt.setTimestamp(2, new Timestamp(now.getTime()));
        activateStmt.executeUpdate();
        
        // Mark overdue rentals
        overdueStmt.setTimestamp(1, new Timestamp(now.getTime()));
        overdueStmt.executeUpdate();
    }
}
// In SortieDAO.java
public void updateReservationsToActive() throws SQLException {
    String sql = "UPDATE sorties SET is_reservation = false, date_sortie = ? " +
               "WHERE is_reservation = true AND date_debut <= ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        Timestamp now = new Timestamp(new Date().getTime());
        stmt.setTimestamp(1, now);
        stmt.setTimestamp(2, now);
        stmt.executeUpdate();
    }
}
public List<SortieVoiture> getReservationsByVoiture(int voitureId) throws SQLException {
    String query = "SELECT id, voiture_id, plaque, client, telephone, avance, resteApayer, " +
                   "lieu_arrivee, lieu_retour, heure_arrivee, heure_retour, " +
                   "date_debut, date_retour, date_sortie, is_reservation, prolongee, est_annule " +
                   "FROM sorties WHERE voiture_id = ? AND is_reservation = true AND est_annule = false";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setInt(1, voitureId);
        ResultSet rs = stmt.executeQuery();
        List<SortieVoiture> reservations = new ArrayList<>();
        while (rs.next()) {
            SortieVoiture sortie = extractSortieFromResultSet(rs);
            reservations.add(sortie);
        }
        return reservations;
    }
}

// Record return
private SortieVoiture mapResultSetToSortie(ResultSet rs) throws SQLException {
    SortieVoiture sortie = new SortieVoiture();
    
    // Required fields (non-null in database)
    sortie.setId(rs.getInt("id"));
    sortie.setVoitureId(rs.getInt("voiture_id"));
    sortie.setPlaque(rs.getString("plaque"));
    sortie.setClient(rs.getString("client"));
    sortie.setClient(rs.getString("telephone"));
    sortie.setAvance(rs.getDouble("avance"));
    sortie.setReservation(rs.getBoolean("is_reservation"));
    
    // Handle nullable dates
    Timestamp dateDebut = rs.getTimestamp("date_debut");
    sortie.setDateDebut(dateDebut != null ? new Date(dateDebut.getTime()) : null);
    
    Timestamp dateRetour = rs.getTimestamp("date_retour");
    sortie.setDateRetour(dateRetour != null ? new Date(dateRetour.getTime()) : null);
    
    Timestamp dateSortie = rs.getTimestamp("date_sortie");
    sortie.setDateSortie(dateSortie != null ? new Date(dateSortie.getTime()) : null);
    
    return sortie;
}
public int activateEligibleReservations() throws SQLException {
    String sql = "UPDATE sorties SET is_reservation = false, date_sortie = ? " +
                 "WHERE is_reservation = true " +
                 "AND date_debut <= ? " +  // Reservation start date has arrived
                 "AND date_sortie IS NULL " + // Not already marked as out
                 "AND est_annule = false"; // Not canceled
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        Date now = new Date();
        stmt.setDate(1, new java.sql.Date(now.getTime())); // Set date_sortie to now
        stmt.setDate(2, new java.sql.Date(now.getTime())); // Compare with date_debut
        
        return stmt.executeUpdate(); // Returns number of rows updated
    }
}
//contrarts 
// Get all reservations (all entries in sorties table)
public static List<SortieVoiture> getAllSorties2() throws SQLException {
        String sql = "SELECT * FROM sorties";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            List<SortieVoiture> sorties = new ArrayList<>();
            while (rs.next()) {
                SortieVoiture sortie = new SortieVoiture();
                sortie.setId(rs.getInt("id"));
                sortie.setClient(rs.getString("client"));
                sortie.setPlaque(rs.getString("plaque"));
                sortie.setDateSortie(rs.getDate("date_sortie"));
                sortie.setAvance(rs.getDouble("avance"));
                sorties.add(sortie);
            }
            return sorties;
        }
    }

// Get a specific sortie by client name
public static SortieVoiture getSortieByClientName(String nomClient) throws SQLException {
    String sql = "SELECT * FROM sorties WHERE client = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, nomClient);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                SortieVoiture sortie = new SortieVoiture();
                sortie.setId(rs.getInt("id"));
                sortie.setClient(rs.getString("client"));
                sortie.setPlaque(rs.getString("plaque"));
                sortie.setDateSortie(rs.getDate("date_sortie"));
                sortie.setAvance(rs.getDouble("avance"));
                return sortie;
            }
        }
    }
    return null;
}
public static List<SortieVoiture> getAllReservationsWithVehicles() throws SQLException {
     String sql = "SELECT s.*, v.marque, v.modele, v.plaque_immatriculation as plaque, " +
                 "CASE " +
                 "  WHEN s.date_sortie IS NOT NULL THEN 'En sortie' " +
                 "  WHEN s.date_debut IS NOT NULL AND s.date_sortie IS NULL THEN 'Réservé' " +
                 "  ELSE 'Disponible' " +
                 "END as statut " +
                 "FROM sorties s " +
                 "JOIN voitures v ON s.voiture_id = v.id " +
                 "WHERE (s.date_retour >= CURRENT_DATE() OR s.date_retour IS NULL) " +
                 "AND s.statut != 'Terminé'";  // Exclude completed rentals
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        List<SortieVoiture> reservations = new ArrayList<>();
        while (rs.next()) {
            SortieVoiture reservation = new SortieVoiture();
            // Set basic fields
            reservation.setId(rs.getInt("id"));
            reservation.setClient(rs.getString("client"));
            reservation.setVoitureId(rs.getInt("voiture_id"));
            
            // Set all date fields
            reservation.setDateDebut(rs.getDate("date_debut"));  // For reservations
            reservation.setDateSortie(rs.getDate("date_sortie")); // For active rentals
            reservation.setDateRetour(rs.getDate("date_retour"));
            
            reservation.setAvance(rs.getDouble("avance"));
            
            // Set vehicle information
            reservation.setMarque(rs.getString("marque"));
            reservation.setModele(rs.getString("modele"));
            reservation.setImmatriculation(rs.getString("plaque"));
            
            // Set status (calculated in SQL)
            reservation.setStatut(rs.getString("statut"));
            
            // Set reservation flag based on status
            boolean isReservation = "Réservé".equals(rs.getString("statut"));
            reservation.setReservation(isReservation);
            
            reservations.add(reservation);
        }
        return reservations;
    }
}
 // Temporary debug method - add this to your DAO class
public static void debugQueryResults() throws SQLException {
    String sql = "SELECT s.*, v.marque, v.modele, v.plaque_immatriculation " +
                 "FROM sorties s " +
                 "JOIN voitures v ON s.voiture_id = v.id";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
    
        while (rs.next()) {
            
        }
    }
}
    // Get specific reservation with vehicle info
    public static SortieVoiture getReservationWithVehicle(String nomClient) throws SQLException {
        String sql = "SELECT s.*, v.marque, v.modele, v.plaque_immatriculation,s.date_sortie, s.date_retour " +
                     "FROM sorties s " +
                     "JOIN voitures v ON s.voiture_id = v.id " +
                     "WHERE s.client = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomClient);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    SortieVoiture reservation = new SortieVoiture();
                    reservation.setId(rs.getInt("id"));
                    reservation.setClient(rs.getString("client"));
                    reservation.setVoitureId(rs.getInt("voiture_id"));
                    reservation.setDateSortie(rs.getDate("date_sortie"));
                    reservation.setAvance(rs.getDouble("avance"));
                    reservation.setModele(rs.getString("modele"));
                    reservation.setDateReservation(rs.getDate("date_debut"));
                    
                    
                    // Vehicle information
                    reservation.setMarque(rs.getString("marque"));
                    reservation.setImmatriculation(rs.getString("plaque"));
                    reservation.setDateSortie(rs.getDate("date_sortie"));
                reservation.setDateRetour(rs.getDate("date_retour"));
                    return reservation;
                }
            }
        }
        return null;
    }
    public static int calculateDuree(int sortieId) throws SQLException {
    String sql = "SELECT DATEDIFF(date_retour, date_sortie) FROM sorties WHERE id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, sortieId);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
    }
    return 0;
}
    public static SortieVoiture getReservationByClientName(String nomClient) throws SQLException {
    String sql = "SELECT s.*, v.marque, v.plaque_immatriculation " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.client = ? "; // Assuming you have an 'etat' field
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, nomClient);
        
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                SortieVoiture reservation = new SortieVoiture();
                // Basic reservation info
                reservation.setId(rs.getInt("id"));
                reservation.setClient(rs.getString("client"));
                reservation.setVoitureId(rs.getInt("voiture_id"));
                reservation.setDateSortie(rs.getDate("date_sortie"));
                reservation.setDateRetour(rs.getDate("date_retour"));
                reservation.setAvance(rs.getDouble("avance"));
                reservation.setReservation(rs.getBoolean("is_reservation")); 
                
                // Vehicle info from join
                reservation.setMarque(rs.getString("marque"));
                reservation.setImmatriculation(rs.getString("plaque"));
                
                
                return reservation;
            }
        }
    }
    return null; // No reservation found
}
    public static List<SortieVoiture> getActiveReservations() throws SQLException {
        // Use date_retour to determine if reservation is completed
        String sql = "SELECT sv.* FROM sorties sv " +
                     "WHERE sv.date_retour > CURRENT_DATE OR sv.date_retour IS NULL";
        
        List<SortieVoiture> reservations = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                SortieVoiture reservation = mapResultSetToSortieVoiture(rs);
                reservations.add(reservation);
            }
        }
        return reservations;
    }

    /**
     * Marks a reservation as completed by setting return date
     */
    public static boolean completeReservation(int sortieId) throws SQLException {
        String sql = "UPDATE sorties SET date_retour = CURRENT_DATE " +
                     "WHERE id = ? AND date_retour > CURRENT_DATE";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sortieId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

 private static SortieVoiture mapResultSetToSortieVoiture(ResultSet rs) throws SQLException {
    SortieVoiture sortie = new SortieVoiture();
    
    // Required fields
    sortie.setId(rs.getInt("id"));
    sortie.setVoitureId(rs.getInt("voiture_id"));  // This was missing
    sortie.setClient(rs.getString("client"));
    
    // Optional fields with null checks
    sortie.setAvance(rs.getDouble("avance"));
    if (rs.wasNull()) sortie.setAvance(0.0);
    
    // Date fields
    sortie.setDateSortie(rs.getTimestamp("date_sortie"));
    sortie.setDateRetour(rs.getTimestamp("date_retour"));
    sortie.setDateDebut(rs.getTimestamp("date_debut"));
    
    // Boolean flags
    sortie.setProlongee(rs.getBoolean("prolongee"));
    sortie.setReservation(rs.getBoolean("is_reservation"));
    
    // Vehicle info (from join)
    sortie.setMarque(rs.getString("marque"));
    sortie.setModele(rs.getString("modele"));
    sortie.setImmatriculation(rs.getString("plaque_immatriculation"));
    sortie.setTelephone(rs.getString("telephone"));
    
    return sortie;
}
 public SortieVoiture getMostRecentActiveRecord(int voitureId) throws SQLException {
    String sql = "SELECT * FROM sorties WHERE voiture_id = ? AND est_annule = false ORDER BY date_debut DESC LIMIT 1";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, voitureId);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            return mapResultSetToSortie(rs);
        }
    }
    return null;
}
/*public static List<SortieVoiture> getActiveReservationsWithVehicles() throws SQLException {
    // Triple-check column names match your database exactly
    String sql = "SELECT "
            + "sv.id, "
            + "sv.voiture_id, " 
            + "sv.client, "
            + "sv.avance, "
            + "sv.telephone, "
            + "sv.date_sortie, "
            + "sv.date_retour, "
            + "sv.prolongee, "
            + "sv.is_reservation, "
            + "sv.date_debut, "
            + "v.marque, "
            + "v.modele, "
            + "v.plaque_immatriculation "
            + "FROM sorties sv "
            + "LEFT JOIN voitures v ON sv.voiture_id = v.id "
            + "WHERE sv.date_retour > CURRENT_DATE OR sv.date_retour IS NULL";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
       
        
        try (ResultSet rs = stmt.executeQuery()) {
            List<SortieVoiture> reservations = new ArrayList<>();
            while (rs.next()) {
                reservations.add(mapResultSetToSortieVoiture(rs));
            }
            return reservations;
        }
    }
}*/
  public static List<SortieVoiture> getActiveReservationsWithVehicles() throws SQLException {
    List<SortieVoiture> reservations = new ArrayList<>();
    String query = "SELECT s.*, v.marque, v.modele, v.plaque_immatriculation " +
                  "FROM sorties s " +
                  "JOIN voitures v ON s.voiture_id = v.id " +
                  "WHERE s.est_annule = 0 AND s.date_retour > CURRENT_TIMESTAMP";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query);
         ResultSet rs = stmt.executeQuery()) {

        while (rs.next()) {
            SortieVoiture reservation = new SortieVoiture();
            reservation.setId(rs.getInt("id"));
            reservation.setClient(rs.getString("client"));
            reservation.setVoitureId(rs.getInt("voiture_id"));
            reservation.setMarque(rs.getString("marque"));
            reservation.setModele(rs.getString("modele"));
            reservation.setImmatriculation(rs.getString("plaque_immatriculation")); // Fixed column name
            
            // FIXED: Use correct column names and handle null values
            java.sql.Timestamp dateDebutTs = rs.getTimestamp("date_debut");
            java.sql.Timestamp dateRetourTs = rs.getTimestamp("date_retour");
            java.sql.Timestamp dateSortieTs = rs.getTimestamp("date_sortie");
            
            // Convert to java.util.Date and handle nulls
            reservation.setDateDebut(dateDebutTs != null ? new Date(dateDebutTs.getTime()) : null);
            reservation.setDateRetour(dateRetourTs != null ? new Date(dateRetourTs.getTime()) : null);
            reservation.setDateSortie(dateSortieTs != null ? new Date(dateSortieTs.getTime()) : null);
            
            reservation.setTelephone(rs.getString("telephone"));
            reservation.setAvance(rs.getDouble("avance"));
            reservation.setAnnule(rs.getBoolean("est_annule"));
            
            // Set status based on whether it's a reservation or active rental
            if (dateSortieTs == null) {
                reservation.setStatut("Réservé");
                reservation.setReservation(true);
            } else {
                reservation.setStatut("En sortie");
                reservation.setReservation(false);
            }
            
            reservations.add(reservation);
            
            
           
        }
        
    } catch (SQLException e) {
        
        throw e;
    }
    return reservations;
}
public static boolean cancelReservation(int reservationId) throws SQLException {
        String query = "UPDATE sorties SET est_annule = 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, reservationId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            
            throw e;
        }
    }
public void deleteSortie(int sortieId) throws SQLException {
    String sql = "DELETE FROM sorties WHERE id = ?";
    Connection conn = null;
    try {
        conn = DBConnection.getConnection();
        boolean originalAutoCommit = conn.getAutoCommit();
        if (originalAutoCommit) {
            conn.setAutoCommit(false); // Disable auto-commit for manual control
        }

        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sortieId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SQLException("Aucune sortie trouvée avec l'ID: " + sortieId);
            }
            if (!originalAutoCommit) {
                conn.commit(); // Commit only if auto-commit was originally false
            }
        } catch (SQLException e) {
            if (!originalAutoCommit) {
                conn.rollback(); // Rollback on error if manual transaction
            }
            throw e;
        } finally {
            if (originalAutoCommit) {
                conn.setAutoCommit(true); // Restore auto-commit if it was originally true
            }
        }
    } catch (SQLException e) {
        
        throw e;
    } finally {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                
            }
        }
    }
}
public static SortieVoiture getReservationByImmatriculation(String immatriculation) throws SQLException {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    SortieVoiture reservation = null;

    try {
        conn = DBConnection.getConnection();
        String sql = "SELECT s.*, v.marque, v.modele, v.plaque_immatriculation as immatriculation, " +
                    "CASE " +
                    "  WHEN s.date_sortie IS NOT NULL THEN 'En sortie' " +
                    "  WHEN s.date_debut IS NOT NULL AND s.date_sortie IS NULL THEN 'Réservé' " +
                    "  ELSE 'Disponible' " +
                    "END as statut " +
                    "FROM sorties s " +
                    "JOIN voitures v ON s.voiture_id = v.id " +
                    "WHERE v.plaque_immatriculation = ? " +
                    "AND (s.date_retour >= CURRENT_DATE() OR s.date_retour IS NULL) " +
                    "AND s.statut != 'Terminé' " +
                    "ORDER BY s.date_debut DESC LIMIT 1";

        stmt = conn.prepareStatement(sql);
        stmt.setString(1, immatriculation);
        rs = stmt.executeQuery();

        if (rs.next()) {
            reservation = new SortieVoiture();
            // Map reservation fields
            reservation.setId(rs.getInt("id"));
            reservation.setVoitureId(rs.getInt("voiture_id"));
            reservation.setDateReservation(rs.getDate("date_reservation"));
            reservation.setDateDebut(rs.getDate("date_debut")); // Critical for reserved cars
            reservation.setDateSortie(rs.getDate("date_sortie"));
            reservation.setDateRetour(rs.getDate("date_retour")); // Critical for duration calculation
            reservation.setAvance(rs.getDouble("avance"));
            reservation.setStatut(rs.getString("statut"));
            
            // Map vehicle information
            reservation.setMarque(rs.getString("marque"));
            reservation.setModele(rs.getString("modele"));
            reservation.setImmatriculation(rs.getString("immatriculation"));
            
            // Set client name if available in the query
            try {
                reservation.setClient(rs.getString("client_nom"));
            } catch (SQLException e) {
                // Field not available in this query
            }
        }
    } finally {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
    return reservation;
}
 public List<SortieVoiture> getSortiesByVoiture(int voitureId) throws SQLException {
    String sql = "SELECT id, voiture_id, plaque, client, telephone, avance, resteApayer, " +
                 "lieu_arrivee, lieu_retour, heure_arrivee, heure_retour, " +
                 "date_debut, date_retour, date_sortie, is_reservation, prolongee, est_annule " +
                 "FROM sorties WHERE voiture_id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, voitureId);
        ResultSet rs = stmt.executeQuery();
        List<SortieVoiture> sorties = new ArrayList<>();
        while (rs.next()) {
            sorties.add(extractSortieFromResultSet(rs));
        }
        return sorties;
    }
}
 private SortieVoiture extractSortieFromResultSet(ResultSet rs) throws SQLException {
    SortieVoiture sortie = new SortieVoiture();
    sortie.setId(rs.getInt("id"));
    sortie.setVoitureId(rs.getInt("voiture_id"));
    sortie.setPlaque(rs.getString("plaque"));
    sortie.setClient(rs.getString("client"));
    sortie.setTelephone(rs.getString("telephone"));
    sortie.setAvance(rs.getDouble("avance"));
    sortie.setResteAPayer(rs.getDouble("resteApayer"));
    sortie.setLieuArrivee(rs.getString("lieu_arrivee"));
    sortie.setLieuRetour(rs.getString("lieu_retour"));
    sortie.setHeureArrivee(rs.getString("heure_arrivee"));
    sortie.setHeureRetour(rs.getString("heure_retour"));
    sortie.setDateDebut(rs.getTimestamp("date_debut"));
    sortie.setDateRetour(rs.getTimestamp("date_retour"));
    sortie.setDateSortie(rs.getTimestamp("date_sortie"));
    sortie.setReservation(rs.getBoolean("is_reservation"));
    sortie.setProlongee(rs.getBoolean("prolongee"));
    sortie.setAnnule(rs.getBoolean("est_annule"));
    return sortie;
}
 public boolean cancelExpiredReservations(int voitureId) throws SQLException {
    String sql = "UPDATE sorties SET est_annule = true " +
                 "WHERE voiture_id = ? AND is_reservation = true AND est_annule = false " +
                 "AND date_retour < ?"; // Reservations that should have ended
    
    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        
        statement.setInt(1, voitureId);
        statement.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
        int rowsAffected = statement.executeUpdate();
        
        return rowsAffected > 0;
    }
}
 public boolean initializeCarStatus(int voitureId) throws SQLException {
    Connection connection = null;
    try {
        connection = DBConnection.getConnection();
        connection.setAutoCommit(false);
        
        boolean changesMade = false;
        Date now = new Date();

        // 1. Force return any active rental (set return date to now)
        String endRentalSql = "UPDATE sorties SET date_retour = ?, est_annule = true " +
                            "WHERE voiture_id = ? AND is_reservation = false " +
                            "AND (date_retour IS NULL OR date_retour > ?)";
        try (PreparedStatement stmt = connection.prepareStatement(endRentalSql)) {
            stmt.setTimestamp(1, new Timestamp(now.getTime()));
            stmt.setInt(2, voitureId);
            stmt.setTimestamp(3, new Timestamp(now.getTime()));
            changesMade = stmt.executeUpdate() > 0 || changesMade;
        }

        // 2. Cancel all reservations (past and future)
        String cancelReservationsSql = "UPDATE sorties SET est_annule = true " +
                                     "WHERE voiture_id = ? AND is_reservation = true " +
                                     "AND est_annule = false";
        try (PreparedStatement stmt = connection.prepareStatement(cancelReservationsSql)) {
            stmt.setInt(1, voitureId);
            changesMade = stmt.executeUpdate() > 0 || changesMade;
        }

        connection.commit();
        return changesMade;
    } catch (SQLException e) {
        if (connection != null) connection.rollback();
        throw e;
    } finally {
        if (connection != null) {
            connection.setAutoCommit(true);
            connection.close();
        }
    }
}
 public int deleteAllReservationsForCar(int voitureId) throws SQLException {
    Connection connection = null;
    try {
        connection = DBConnection.getConnection();
        connection.setAutoCommit(false);
        
        // DELETE all reservations for this car
        String sql = "DELETE FROM sorties WHERE voiture_id = ? ";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, voitureId);
            int deletedCount = stmt.executeUpdate();
            connection.commit();
            return deletedCount;
        }
    } catch (SQLException e) {
        if (connection != null) connection.rollback();
        throw e;
    } finally {
        if (connection != null) {
            connection.setAutoCommit(true);
            connection.close();
        }
    }
}
 public boolean updateResteApayer(int sortieId, double newValue) throws SQLException {
    String sql = "UPDATE sorties SET resteApayer = ? WHERE id = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setDouble(1, newValue);
        stmt.setInt(2, sortieId);
        
        int rowsAffected = stmt.executeUpdate();
        return rowsAffected > 0;
    }
}
 public static double getPrixJournalierByVoitureId(int voitureId) throws SQLException {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    
    try {
        conn = DBConnection.getConnection();
        String sql = "SELECT prixJour FROM voitures WHERE id = ?";
        stmt = conn.prepareStatement(sql);
        stmt.setInt(1, voitureId);
        rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getDouble("prixJour");
        }
        return 0.0;
    } finally {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
}
 //for the dashboard 
 // Add these methods to your SortieDAO class

public double getMonthlyRevenue() throws SQLException {
    String sql = "SELECT COALESCE(SUM(total), 0) as total_revenue " +
                 "FROM contrats " +
                 "WHERE MONTH(created_at) = MONTH(CURRENT_DATE()) " +
                 "AND YEAR(created_at) = YEAR(CURRENT_DATE())";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getDouble("total_revenue");
        }
        return 0.0;
    }
}
public Map<String, Object> getFinancialOverview() throws SQLException {
    String sql = "SELECT " +
                 "COALESCE(SUM(total), 0) as total_revenue, " +
                 "COUNT(*) as total_contracts, " +
                 "COALESCE(AVG(total), 0) as average_contract_value, " +
                 "MIN(created_at) as first_contract_date, " +
                 "MAX(created_at) as last_contract_date " +
                 "FROM contrats " +
                 "WHERE MONTH(created_at) = MONTH(CURRENT_DATE()) " +
                 "AND YEAR(created_at) = YEAR(CURRENT_DATE())";
    
    Map<String, Object> overview = new HashMap<>();
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            overview.put("total_revenue", rs.getDouble("total_revenue"));
            overview.put("total_contracts", rs.getInt("total_contracts"));
            overview.put("average_contract_value", rs.getDouble("average_contract_value"));
            overview.put("first_contract_date", rs.getDate("first_contract_date"));
            overview.put("last_contract_date", rs.getDate("last_contract_date"));
            
            // Calculate contracts per day (approx)
            long daysInMonth = ChronoUnit.DAYS.between(
                rs.getDate("first_contract_date").toLocalDate(),
                rs.getDate("last_contract_date").toLocalDate()
            ) + 1;
            overview.put("contracts_per_day", (double) rs.getInt("total_contracts") / daysInMonth);
        }
    }
    return overview;
}

public Map<String, Double> getMonthlyRevenueData() throws SQLException {
    Map<String, Double> revenueData = new LinkedHashMap<>();
    String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, " +
                 "COALESCE(SUM(total), 0) as monthly_revenue, " +
                 "COUNT(*) as contract_count " +
                 "FROM contrats " +
                 "WHERE created_at >= DATE_SUB(CURRENT_DATE(), INTERVAL 6 MONTH) " +
                 "GROUP BY DATE_FORMAT(created_at, '%Y-%m') " +
                 "ORDER BY month";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            String monthYear = rs.getString("month");
            double revenue = rs.getDouble("monthly_revenue");
            revenueData.put(monthYear, revenue);
        }
    }
    return revenueData;
}

public int getActiveContractsCount() throws SQLException {
    String sql = "SELECT COUNT(*) as active_count " +
                 "FROM sorties " +
                 "WHERE est_annule = false " +
                 "AND (date_retour IS NULL OR date_retour > CURRENT_DATE())";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getInt("active_count");
        }
        return 0;
    }
}

public List<SortieVoiture> getRecentActivities(int limit) throws SQLException {
    List<SortieVoiture> activities = new ArrayList<>();
    String sql = "SELECT s.*, v.marque, v.modele " +
                 "FROM sorties s " +
                 "JOIN voitures v ON s.voiture_id = v.id " +
                 "WHERE s.est_annule = false " +
                 "ORDER BY s.date_sortie DESC, s.date_debut DESC " +
                 "LIMIT ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, limit);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            SortieVoiture activity = extractSortieFromResultSet(rs);
            // Add vehicle info
            activity.setMarque(rs.getString("marque"));
            activity.setModele(rs.getString("modele"));
            activities.add(activity);
        }
    }
    return activities;
}
public Map<String, Double> getPaymentStatusOverview() throws SQLException {
    String sql = "SELECT " +
                 "COALESCE(SUM(c.total - s.resteApayer), 0) as amount_received, " +
                 "COALESCE(SUM(s.resteApayer), 0) as amount_owed, " +
                 "COALESCE(SUM(c.montant_total), 0) as total_contract_value " +
                 "FROM contrats c " +
                 "JOIN voitures v ON c.voiture_id = v.id " +
                 "JOIN sorties s ON v.id = s.voiture_id " +
                 "WHERE MONTH(s.date_sortie) = MONTH(CURRENT_DATE()) " +
                 "AND YEAR(s.date_sortie) = YEAR(CURRENT_DATE()) " +
                 "AND s.est_annule = false";
    
    Map<String, Double> paymentStatus = new HashMap<>();
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            paymentStatus.put("received", rs.getDouble("amount_received"));
            paymentStatus.put("owed", rs.getDouble("amount_owed"));
            paymentStatus.put("total", rs.getDouble("total_contract_value"));
        }
    }
    return paymentStatus;
}
public List<Map<String, Object>> getTopPerformingVehicles() throws SQLException {
    String sql = "SELECT v.plaque_immatriculation, v.marque, v.modele, " +
                 "COUNT(s.id) as rental_count, " +
                 "SUM(c.total) as total_revenue " +
                 "FROM voitures v " +
                 "JOIN sorties s ON v.id = s.voiture_id " +
                 "JOIN contrats c ON v.id = c.voiture_id " +
                 "WHERE MONTH(s.date_sortie) = MONTH(CURRENT_DATE()) " +
                 "AND YEAR(s.date_sortie) = YEAR(CURRENT_DATE()) " +
                 "AND s.est_annule = false " +
                 "GROUP BY v.id, v.plaque_immatriculation, v.marque, v.modele " +
                 "ORDER BY total_revenue DESC " +
                 "LIMIT 5";
    
    List<Map<String, Object>> topVehicles = new ArrayList<>();
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> vehicle = new HashMap<>();
            vehicle.put("plaque", rs.getString("plaque_immatriculation"));
            vehicle.put("marque", rs.getString("marque"));
            vehicle.put("modele", rs.getString("modele"));
            vehicle.put("rental_count", rs.getInt("rental_count"));
            vehicle.put("revenue", rs.getDouble("total_revenue"));
            topVehicles.add(vehicle);
        }
    }
    return topVehicles;
}
//for notification
public List<String> getContractAlerts() throws SQLException {
    List<String> alerts = new ArrayList<>();
    String sql = "SELECT s.id, s.client, v.plaque_immatriculation, v.marque, v.modele, " +
                "s.date_retour, DATEDIFF(s.date_retour, CURRENT_DATE()) as days_remaining " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.est_annule = false " +
                "AND s.date_retour IS NOT NULL " +
                "AND s.date_retour BETWEEN CURRENT_DATE() AND DATE_ADD(CURRENT_DATE(), INTERVAL 7 DAY) " +
                "ORDER BY s.date_retour ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            String client = rs.getString("client");
            String plaque = rs.getString("plaque_immatriculation");
            String marque = rs.getString("marque");
            String modele = rs.getString("modele");
            int daysRemaining = rs.getInt("days_remaining");
            
            String alert = String.format("Contrat de %s - %s %s (%s) expire dans %d jours",
                client, marque, modele, plaque, daysRemaining);
            
            alerts.add(alert);
        }
    }
    return alerts;
}

/**
 * Get overdue contracts
 */
public List<Map<String, Object>> getOverdueContracts() throws SQLException {
    List<Map<String, Object>> overdue = new ArrayList<>();
    String sql = "SELECT s.id, s.client, v.plaque_immatriculation, v.marque, v.modele, " +
                "s.date_retour, DATEDIFF(CURRENT_DATE(), s.date_retour) as days_overdue, " +
                "s.resteApayer " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.est_annule = false " +
                "AND s.date_retour < CURRENT_DATE() " +
                "AND (s.date_retour_effectif IS NULL OR s.date_retour_effectif > s.date_retour) " +
                "ORDER BY s.date_retour ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> contract = new HashMap<>();
            contract.put("id", rs.getInt("id"));
            contract.put("client", rs.getString("client"));
            contract.put("plaque", rs.getString("plaque_immatriculation"));
            contract.put("marque", rs.getString("marque"));
            contract.put("modele", rs.getString("modele"));
            contract.put("date_retour", rs.getDate("date_retour"));
            contract.put("days_overdue", rs.getInt("days_overdue"));
            contract.put("reste_apayer", rs.getDouble("resteApayer"));
            
            overdue.add(contract);
        }
    }
    return overdue;
}

/**
 * Get upcoming reservations
 */
public List<Map<String, Object>> getUpcomingReservations() throws SQLException {
    List<Map<String, Object>> reservations = new ArrayList<>();
    String sql = "SELECT s.id, s.client, v.plaque_immatriculation, v.marque, v.modele, " +
                "s.date_debut, DATEDIFF(s.date_debut, CURRENT_DATE()) as days_until " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.est_annule = false " +
                "AND s.is_reservation = true " +
                "AND s.date_debut BETWEEN CURRENT_DATE() AND DATE_ADD(CURRENT_DATE(), INTERVAL 3 DAY) " +
                "ORDER BY s.date_debut ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> reservation = new HashMap<>();
            reservation.put("id", rs.getInt("id"));
            reservation.put("client", rs.getString("client"));
            reservation.put("plaque", rs.getString("plaque_immatriculation"));
            reservation.put("marque", rs.getString("marque"));
            reservation.put("modele", rs.getString("modele"));
            reservation.put("date_debut", rs.getDate("date_debut"));
            reservation.put("days_until", rs.getInt("days_until"));
            
            reservations.add(reservation);
        }
    }
    return reservations;
}

/**
 * Get revenue comparison data for notifications
 */
public Map<String, Double> getRevenueComparisonData() throws SQLException {
    Map<String, Double> revenueData = new LinkedHashMap<>();
    String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, " +
                "COALESCE(SUM(total), 0) as monthly_revenue " +
                "FROM contrats " +
                "WHERE created_at >= DATE_SUB(CURRENT_DATE(), INTERVAL 6 MONTH) " +
                "GROUP BY DATE_FORMAT(created_at, '%Y-%m') " +
                "ORDER BY month DESC " +
                "LIMIT 2";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            revenueData.put(rs.getString("month"), rs.getDouble("monthly_revenue"));
        }
    }
    return revenueData;
}

/**
 * Get active contracts summary for daily notifications
 */
public Map<String, Object> getActiveContractsSummary() throws SQLException {
    Map<String, Object> summary = new HashMap<>();
    String sql = "SELECT " +
                "COUNT(*) as total_active, " +
                "SUM(resteApayer) as total_owed, " +
                "AVG(DATEDIFF(date_retour, CURRENT_DATE())) as avg_days_remaining " +
                "FROM sorties " +
                "WHERE est_annule = false " +
                "AND date_retour >= CURRENT_DATE() " +
                "AND is_reservation = false";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            summary.put("total_active", rs.getInt("total_active"));
            summary.put("total_owed", rs.getDouble("total_owed"));
            summary.put("avg_days_remaining", rs.getInt("avg_days_remaining"));
        }
    }
    return summary;
}

/**
 * Get vehicles with upcoming maintenance based on usage
 */
public List<Map<String, Object>> getUsageBasedMaintenanceAlerts() throws SQLException {
    List<Map<String, Object>> alerts = new ArrayList<>();
    String sql = "SELECT v.id, v.plaque_immatriculation, v.marque, v.modele, " +
                "v.kilometrage, v.dernier_vidange_km, v.prochain_changement_pneus_km, " +
                "MAX(s.date_retour) as last_rental_date, " +
                "COUNT(s.id) as rental_count " +
                "FROM voitures v " +
                "LEFT JOIN sorties s ON v.id = s.voiture_id " +
                "WHERE v.est_annule = false " +
                "AND (v.kilometrage - v.dernier_vidange_km) >= 8000 " +
                "OR (v.prochain_changement_pneus_km IS NOT NULL AND v.kilometrage >= (v.prochain_changement_pneus_km - 1000)) " +
                "GROUP BY v.id, v.plaque_immatriculation, v.marque, v.modele, " +
                "v.kilometrage, v.dernier_vidange_km, v.prochain_changement_pneus_km " +
                "HAVING rental_count > 0 " +
                "ORDER BY (v.kilometrage - v.dernier_vidange_km) DESC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("id", rs.getInt("id"));
            alert.put("plaque", rs.getString("plaque_immatriculation"));
            alert.put("marque", rs.getString("marque"));
            alert.put("modele", rs.getString("modele"));
            alert.put("kilometrage", rs.getInt("kilometrage"));
            alert.put("dernier_vidange", rs.getInt("dernier_vidange_km"));
            alert.put("prochain_pneus", rs.getInt("prochain_changement_pneus_km"));
            alert.put("last_rental", rs.getDate("last_rental_date"));
            alert.put("rental_count", rs.getInt("rental_count"));
            
            alerts.add(alert);
        }
    }
    return alerts;
}
public double getPreviousMonthRevenue() throws SQLException {
    String sql = "SELECT COALESCE(SUM(total), 0) as previous_month_revenue " +
                 "FROM contrats " +
                 "WHERE MONTH(created_at) = MONTH(CURRENT_DATE() - INTERVAL 1 MONTH) " +
                 "AND YEAR(created_at) = YEAR(CURRENT_DATE() - INTERVAL 1 MONTH)";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getDouble("previous_month_revenue");
        }
        return 0.0;
    }
}
public int getRentedVehiclesCount() throws SQLException {
    // Count vehicles with status "En sortie" or similar
    String sql = "SELECT COUNT(DISTINCT v.id) FROM voitures v " +
                 "JOIN sorties s ON v.id = s.voiture_id " +
                 "WHERE s.is_reservation = false " +
                 "AND s.est_annule = false " +
                 "AND (s.date_retour IS NULL OR s.date_retour > NOW())";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
    }
}

public int getReservedVehiclesCount() throws SQLException {
    // Count vehicles with status "Réservé" or similar
    String sql = "SELECT COUNT(DISTINCT v.id) FROM voitures v " +
                 "JOIN sorties s ON v.id = s.voiture_id " +
                 "WHERE s.is_reservation = true " +
                 "AND s.est_annule = false " +
                 "AND s.date_debut > NOW()";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
    }
}

public int getAvailableVehiclesCount() throws SQLException {
    // Count vehicles with status "Disponible"
    String sql = "SELECT COUNT(*) FROM voitures WHERE statut LIKE '%disponible%'";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
    }
}
// Get reservations starting in the next 48 hours
public List<Map<String, Object>> getReservationsStartingSoon() throws SQLException {
    List<Map<String, Object>> reservations = new ArrayList<>();
    String sql = "SELECT s.client, v.plaque_immatriculation as plaque, v.marque, v.modele, " +
                "s.date_debut, TIMESTAMPDIFF(HOUR, NOW(), s.date_debut) as hours_until " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.is_reservation = true " +
                "AND s.est_annule = false " +
                "AND s.date_debut BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 48 HOUR) " +
                "ORDER BY s.date_debut ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> reservation = new HashMap<>();
            reservation.put("client", rs.getString("client"));
            reservation.put("plaque", rs.getString("plaque"));
            reservation.put("marque", rs.getString("marque"));
            reservation.put("modele", rs.getString("modele"));
            reservation.put("date_debut", rs.getTimestamp("date_debut"));
            reservation.put("hours_until", rs.getInt("hours_until"));
            
            reservations.add(reservation);
        }
    }
    return reservations;
}

// Get vehicles returning in the next 48 hours
public List<Map<String, Object>> getVehiclesReturningSoon() throws SQLException {
    List<Map<String, Object>> returns = new ArrayList<>();
    String sql = "SELECT s.client, v.plaque_immatriculation as plaque, v.marque, v.modele, " +
                "s.date_retour, TIMESTAMPDIFF(HOUR, NOW(), s.date_retour) as hours_until " +
                "FROM sorties s " +
                "JOIN voitures v ON s.voiture_id = v.id " +
                "WHERE s.is_reservation = false " +
                "AND s.est_annule = false " +
                "AND s.date_retour BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 48 HOUR) " +
                "ORDER BY s.date_retour ASC";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            Map<String, Object> rental = new HashMap<>();
            rental.put("client", rs.getString("client"));
            rental.put("plaque", rs.getString("plaque"));
            rental.put("marque", rs.getString("marque"));
            rental.put("modele", rs.getString("modele"));
            rental.put("date_retour", rs.getTimestamp("date_retour"));
            rental.put("hours_until", rs.getInt("hours_until"));
            
            returns.add(rental);
        }
    }
    return returns;
}
}
