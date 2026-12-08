package org.kata.store.cucumber;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.domain.User;
import org.kata.store.repository.OrderRepositoryImpl;
import org.kata.store.repository.UserRepositoryImpl;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class OrderSteps {
    
    private UserRepositoryImpl userRepository = new UserRepositoryImpl();
    private OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();

    private UserService userService = new UserService(userRepository);
    private OrderService orderService = new OrderService(userRepository, orderRepository);

    private Order order;

    @Given("un usuario con id {int} llamado {string} {string}")
    public void registerUser(int id, String name, String surname) {
        User user = new User(id, name, surname);
        userService.registerUser(user);
    }

    @When("el usuario {int} crea un pedido de {double} euros")
    public void createOrder(int userId, double price) {
        order = orderService.createOrder(10L, userId, price);
    }

    @Then("el pedido está en estado {string}")
    public void checkOrderStatus(String status) {
        assertEquals(OrderStatus.valueOf(status), order.getStatus());
    }

    @Given("un pedido en estado {string}")
    public void createOrderWithStatus(String status) {
        userService.registerUser(new User(1L, "Ana", "García"));
        order = orderService.createOrder(10L, 1L, 50.0);

        OrderStatus currentStatus = OrderStatus.valueOf(status);

        if (currentStatus == OrderStatus.PROCESSED) {
            orderService.changeOrderStatus(order, OrderStatus.PROCESSED);
        } else if (currentStatus == OrderStatus.DISPATCHED) {
            orderService.changeOrderStatus(order, OrderStatus.PROCESSED);
            orderService.changeOrderStatus(order, OrderStatus.DISPATCHED);
        }
    }

    @When("avanzo el pedido")
    public void advanceOrder() {
        switch (order.getStatus()) {
            case DRAFT:
                orderService.changeOrderStatus(order, OrderStatus.PROCESSED);
                break;
            case PROCESSED:
                orderService.changeOrderStatus(order, OrderStatus.DISPATCHED);
                break;
            case DISPATCHED:
                orderService.changeOrderStatus(order, OrderStatus.DELIVERED);
                break;
            default:
                throw new IllegalStateException("Invalid status transition");
        }
    }
}
