package org.example.client;

import java.time.LocalDateTime;
import java.util.List;

public class HomeKitClient extends BaseHttpClient {

    public HomeKitClient() {
        super();
    }

    public List<BackendHomeKit> getAvailableKits() throws Exception {
        return getList("/api/home-kits", BackendHomeKit.class);
    }

    public BackendHomeKitOrder createOrder(long userId, long homeKitId, String address) throws Exception {
        CreateOrderRequest request = new CreateOrderRequest(homeKitId, address);
        return post("/api/home-kits/orders/user/" + userId, request, BackendHomeKitOrder.class);
    }

    public List<BackendHomeKitOrder> getOrdersForUser(long userId) throws Exception {
        return getList("/api/home-kits/orders/user/" + userId, BackendHomeKitOrder.class);
    }

    public static class BackendHomeKit {
        private Long id;
        private String name;
        private String description;
        private boolean active;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    public static class BackendHomeKitOrder {
        private Long id;
        private BackendUser user;
        private BackendHomeKit homeKit;
        private String address;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public BackendUser getUser() {
            return user;
        }

        public void setUser(BackendUser user) {
            this.user = user;
        }

        public BackendHomeKit getHomeKit() {
            return homeKit;
        }

        public void setHomeKit(BackendHomeKit homeKit) {
            this.homeKit = homeKit;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class BackendUser {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String phoneNumber;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private boolean active;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    public static class CreateOrderRequest {
        private Long homeKitId;
        private String address;

        public CreateOrderRequest() {
        }

        public CreateOrderRequest(Long homeKitId, String address) {
            this.homeKitId = homeKitId;
            this.address = address;
        }

        public Long getHomeKitId() {
            return homeKitId;
        }

        public void setHomeKitId(Long homeKitId) {
            this.homeKitId = homeKitId;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }
    }
}
