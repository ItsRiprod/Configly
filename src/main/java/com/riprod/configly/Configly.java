package com.riprod.configly;

import com.hypixel.hytale.assetstore.AssetMap;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.logger.HytaleLogger;
import com.riprod.embedly.Embedly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.logging.Level;

public final class Configly {
    static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private static volatile AssetStore<String, ?, ?> store;

    private Configly() {
    }

    public static <T extends Config> void register(@Nonnull String type, @Nonnull Class<T> clazz,
            @Nonnull BuilderCodec<T> codec) {
        ((AssetCodecMapCodec) mapCodec()).register(type, clazz, codec);
        LOGGER.at(Level.FINE).log("Registered config type '%s' for %s", type, clazz.getName());
    }

    @Nullable
    public static <T extends Config> T get(@Nonnull String id, @Nonnull Class<T> clazz) {
        var asset = assetMap().getAsset(id);
        return clazz.isInstance(asset) ? clazz.cast(asset) : null;
    }

    @Nonnull
    public static <T extends Config> T getOrElse(@Nonnull String id, @Nonnull Class<T> clazz, @Nonnull T fallback) {
        var value = get(id, clazz);
        return value != null ? value : fallback;
    }

    public static void install() {
        store();
    }

    @Nonnull
    public static String describe() {
        try {
            return Embedly.describe(ConfiglyEntry.class);
        } catch (RuntimeException | LinkageError e) {
            return "Configly " + ConfiglyEntry.VERSION + ": coordination unavailable (" + e + ")";
        }
    }

    @Nonnull
    private static AssetMap assetMap() {
        return store().getAssetMap();
    }

    @Nonnull
    private static AssetCodecMapCodec<?, ?> mapCodec() {
        var codec = store().getCodec();
        if (codec instanceof AssetCodecMapCodec<?, ?> map)
            return map;
        throw new IllegalStateException(
                "The registered config store is not backed by an AssetCodecMapCodec: " + codec.getClass().getName());
    }

    static AssetStore<String, ?, ?> store() {
        var known = store;
        if (known != null)
            return known;
        synchronized (Configly.class) {
            if (store != null)
                return store;
            try {
                Embedly.start(null, ConfiglyEntry.class);
            } catch (RuntimeException | LinkageError e) {
                LOGGER.at(Level.WARNING).withCause(e).log(
                        "Configly %s could not coordinate with its other copies; using its own store logic",
                        ConfiglyEntry.VERSION);
            }
            return store = ConfigStore.findOrRegister();
        }
    }
}
