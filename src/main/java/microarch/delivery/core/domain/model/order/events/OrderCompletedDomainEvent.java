package microarch.delivery.core.domain.model.order.events;

import java.util.UUID;

import libs.ddd.DomainEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import microarch.delivery.core.domain.model.order.Order;

@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED)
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
