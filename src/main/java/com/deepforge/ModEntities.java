package com.deepforge;

import com.deepforge.entity.CaveCrawlerEntity;
import com.deepforge.entity.CaveStalkerEntity;
import com.deepforge.entity.CryptLordEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;

public class ModEntities {
    public static final EntityType<CaveStalkerEntity> CAVE_STALKER = Registry.register(Registries.ENTITY_TYPE,
            DeepForge.id("cave_stalker"),
            FabricEntityTypeBuilder.<CaveStalkerEntity>createMob()
                    .spawnRestriction(SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
                    .spawnGroup(SpawnGroup.MONSTER)
                    .entityFactory(CaveStalkerEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.95f))
                    .build());

    public static final EntityType<CaveCrawlerEntity> CAVE_CRAWLER = Registry.register(Registries.ENTITY_TYPE,
            DeepForge.id("cave_crawler"),
            FabricEntityTypeBuilder.<CaveCrawlerEntity>createMob()
                    .spawnRestriction(SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
                    .spawnGroup(SpawnGroup.MONSTER)
                    .entityFactory(CaveCrawlerEntity::new)
                    .dimensions(EntityDimensions.fixed(1.4f, 0.9f))
                    .build());

    public static final EntityType<CryptLordEntity> CRYPT_LORD = Registry.register(Registries.ENTITY_TYPE,
            DeepForge.id("crypt_lord"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CryptLordEntity::new)
                    .dimensions(EntityDimensions.fixed(1.0f, 3.1f))
                    .trackRangeBlocks(80)
                    .build());

    public static void register() {
        FabricDefaultAttributeRegistry.register(CAVE_STALKER, CaveStalkerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CAVE_CRAWLER, CaveCrawlerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CRYPT_LORD, CryptLordEntity.createAttributes());
    }
}
