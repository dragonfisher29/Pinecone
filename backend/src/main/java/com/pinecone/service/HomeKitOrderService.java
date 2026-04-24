package com.pinecone.service;

import com.pinecone.entity.HomeKit;
import com.pinecone.entity.HomeKitOrder;
import com.pinecone.entity.User;
import com.pinecone.repository.HomeKitOrderRepository;
import com.pinecone.repository.HomeKitRepository;
import com.pinecone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeKitOrderService {

    private final HomeKitOrderRepository homeKitOrderRepository;
    private final HomeKitRepository homeKitRepository;
    private final UserRepository userRepository;

    @Transactional
    public HomeKitOrder createOrder(Long userId, Long homeKitId, String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Shipping address is required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        HomeKit homeKit = homeKitRepository.findById(homeKitId)
                .orElseThrow(() -> new IllegalArgumentException("Home kit not found with id: " + homeKitId));

        HomeKitOrder order = HomeKitOrder.builder()
                .user(user)
                .homeKit(homeKit)
                .address(address)
                .status(HomeKitOrder.OrderStatus.PROCESSING)
                .build();

        return homeKitOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<HomeKitOrder> getOrdersByUser(Long userId) {
        return homeKitOrderRepository.findByUserId(userId);
    }

    @Transactional
    public HomeKitOrder updateOrderStatus(Long orderId, HomeKitOrder.OrderStatus status) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order id is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        HomeKitOrder order = homeKitOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
        order.setStatus(status);
        return homeKitOrderRepository.save(order);
    }
}
