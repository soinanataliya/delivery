package microarch.delivery.core.application.eventhandlers;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import microarch.delivery.core.ports.DomainEventProducer;

@Service
public class OrderCompletedDomainEventHandlerImpl {

    private final DomainEventProducer producer;

    public OrderCompletedDomainEventHandlerImpl(DomainEventProducer producer) {
        this.producer = producer;
    }

    @EventListener
    public void handle(OrderCompletedDomainEvent event) {
        producer.produce(event);
    }
}
