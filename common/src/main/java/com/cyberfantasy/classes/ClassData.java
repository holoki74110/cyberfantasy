package com.cyberfantasy.classes;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClassData extends SavedData {
    public static class Profile {
        public int chosen = -1;
        public final int[] xp = new int[10];
        public long readyR, readyG;
    }

    private final Map<UUID, Profile> players = new HashMap<>();

    public static Profile get(ServerPlayer player) {
        ClassData data = player.server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ClassData::new, ClassData::load, DataFixTypes.LEVEL), "cyberfantasy_classes");
        data.setDirty();
        return data.players.computeIfAbsent(player.getUUID(), id -> new Profile());
    }

    private static ClassData load(CompoundTag tag, HolderLookup.Provider registries) {
        ClassData data = new ClassData();
        for (String key : tag.getAllKeys()) {
            CompoundTag t = tag.getCompound(key);
            Profile p = new Profile();
            p.chosen = t.getInt("class");
            for (int i = 0; i < 10; i++) p.xp[i] = t.getInt("xp" + i);
            data.players.put(UUID.fromString(key), p);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        players.forEach((id, p) -> {
            CompoundTag t = new CompoundTag();
            t.putInt("class", p.chosen);
            for (int i = 0; i < 10; i++) t.putInt("xp" + i, p.xp[i]);
            tag.put(id.toString(), t);
        });
        return tag;
    }
}
