package org.kata.store.repository;

import java.util.HashMap;
import java.util.Map;

import org.kata.store.domain.Order;

public class OrderRepositoryImpl implements OrderRepository {

    private Map<Long, Order> orders = new HashMap<>();
    
    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    @Override
    public Order findById(Long id) {
        return orders.get(id);
    }

}
