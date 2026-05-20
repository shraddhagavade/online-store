package com.itk.onlinestore.service;

import com.itk.onlinestore.dto.OrderRequest;
import com.itk.onlinestore.entity.Order;
import com.itk.onlinestore.entity.User;
import com.itk.onlinestore.exception.ResourceNotFoundException;
import com.itk.onlinestore.repository.OrderRepository;
import com.itk.onlinestore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(Long userId) {
        ensureUserExists(userId);
        return orderRepository.findByUserId(userId);
    }

    @Transactional
    public Order createOrder(Long userId, OrderRequest request) {
        User user = getUserEntity(userId);
        Order order = new Order();
        applyRequest(order, request);
        order.setUser(user);
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(Long userId, Long orderId, OrderRequest request) {
        ensureUserExists(userId);
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId + " for user " + userId));
        applyRequest(order, request);
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long userId, Long orderId) {
        ensureUserExists(userId);
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId + " for user " + userId));
        orderRepository.delete(order);
    }

    private User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }

    private void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id " + userId);
        }
    }

    private void applyRequest(Order order, OrderRequest request) {
        order.setProducts(request.getProducts());
        order.setOrderTotal(request.getOrderTotal());
        order.setStatus(request.getStatus());
    }
}
