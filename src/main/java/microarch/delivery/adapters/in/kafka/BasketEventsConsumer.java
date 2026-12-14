package microarch.delivery.adapters.in.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import queues.basket.events.BasketEventsProto;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BasketEventsConsumer {
    private final CreateOrderCommandHandler createOrderCommandHandler;

    @KafkaListener(topics = "${app.kafka.basket-events-topic}")
    public void listen(byte[] message) {
        try {
            var event = BasketEventsProto.BasketConfirmedIntegrationEvent.parseFrom(message);
            // Создаем команду
            var createCommandResult = CreateOrderCommand.create(UUID.fromString(event.getBasketId()),
                    event.getAddress().getCountry(),
                    event.getAddress().getCity(),
                    event.getAddress().getStreet(),
                    event.getAddress().getHouse(),
                    event.getAddress().getApartment(),
                    event.getVolume());
            if (createCommandResult.isFailure()) {
                log.error("Failed to create command from basket event: {}", createCommandResult.getError());
                return;
            }
            var command = createCommandResult.getValue();

            // Обрабатываем команду
            var handleCommandResult = this.createOrderCommandHandler.handle(command);
            if (handleCommandResult.isFailure()) {
                log.error("Failed to handle command: {}", handleCommandResult.getError());
                return;
            }

        } catch (com.google.protobuf.InvalidProtocolBufferException ex) {
            throw new RuntimeException("Failed to parse protobuf message", ex);
        }
    }
}