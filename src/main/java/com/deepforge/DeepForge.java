package com.deepforge;

import com.deepforge.world.CryptFeature;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

public class DeepForge implements ModInitializer {
    public static final String MOD_ID = "deepforge";

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        Registry.register(Registries.FEATURE, id("crypt"), new CryptFeature());
        addWorldGen();
        ServerTickEvents.END_SERVER_TICK.register(DeepForge::tickPlayers);
    }

    private static RegistryKey<PlacedFeature> feature(String name) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, id(name));
    }

    private static void addWorldGen() {
        var overworld = BiomeSelectors.foundInOverworld();
        for (String ore : new String[]{"ore_azurite", "ore_emberite", "ore_umbrium"}) {
            BiomeModifications.addFeature(overworld, GenerationStep.Feature.UNDERGROUND_ORES, feature(ore));
        }
        BiomeModifications.addFeature(overworld, GenerationStep.Feature.UNDERGROUND_STRUCTURES, feature("crypt"));
        BiomeModifications.addFeature(overworld, GenerationStep.Feature.VEGETAL_DECORATION, feature("pebble_patch"));
        BiomeModifications.addFeature(overworld, GenerationStep.Feature.VEGETAL_DECORATION, feature("twig_patch"));
        BiomeModifications.addSpawn(overworld, SpawnGroup.MONSTER, ModEntities.CAVE_STALKER, 35, 1, 3);
        BiomeModifications.addSpawn(overworld, SpawnGroup.MONSTER, ModEntities.CAVE_CRAWLER, 30, 1, 3);
    }

    /** Раз в 2 секунды: бонусы полного сета эмберита и "страх темноты" в пещерах. */
    private static void tickPlayers(MinecraftServer server) {
        if (server.getTicks() % 40 != 0) return;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (p.isSpectator()) continue;
            boolean ember = wearsEmberiteSet(p);
            if (ember) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 100, 0, true, false, true));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, true));
            }
            applyCaveDarkness(p, ember);
        }
    }

    private static boolean wearsEmberiteSet(PlayerEntity p) {
        return p.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.EMBERITE_HELMET)
                && p.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.EMBERITE_CHESTPLATE)
                && p.getEquippedStack(EquipmentSlot.LEGS).isOf(ModItems.EMBERITE_LEGGINGS)
                && p.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.EMBERITE_BOOTS);
    }

    private static boolean holdsLight(PlayerEntity p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandStack(), p.getOffHandStack()}) {
            if (s.getItem() instanceof BlockItem bi && bi.getBlock().getDefaultState().getLuminance() > 0) return true;
        }
        return false;
    }

    private static void applyCaveDarkness(ServerPlayerEntity p, boolean ember) {
        if (ember || p.isCreative() || p.hasStatusEffect(StatusEffects.NIGHT_VISION)) return;
        ServerWorld w = p.getServerWorld();
        if (w.getRegistryKey() != World.OVERWORLD) return;
        BlockPos pos = BlockPos.ofFloored(p.getEyePos());
        if (pos.getY() > 40 || w.isSkyVisible(pos)) return;
        int light = Math.max(w.getLightLevel(LightType.BLOCK, pos), w.getLightLevel(LightType.SKY, pos));
        if (light > 3 || holdsLight(p)) return;
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0, true, false, false));
    }
}
