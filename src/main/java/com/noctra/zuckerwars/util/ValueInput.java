package com.noctra.zuckerwars.util;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 1.21.1 CompoundTag-backed adapter matching 26.2's ValueInput API for faithful serialization parity. */
public final class ValueInput {
    private final CompoundTag tag;
    @Nullable private final HolderLookup.Provider registries;

    private ValueInput(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public static ValueInput of(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        return new ValueInput(tag, registries);
    }

    public CompoundTag tag() { return tag; }

    public int getIntOr(String key, int def) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getInt(key) : def; }
    public long getLongOr(String key, long def) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getLong(key) : def; }
    public float getFloatOr(String key, float def) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getFloat(key) : def; }
    public double getDoubleOr(String key, double def) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getDouble(key) : def; }
    public boolean getBooleanOr(String key, boolean def) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getBoolean(key) : def; }
    public String getStringOr(String key, String def) { return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : def; }
    public Optional<String> getString(String key) { return tag.contains(key, Tag.TAG_STRING) ? Optional.of(tag.getString(key)) : Optional.empty(); }
    public Optional<Integer> getInt(String key) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getInt(key)) : Optional.empty(); }
    public Optional<Long> getLong(String key) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getLong(key)) : Optional.empty(); }
    public Optional<Double> getDouble(String key) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getDouble(key)) : Optional.empty(); }
    public Optional<Boolean> getBoolean(String key) { return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getBoolean(key)) : Optional.empty(); }

    public Optional<ValueInput> child(String key) {
        if (!tag.contains(key, Tag.TAG_COMPOUND)) return Optional.empty();
        return Optional.of(new ValueInput(tag.getCompound(key), registries));
    }

    public ValueInput childOrEmpty(String key) {
        return child(key).orElseGet(() -> new ValueInput(new CompoundTag(), registries));
    }

    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag raw = tag.get(key);
        if (raw == null) return Optional.empty();
        var ops = registries != null ? registries.createSerializationContext(NbtOps.INSTANCE) : NbtOps.INSTANCE;
        return codec.parse(ops, raw).result();
    }

    public Optional<List<ValueInput>> childrenList(String key) {
        if (!tag.contains(key, Tag.TAG_LIST)) return Optional.empty();
        return Optional.of(childrenListOrEmpty(key));
    }

    public List<ValueInput> childrenListOrEmpty(String key) {
        List<ValueInput> out = new ArrayList<>();
        if (!tag.contains(key, Tag.TAG_LIST)) return out;
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            out.add(new ValueInput(list.getCompound(i), registries));
        }
        return out;
    }

    public <T> Optional<List<T>> list(String key, Codec<T> codec) {
        if (!tag.contains(key, Tag.TAG_LIST)) return Optional.empty();
        return Optional.of(listOrEmpty(key, codec));
    }

    public <T> List<T> listOrEmpty(String key, Codec<T> codec) {
        List<T> out = new ArrayList<>();
        Tag raw = tag.get(key);
        if (!(raw instanceof ListTag list)) return out;
        var ops = registries != null ? registries.createSerializationContext(NbtOps.INSTANCE) : NbtOps.INSTANCE;
        for (Tag el : list) {
            codec.parse(ops, el).result().ifPresent(out::add);
        }
        return out;
    }
}
