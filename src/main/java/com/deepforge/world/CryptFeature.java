package com.deepforge.world;

import com.deepforge.DeepForge;
import com.deepforge.ModEntities;
import com.deepforge.entity.CryptLordEntity;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Подземный склеп 11x6x11: сундук с добычей, спавнер сталкеров, иногда босс. */
public class CryptFeature extends Feature<DefaultFeatureConfig> {
    public CryptFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess world = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        Random random = ctx.getRandom();

        // склеп строим только внутри сплошной породы
        for (int dx : new int[]{-5, 0, 5}) for (int dz : new int[]{-5, 0, 5}) for (int dy : new int[]{-1, 5}) {
            if (!world.getBlockState(o.add(dx, dy, dz)).isOpaque()) return false;
        }

        for (int x = -5; x <= 5; x++) for (int y = -1; y <= 5; y++) for (int z = -5; z <= 5; z++) {
            boolean shell = Math.abs(x) == 5 || Math.abs(z) == 5 || y == -1 || y == 5;
            set(world, o.add(x, y, z), shell ? pickBrick(random) : Blocks.AIR);
        }

        // колонны с душевыми факелами
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) {
            for (int y = 0; y <= 3; y++) set(world, o.add(sx, y, sz), Blocks.CHISELED_DEEPSLATE);
            set(world, o.add(sx, 4, sz), Blocks.SOUL_TORCH);
        }
        // паутина по углам
        for (int sx : new int[]{-4, 4}) for (int sz : new int[]{-4, 4}) {
            if (random.nextBoolean()) set(world, o.add(sx, 4, sz), Blocks.COBWEB);
        }
        // постамент и сундук
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) set(world, o.add(x, 0, z), Blocks.CRACKED_DEEPSLATE_BRICKS);
        BlockPos chest = o.add(0, 1, 0);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.NORTH), Block.NOTIFY_LISTENERS);
        LootableContainerBlockEntity.setLootTable(world, random, chest, DeepForge.id("chests/crypt"));

        // спавнер сталкеров
        BlockPos sp = o.add(0, 0, -3);
        world.setBlockState(sp, Blocks.SPAWNER.getDefaultState(), Block.NOTIFY_LISTENERS);
        BlockEntity be = world.getBlockEntity(sp);
        if (be instanceof MobSpawnerBlockEntity spawner) spawner.setEntityType(ModEntities.CAVE_STALKER, random);

        // босс с шансом 40%
        if (random.nextFloat() < 0.4f) {
            CryptLordEntity boss = ModEntities.CRYPT_LORD.create(world.toServerWorld());
            if (boss != null) {
                boss.refreshPositionAndAngles(o.getX() + 0.5, o.getY(), o.getZ() + 3.5, 0f, 0f);
                boss.setPersistent();
                boss.initialize(world, world.getLocalDifficulty(o), SpawnReason.STRUCTURE, null, null);
                world.spawnEntityAndPassengers(boss);
            }
        }
        return true;
    }

    private static void set(StructureWorldAccess world, BlockPos pos, Block block) {
        world.setBlockState(pos, block.getDefaultState(), Block.NOTIFY_LISTENERS);
    }

    private static Block pickBrick(Random r) {
        float f = r.nextFloat();
        if (f < 0.35f) return Blocks.DEEPSLATE_BRICKS;
        if (f < 0.60f) return Blocks.CRACKED_DEEPSLATE_BRICKS;
        if (f < 0.80f) return Blocks.STONE_BRICKS;
        if (f < 0.92f) return Blocks.MOSSY_STONE_BRICKS;
        return Blocks.COBBLED_DEEPSLATE;
    }
}
