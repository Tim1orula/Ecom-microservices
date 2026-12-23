package com.example.inventory.repository;
import com.example.inventory.entity.ReservationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReservationItemRepository extends JpaRepository<ReservationItem,Long>{List<ReservationItem> findByOrderId(Long orderId);}
