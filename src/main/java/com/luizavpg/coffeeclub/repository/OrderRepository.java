
package com.luizavpg.coffeeclub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luizavpg.coffeeclub.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser_NameContainingIgnoreCase(String userName);

}

