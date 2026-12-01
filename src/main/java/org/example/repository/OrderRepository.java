package org.example.repository;

import org.example.model.Order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderRepository {
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextId = 1;

    public int nextId() {
        return nextId++;
    }

    public void save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }
        orders.put(order.getId(), order);
    }

    public Order findById(int id) {
        return orders.get(id);
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }
}