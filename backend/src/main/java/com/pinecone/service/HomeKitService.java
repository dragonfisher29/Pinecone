package com.pinecone.service;

import com.pinecone.entity.HomeKit;
import com.pinecone.repository.HomeKitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeKitService {

    private final HomeKitRepository homeKitRepository;

    @Transactional(readOnly = true)
    public List<HomeKit> getAllKits() {
        List<HomeKit> kits = homeKitRepository.findAll();
        if (kits.isEmpty()) {
            kits = seedDefaultKits();
        }
        return kits;
    }

    @Transactional
    public List<HomeKit> seedDefaultKits() {
        if (homeKitRepository.count() > 0) {
            return homeKitRepository.findAll();
        }
        List<HomeKit> kits = List.of(
                HomeKit.builder()
                        .name("Chlamydia & Gonorrhea Home Kit")
                        .description("Discreet home collection kit for Chlamydia and Gonorrhea.")
                        .build(),
                HomeKit.builder()
                        .name("HIV Home Test Kit")
                        .description("Confidential HIV home test with clear instructions.")
                        .build(),
                HomeKit.builder()
                        .name("Syphilis Home Test Kit")
                        .description("Home kit for Syphilis screening.")
                        .build(),
                HomeKit.builder()
                        .name("Full Sexual Health Screen (4-in-1)")
                        .description("Comprehensive home kit covering common STIs.")
                        .build()
        );
        return homeKitRepository.saveAll(kits);
    }
}

