/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Calendar;
import services.PasswordUtil;
/**
 *
 * @author samsung
 */
public class UserDAO {
     private Connection connection;

    public UserDAO() throws SQLException {
        this.connection = DBConnection.getConnection();
    }
public User authenticate(String email, String password) {
    String sql = "SELECT * FROM users WHERE email = ?";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, email);
        
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            String storedPassword = rs.getString("password");
            int userId = rs.getInt("id");
            
            System.out.println("Input password: " + password);
            System.out.println("Stored password: " + storedPassword);
            
            if (PasswordUtil.verifyPassword(password, storedPassword)) {
                // If authentication succeeded and password was plain text, upgrade to hash
                if (PasswordUtil.needsHashUpgrade(storedPassword)) {
                    System.out.println("Upgrading plain text password to hash for user: " + email);
                    upgradePasswordToHash(userId, password);
                }
                return createUserFromResultSet(rs);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}
private void upgradePasswordToHash(int userId, String plainPassword) {
    try {
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        String sql = "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, hashedPassword);
        stmt.setInt(2, userId);
        
        stmt.executeUpdate();
        System.out.println("Password upgraded to hash for user ID: " + userId);
    } catch (SQLException e) {
        System.err.println("Failed to upgrade password: " + e.getMessage());
    }
}
private User createUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setHashedPassword(rs.getString("password")); // Store the hash
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        return user;
    }
   

    // Check if email exists
    // Check if email exists
    public boolean emailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
      public boolean register(User user) {
    String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
    try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        stmt.setString(1, user.getName());
        stmt.setString(2, user.getEmail());
        
        // Always hash the password before storing
        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());
        stmt.setString(3, hashedPassword);
        
        stmt.setString(4, "user");
        
        int affectedRows = stmt.executeUpdate();
        return affectedRows > 0;
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
     
    public boolean updateUserProfile(int userId, String name, String email, String phone) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setInt(4, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get user by email (to find the user ID)
    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getString("phone"),
                    rs.getBytes("avatar"), // Changed from avatar_url to avatar
                    rs.getTimestamp("created_at"),
                    rs.getTimestamp("updated_at")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String hashedPassword = PasswordUtil.hashPassword(newPassword);
            stmt.setString(1, hashedPassword);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get user by ID
    public User getUserById(int userId) {
        String sql = "SELECT id, name, email, password, role, phone, avatar, created_at, updated_at, " +
                    "company_name, company_address, company_phone, company_email FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getString("phone"),
                    rs.getBytes("avatar"), // Changed from avatar_url to avatar
                    rs.getTimestamp("created_at"),
                    rs.getTimestamp("updated_at")
                );
                // Set company information
                user.setCompanyName(rs.getString("company_name"));
                user.setCompanyAddress(rs.getString("company_address"));
                user.setCompanyPhone(rs.getString("company_phone"));
                user.setCompanyEmail(rs.getString("company_email"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Update user profile with User object
    public boolean updateUserProfile(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPhone());
            stmt.setInt(4, user.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update user avatar
    public boolean updateUserAvatar(int userId, byte[] avatarData) throws SQLException {
        String sql = "UPDATE users SET avatar = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            if (avatarData != null) {
                stmt.setBytes(1, avatarData);
            } else {
                stmt.setNull(1, java.sql.Types.BLOB);
            }
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    // Get user avatar
    public byte[] getUserAvatar(int userId) throws SQLException {
        String sql = "SELECT avatar FROM users WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBytes("avatar");
            }
            return null;
        }
    }

    // Session management methods
    public void saveUserSession(int userId, String sessionToken, Timestamp expiration) throws SQLException {
    String sql = "INSERT INTO user_sessions (user_id, session_token, expires_at) VALUES (?, ?, ?)";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, userId);
        stmt.setString(2, sessionToken);
        stmt.setTimestamp(3, expiration);
        int rowsAffected = stmt.executeUpdate();
        
        // Verify the session was saved with correct expiration
        String verifySql = "SELECT expires_at FROM user_sessions WHERE session_token = ?";
        try (PreparedStatement verifyStmt = connection.prepareStatement(verifySql)) {
            verifyStmt.setString(1, sessionToken);
            ResultSet rs = verifyStmt.executeQuery();
            if (rs.next()) {
                Timestamp savedExpiration = rs.getTimestamp("expires_at");
            }
        }
    }
}

    public User getUserBySessionToken(String sessionToken) throws SQLException {
    
    String sql = "SELECT u.*, s.expires_at FROM users u " +
                "JOIN user_sessions s ON u.id = s.user_id " +
                "WHERE s.session_token = ? AND s.expires_at > NOW()";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, sessionToken);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
           
            return new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getString("phone"),
                rs.getBytes("avatar"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
            );
        } else {
            
            
            // Let's check if it exists but is expired
            String checkSql = "SELECT expires_at FROM user_sessions WHERE session_token = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setString(1, sessionToken);
                ResultSet checkRs = checkStmt.executeQuery();
                if (checkRs.next()) {
                  
                } else {
                    
                }
            }
        }
    }
    return null;
}

    public void deleteUserSession(int userId) throws SQLException {
    String sql = "DELETE FROM user_sessions WHERE user_id = ?";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, userId);
        stmt.executeUpdate();
    }
}

    public void deleteUserSessionByToken(String sessionToken) throws SQLException {
        String sql = "DELETE FROM user_sessions WHERE session_token = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, sessionToken);
            stmt.executeUpdate();
        }
    }

    public void cleanupExpiredSessions() throws SQLException {
        String sql = "DELETE FROM user_sessions WHERE expires_at <= NOW()";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    // Utility method to generate session expiration (30 days from now)
    public Timestamp getSessionExpiration() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 30); // 30 days expiration
        return new Timestamp(calendar.getTimeInMillis());
    }

    // Utility method to check if a session exists and is valid
    public boolean isValidSession(String sessionToken) throws SQLException {
        String sql = "SELECT 1 FROM user_sessions WHERE session_token = ? AND expires_at > NOW()";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, sessionToken);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    // Get all active sessions for a user (optional, for admin purposes)
    public List<String> getUserActiveSessions(int userId) throws SQLException {
        List<String> sessions = new ArrayList<>();
        String sql = "SELECT session_token FROM user_sessions WHERE user_id = ? AND expires_at > NOW()";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                sessions.add(rs.getString("session_token"));
            }
        }
        return sessions;
    }

    // Update user last login time (optional)
    public void updateLastLogin(int userId) throws SQLException {
        String sql = "UPDATE users SET last_login = NOW(), updated_at = NOW() WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }
    
    public void updateCompanyInfo(int userId, String companyName, String companyAddress, String companyPhone, String companyEmail) throws SQLException {
        String sql = "UPDATE users SET company_name = ?, company_address = ?, company_phone = ?, company_email = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, companyName);
            stmt.setString(2, companyAddress);
            
            // Handle null values for phone and email
            if (companyPhone != null) {
                stmt.setString(3, companyPhone);
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }
            
            if (companyEmail != null) {
                stmt.setString(4, companyEmail);
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            
            stmt.setInt(5, userId);
            stmt.executeUpdate();
        }
    }
    
    // Helper method to get any user from database (fallback)
    public User getAnyUserFromDatabase() {
        try {
            UserDAO userDAO = new UserDAO();
            
            // Try to get the first user from the database
            String sql = "SELECT id FROM users LIMIT 1";
            try (PreparedStatement stmt = userDAO.connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    return userDAO.getUserById(userId);
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting any user: " + e.getMessage());
        }
        return null;
    }
    
    // Helper method to get current user from database
    public User getCurrentUserFromDatabase() {
        try {
            UserDAO userDAO = new UserDAO();
            
            // Try to get the current user (you might need to adjust this based on your session management)
            // For now, get the first user in the database
            String sql = "SELECT id FROM users ORDER BY id LIMIT 1";
            try (PreparedStatement stmt = userDAO.connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    return userDAO.getUserById(userId);
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting current user from database: " + e.getMessage());
        }
        return null;
    }
    public void resetUserPassword(String email, String newPassword) {
    try {
        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        String sql = "UPDATE users SET password = ? WHERE email = ?";
        
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, hashedPassword);
        stmt.setString(2, email);
        
        stmt.executeUpdate();
        System.out.println("Password reset for: " + email);
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
}
