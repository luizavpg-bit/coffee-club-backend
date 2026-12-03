
package com.luizavpg.coffeeclub.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.luizavpg.coffeeclub.model.Order;
import com.luizavpg.coffeeclub.model.User;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {

        User user = new User();
        user.setName("Maria Souza");
        user.setEmail("maria.souza@email.com");
        user.setPassword("password123");

        user = userRepository.save(user);

        Order order = new Order();
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(new BigDecimal("4599.90"));
        order.setUser(user);

        orderRepository.save(order);
    }

    @Test
    void shouldFindOrdersByUserName() {

        List<Order> result =
                orderRepository.findByUser_NameContainingIgnoreCase("maria");

        assertFalse(result.isEmpty());
        assertEquals("Maria Souza", result.get(0).getUser().getName());
    }

    @Test
    void shouldReturnEmptyListWhenUserDoesNotExist() {

        List<Order> result =
                orderRepository.findByUser_NameContainingIgnoreCase("Joao");

        assertTrue(result.isEmpty());
    }
}
