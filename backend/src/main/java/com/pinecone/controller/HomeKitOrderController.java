package com.pinecone.controller;

import com.pinecone.dto.HomeKitOrderRequest;
import com.pinecone.entity.HomeKitOrder;
import com.pinecone.service.HomeKitOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home-kits/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HomeKitOrderController {

    private final HomeKitOrderService homeKitOrderService;

    @PostMapping("/user/{userId}")
    public ResponseEntity<HomeKitOrder> createOrder(
            @PathVariable Long userId,
            @Valid @RequestBody HomeKitOrderRequest request) {
        try {
            HomeKitOrder order = homeKitOrderService.createOrder(userId, request.getHomeKitId(), request.getAddress());
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .header("X-Error-Reason", e.getMessage())
                    .build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<HomeKitOrder>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(homeKitOrderService.getOrdersByUser(userId));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<HomeKitOrder> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody(required = false) Map<String, String> body) {
        String statusValue = body == null ? null : body.get("status");
        if (statusValue == null || statusValue.isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .header("X-Error-Reason", "status is required")
                    .build();
        }

        try {
            HomeKitOrder.OrderStatus status = HomeKitOrder.OrderStatus.valueOf(statusValue.trim());
            HomeKitOrder updated = homeKitOrderService.updateOrderStatus(orderId, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .header("X-Error-Reason", e.getMessage())
                    .build();
        }
    }
}

