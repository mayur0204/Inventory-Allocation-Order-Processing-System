package com.intern.inventory.model;
import jakarta.persistence.*;
import lombok.Data;
@Entity @Data
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private Integer requestedQty;
    private Integer allocatedQty;
    private Double priceAtOrderTime;
}
