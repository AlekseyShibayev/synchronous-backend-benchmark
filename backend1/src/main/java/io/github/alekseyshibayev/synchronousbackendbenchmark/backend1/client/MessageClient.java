package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;

public interface MessageClient {

    int send(MessagePayload payload);
}
