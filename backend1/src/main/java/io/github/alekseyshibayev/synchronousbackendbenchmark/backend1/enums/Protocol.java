package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.enums;

public enum Protocol {
    REST,
    GRPC;

    public static Protocol fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Укажите протокол REST или GRPC");
        }
        return switch (value) {
            case "REST" -> REST;
            case "GRPC" -> GRPC;
            default -> throw new IllegalArgumentException("Укажите протокол REST или GRPC");
        };
    }
}
