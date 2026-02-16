package org.example.auth;

import org.example.dto.AuthResponse;

/**
 * Manages JWT token storage and retrieval.
 * 
 * JWT Storage Strategy for JavaFX Desktop Application:
 * ==================================================
 * 
 * In this JavaFX desktop application, the JWT token is stored in MEMORY as an
 * in-app variable using a Singleton pattern. This approach is suitable for
 * desktop applications where:
 * 
 * 1. The app runs in a single user session
 * 2. Security threats like XSS don't exist (not a browser)
 * 3. The app lifecycle is the session lifecycle
 * 
 * WHY NOT COOKIES (for Desktop App):
 * - Cookies are a browser concept, not available in JavaFX desktop apps
 * - JavaFX doesn't have a built-in cookie management system
 * 
 * ALTERNATIVES FOR DESKTOP APPS:
 * - In-Memory (Current): Fast, secure for single session, lost on app restart
 * - File Storage: Persist token across sessions (less secure, needs encryption)
 * - OS Keychain: Most secure option (macOS Keychain, Windows Credential Manager)
 * 
 * FOR WEB APPS, JWT STORAGE OPTIONS:
 * ========================================
 * 1. LocalStorage: Easy to use, but vulnerable to XSS attacks
 * 2. SessionStorage: Cleared when browser tab closes, still XSS vulnerable
 * 3. Memory (JavaScript variable): Most secure against XSS, lost on page refresh
 * 4. HttpOnly Secure Cookies: Best practice for web - immune to XSS, sent automatically
 * 
 * RECOMMENDATION:
 * - Desktop App (JavaFX): In-memory (this implementation) or OS Keychain for persistence
 * - Web App: HttpOnly Secure Cookies with SameSite=Strict flag
 */
public class TokenManager {
    
    private static TokenManager instance;
    
    private String jwtToken;
    private Long userId;
    private String userEmail;
    private String userFirstName;
    private String userLastName;
    
    private TokenManager() {
        // Private constructor for singleton
    }
    
    /**
     * Get singleton instance of TokenManager
     */
    public static TokenManager getInstance() {
        if (instance == null) {
            instance = new TokenManager();
        }
        return instance;
    }
    
    /**
     * Store authentication data from login/registration response
     */
    public void setAuthData(AuthResponse authResponse) {
        this.jwtToken = authResponse.getToken();
        this.userId = authResponse.getUserId();
        this.userEmail = authResponse.getEmail();
        this.userFirstName = authResponse.getFirstName();
        this.userLastName = authResponse.getLastName();
    }
    
    /**
     * Get the current JWT token
     */
    public String getToken() {
        return jwtToken;
    }
    
    /**
     * Check if user is authenticated (has valid token)
     */
    public boolean isAuthenticated() {
        return jwtToken != null && !jwtToken.isEmpty();
    }
    
    /**
     * Get the authenticated user's ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Get the authenticated user's email
     */
    public String getUserEmail() {
        return userEmail;
    }
    
    /**
     * Get the authenticated user's first name
     */
    public String getUserFirstName() {
        return userFirstName;
    }
    
    /**
     * Get the authenticated user's last name
     */
    public String getUserLastName() {
        return userLastName;
    }
    
    /**
     * Get the authenticated user's full name
     */
    public String getUserFullName() {
        if (userFirstName != null && userLastName != null) {
            return userFirstName + " " + userLastName;
        }
        return userEmail;
    }
    
    /**
     * Clear all authentication data (logout)
     */
    public void clearAuth() {
        this.jwtToken = null;
        this.userId = null;
        this.userEmail = null;
        this.userFirstName = null;
        this.userLastName = null;
    }
    
    /**
     * Get authorization header value for HTTP requests
     */
    public String getAuthorizationHeader() {
        if (jwtToken != null) {
            return "Bearer " + jwtToken;
        }
        return null;
    }
}
