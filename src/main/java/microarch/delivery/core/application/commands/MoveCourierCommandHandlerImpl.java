package microarch.delivery.core.application.commands;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;

@Service
public class MoveCourierCommandHandlerImpl implements MoveCourierCommandHandler {

    private final CourierRepository courierRepository;

    public MoveCourierCommandHandlerImpl(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    @Override
    public UnitResult<Error> handle(MoveCourierCommand command) {

        Optional<Courier> courierResult = courierRepository.findById(command.getCourierId());

        if (courierResult.isEmpty()) {
            return UnitResult.failure(GeneralErrors.notFound("courier", command.getCourierId()));
        }

        var courier = courierResult.get();
        var moveResult = courier.moveTo(command.getLocation());
        if (moveResult.isFailure()) {
            return moveResult;

        }
        courierRepository.update(courier);
        return UnitResult.success();
    }

}
