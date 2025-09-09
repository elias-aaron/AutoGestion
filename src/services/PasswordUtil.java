/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import org.mindrot.jbcrypt.BCrypt;
/**
 *
 * @author samsung
 */
public class PasswordUtil {
   public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
    
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        try {
            // First try BCrypt verification (for newly hashed passwords)
            if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
                return BCrypt.checkpw(plainPassword, storedPassword);
            }
            // Fallback to plain text comparison (for existing passwords)
            else {
                return plainPassword.equals(storedPassword);
            }
        } catch (Exception e) {
            System.err.println("Password verification error: " + e.getMessage());
            // Fallback to plain text comparison on error
            return plainPassword.equals(storedPassword);
        }
    }
    
    // Helper method to check if a password needs to be upgraded from plain text to hash
    public static boolean needsHashUpgrade(String storedPassword) {
        return !(storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$"));
    }
}
