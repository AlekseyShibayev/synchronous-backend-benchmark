package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.temp;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller.MessageGrpcController;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfig {

    @Bean(destroyMethod = "shutdown")
    public Server grpcServer(@Value("${app.grpc.port:9090}") int port,
                             MessageGrpcController messageGrpcController) throws IOException {
        return NettyServerBuilder.forPort(port)
                .addService(messageGrpcController)
                .build()
                .start();
    }
}
