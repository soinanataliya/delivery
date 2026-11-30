package microarch.delivery.core.application.queries;

import java.util.List;

import microarch.delivery.core.application.queries.dto.OrderDto;

public record GetNotCompletedOrdersResponse(List<OrderDto> orders) {
}
