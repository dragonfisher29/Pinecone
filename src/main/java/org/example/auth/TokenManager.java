package org.example.auth;

import java.util.Base64;
import java.util.prefs.Preferences;

import org.example.dto.AuthResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Manages JWT token storage and retrieval with persistence.
 * 
 * JWT Storage Strategy for JavaFX Desktop Application:
 * ==================================================
 * 
 * This implementation stores JWT tokens persistently using Java Preferences API,
 * which provides secure, platform-specific storage:
 * - macOS: ~/Library/Preferences
 * - Windows: Registry
 * - Linux: ~/.java/.userPrefs
 * 
 * Features:
 * 1. Token persists across app restarts
 * 2. Automatic expiration checking before use
 * 3. Automatic token loading on startup
 * 4. Secure storage using OS-level preferences
 * 
 * WHY NOT COOKIES (for Desktop App):
 * - Cookies are a browser concept, not available in JavaFX desktop apps
 * - JavaFX doesn't have a built-in cookie management system
 * 
 * ALTERNATIVES FOR DESKTOP APPS:
 * - Java Preferences (Current): Persistent, OS-specific, secure
 * - In-Memory: Fast, secure for single session, lost on app restart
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
 * - Desktop App (JavaFX): Java Preferences (this implementation) or OS Keychain
 * - Web App: HttpOnly Secure Cookies with SameSite=Strict flag
 */
public class TokenManager {
    
    private static TokenManager instance;
    private static final String PREFS_JWT_TOKEN = "jwt_token";
    private static final String PREFS_USER_ID = "user_id";
    private static final String PREFS_USER_EMAIL = "user_email";
    private static final String PREFS_USER_FIRST_NAME = "user_first_name";
    private static final String PREFS_USER_LAST_NAME = "user_last_name";
    
    private final Preferences preferences;
    private final ObjectMapper objectMapper;
    
    private String jwtToken;
    private Long userId;
    private String userEmail;
    private String userFirstName;
    private String userLastName;
    
    protected TokenManager() {
        // Protected constructor for testing/subclassing
        this.preferences = Preferences.userNodeForPackage(TokenManager.class);
        this.objectMapper = new ObjectMapper();
        
        // Load saved authentication data on initialization
        loadAuthData();
    }
    
    /**
     * Set singleton instance for testing purposes
     */
    public static void setInstance(TokenManager mockInstance) {
        instance = mockInstance;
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
    
    protected void loadAuthData() {
        String storedToken = preferences.get(PREFS_JWT_TOKEN, null);
        
        if (storedToken != null && !isTokenExpired(storedToken)) {
            this.jwtToken = storedToken;
            this.userId = preferences.getLong(PREFS_USER_ID, 0L);
            if (this.userId == 0L) {
                this.userId = null;
            }
            this.userEmail = preferences.get(PREFS_USER_EMAIL, null);
            this.userFirstName = preferences.get(PREFS_USER_FIRST_NAME, null);
            this.userLastName = preferences.get(PREFS_USER_LAST_NAME, null);
        } else if (storedToken != null) {
            clearPersistedAuth();
        }
    }
    
    protected void saveAuthData() {
        if (jwtToken != null) {
            preferences.put(PREFS_JWT_TOKEN, jwtToken);
            if (userId != null) {
                preferences.putLong(PREFS_USER_ID, userId);
            }
            if (userEmail != null) {
                preferences.put(PREFS_USER_EMAIL, userEmail);
            }
            if (userFirstName != null) {
                preferences.put(PREFS_USER_FIRST_NAME, userFirstName);
            }
            if (userLastName != null) {
                preferences.put(PREFS_USER_LAST_NAME, userLastName);
            }
            try {
                preferences.flush(); // Ensure changes are written to disk
            } catch (Exception e) {
                System.err.println("Failed to save auth data: " + e.getMessage());
            }
        }
    }
    
    /**
     * Clear persisted authentication data
     */
    protected void clearPersistedAuth() {
        preferences.remove(PREFS_JWT_TOKEN);
        preferences.remove(PREFS_USER_ID);
        preferences.remove(PREFS_USER_EMAIL);
        preferences.remove(PREFS_USER_FIRST_NAME);
        preferences.remove(PREFS_USER_LAST_NAME);
        try {
            preferences.flush(); // Force immediate write to disk
        } catch (Exception e) {
            System.err.println("Failed to clear auth data: " + e.getMessage());
        }
    }
    
    /**
     * Check if JWT token is expired
     * @param token JWT token to check
     * @return true if token is expired or invalid, false otherwise
     */
    private boolean isTokenExpired(String token) {
        try {
            // JWT has three parts separated by dots: header.payload.signature
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return true; // Invalid token format
            }
            
            // Decode the payload (second part)
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            
            // Parse JSON to get the expiration time
            JsonNode payloadJson = objectMapper.readTree(payload);
            if (!payloadJson.has("exp")) {
                return true; // No expiration field
            }
            
            long expiration = payloadJson.get("exp").asLong();
            long currentTime = System.currentTimeMillis() / 1000; // Convert to seconds
            
            // Token is expired if current time is past expiration
            return currentTime >= expiration;
            
        } catch (Exception e) {
            // If we can't parse the token, consider it expired
            return true;
        }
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
        
        // Persist the authentication data
        saveAuthData();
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
        // Check if token exists and is not expired
        return jwtToken != null && !jwtToken.isEmpty() && !isTokenExpired(jwtToken);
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
        
        // Clear persisted data
        clearPersistedAuth();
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
