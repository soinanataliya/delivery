package microarch.delivery.adapters.in.http;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.MoveCourierApi;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.core.application.commands.MoveCourierCommand;
import microarch.delivery.core.application.commands.MoveCourierCommandHandler;

@RestController
@RequiredArgsConstructor
public class MoveCourierController implements MoveCourierApi {

    private final MoveCourierCommandHandler handler;

    @Override
    public ResponseEntity<Void> moveCourier(UUID courierId, Location location) {
        var locationResult = microarch.delivery.core.domain.model.Location.create(
                location.getX(), location.getY());

        var commandResult = MoveCourierCommand.create(courierId, locationResult.getValue());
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
