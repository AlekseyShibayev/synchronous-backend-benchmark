package io.github.alekseyshibayev.synchronousbackendbenchmark.common.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageContract {

    public static final int EXTERNAL_ID_MAX_LENGTH = 100;
    public static final int TEXT_MAX_LENGTH = 1000;
    public static final String TEXT_PREFIX = "message-";
}
