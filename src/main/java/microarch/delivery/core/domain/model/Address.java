package microarch.delivery.core.domain.model;

import java.util.List;

import libs.ddd.ValueObject;
import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Address extends ValueObject<Address> {

    private final String country;
    private final String city;
    private final String street;
    private final String house;
    private final String apartment;

    public static Result<Address, Error> create(String country, String city, String street, String house,
            String apartment) {

        if (country == null || country.isBlank())
            return Result.failure(GeneralErrors.valueIsRequired("country"));
        if (city == null || city.isBlank())
            return Result.failure(GeneralErrors.valueIsRequired("city"));
        if (street == null || street.isBlank())
            return Result.failure(GeneralErrors.valueIsRequired("street"));
        if (house == null || house.isBlank())
            return Result.failure(GeneralErrors.valueIsRequired("house"));

        var address = new Address(country, city, street, house, apartment);
        return Result.success(address);
    }

    @Override
    protected Iterable<Object> equalityComponents() {
        return List.of(country, city, street, house, apartment);
    }
}
