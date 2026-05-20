package com.itk.onlinestore.dto;

import com.itk.onlinestore.entity.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class OrderRequest {

    @NotEmpty(message = "At least one product is required")
    private List<@NotBlank(message = "Product name is required") String> products;

    @NotNull(message = "Order total is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Order total must be greater than zero")
    private BigDecimal orderTotal;

    @NotNull(message = "Order status is required")
    private OrderStatus status;

    public List<String> getProducts() {
        return products;
    }

    public void setProducts(List<String> products) {
        this.products = products;
    }

    public BigDecimal getOrderTotal() {
        return orderTotal;
    }

    public void setOrderTotal(BigDecimal orderTotal) {
        this.orderTotal = orderTotal;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
