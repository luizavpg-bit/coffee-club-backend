
package com.luizavpg.coffeeclub.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.luizavpg.coffeeclub.model.Order;
import com.luizavpg.coffeeclub.model.User;
import com.luizavpg.coffeeclub.security.JwtService;
import com.luizavpg.coffeeclub.security.UserDetailsServiceImpl;
import com.luizavpg.coffeeclub.service.OrderService;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    private static final String ORDER_JSON =
            "{\"id\":1,\"orderDate\":\"2026-12-03\","
            + "\"totalAmount\":4599.90,\"user\":{\"id\":1}}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void shouldReturn200WhenGettingAllOrders() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setName("Maria Souza");
        user.setEmail("maria.souza@email.com");

        Order order = new Order();
        order.setId(1L);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(new BigDecimal("4599.90"));
        order.setUser(user);

        when(orderService.getAll()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenSearchingOrdersByUserName() throws Exception {

        when(orderService.getByUserName("Maria")).thenReturn(List.of());

        mockMvc.perform(get("/orders/search")
                        .param("userName", "Maria"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenOrderDoesNotExist() throws Exception {

        when(orderService.getById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn201WhenCreatingValidOrder() throws Exception {

        when(orderService.createOrder(any(Order.class)))
                .thenReturn(Optional.of(new Order()));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn400WhenOrderCannotBeCreated() throws Exception {

        when(orderService.createOrder(any(Order.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200WhenUpdatingExistingOrder() throws Exception {

        when(orderService.updateOrder(any(Order.class)))
                .thenReturn(Optional.of(new Order()));

        mockMvc.perform(put("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingOrder() throws Exception {

        when(orderService.updateOrder(any(Order.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn204WhenDeletingExistingOrder() throws Exception {

        when(orderService.deleteOrder(1L)).thenReturn(true);

        mockMvc.perform(delete("/orders/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistingOrder() throws Exception {

        when(orderService.deleteOrder(99L)).thenReturn(false);

        mockMvc.perform(delete("/orders/99"))
                .andExpect(status().isNotFound());
    }
}
