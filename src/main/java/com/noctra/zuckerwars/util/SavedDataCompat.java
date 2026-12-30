package com.noctra.zuckerwars.util;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.Supplier;

/** 1.21.1 Codec-backed SavedData helper matching 26.2's SavedDataType<T> pattern. */
public final class SavedDataCompat {
    private SavedDataCompat() {}

    public static <T extends SavedData> SavedData.Factory<T> factory(Supplier<T> constructor, Codec<T> codec) {
        return new SavedData.Factory<>(
            constructor,
            (tag, reg) -> {
                var data = tag.get("data");
                if (data == null) return constructor.get();
                return codec.parse(reg.createSerializationContext(NbtOps.INSTANCE), data)
                    .result()
                    .orElseGet(constructor);
            }
        );
    }

    public static <T extends SavedData> CompoundTag save(T instance, Codec<T> codec, CompoundTag tag, HolderLookup.Provider reg) {
        codec.encodeStart(reg.createSerializationContext(NbtOps.INSTANCE), instance)
            .result()
            .ifPresent(encoded -> tag.put("data", encoded));
        return tag;
    }

    public static <T extends SavedData> T get(MinecraftServer server, SavedData.Factory<T> factory, String name) {
        return server.overworld().getDataStorage().computeIfAbsent(factory, name);
    }
}
