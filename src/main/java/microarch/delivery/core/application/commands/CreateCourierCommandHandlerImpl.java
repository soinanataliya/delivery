package microarch.delivery.core.application.commands;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;

@Service
public class CreateCourierCommandHandlerImpl implements CreateCourierCommandHandler {
    private final CourierRepository courierRepository;

    public CreateCourierCommandHandlerImpl(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(CreateCourierCommand command) {
        var location = Location.create(1, 1).getValueOrThrow();
        var courierResult = Courier.create(command.getName(), location);
        if (courierResult.isFailure()) {
            return UnitResult.failure(courierResult.getError());
        }

        courierRepository.add(courierResult.getValue());
        return UnitResult.success();
    }
}