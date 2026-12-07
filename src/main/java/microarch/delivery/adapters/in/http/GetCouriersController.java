package microarch.delivery.adapters.in.http;

import java.util.List;

import lombok.RequiredArgsConstructor;
import microarch.delivery.core.application.queries.GetAllCouriersQuery;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandler;
import microarch.delivery.adapters.in.http.api.GetCouriersApi;
import microarch.delivery.adapters.in.http.model.Courier;
import microarch.delivery.adapters.in.http.model.Location;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class GetCouriersController implements GetCouriersApi {
    private final GetAllCouriersQueryHandler getAllCouriersQueryHandler;

    @Override
    public ResponseEntity<List<Courier>> getCouriers() {
        var result = getAllCouriersQueryHandler.handle(new GetAllCouriersQuery());
        if (result.isFailure()) {
            return ResponseEntity.internalServerError().build();
        }

        var couriers = result.getValue().couriers().stream()
                .map(dto -> new Courier(dto.id(), dto.name(), new Location(dto.x(), dto.y()))).toList();

        return ResponseEntity.ok(couriers);
    }
}