package microarch.delivery.core.domain.model.order.events;

import java.util.UUID;

import libs.ddd.DomainEvent;
import microarch.delivery.core.domain.model.order.Order;

public final class OrderCompletedDomainEvent extends DomainEvent {
    private final UUID orderId;

    public OrderCompletedDomainEvent(Order order) {
        super(order);
        this.orderId = order.getId();
    }

    public UUID getOrderId() {
        return orderId;
    }
}
