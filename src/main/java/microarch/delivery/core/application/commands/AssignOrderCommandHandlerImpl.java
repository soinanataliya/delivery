package microarch.delivery.core.application.commands;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import libs.ddd.DomainEventPublisher;
import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.domain.services.DispatchOrderService;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;

import java.util.List;

@Service
public class AssignOrderCommandHandlerImpl implements AssignOrderCommandHandler {

    private final OrderRepository orderRepository;
    private final CourierRepository courierRepository;
    private final DispatchOrderService dispatchOrderService;
    private final DomainEventPublisher domainEventPublisher;

    public AssignOrderCommandHandlerImpl(OrderRepository orderRepository, CourierRepository courierRepository,
            DispatchOrderService dispatchOrderService, DomainEventPublisher domainEventPublisher) {
        this.orderRepository = orderRepository;
        this.courierRepository = courierRepository;
        this.dispatchOrderService = dispatchOrderService;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(AssignOrderCommand command) {

        var orderResult = orderRepository.findAnyCreated();
        if (orderResult.isEmpty()) {
            return UnitResult.success();
        }

        var order = orderResult.get();
        var couriers = courierRepository.findAll().toArray(Courier[]::new);
        var dispatchResult = dispatchOrderService.dispatch(order, couriers);
        if (dispatchResult.isFailure()) {
            return UnitResult.failure(dispatchResult.getError());
        }
        orderRepository.update(order);
        courierRepository.update(dispatchResult.getValue());
        domainEventPublisher.publish(List.of(order));
        return UnitResult.success();

    }
}