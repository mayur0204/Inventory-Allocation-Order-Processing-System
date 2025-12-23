package com.intern.inventory.model;
import jakarta.persistence.*;
import lombok.Data;

@Entity 
@Data
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;
    
    private String name;
    
    @Column(unique = true)
    private String email;
}
