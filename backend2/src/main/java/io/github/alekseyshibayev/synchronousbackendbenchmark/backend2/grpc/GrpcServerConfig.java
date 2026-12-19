package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.grpc;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfig {

    @Bean(destroyMethod = "shutdown")
    public Server grpcServer(@Value("${app.grpc.port:9090}") int port, MessageGrpcService messageGrpcService)
            throws IOException {
        return NettyServerBuilder.forPort(port)
                .addService(messageGrpcService)
                .build()
                .start();
    }
}
