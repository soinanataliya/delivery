package microarch.delivery.core.application.queries;

import java.util.List;

import microarch.delivery.core.application.queries.dto.CourierDto;

public record GetAllCouriersResponse(List<CourierDto> couriers) {
}
