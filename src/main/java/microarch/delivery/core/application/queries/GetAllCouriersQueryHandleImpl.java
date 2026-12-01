package microarch.delivery.core.application.queries;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.dto.CourierDto;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;

@Service
public final class GetAllCouriersQueryHandleImpl implements GetAllCouriersQueryHandler {
    private final CourierRepository courierRepository;

    public GetAllCouriersQueryHandleImpl(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    @Override
    public Result<GetAllCouriersResponse, Error> handle(GetAllCouriersQuery query) {
        var couriers = courierRepository.findAll();

        List<CourierDto> couriersDto = couriers.stream().map(this::mapToDto).collect(Collectors.toList());

        return Result.success(new GetAllCouriersResponse(couriersDto));
    }

    private CourierDto mapToDto(Courier courier) {
        var location = courier.getLocation();
        return new CourierDto(courier.getId(), courier.getName(), location.getX(), location.getY());
    }
}
