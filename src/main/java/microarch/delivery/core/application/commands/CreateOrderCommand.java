package microarch.delivery.core.application.commands;

import java.util.UUID;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import microarch.delivery.core.domain.model.Address;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CreateOrderCommand {
    private final UUID orderId;
    private final Address address;
    private final int volume;

    public static Result<CreateOrderCommand, Error> create(UUID orderId, String country, String city, String street,
            String house, String apartment, int volume) {

        if (orderId == null) {
            return Result.failure(GeneralErrors.valueIsRequired("orderId"));
        }

        var addressResult = Address.create(country, city, street, house, apartment);
        if (addressResult.isFailure()) {
            return Result.failure(addressResult.getError());
        }

        return Result.success(new CreateOrderCommand(orderId, addressResult.getValue(), volume));
    }
}
