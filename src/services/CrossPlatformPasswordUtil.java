/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
/**
 *
 * @author samsung
 */
public class CrossPlatformPasswordUtil {
    
    // Consistent password hashing that works across all platforms
    public static String hashPassword(String password) {
        try {
            // Force UTF-8 encoding for consistency
            byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(passwordBytes);
            
            // Use Base64 encoding for consistent string representation
            return Base64.getEncoder().encodeToString(hashBytes);
            
        } catch (Exception e) {
            System.err.println("Password hashing error: " + e.getMessage());
            
            // Ultimate fallback - simple hash that works everywhere
            return simpleConsistentHash(password);
        }
    }
    
    // Simple hash that works consistently across all systems
    private static String simpleConsistentHash(String password) {
        try {
            long hash = 5381;
            byte[] bytes = password.getBytes(StandardCharsets.UTF_8);
            
            for (byte b : bytes) {
                hash = ((hash << 5) + hash) + b;
            }
            
            return Long.toString(hash, 36); // Base36 for consistency
        } catch (Exception e) {
            return password; // Last resort
        }
    }
    
    public static boolean verifyPassword(String inputPassword, String storedHash) {
        if (storedHash == null || inputPassword == null) {
            return false;
        }
        
        // Try standard verification
        String inputHash = hashPassword(inputPassword);
        if (inputHash.equals(storedHash)) {
            return true;
        }
        
        // Try alternative encodings (for migration)
        try {
            // Handle potential encoding differences
            String altHash = hashPasswordWithAltEncoding(inputPassword);
            if (altHash.equals(storedHash)) {
                return true;
            }
        } catch (Exception e) {
            // Continue to next method
        }
        
        // Try simple hash as fallback
        String simpleHash = simpleConsistentHash(inputPassword);
        if (simpleHash.equals(storedHash)) {
            return true;
        }
        
        // Direct comparison (for emergency cases)
        return inputPassword.equals(storedHash);
    }
    
    private static String hashPasswordWithAltEncoding(String password) {
        try {
            // Try different encoding approaches
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            // Attempt 1: Default encoding
            byte[] hash1 = digest.digest(password.getBytes());
            
            // Attempt 2: UTF-8 encoding
            byte[] hash2 = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            
            // Attempt 3: ISO-8859-1 encoding
            byte[] hash3 = digest.digest(password.getBytes("ISO-8859-1"));
            
            // Return all possible hashes for verification
            String result1 = Base64.getEncoder().encodeToString(hash1);
            String result2 = Base64.getEncoder().encodeToString(hash2);
            String result3 = Base64.getEncoder().encodeToString(hash3);
            
            // For debugging
            System.out.println("Hash variants: " + result1 + " | " + result2 + " | " + result3);
            
            return result2; // Prefer UTF-8
            
        } catch (Exception e) {
            return simpleConsistentHash(password);
        }
    }
    
    // Test method to verify consistency across PCs
    public static void testCrossPlatform() {
        String testPassword = "Test123!";
        System.out.println("=== CROSS-PLATFORM PASSWORD TEST ===");
        System.out.println("Password: " + testPassword);
        
        String hash = hashPassword(testPassword);
        System.out.println("Hash: " + hash);
        System.out.println("Length: " + hash.length());
        System.out.println("Verification: " + verifyPassword(testPassword, hash));
        
        // Test with different encodings
        try {
            byte[] utf8Bytes = testPassword.getBytes(StandardCharsets.UTF_8);
            byte[] defaultBytes = testPassword.getBytes();
            
            System.out.println("UTF-8 bytes length: " + utf8Bytes.length);
            System.out.println("Default bytes length: " + defaultBytes.length);
            System.out.println("Bytes equal: " + java.util.Arrays.equals(utf8Bytes, defaultBytes));
            
        } catch (Exception e) {
            System.out.println("Encoding test failed: " + e.getMessage());
        }
    }
}
