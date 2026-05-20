package com.itk.onlinestore.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.itk.onlinestore.dto.OrderRequest;
import com.itk.onlinestore.entity.Order;
import com.itk.onlinestore.service.OrderService;
import com.itk.onlinestore.view.Views;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @JsonView(Views.UserDetails.class)
    public List<Order> getOrders(@PathVariable Long userId) {
        return orderService.getOrdersByUserId(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @JsonView(Views.UserDetails.class)
    public Order createOrder(@PathVariable Long userId, @Valid @RequestBody OrderRequest request) {
        return orderService.createOrder(userId, request);
    }

    @PutMapping("/{orderId}")
    @JsonView(Views.UserDetails.class)
    public Order updateOrder(@PathVariable Long userId, @PathVariable Long orderId, @Valid @RequestBody OrderRequest request) {
        return orderService.updateOrder(userId, orderId, request);
    }

    @DeleteMapping("/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        orderService.deleteOrder(userId, orderId);
    }
}
