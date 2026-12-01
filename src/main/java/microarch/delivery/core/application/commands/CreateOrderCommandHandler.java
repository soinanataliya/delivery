package microarch.delivery.core.application.commands;

import libs.errs.UnitResult;
import libs.errs.Error;

public interface CreateOrderCommandHandler {
    UnitResult<Error> handle(CreateOrderCommand command);
}