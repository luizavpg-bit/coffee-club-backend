
package com.luizavpg.coffeeclub.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.luizavpg.coffeeclub.model.Order;
import com.luizavpg.coffeeclub.model.User;
import com.luizavpg.coffeeclub.repository.OrderRepository;
import com.luizavpg.coffeeclub.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Optional<Order> getById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getByUserName(String userName) {
        return orderRepository.findByUser_NameContainingIgnoreCase(userName);
    }

    public Optional<Order> createOrder(Order order) {

        if (order.getUser() == null || order.getUser().getId() == null) {
            return Optional.empty();
        }

        Optional<User> user = userRepository.findById(order.getUser().getId());

        if (user.isEmpty()) {
            return Optional.empty();
        }

        order.setId(null);
        order.setUser(user.get());

        return Optional.of(orderRepository.save(order));
    }

    public Optional<Order> updateOrder(Order order) {

        if (order.getId() == null) {
            return Optional.empty();
        }

        Optional<Order> existingOrder = orderRepository.findById(order.getId());

        if (existingOrder.isEmpty()) {
            return Optional.empty();
        }

        if (order.getUser() == null || order.getUser().getId() == null) {
            return Optional.empty();
        }

        Optional<User> user = userRepository.findById(order.getUser().getId());

        if (user.isEmpty()) {
            return Optional.empty();
        }

        Order updatedOrder = existingOrder.get();

        updatedOrder.setOrderDate(order.getOrderDate());
        updatedOrder.setDeliveryDate(order.getDeliveryDate());
        updatedOrder.setTotalAmount(order.getTotalAmount());
        updatedOrder.setStatus(order.getStatus());
        updatedOrder.setUser(user.get());

        return Optional.of(orderRepository.save(updatedOrder));
    }

    public boolean deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {
            return false;
        }

        orderRepository.deleteById(id);
        return true;
    }
}
