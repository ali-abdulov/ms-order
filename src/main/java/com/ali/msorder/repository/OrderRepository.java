package com.ali.msorder.repository;

import com.ali.msorder.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByCourierId(Long courierId);
}