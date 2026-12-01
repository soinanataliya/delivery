package microarch.delivery.core.application.commands;

import libs.errs.UnitResult;
import libs.errs.Error;

public interface MoveCourierCommandHandler {
    UnitResult<Error> handle(MoveCourierCommand command);
}