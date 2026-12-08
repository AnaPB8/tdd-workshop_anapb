package org.kata.store.domain;

/*
 * TODO: Pedido de la tienda.
 *
 * Datos: id de pedido, id de usuario, estado (OrderStatus) y precio.
 *
 * Requisitos (escribe primero el test de cada uno):
 *   - Un pedido nuevo empieza en estado DRAFT.
 *   - El precio tiene que ser mayor que 0.
 *   - Cambia de estado siguiendo el flujo descrito en OrderStatus.
 *
 * Pista: para el precio, piensa en los casos límite (0, negativo, decimales).
 * Un @ParameterizedTest te ahorra repetir tests casi iguales.
 */
public class Order {

    private Long id;
    private Long userId;
    private Double price;
    private OrderStatus status;

    public Order(long id, long userId, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        this.id = id;
        this.userId = userId;
        this.price = price;
        this.status = OrderStatus.DRAFT;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public void process() {
        changeStatus(OrderStatus.PROCESSED,
            "Only draft orders can be processed");
    }

    public void dispatch() {
        changeStatus(OrderStatus.DISPATCHED,
            "Only processed orders can be dispatched");
    }

    public void deliver() {
        changeStatus(OrderStatus.DELIVERED,
            "Only dispatched orders can be delivered");
    }

    private void changeStatus(OrderStatus newStatus, String errorMessage) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(errorMessage);
        }

        this.status = newStatus;
    }

    public Long getId() {
        return this.id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Double getPrice() {
        return this.price;
    }
}
