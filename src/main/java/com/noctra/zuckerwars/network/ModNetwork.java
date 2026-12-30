package com.noctra.zuckerwars.network;

import java.util.function.BiConsumer;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Payload registration (mod bus). Client-bound payloads delegate through {@link #CLIENT_DISPATCH},
 * which is installed by ZuckerwarsClient on the physical client so a dedicated server never loads client classes.
 */
public final class ModNetwork {
    public static volatile BiConsumer<CustomPacketPayload, IPayloadContext> CLIENT_DISPATCH = (p, ctx) -> {};

    private static <T extends CustomPacketPayload> void toClient(PayloadRegistrar r, CustomPacketPayload.Type<T> type,
            net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> codec) {
        r.playToClient(type, codec, (payload, ctx) -> ctx.enqueueWork(() -> CLIENT_DISPATCH.accept(payload, ctx)));
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("7");
        toClient(r, BossMusicPayloads.Start.TYPE, BossMusicPayloads.Start.CODEC);
        toClient(r, BossMusicPayloads.Pos.TYPE, BossMusicPayloads.Pos.CODEC);
        toClient(r, BossMusicPayloads.Stop.TYPE, BossMusicPayloads.Stop.CODEC);
        toClient(r, VfxPayload.TYPE, VfxPayload.CODEC);
        toClient(r, DistantPayloads.Update.TYPE, DistantPayloads.Update.CODEC);
        toClient(r, DistantPayloads.Remove.TYPE, DistantPayloads.Remove.CODEC);
        toClient(r, PropulsionPayloads.State.TYPE, PropulsionPayloads.State.CODEC);
        toClient(r, ScuBeaconPayloads.Sync.TYPE, ScuBeaconPayloads.Sync.CODEC);
        toClient(r, ScuBeaconPayloads.Remove.TYPE, ScuBeaconPayloads.Remove.CODEC);
        toClient(r, ScuPortalPayloads.Sync.TYPE, ScuPortalPayloads.Sync.CODEC);
        toClient(r, ScuPortalPayloads.Remove.TYPE, ScuPortalPayloads.Remove.CODEC);
        toClient(r, ScuPortalPayloads.Glitch.TYPE, ScuPortalPayloads.Glitch.CODEC);
        toClient(r, MonsterPayloads.State.TYPE, MonsterPayloads.State.CODEC);
        toClient(r, MonsterPayloads.Stop.TYPE, MonsterPayloads.Stop.CODEC);
        toClient(r, DishPayloads.Flash.TYPE, DishPayloads.Flash.CODEC);
        toClient(r, AirshipPayloads.GridDelta.TYPE, AirshipPayloads.GridDelta.CODEC);
        toClient(r, AirshipPayloads.NavMapData.TYPE, AirshipPayloads.NavMapData.CODEC);
        toClient(r, ChromaticPayloads.State.TYPE, ChromaticPayloads.State.CODEC);
        toClient(r, ChromaticPayloads.MinigunShot.TYPE, ChromaticPayloads.MinigunShot.CODEC);
        toClient(r, ChromaticPayloads.MinigunStop.TYPE, ChromaticPayloads.MinigunStop.CODEC);

        r.playToServer(ScuBeaconPayloads.SwitchMode.TYPE, ScuBeaconPayloads.SwitchMode.CODEC, com.noctra.zuckerwars.block.scu.ScuBeaconMenu::onSwitchMode);
        r.playToServer(ScuBeaconPayloads.SetEffects.TYPE, ScuBeaconPayloads.SetEffects.CODEC, com.noctra.zuckerwars.block.scu.ScuBeaconMenu::onSetEffects);
        r.playToServer(PropulsionPayloads.Input.TYPE, PropulsionPayloads.Input.CODEC, com.noctra.zuckerwars.item.PropulsionDevice::onInput);
        r.playToServer(TurretPayloads.ToggleMode.TYPE, TurretPayloads.ToggleMode.CODEC, TurretPayloads::onToggleMode);
        r.playToServer(TurretPayloads.RotateMounted.TYPE, TurretPayloads.RotateMounted.CODEC, TurretPayloads::onRotateMounted);
        r.playToServer(TurretPayloads.RemoveMounted.TYPE, TurretPayloads.RemoveMounted.CODEC, TurretPayloads::onRemoveMounted);
        r.playToServer(AirshipPayloads.Control.TYPE, AirshipPayloads.Control.CODEC, AirshipPayloads::onControl);
        r.playToServer(AirshipPayloads.SetDestination.TYPE, AirshipPayloads.SetDestination.CODEC, AirshipPayloads::onSetDestination);
        r.playToServer(AirshipPayloads.SetAltitudes.TYPE, AirshipPayloads.SetAltitudes.CODEC, AirshipPayloads::onSetAltitudes);
        r.playToServer(AirshipPayloads.ManualButton.TYPE, AirshipPayloads.ManualButton.CODEC, AirshipPayloads::onManualButton);
        r.playToServer(AirshipPayloads.OpenNearestTurret.TYPE, AirshipPayloads.OpenNearestTurret.CODEC, AirshipPayloads::onOpenNearestTurret);
        r.playToServer(AirshipPayloads.ShiftClickAbove.TYPE, AirshipPayloads.ShiftClickAbove.CODEC, AirshipPayloads::onShiftClickAbove);
        r.playToServer(AirshipJukeboxPayload.TYPE, AirshipJukeboxPayload.CODEC, AirshipJukeboxPayload::handle);
        r.playToServer(ChromaticPayloads.Input.TYPE, ChromaticPayloads.Input.CODEC, ChromaticPayloads::onInput);
        r.playToServer(ChromaticPayloads.Sprint.TYPE, ChromaticPayloads.Sprint.CODEC, ChromaticPayloads::onSprint);
    }

    private ModNetwork() {}

    public static void sendToPlayer(net.minecraft.server.level.ServerPlayer sp, CustomPacketPayload payload) {
        if (sp != null && sp.connection != null && sp.connection.hasChannel(payload)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, payload);
        }
    }
    public static void sendToPlayersInDimension(net.minecraft.server.level.ServerLevel sl, CustomPacketPayload payload) {
        for (net.minecraft.server.level.ServerPlayer sp : sl.players()) sendToPlayer(sp, payload);
    }
    public static void sendToPlayersNear(net.minecraft.server.level.ServerLevel sl, net.minecraft.server.level.ServerPlayer excl, double x, double y, double z, double r, CustomPacketPayload payload) {
        double r2 = r * r;
        for (net.minecraft.server.level.ServerPlayer sp : sl.players()) {
            if (sp != excl && sp.distanceToSqr(x, y, z) <= r2) sendToPlayer(sp, payload);
        }
    }
}
