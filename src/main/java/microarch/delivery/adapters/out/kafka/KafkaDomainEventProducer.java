package microarch.delivery.adapters.out.kafka;

import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import libs.ddd.DomainEvent;
import lombok.RequiredArgsConstructor;
import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import microarch.delivery.core.ports.DomainEventProducer;
import queues.order.events.OrderEventsProto;

@Component
@RequiredArgsConstructor
public class KafkaDomainEventProducer implements DomainEventProducer {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    @Value("${app.kafka.order-events-topic}")
    private String topic;

    @Override
    public void produce(DomainEvent event) {
        try {
            switch (event) {
            case OrderAssignedDomainEvent e -> kafkaTemplate.send(topic, e.getOrderId().toString(),
                    mapAssigned(e).toByteArray()).get();
            case OrderCompletedDomainEvent e -> kafkaTemplate.send(topic, e.getOrderId().toString(),
                    mapCompleted(e).toByteArray()).get();
            default -> throw new IllegalArgumentException("Unknown event type: " + event.getClass().getName());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Kafka publish interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Kafka publish failed", e);
        }
    }

    private OrderEventsProto.OrderAssignedIntegrationEvent mapAssigned(OrderAssignedDomainEvent event) {
        return OrderEventsProto.OrderAssignedIntegrationEvent.newBuilder()
                .setOrderId(event.getOrderId().toString())
                .build();
    }

    private OrderEventsProto.OrderCompletedIntegrationEvent mapCompleted(OrderCompletedDomainEvent event) {
        return OrderEventsProto.OrderCompletedIntegrationEvent.newBuilder()
                .setOrderId(event.getOrderId().toString())
                .build();
    }
}
