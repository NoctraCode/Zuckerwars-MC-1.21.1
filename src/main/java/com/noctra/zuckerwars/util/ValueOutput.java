package com.noctra.zuckerwars.util;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;

import javax.annotation.Nullable;

/** 1.21.1 CompoundTag-backed adapter matching 26.2's ValueOutput API for faithful serialization parity. */
public final class ValueOutput {
    private final CompoundTag tag;
    @Nullable private final HolderLookup.Provider registries;

    private ValueOutput(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public static ValueOutput of(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        return new ValueOutput(tag, registries);
    }

    public CompoundTag tag() { return tag; }

    public void putInt(String key, int val) { tag.putInt(key, val); }
    public void putLong(String key, long val) { tag.putLong(key, val); }
    public void putFloat(String key, float val) { tag.putFloat(key, val); }
    public void putDouble(String key, double val) { tag.putDouble(key, val); }
    public void putBoolean(String key, boolean val) { tag.putBoolean(key, val); }
    public void putString(String key, String val) { tag.putString(key, val); }

    public ValueOutput child(String key) {
        CompoundTag c = new CompoundTag();
        tag.put(key, c);
        return new ValueOutput(c, registries);
    }

    public <T> void store(String key, Codec<T> codec, T value) {
        var ops = registries != null ? registries.createSerializationContext(NbtOps.INSTANCE) : NbtOps.INSTANCE;
        codec.encodeStart(ops, value).result().ifPresent(encoded -> tag.put(key, encoded));
    }

    public <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) {
        if (value != null) store(key, codec, value);
    }

    public ValueOutputList childrenList(String key) {
        ListTag list = new ListTag();
        tag.put(key, list);
        return new ValueOutputList(list, registries);
    }

    public <T> TypedOutputList<T> list(String key, Codec<T> codec) {
        ListTag list = new ListTag();
        tag.put(key, list);
        return new TypedOutputList<>(list, codec, registries);
    }

    public static final class ValueOutputList {
        private final ListTag list;
        @Nullable private final HolderLookup.Provider registries;
        ValueOutputList(ListTag list, @Nullable HolderLookup.Provider registries) {
            this.list = list;
            this.registries = registries;
        }
        public ValueOutput addChild() {
            CompoundTag c = new CompoundTag();
            list.add(c);
            return new ValueOutput(c, registries);
        }
        public boolean isEmpty() { return list.isEmpty(); }
    }

    public static final class TypedOutputList<T> {
        private final ListTag list;
        private final Codec<T> codec;
        @Nullable private final HolderLookup.Provider registries;
        TypedOutputList(ListTag list, Codec<T> codec, @Nullable HolderLookup.Provider registries) {
            this.list = list;
            this.codec = codec;
            this.registries = registries;
        }
        public void add(T value) {
            var ops = registries != null ? registries.createSerializationContext(NbtOps.INSTANCE) : NbtOps.INSTANCE;
            codec.encodeStart(ops, value).result().ifPresent(list::add);
        }
        public boolean isEmpty() { return list.isEmpty(); }
    }
}
