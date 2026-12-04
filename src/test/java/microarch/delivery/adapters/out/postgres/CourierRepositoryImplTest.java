package microarch.delivery.adapters.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.CourierRepository;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourierRepositoryIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    CourierRepository repository;

    @Autowired
    PlatformTransactionManager transactionManager;

    private Courier createCourier() {
        var location = Location.create(1, 2).getValue();
        return Courier.create("Иван", location).getValue();
    }

    @Test
    void CanAddAndFindCourierById() {
        // Arrange
        var courier = createCourier();

        // Act
        repository.add(courier);
        var loaded = repository.findById(courier.getId());

        // Assert
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getId()).isEqualTo(courier.getId());
        assertThat(loaded.get().getName()).isEqualTo(courier.getName());
    }

    @Test
    void CanFindAllCouriers() {
        // Arrange
        var first = createCourier();
        var second = createCourier();

        // Act
        repository.add(first);
        repository.add(second);
        var all = repository.findAll();

        // Assert
        assertThat(all).extracting(currCourier -> currCourier.getId()).contains(first.getId(), second.getId());
    }

    @Test
    void CanUpdateCourierWithNewAssignment() {
        // Arrange
        var courier = createCourier();
        repository.add(courier);

        var orderId = UUID.randomUUID();
        var order = Order.create(orderId, Volume.create(5).getValue(), Location.create(3, 4).getValue()).getValue();

        // Act
        var transactionTemplate = new TransactionTemplate(transactionManager);
        var assignResult = transactionTemplate.execute(status -> {
            var loaded = repository.findById(courier.getId()).get();
            var result = loaded.assignOrder(order);
            repository.update(loaded);
            return result;
        });

        // Assert
        assertThat(assignResult).isNotNull();
        assertThat(assignResult.isSuccess()).isTrue();
        var hasAssignment = transactionTemplate.execute(status -> repository.findById(courier.getId()).get()
                .hasAssignmentForOrder(orderId));
        assertThat(hasAssignment).isTrue();
    }
}