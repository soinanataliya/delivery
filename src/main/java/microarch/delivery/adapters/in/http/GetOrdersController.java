package microarch.delivery.adapters.in.http;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetOrdersApi;
import microarch.delivery.adapters.in.http.model.Order;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQuery;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandler;
import microarch.delivery.adapters.in.http.model.Location;

@RestController
@RequiredArgsConstructor
public class GetOrdersController implements GetOrdersApi {

    private final GetNotCompletedOrdersQueryHandler handler;

    @Override
    public ResponseEntity<List<Order>> getOrders() {
        var result = handler.handle(new GetNotCompletedOrdersQuery());
        if (result.isFailure()) {
            return ResponseEntity.internalServerError().build();
        }
         var activeOrders = result.getValue().orders().stream()
                .map(dto -> new Order(dto.id(), new Location(dto.x(), dto.y())))
                .toList();

        return ResponseEntity.ok(activeOrders);
    }

}