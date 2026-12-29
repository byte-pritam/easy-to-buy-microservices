package com.easytobuy.inventory.repository;

import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    public Optional<InventoryReservation> findByOrderId(Long orderId);
    public Optional<InventoryReservation> findLockByOrderId(Long orderId);

}
