package com.example.inventory.repository;
import com.example.inventory.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ReservationRepository extends JpaRepository<Reservation,Long>{Optional<Reservation> findByOrderId(Long orderId);}
