package com.intern.inventory.controller;
import com.intern.inventory.model.*;
import com.intern.inventory.service.OrderService;
import com.intern.inventory.repository.ProductRepository;
import com.intern.inventory.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class InventoryController {
    @Autowired private OrderService orderService;
    @Autowired private ProductRepository productRepository;
    @Autowired private CustomerRepository customerRepository;

    // --- Product APIs ---
    @GetMapping("/products")
    public List<Product> getAllProducts() { return productRepository.findAll(); }

    @PostMapping("/products")
    public Product addProduct(@RequestBody Product p) { return productRepository.save(p); }

    // --- Customer APIs ---
    @GetMapping("/customers")
    public List<Customer> getAllCustomers() { return customerRepository.findAll(); }

    @PostMapping("/customers")
    public Customer addCustomer(@RequestBody Customer c) { return customerRepository.save(c); }

    // --- Order APIs ---
    @PostMapping("/orders")
    public Order createOrder(@RequestBody OrderRequest request) {
        return orderService.createOrder(request.getCustomerId(), request.getItems());
    }

    @PostMapping("/orders/{id}/cancel")
    public Order cancelOrder(@PathVariable Long id) { return orderService.cancelOrder(id); }
}

class OrderRequest {
    private Long customerId;
    private List<OrderItem> items;
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
