package com.deepforge;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.List;
import java.util.function.Supplier;

public class ModBlocks {
    public static final Block AZURITE_ORE = reg("azurite_ore", new ExperienceDroppingBlock(
            FabricBlockSettings.copyOf(Blocks.IRON_ORE).strength(3.5f, 5.0f).requiresTool().luminance(state -> 3),
            UniformIntProvider.create(2, 5)));
    public static final Block EMBERITE_ORE = reg("emberite_ore", new ExperienceDroppingBlock(
            FabricBlockSettings.copyOf(Blocks.IRON_ORE).strength(4.0f, 6.0f).requiresTool().luminance(state -> 7),
            UniformIntProvider.create(3, 6)));
    public static final Block UMBRIUM_ORE = reg("umbrium_ore", new ExperienceDroppingBlock(
            FabricBlockSettings.copyOf(Blocks.DEEPSLATE_DIAMOND_ORE).strength(5.0f, 8.0f).requiresTool().luminance(state -> 4),
            UniformIntProvider.create(4, 8)));

    public static final Block PEBBLE = Registry.register(Registries.BLOCK, DeepForge.id("pebble"),
            new GroundDecorBlock(decorSettings(BlockSoundGroup.STONE), () -> ModBlocks.PEBBLE_ITEM));
    public static final Item PEBBLE_ITEM = Registry.register(Registries.ITEM, DeepForge.id("pebble"),
            new BlockItem(PEBBLE, new FabricItemSettings()));
    public static final Block TWIG = Registry.register(Registries.BLOCK, DeepForge.id("twig"),
            new GroundDecorBlock(decorSettings(BlockSoundGroup.WOOD), () -> Items.STICK));

    private static AbstractBlock.Settings decorSettings(BlockSoundGroup sounds) {
        return FabricBlockSettings.create().mapColor(MapColor.STONE_GRAY).noCollision().breakInstantly()
                .nonOpaque().sounds(sounds).pistonBehavior(PistonBehavior.DESTROY).replaceable();
    }

    private static Block reg(String name, Block block) {
        Registry.register(Registries.BLOCK, DeepForge.id(name), block);
        Registry.register(Registries.ITEM, DeepForge.id(name), new BlockItem(block, new FabricItemSettings()));
        return block;
    }

    public static void register() {
        // вызов инициализирует статические поля
    }

    /** Камушек / веточка на земле: ПКМ - подобрать, ЛКМ - сломать и получить предмет. */
    public static class GroundDecorBlock extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2, 0, 2, 14, 2, 14);
        private final Supplier<Item> drop;

        public GroundDecorBlock(Settings settings, Supplier<Item> drop) {
            super(settings);
            this.drop = drop;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext ctx) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            BlockPos below = pos.down();
            return world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState neighbor,
                                                    WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            return !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient) {
                world.removeBlock(pos, false);
                player.getInventory().offerOrDrop(new ItemStack(drop.get()));
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.4f, 1.4f);
            }
            return ActionResult.success(world.isClient);
        }

        @Override
        public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
            return List.of(new ItemStack(drop.get()));
        }
    }
}
