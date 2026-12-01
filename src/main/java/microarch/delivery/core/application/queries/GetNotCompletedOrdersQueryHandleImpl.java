package microarch.delivery.core.application.queries;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.dto.OrderDto;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.OrderRepository;

@Service
public final class GetNotCompletedOrdersQueryHandleImpl implements GetNotCompletedOrdersQueryHandler {
    private final OrderRepository orderRepository;

    public GetNotCompletedOrdersQueryHandleImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Result<GetNotCompletedOrdersResponse, Error> handle(GetNotCompletedOrdersQuery query) {
        var orders = orderRepository.findAllNotCompleted();
        var response = mapToDto(orders);

        return Result.success(response);
    }

    private GetNotCompletedOrdersResponse mapToDto(List<Order> orders) {
        List<OrderDto> ordersDto = orders.stream()
                .map(currOrder -> {
                    var location = currOrder.getLocation();
                    return new OrderDto(currOrder.getId(), location.getX(), location.getY());
                })
                .collect(Collectors.toList());

        return new GetNotCompletedOrdersResponse(ordersDto);
    }
}
