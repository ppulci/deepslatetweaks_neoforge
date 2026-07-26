package com.syco.deepslatetweaks.network;

import com.syco.deepslatetweaks.DeepslateTweaks;
import com.syco.deepslatetweaks.DeepslateTweaksConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

/**
 * Sends the server's block settings to each client on join and reports any mismatch.
 *
 * <p>Detection only — a mismatch cannot be corrected at runtime. Block properties are built during
 * {@code Blocks.<clinit>}, long before a connection exists, so the client's blocks are already
 * constructed by the time this arrives. Making the server's values actually win would require
 * reading hardness at query time instead of construction time.
 *
 * <p>Registering this payload as non-optional also makes the mod a hard requirement: a client
 * without it fails negotiation and is refused with an "install NeoForge/this mod" screen, rather
 * than silently connecting and mining at vanilla speed.
 */
@EventBusSubscriber(modid = DeepslateTweaks.MODID)
public final class DeepslateTweaksNetwork {

    /** Bump on any change to the payload's meaning; mismatched versions fail negotiation. */
    private static final String PAYLOAD_VERSION = "1";

    /** Values are floats in-game, so only compare to float precision. */
    private static final double EPSILON = 1.0E-4D;

    private DeepslateTweaksNetwork() {}

    /** Subscribed from the mod constructor — {@code EventBusSubscriber(bus = MOD)} is deprecated. */
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PAYLOAD_VERSION);
        registrar.playToClient(
                ConfigSyncPayload.TYPE,
                ConfigSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> compare(payload, context.player())));
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new ConfigSyncPayload(DeepslateTweaksConfig.snapshot()));
        }
    }

    /** Runs on the client: compare the server's values against ours and report any differences. */
    private static void compare(ConfigSyncPayload payload, net.minecraft.world.entity.player.Player player) {
        List<Double> theirs = payload.values();
        List<Double> ours = DeepslateTweaksConfig.snapshot();

        if (theirs.size() != ours.size()) {
            DeepslateTweaks.LOGGER.warn(
                    "Deepslate Tweaks: server sent {} values but this client expects {} — version mismatch?",
                    theirs.size(), ours.size());
            return;
        }

        List<String> differences = new ArrayList<>();
        List<String> keys = DeepslateTweaksConfig.keys();
        for (int i = 0; i < keys.size(); i++) {
            double theirHardness = theirs.get(i * 2);
            double theirResistance = theirs.get(i * 2 + 1);
            double ourHardness = ours.get(i * 2);
            double ourResistance = ours.get(i * 2 + 1);

            if (Math.abs(theirHardness - ourHardness) > EPSILON) {
                differences.add("%s hardness: server %s, you %s".formatted(keys.get(i), theirHardness, ourHardness));
            }
            if (Math.abs(theirResistance - ourResistance) > EPSILON) {
                differences.add("%s blast_resistance: server %s, you %s".formatted(keys.get(i), theirResistance, ourResistance));
            }
        }

        if (differences.isEmpty()) {
            DeepslateTweaks.LOGGER.info("Deepslate Tweaks: config matches the server.");
            return;
        }

        DeepslateTweaks.LOGGER.warn("Deepslate Tweaks: config differs from the server in {} place(s). "
                + "Mining may desync until your config matches. Differences: {}", differences.size(), differences);

        // Only hardness lower than the server's causes visible desync — the server rejects breaks it
        // thinks are too fast. A higher value just mines slower than intended.
        Component message = Component.literal("[Deepslate Tweaks] ")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.literal(
                        "Your config differs from this server's in " + differences.size()
                        + " place(s). Blocks may not break as expected. See your log for details.")
                        .withStyle(ChatFormatting.YELLOW));
        // Player, not Minecraft.getInstance() — this class is loaded on the dedicated server too,
        // so it must not reference client-only types.
        player.sendSystemMessage(message);
    }
}
