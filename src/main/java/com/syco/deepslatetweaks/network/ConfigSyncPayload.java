package com.syco.deepslatetweaks.network;

import com.syco.deepslatetweaks.DeepslateTweaks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The server's block settings, sent to each client on join so mismatches can be reported.
 *
 * <p>Values are {hardness, blastResistance} pairs in {@link
 * com.syco.deepslatetweaks.DeepslateTweaksConfig#keys()} order — the key names are not sent, so both
 * sides must share the same build. The payload version in {@link DeepslateTweaksNetwork} enforces
 * that: a client registering a different version fails negotiation and cannot connect.
 */
public record ConfigSyncPayload(List<Double> values) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ConfigSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(DeepslateTweaks.MODID, "config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE.apply(ByteBufCodecs.list()),
                    ConfigSyncPayload::values,
                    ConfigSyncPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
