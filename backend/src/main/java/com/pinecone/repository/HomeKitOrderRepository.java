package com.pinecone.repository;

import com.pinecone.entity.HomeKitOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HomeKitOrderRepository extends JpaRepository<HomeKitOrder, Long> {

    List<HomeKitOrder> findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
