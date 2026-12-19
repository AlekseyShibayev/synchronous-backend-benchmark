package io.github.alekseyshibayev.synchronousbackendbenchmark.common.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageContract {

    public static final int EXTERNAL_ID_MAX_LENGTH = 100;
    public static final int TEXT_MAX_LENGTH = 1000;
    public static final int ITEM_KEY_MAX_LENGTH = 100;
    public static final int ITEM_VALUE_MAX_LENGTH = 500;
    public static final int MIN_ITEM_COUNT = 1;
    public static final int MAX_ITEM_COUNT = 1000;
    public static final int DEFAULT_ITEM_COUNT = 100;
    public static final String TEXT_PREFIX = "message-";
    public static final String ITEM_KEY_PREFIX = "item-";
    public static final String ITEM_VALUE_PREFIX = "value-";
}
