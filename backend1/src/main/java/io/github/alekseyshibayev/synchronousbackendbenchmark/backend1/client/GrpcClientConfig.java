package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdownNow")
    public ManagedChannel backend2Channel(@Value("${app.backend2.grpc.host:localhost}") String host,
                                          @Value("${app.backend2.grpc.port:9090}") int port) {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
    }

    @Bean
    public MessageServiceGrpc.MessageServiceBlockingStub messageServiceBlockingStub(ManagedChannel backend2Channel) {
        return MessageServiceGrpc.newBlockingStub(backend2Channel);
    }
}
