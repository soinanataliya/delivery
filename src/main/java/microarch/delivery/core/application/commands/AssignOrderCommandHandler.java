package microarch.delivery.core.application.commands;

import libs.errs.UnitResult;
import libs.errs.Error;

public interface AssignOrderCommandHandler {
    UnitResult<Error> handle(AssignOrderCommand command);
}
