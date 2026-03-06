package com.pinecone.repository;

import com.pinecone.entity.HomeKit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HomeKitRepository extends JpaRepository<HomeKit, Long> {
}

