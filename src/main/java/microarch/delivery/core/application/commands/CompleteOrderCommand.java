package microarch.delivery.core.application.commands;

import java.util.UUID;

import libs.errs.GeneralErrors;
import libs.errs.Error;
import libs.errs.Result;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.AccessLevel;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CompleteOrderCommand {
    private final UUID courierId;
    private final UUID orderId;

    public static Result<CompleteOrderCommand, Error> create(UUID courierId, UUID orderId) {

        if (courierId == null) {
            return Result.failure(GeneralErrors.valueIsRequired("courierId"));
        }

        if (orderId == null) {
            return Result.failure(GeneralErrors.valueIsRequired("orderId"));
        }

        return Result.success(new CompleteOrderCommand(courierId, orderId));
    }
}
