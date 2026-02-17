package org.example.client;

import org.example.auth.TokenManager;
import org.example.dto.AuthResponse;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;

/**
 * Authentication service for user registration and login.
 * Extends BaseHttpClient to communicate with the backend authentication API.
 */
public class AuthenticationService extends BaseHttpClient {
    
    private final TokenManager tokenManager;
    
    /**
     * Constructor with default base URL (remote backend)
     */
    public AuthenticationService() {
        super();
        this.tokenManager = TokenManager.getInstance();
    }
    
    /**
     * Constructor with custom base URL
     * @param baseUrl The base URL of the backend API
     */
    public AuthenticationService(String baseUrl) {
        super(baseUrl);
        this.tokenManager = TokenManager.getInstance();
    }
    
    /**
     * Register a new user
     * @param request Registration request containing user details
     * @return AuthResponse with JWT token and user information
     * @throws Exception if registration fails
     */
    public AuthResponse register(RegisterRequest request) throws Exception {
        try {
            AuthResponse response = post("/api/auth/register", request, AuthResponse.class);
            
            // Store the token and user data
            if (response != null && response.getToken() != null) {
                tokenManager.setAuthData(response);
            }
            
            return response;
        } catch (RuntimeException e) {
            // Try to extract error message from the exception
            String errorMessage = extractErrorMessage(e.getMessage());
            throw new Exception(errorMessage);
        }
    }
    
    /**
     * Login an existing user
     * @param request Login request containing email and password
     * @return AuthResponse with JWT token and user information
     * @throws Exception if login fails
     */
    public AuthResponse login(LoginRequest request) throws Exception {
        try {
            AuthResponse response = post("/api/auth/login", request, AuthResponse.class);
            
            // Store the token and user data
            if (response != null && response.getToken() != null) {
                tokenManager.setAuthData(response);
            }
            
            return response;
        } catch (RuntimeException e) {
            // Try to extract error message from the exception
            String errorMessage = extractErrorMessage(e.getMessage());
            throw new Exception(errorMessage);
        }
    }
    
    /**
     * Logout the current user by clearing stored authentication data
     */
    public void logout() {
        tokenManager.clearAuth();
    }
    
    /**
     * Check if a user is currently authenticated
     * @return true if user is authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        return tokenManager.isAuthenticated();
    }
    
    public void deleteUserData() throws Exception {
        Long userId = tokenManager.getUserId();
        if (userId == null) {
            return;
        }
        try {
            delete("/api/users/" + userId + "/data");
        } catch (RuntimeException e) {
            String errorMessage = extractErrorMessage(e.getMessage());
            throw new Exception(errorMessage);
        }
    }
    
    /**
     * Extract error message from exception message
     * Tries to parse JSON error response if available
     */
    private String extractErrorMessage(String exceptionMessage) {
        if (exceptionMessage == null) {
            return "An error occurred during authentication";
        }
        
        // Try to find the error message in JSON response
        int bodyIndex = exceptionMessage.indexOf("body: {");
        if (bodyIndex != -1) {
            int messageStartIndex = exceptionMessage.indexOf("\"message\"", bodyIndex);
            if (messageStartIndex != -1) {
                int colonIndex = exceptionMessage.indexOf(":", messageStartIndex);
                int valueStartIndex = exceptionMessage.indexOf("\"", colonIndex) + 1;
                int valueEndIndex = exceptionMessage.indexOf("\"", valueStartIndex);
                if (valueStartIndex > 0 && valueEndIndex > valueStartIndex) {
                    return exceptionMessage.substring(valueStartIndex, valueEndIndex);
                }
            }
        }
        
        // Check for specific status codes
        if (exceptionMessage.contains("status: 400")) {
            return "Invalid input. Please check your details and try again.";
        } else if (exceptionMessage.contains("status: 401")) {
            return "Invalid email or password.";
        } else if (exceptionMessage.contains("status: 409")) {
            return "Email already registered.";
        } else if (exceptionMessage.contains("status: 500")) {
            return "Server error. Please try again later.";
        }
        
        return "Authentication failed. Please try again.";
    }
}
