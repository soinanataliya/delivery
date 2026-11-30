package microarch.delivery.core.application.commands;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.domain.model.order.OrderStatus;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;

@Service
public class CompleteOrderCommandHandlerImpl implements CompleteOrderCommandHandler {

    private final CourierRepository courierRepository;
    private final OrderRepository orderRepository;

    public CompleteOrderCommandHandlerImpl(CourierRepository courierRepository, OrderRepository orderRepository) {
        this.courierRepository = courierRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(CompleteOrderCommand command) {

        Optional<Courier> courierResult = courierRepository.findById(command.getCourierId());

        if (courierResult.isEmpty()) {
            return UnitResult.failure(GeneralErrors.notFound("courier", command.getCourierId()));
        }

        var orderResult = orderRepository.findById(command.getOrderId());
        if (orderResult.isEmpty()) {
            return UnitResult.failure(GeneralErrors.notFound("order", command.getOrderId()));
        }

        var courier = courierResult.get();
        var order = orderResult.get();

        var assignment = courier.getAssignments().stream().filter(item -> item.getOrderId().equals(order.getId()))
                .findFirst();
        if (assignment.isEmpty()) {
            return UnitResult.failure(GeneralErrors.notFound("assignment for order", order.getId()));
        }

        if (order.getStatus() != OrderStatus.Assigned) {
            return order.complete();
        }

        var assignmentResult = courier.completeAssignment(assignment.get().getId());
        if (assignmentResult.isFailure()) {
            return assignmentResult;
        }

        var completeResult = order.complete();
        if (completeResult.isFailure()) {
            return completeResult;
        }

        courierRepository.update(courier);
        orderRepository.update(order);
        return UnitResult.success();

    }

}
