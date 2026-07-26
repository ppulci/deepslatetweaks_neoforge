package com.syco.deepslatetweaks.mixin;

import com.syco.deepslatetweaks.DeepslateTweaksConfig;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Slice;

import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Blocks.class)
public class BlocksMixin {

    // Modify Deepslate block strength
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate"));
    }

    // Modify Cobbled Deepslate block strength
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=cobbled_deepslate"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "COBBLED_DEEPSLATE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyCobbledDeepslateStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("cobbled_deepslate"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("cobbled_deepslate"));
    }

    // Redirect the Deepslate Gold Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_gold_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_GOLD_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateGoldOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_gold_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_gold_ore"));
    }

    // Redirect the Deepslate Iron Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_iron_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_IRON_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateIronOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_iron_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_iron_ore"));
    }

    // Redirect the Deepslate Coal Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_coal_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_COAL_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateCoalOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_coal_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_coal_ore"));
    }

    // Redirect the Deepslate Lapis Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_lapis_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_LAPIS_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateLapisOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_lapis_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_lapis_ore"));
    }

    // Redirect the Deepslate Diamond Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_diamond_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_DIAMOND_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateDiamondOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_diamond_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_diamond_ore"));
    }

    // Redirect the Deepslate Redstone Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_redstone_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_REDSTONE_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateRedstoneOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_redstone_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_redstone_ore"));
    }


    // Redirect the Deepslate Emerald Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_emerald_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_EMERALD_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateEmeraldOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_emerald_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_emerald_ore"));
    }

    // Redirect the Deepslate Copper Ore registry
    @ModifyArgs(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=deepslate_copper_ore"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;" +
                            "DEEPSLATE_COPPER_ORE:Lnet/minecraft/world/level/block/Block;")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;strength(FF)" +
                            "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;"
            )
    )
    private static void modifyDeepslateCopperOreStrength(Args args) {
        args.set(0, (float) DeepslateTweaksConfig.hardness("deepslate_copper_ore"));
        args.set(1, (float) DeepslateTweaksConfig.blastResistance("deepslate_copper_ore"));
    }
}