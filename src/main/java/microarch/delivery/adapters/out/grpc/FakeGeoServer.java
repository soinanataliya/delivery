package microarch.delivery.adapters.out.grpc;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import clients.geo.GeoGrpc;
import clients.geo.GeoProto;
import clients.geo.GeoProto.GetGeolocationReply;
import clients.geo.GeoProto.GetGeolocationRequest;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * Локальный gRPC-сервер-заглушка Geo по контракту geo.proto.
 * Нужен, потому что реальный контейнер Geo (образ amd64) не запускается
 * на этой машине под эмуляцией. Включается только флагом
 * app.grpc.geo-service.embedded=true; при доступном реальном Geo не используется.
 */
@Component
@ConditionalOnProperty(name = "app.grpc.geo-service.embedded", havingValue = "true")
public class FakeGeoServer {

    private final int port;
    private Server server;

    public FakeGeoServer(@Value("${app.grpc.geo-service.embedded-port:5005}") int port) {
        this.port = port;
    }

    @PostConstruct
    void start() throws IOException {
        server = ServerBuilder.forPort(port)
                .addService(new GeoImpl())
                .build()
                .start();
    }

    @PreDestroy
    void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    private static class GeoImpl extends GeoGrpc.GeoImplBase {

        @Override
        public void getGeolocation(GetGeolocationRequest request,
                StreamObserver<GetGeolocationReply> responseObserver) {
            int hash = Math.abs(request.getStreet().hashCode());
            var reply = GetGeolocationReply.newBuilder()
                    .setLocation(GeoProto.Location.newBuilder()
                            .setX(hash % 10 + 1)
                            .setY(hash / 10 % 10 + 1))
                    .build();
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
}
