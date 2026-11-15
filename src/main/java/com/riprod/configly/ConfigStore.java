package com.riprod.configly;

import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.lookup.Priority;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;

import javax.annotation.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.logging.Level;

final class ConfigStore {
    static final String PATH = "Configs";
    private static final String MARKER = Config.class.getSimpleName();

    private ConfigStore() {
    }

    static synchronized AssetStore<String, ?, ?> findOrRegister() {
        var existing = find();
        if (existing != null) {
            Configly.LOGGER.at(Level.FINE).log("Configly %s bound to a config store registered by another copy", ConfiglyEntry.VERSION);
            return existing;
        }

        var map = new AssetCodecMapCodec<String, Config>(Codec.STRING,
            setter(ConfigAccess::setId), getter(ConfigAccess::getId),
            setter(ConfigAccess::setData), getter(ConfigAccess::getData),
            true);

        var registered = AssetRegistry.register(HytaleAssetStore
            .builder(Config.class, new DefaultAssetMap<String, Config>())
            .setPath(PATH)
            .setCodec(map)
            .setKeyFunction(getter(ConfigAccess::getId))
            .build());

        map.register(Priority.DEFAULT, "Configly:Opaque", OpaqueConfig.class, OpaqueConfig.CODEC);

        Configly.LOGGER.at(Level.INFO).log("Configly %s registered the config store at Server/%s", ConfiglyEntry.VERSION, PATH);
        return registered;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <A, B> BiConsumer<A, B> setter(BiConsumer<Object, Object> raw) {
        return (BiConsumer) raw;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <A, B> Function<A, B> getter(Function<Object, Object> raw) {
        return (Function) raw;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    static AssetStore<String, ?, ?> find() {
        for (var candidate : AssetRegistry.getStoreMap().values()) {
            if (PATH.equals(candidate.getPath()) && MARKER.equals(candidate.getAssetClass().getSimpleName())) {
                return (AssetStore<String, ?, ?>) candidate;
            }
        }
        return null;
    }
}
