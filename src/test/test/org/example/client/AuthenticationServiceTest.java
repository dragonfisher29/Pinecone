package org.example.client;

import org.example.auth.TokenManager;
import org.example.client.AuthenticationService.BackendUser;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class AuthenticationServiceTest {

    private TestableAuthenticationService authService;
    private MockTokenManager mockTokenManager;

    @Before
    public void setUp() {
        mockTokenManager = new MockTokenManager();
        TokenManager.setInstance(mockTokenManager);
        authService = new TestableAuthenticationService();
    }

    @After
    public void tearDown() {
        // Reset singleton
        TokenManager.setInstance(null);
    }

    @Test
    public void testDeleteUserData() throws Exception {
        mockTokenManager.setUserId(123L);
        authService.deleteUserData();
        
        assertEquals("DELETE", authService.lastMethod);
        assertEquals("/api/users/123/data", authService.lastEndpoint);
    }

    @Test
    public void testUpdateCurrentUserProfile() throws Exception {
        mockTokenManager.setUserId(456L);
        mockTokenManager.setFirstName("Test");
        mockTokenManager.setLastName("User");
        mockTokenManager.setEmail("test@example.com");

        authService.updateCurrentUserProfile(30, "Female", "Bisexual");

        // Verify GET called first to fetch current profile
        assertEquals("PUT", authService.lastMethod);
        assertEquals("/api/users/456", authService.lastEndpoint);
        
        BackendUser updatedUser = (BackendUser) authService.lastBody;
        assertNotNull(updatedUser);
        assertEquals(Integer.valueOf(30), updatedUser.getAge());
        assertEquals("Female", updatedUser.getSex());
        assertEquals("Bisexual", updatedUser.getSexualOrientation());
        
        // Check required fields are preserved (from the mocked server response)
        assertEquals("Existing", updatedUser.getFirstName());
        assertEquals("User", updatedUser.getLastName());
        assertEquals("existing@example.com", updatedUser.getEmail());
    }
    
    // Mock TokenManager to control user state
    private static class MockTokenManager extends TokenManager {
        private Long userId;
        private String firstName;
        private String lastName;
        private String email;

        public void setUserId(Long userId) { this.userId = userId; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public void setEmail(String email) { this.email = email; }

        @Override
        public Long getUserId() { return userId; }
        @Override
        public String getUserFirstName() { return firstName; }
        @Override
        public String getUserLastName() { return lastName; }
        @Override
        public String getUserEmail() { return email; }

        @Override
        protected void loadAuthData() {
            // Do nothing
        }
        
        @Override
        protected void saveAuthData() {
            // Do nothing
        }
        
        @Override
        protected void clearPersistedAuth() {
            // Do nothing
        }
    }
    
    // Testable subclass of AuthenticationService
    private static class TestableAuthenticationService extends AuthenticationService {
        String lastMethod;
        String lastEndpoint;
        Object lastBody;

        // Override to intercept calls
        @Override
        protected <T> T get(String endpoint, Class<T> responseType) throws Exception {
            lastMethod = "GET";
            lastEndpoint = endpoint;
            
            // Return a mock user for GET request
            if (endpoint.startsWith("/api/users/")) {
                BackendUser user = new BackendUser();
                user.setId(Long.parseLong(endpoint.substring(11)));
                user.setFirstName("Existing"); // Simulate server having data
                user.setLastName("User");
                user.setEmail("existing@example.com");
                return responseType.cast(user);
            }
            return null;
        }

        @Override
        protected <T, R> R put(String endpoint, T requestBody, Class<R> responseType) throws Exception {
            lastMethod = "PUT";
            lastEndpoint = endpoint;
            lastBody = requestBody;
            return null;
        }

        @Override
        protected void delete(String endpoint) throws Exception {
            lastMethod = "DELETE";
            lastEndpoint = endpoint;
        }
    }
}
