package com.pinecone.controller;

import com.pinecone.entity.HomeKit;
import com.pinecone.service.HomeKitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/home-kits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HomeKitController {

    private final HomeKitService homeKitService;

    @GetMapping
    public ResponseEntity<List<HomeKit>> getAllKits() {
        return ResponseEntity.ok(homeKitService.getAllKits());
    }
}

