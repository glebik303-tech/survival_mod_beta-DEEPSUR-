package com.deepforge;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.function.BiConsumer;

public class ModItems {
    public static final Item AZURITE_GEM = reg("azurite_gem", new Item(new FabricItemSettings()));
    public static final Item EMBERITE_GEM = reg("emberite_gem", new Item(new FabricItemSettings().fireproof()));
    public static final Item UMBRIUM_SHARD = reg("umbrium_shard", new Item(new FabricItemSettings().fireproof()));

    // Азурит: ледяной меч (замораживает) и кирка
    public static final Item AZURITE_SWORD = reg("azurite_sword", new EffectSword(ModMaterials.Tools.AZURITE, 3, -2.4f,
            new FabricItemSettings(), (target, attacker) -> {
        target.setFrozenTicks(220);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1), attacker);
    }));
    public static final Item AZURITE_PICKAXE = reg("azurite_pickaxe",
            new PickaxeItem(ModMaterials.Tools.AZURITE, 1, -2.8f, new FabricItemSettings()));

    // Умбрий: оружие бездны (иссушение + кража здоровья, топор вешает слабость)
    public static final Item UMBRIUM_SWORD = reg("umbrium_sword", new EffectSword(ModMaterials.Tools.UMBRIUM, 3, -2.4f,
            new FabricItemSettings().fireproof(), (target, attacker) -> {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 0), attacker);
        attacker.heal(1.5f);
    }));
    public static final Item UMBRIUM_AXE = reg("umbrium_axe", new EffectAxe(ModMaterials.Tools.UMBRIUM, 5.0f, -3.0f,
            new FabricItemSettings().fireproof(), (target, attacker) ->
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1), attacker)));

    // Эмберит: броня (полный сет = огнестойкость + ночное зрение + защита от тьмы)
    public static final Item EMBERITE_HELMET = reg("emberite_helmet",
            new ArmorItem(ModMaterials.Armor.EMBERITE, ArmorItem.Type.HELMET, new FabricItemSettings().fireproof()));
    public static final Item EMBERITE_CHESTPLATE = reg("emberite_chestplate",
            new ArmorItem(ModMaterials.Armor.EMBERITE, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().fireproof()));
    public static final Item EMBERITE_LEGGINGS = reg("emberite_leggings",
            new ArmorItem(ModMaterials.Armor.EMBERITE, ArmorItem.Type.LEGGINGS, new FabricItemSettings().fireproof()));
    public static final Item EMBERITE_BOOTS = reg("emberite_boots",
            new ArmorItem(ModMaterials.Armor.EMBERITE, ArmorItem.Type.BOOTS, new FabricItemSettings().fireproof()));

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, DeepForge.id(name), item);
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, DeepForge.id("main"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(UMBRIUM_SHARD))
                .displayName(Text.translatable("itemGroup.deepforge.main"))
                .entries((ctx, entries) -> {
                    for (Identifier id : Registries.ITEM.getIds()) {
                        if (id.getNamespace().equals(DeepForge.MOD_ID)) entries.add(Registries.ITEM.get(id));
                    }
                }).build());
    }

    public static class EffectSword extends SwordItem {
        private final BiConsumer<LivingEntity, LivingEntity> onHit;

        public EffectSword(ToolMaterial m, int dmg, float speed, Settings s, BiConsumer<LivingEntity, LivingEntity> onHit) {
            super(m, dmg, speed, s);
            this.onHit = onHit;
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            onHit.accept(target, attacker);
            return super.postHit(stack, target, attacker);
        }
    }

    public static class EffectAxe extends AxeItem {
        private final BiConsumer<LivingEntity, LivingEntity> onHit;

        public EffectAxe(ToolMaterial m, float dmg, float speed, Settings s, BiConsumer<LivingEntity, LivingEntity> onHit) {
            super(m, dmg, speed, s);
            this.onHit = onHit;
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            onHit.accept(target, attacker);
            return super.postHit(stack, target, attacker);
        }
    }
}
