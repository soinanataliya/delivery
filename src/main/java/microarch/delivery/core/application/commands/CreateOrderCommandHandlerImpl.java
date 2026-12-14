package microarch.delivery.core.application.commands;

import org.springframework.stereotype.Service;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.GeoClient;
import microarch.delivery.core.ports.OrderRepository;

@Service
public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler {

    private final OrderRepository orderRepository;
    private final GeoClient geoClient;

    public CreateOrderCommandHandlerImpl(OrderRepository orderRepository, GeoClient geoClient) {
        this.orderRepository = orderRepository;
        this.geoClient = geoClient;
    }

    @Override
    public UnitResult<Error> handle(CreateOrderCommand command) {

        var existingOrder = orderRepository.findById(command.getOrderId());
        if (existingOrder.isPresent()) {
            return UnitResult.failure(GeneralErrors.alreadyExists("order", command.getOrderId()));
        }

        var volumeResult = Volume.create(command.getVolume());
        if (volumeResult.isFailure()) {
            return UnitResult.failure(volumeResult.getError());
        }

        var locationResult = geoClient.getLocation(command.getAddress());
        if (locationResult.isFailure()) {
            return UnitResult.failure(locationResult.getError());
        }

        var orderResult = Order.create(command.getOrderId(), volumeResult.getValue(), locationResult.getValue());
        if (orderResult.isFailure()) {
            return UnitResult.failure(orderResult.getError());
        }

        orderRepository.add(orderResult.getValue());
        return UnitResult.success();
    }
}
