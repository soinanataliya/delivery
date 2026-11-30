package microarch.delivery.core.application.commands;

import libs.errs.UnitResult;
import libs.errs.Error;

public interface CompleteOrderCommandHandler {
    UnitResult<Error> handle(CompleteOrderCommand command);
}