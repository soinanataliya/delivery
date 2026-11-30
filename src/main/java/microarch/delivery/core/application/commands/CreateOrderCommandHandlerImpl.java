package microarch.delivery.core.application.commands;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.OrderRepository;

@Service
public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler {

    private final OrderRepository orderRepository;

    public CreateOrderCommandHandlerImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public UnitResult<Error> handle(CreateOrderCommand command) {

        var volumeResult = Volume.create(command.getVolume());

        if (volumeResult.isFailure()) {
            return UnitResult.failure(volumeResult.getError());
        }

        var random = ThreadLocalRandom.current();
        int x = random.nextInt(1, 11);
        int y = random.nextInt(1, 11);
        var location = Location.create(x, y).getValue();

        var orderResult = Order.create(command.getOrderId(), volumeResult.getValue(), location);
        if (orderResult.isFailure()) {
            return UnitResult.failure(orderResult.getError());
        }

        orderRepository.add(orderResult.getValue());
        return UnitResult.success();
    }

}
