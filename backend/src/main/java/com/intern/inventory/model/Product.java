package com.intern.inventory.model;
import jakarta.persistence.*;
import lombok.Data;
@Entity @Data
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
    private String name;
    @Column(unique = true) private String sku;
    private Double price;
    private Integer availableQuantity;
}
