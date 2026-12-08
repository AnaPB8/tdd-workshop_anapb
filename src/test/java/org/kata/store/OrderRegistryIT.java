package org.kata.store;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.domain.User;
import org.kata.store.repository.OrderRepositoryImpl;
import org.kata.store.repository.UserRepositoryImpl;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

/*
 * Prueba de integración (repositorio en memoria obligatorio, TestContainers opcional).
 *
 * A diferencia de los tests unitarios, aquí NO se usan mocks: se conectan las piezas reales
 * (servicios + repositorios) y se prueba un flujo completo. Por ejemplo:
 *
 *   dar de alta un usuario -> crear un pedido -> avanzarlo hasta DELIVERED -> comprobar su estado final
 *
 * Opciones:
 *   - Repositorios en memoria (lo mínimo).
 *   - Extra: repositorios con PostgreSQL probados con Testcontainers
 *     (@Testcontainers, @Container y PostgreSQLContainer; las dependencias ya están en el pom.xml).
 *
 * Las clases que terminan en IT las ejecuta maven-failsafe-plugin con `mvn verify`, no con `mvn test`.
 * 
 * Tests implementados:
 *   - shouldRegisterUserAndDeliverOrder
 *   - shouldRetrieveDeliveredOrderFromRepository
 * 
 */
class OrderRegistryIT {

    @Test
    public void shouldRegisterUserAndDeliverOrder() {
        // Arrange
        UserRepositoryImpl userRepository = new UserRepositoryImpl();
        OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();

        UserService userService = new UserService(userRepository);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        User user = new User(1L, "Marta", "Lopez");

        // Act
        userService.registerUser(user);
        Order order = orderService.createOrder(10L, user.getId(), 100.54);

        orderService.changeOrderStatus(order, OrderStatus.PROCESSED);
        orderService.changeOrderStatus(order, OrderStatus.DISPATCHED);
        orderService.changeOrderStatus(order, OrderStatus.DELIVERED);

        // Assert
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    public void shouldRetrieveDeliveredOrderFromRepository() {
        // Arrange
        UserRepositoryImpl userRepository = new UserRepositoryImpl();
        OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();

        UserService userService = new UserService(userRepository);
        OrderService orderService = new OrderService(
            userRepository, orderRepository);

        User user = new User(1L, "Marta", "Lopez");

        // Act
        userService.registerUser(user);
        Order order = orderService.createOrder(10L, user.getId(), 100.54);

        orderService.changeOrderStatus(order, OrderStatus.PROCESSED);
        orderService.changeOrderStatus(order, OrderStatus.DISPATCHED);
        orderService.changeOrderStatus(order, OrderStatus.DELIVERED);

        Order retrievedOrder = orderRepository.findById(order.getId());

        // Assert
        assertEquals(OrderStatus.DELIVERED, retrievedOrder.getStatus());
    }
}
