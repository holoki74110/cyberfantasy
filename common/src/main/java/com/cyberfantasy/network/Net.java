package com.cyberfantasy.network;

import com.cyberfantasy.CyberFantasy;
import com.cyberfantasy.classes.ClassSystem;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class Net {
    /** 0-9 = choose class, 10 = skill R, 11 = skill G */
    public record Action(int id) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CyberFantasy.MOD_ID, "action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buf, a) -> buf.writeVarInt(a.id), buf -> new Action(buf.readVarInt()));
        @Override
        public Type<Action> type() { return TYPE; }
    }

    public record Sync(int chosen, int[] xp, int cdR, int cdG) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CyberFantasy.MOD_ID, "sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.of(
                (buf, s) -> {
                    buf.writeVarInt(s.chosen); buf.writeVarIntArray(s.xp); buf.writeVarInt(s.cdR); buf.writeVarInt(s.cdG);
                },
                buf -> new Sync(buf.readVarInt(), buf.readVarIntArray(), buf.readVarInt(), buf.readVarInt()));
        @Override
        public Type<Sync> type() { return TYPE; }
    }

    public static void init() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, Action.TYPE, Action.CODEC,
                (payload, ctx) -> ctx.queue(() -> ClassSystem.action((ServerPlayer) ctx.getPlayer(), payload.id())));
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(Sync.TYPE, Sync.CODEC);
        }
    }
}
