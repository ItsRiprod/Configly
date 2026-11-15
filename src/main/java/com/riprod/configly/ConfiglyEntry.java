package com.riprod.configly;

import java.util.function.Consumer;

public final class ConfiglyEntry implements Consumer<Object> {
    /** Configly's version, written only here: build.gradle reads it, and Embedly compares it across copies. */
    public static final String VERSION = "1.3.0";

    @Override
    public void accept(Object host) {
        ConfigStore.findOrRegister();
    }
}
