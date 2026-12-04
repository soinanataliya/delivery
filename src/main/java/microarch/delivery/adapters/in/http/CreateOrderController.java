package microarch.delivery.adapters.in.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CreateOrderApi;
import microarch.delivery.adapters.in.http.model.CreateOrderResponse;
import microarch.delivery.adapters.in.http.model.NewOrder;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;

@RestController
@RequiredArgsConstructor
public class CreateOrderController implements CreateOrderApi {

    private final CreateOrderCommandHandler handler;

    @Override
    public ResponseEntity<CreateOrderResponse> createOrder(NewOrder newOrder) {

        var commandResult = CreateOrderCommand.create(newOrder.getId(),
                newOrder.getAddress().getCountry(),
                newOrder.getAddress().getCity(),
                newOrder.getAddress().getStreet(),
                newOrder.getAddress().getHouse(),
                newOrder.getAddress().getApartment(),
                newOrder.getVolume());

        if (commandResult.isFailure()) {
            return ResponseEntity.badRequest().build();
        }

        var result = handler.handle(commandResult.getValue());
        if (result.isFailure()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateOrderResponse(commandResult.getValue().getOrderId()));

    }
}
