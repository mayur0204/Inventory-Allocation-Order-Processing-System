package com.intern.inventory.service;
import com.intern.inventory.model.*;
import com.intern.inventory.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private CustomerRepository customerRepository;

    @Transactional
    public Order createOrder(Long customerId, List<OrderItem> requests) {
        // Validate Customer Exists
        if (!customerRepository.existsById(customerId)) {
           // For this task, we can just throw exception
           throw new RuntimeException("Customer not found");
        }

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setCreatedAt(LocalDateTime.now());
        
        double total = 0;
        boolean allAllocated = true;
        boolean noneAllocated = true;

        for (OrderItem item : requests) {
            Product product = productRepository.findByIdWithLock(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            int canAllocate = Math.min(item.getRequestedQty(), product.getAvailableQuantity());
            
            // Deduct Stock
            product.setAvailableQuantity(product.getAvailableQuantity() - canAllocate);
            productRepository.save(product);

            item.setAllocatedQty(canAllocate);
            item.setPriceAtOrderTime(product.getPrice());
            total += (canAllocate * product.getPrice());

            if (canAllocate < item.getRequestedQty()) allAllocated = false;
            if (canAllocate > 0) noneAllocated = false;
            order.getItems().add(item);
        }

        if (noneAllocated) order.setStatus("REJECTED");
        else if (allAllocated) order.setStatus("COMPLETED");
        else order.setStatus("PARTIAL");

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if ("CANCELLED".equals(order.getStatus()) || "REJECTED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel");
        }
        
        for (OrderItem item : order.getItems()) {
            if (item.getAllocatedQty() > 0) {
                Product product = productRepository.findByIdWithLock(item.getProductId()).get();
                product.setAvailableQuantity(product.getAvailableQuantity() + item.getAllocatedQty());
                productRepository.save(product);
            }
        }
        
        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
}
