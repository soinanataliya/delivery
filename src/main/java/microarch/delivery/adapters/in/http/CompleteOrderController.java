package microarch.delivery.adapters.in.http;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CompleteOrderApi;
import microarch.delivery.core.application.commands.CompleteOrderCommand;
import microarch.delivery.core.application.commands.CompleteOrderCommandHandler;

@RestController 
@RequiredArgsConstructor
public class CompleteOrderController implements CompleteOrderApi {
    
    private final CompleteOrderCommandHandler handler;

    @Override 
    public ResponseEntity<Void> completeOrder(UUID courierId, UUID orderId) {

          var commandResult = CompleteOrderCommand.create(courierId, orderId);

          if (commandResult.isFailure()) {
            return ResponseEntity.badRequest().build();
          }
        var result = handler.handle(commandResult.getValue());
             if (result.isFailure()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok().build();
    }
}
