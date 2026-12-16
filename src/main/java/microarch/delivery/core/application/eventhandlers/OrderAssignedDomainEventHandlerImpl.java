package microarch.delivery.core.application.eventhandlers;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import microarch.delivery.core.ports.DomainEventProducer;

@Service
public class OrderAssignedDomainEventHandlerImpl {

    private final DomainEventProducer producer;

    public OrderAssignedDomainEventHandlerImpl(DomainEventProducer producer) {
        this.producer = producer;
    }

    @EventListener
    public void handle(OrderAssignedDomainEvent event) {
        producer.produce(event);
    }
}
