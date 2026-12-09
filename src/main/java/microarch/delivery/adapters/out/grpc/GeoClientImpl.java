package microarch.delivery.adapters.out.grpc;

import org.springframework.stereotype.Service;

import clients.geo.GeoGrpc;
import clients.geo.GeoProto.GetGeolocationReply;
import clients.geo.GeoProto.GetGeolocationRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.ApplicationProperties;
import microarch.delivery.core.domain.model.Address;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.ports.GeoClient;

@Service
public class GeoClientImpl implements GeoClient {

    private final ManagedChannel channel;
    private final GeoGrpc.GeoBlockingStub stub;

    public GeoClientImpl(ApplicationProperties properties) {
        this.channel = ManagedChannelBuilder
                .forAddress(properties.getGrpc().getGeoService().getHost(),
                        properties.getGrpc().getGeoService().getPort())
                .usePlaintext()
                .build();
        this.stub = GeoGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        if (!channel.isShutdown()) {
            channel.shutdown();
        }
    }

    @Override
    public Result<Location, Error> getLocation(Address address) {
        var request = GetGeolocationRequest.newBuilder()
                .setStreet(address.getStreet())
                .build();

        try {
            GetGeolocationReply response = stub.getGeolocation(request);
            var locationResult = Location.create(
                    response.getLocation().getX(),
                    response.getLocation().getY());

            return locationResult.isSuccess()
                    ? Result.success(locationResult.getValue())
                    : Result.failure(locationResult.getError());
        } catch (StatusRuntimeException e) {
            return Result.failure(Error.of("geo_unavailable",
                    "Geo сервис недоступен: " + e.getStatus().getCode()));
        }
    }
}
