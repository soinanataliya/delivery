package microarch.delivery.adapters.in.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;

@Component
@RequiredArgsConstructor
@Slf4j
public class AssignOrdersJob {

    private final AssignOrderCommandHandler assignOrderCommandHandler;

    @Scheduled(fixedRate = 1000)
    public void assignOrders() {
        var commandResult = AssignOrderCommand.create();
        if (commandResult.isFailure()) {
            log.error("Assign order failed: {}", commandResult.getError().getMessage());
            return;
        }

        var result = assignOrderCommandHandler.handle(commandResult.getValue());
        if (result.isFailure()) {
            log.error("Assign order failed: {}", result.getError().getMessage());
        }
    }
}