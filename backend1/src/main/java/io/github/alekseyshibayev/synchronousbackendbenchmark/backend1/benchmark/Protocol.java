package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Protocol {
    REST("REST"),
    GRPC("gRPC");

    private final String displayName;
}
