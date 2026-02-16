package org.example;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.prefs.Preferences;

/**
 * PinManager handles PIN storage and verification for the application.
 * The PIN is stored using Java Preferences API for persistence across application restarts.
 * The PIN is hashed using SHA-256 for security.
 */
public class PinManager {
    private static PinManager instance;
    private static final String PIN_KEY = "user_pin_hash";
    private static final String PIN_SET_KEY = "pin_is_set";
    private final Preferences prefs;
    
    private PinManager() {
        // Use user-level preferences for the application
        prefs = Preferences.userNodeForPackage(PinManager.class);
    }
    
    /**
     * Get singleton instance of PinManager
     */
    public static PinManager getInstance() {
        if (instance == null) {
            instance = new PinManager();
        }
        return instance;
    }
    
    /**
     * Check if a PIN has been set
     */
    public boolean isPinSet() {
        return prefs.getBoolean(PIN_SET_KEY, false);
    }
    
    /**
     * Set a new PIN (must be 4 digits)
     * @param pin The 4-digit PIN to set
     * @return true if successful, false if PIN is invalid
     */
    public boolean setPin(String pin) {
        if (!isValidPin(pin)) {
            return false;
        }
        
        String hashedPin = hashPin(pin);
        if (hashedPin != null) {
            prefs.put(PIN_KEY, hashedPin);
            prefs.putBoolean(PIN_SET_KEY, true);
            return true;
        }
        return false;
    }
    
    /**
     * Verify if the provided PIN matches the stored PIN
     * @param pin The PIN to verify
     * @return true if the PIN matches, false otherwise
     */
    public boolean verifyPin(String pin) {
        if (!isPinSet()) {
            return false;
        }
        
        String storedHash = prefs.get(PIN_KEY, null);
        if (storedHash == null) {
            return false;
        }
        
        String providedHash = hashPin(pin);
        return storedHash.equals(providedHash);
    }
    
    /**
     * Clear the stored PIN
     */
    public void clearPin() {
        prefs.remove(PIN_KEY);
        prefs.putBoolean(PIN_SET_KEY, false);
    }
    
    /**
     * Validate that the PIN is exactly 4 digits
     */
    private boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }
    
    /**
     * Hash the PIN using SHA-256
     */
    private String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pin.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
