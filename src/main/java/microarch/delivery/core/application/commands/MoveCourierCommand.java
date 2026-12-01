package microarch.delivery.core.application.commands;

import java.util.UUID;

import libs.errs.GeneralErrors;
import libs.errs.Error;
import libs.errs.Result;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.AccessLevel;
import microarch.delivery.core.domain.model.Location;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class MoveCourierCommand {
    private final UUID courierId;
    private final Location location;

    public static Result<MoveCourierCommand, Error> create(UUID courierId, Location location) {

        if (courierId == null) {
            return Result.failure(GeneralErrors.valueIsRequired("courierId"));
        }

        if (location == null) {
            return Result.failure(GeneralErrors.valueIsRequired("location"));
        }

        return Result.success(new MoveCourierCommand(courierId, location));
    }
}
