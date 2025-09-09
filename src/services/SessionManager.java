/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;
import java.util.prefs.Preferences;
import java.util.UUID;
import java.sql.Timestamp;
import java.util.Calendar;
/**
 *
 * @author samsung
 */
public class SessionManager {
    private static final String SESSION_TOKEN_KEY = "session_token";
    private static final String REMEMBER_ME_KEY = "remember_me";
    private static final String USER_EMAIL_KEY = "user_email";
    private static Preferences prefs = Preferences.userRoot().node("autogestion_pro");
    
    public static String generateSessionToken() {
        return UUID.randomUUID().toString();
    }
    
    // In SessionManager class
public static Timestamp getSessionExpiration() {
    return new Timestamp(System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000)); // 30 days
}
    
    public static void saveSession(String sessionToken, String email, boolean rememberMe) {
        prefs.put(SESSION_TOKEN_KEY, sessionToken);
        prefs.put(USER_EMAIL_KEY, email);
        prefs.putBoolean(REMEMBER_ME_KEY, rememberMe);
    }
    
    public static String getSavedSessionToken() {
        return prefs.get(SESSION_TOKEN_KEY, null);
    }
    
    public static String getSavedEmail() {
        return prefs.get(USER_EMAIL_KEY, "");
    }
    
    public static boolean shouldRememberMe() {
        return prefs.getBoolean(REMEMBER_ME_KEY, false);
    }
    
    public static void clearSession() {
        prefs.remove(SESSION_TOKEN_KEY);
        prefs.remove(USER_EMAIL_KEY);
        prefs.remove(REMEMBER_ME_KEY);
    }
    
    public static boolean hasValidSession() {
        return getSavedSessionToken() != null && shouldRememberMe();
    }
}
