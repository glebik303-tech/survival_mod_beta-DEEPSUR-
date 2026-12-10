package com.deepforge;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.function.Supplier;

public class ModMaterials {

    public enum Tools implements ToolMaterial {
        AZURITE(3, 1300, 8.5f, 2.0f, 16, () -> Ingredient.ofItems(ModItems.AZURITE_GEM)),
        UMBRIUM(4, 2600, 9.5f, 4.5f, 20, () -> Ingredient.ofItems(ModItems.UMBRIUM_SHARD));

        private final int level, durability, enchantability;
        private final float speed, damage;
        private final Supplier<Ingredient> repair;

        Tools(int level, int durability, float speed, float damage, int enchantability, Supplier<Ingredient> repair) {
            this.level = level; this.durability = durability; this.speed = speed;
            this.damage = damage; this.enchantability = enchantability; this.repair = repair;
        }

        @Override public int getDurability() { return durability; }
        @Override public float getMiningSpeedMultiplier() { return speed; }
        @Override public float getAttackDamage() { return damage; }
        @Override public int getMiningLevel() { return level; }
        @Override public int getEnchantability() { return enchantability; }
        @Override public Ingredient getRepairIngredient() { return repair.get(); }
    }

    public enum Armor implements ArmorMaterial {
        EMBERITE("deepforge_emberite", 34, new int[]{3, 8, 6, 3}, 16, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
                2.0f, 0.05f, () -> Ingredient.ofItems(ModItems.EMBERITE_GEM));

        // порядок ArmorItem.Type: HELMET, CHESTPLATE, LEGGINGS, BOOTS
        private static final int[] BASE_DURABILITY = {11, 16, 15, 13};
        private final String name;
        private final int multiplier, enchantability;
        private final int[] protection;
        private final SoundEvent sound;
        private final float toughness, knockback;
        private final Supplier<Ingredient> repair;

        Armor(String name, int multiplier, int[] protection, int enchantability, SoundEvent sound,
              float toughness, float knockback, Supplier<Ingredient> repair) {
            this.name = name; this.multiplier = multiplier; this.protection = protection;
            this.enchantability = enchantability; this.sound = sound; this.toughness = toughness;
            this.knockback = knockback; this.repair = repair;
        }

        @Override public int getDurability(ArmorItem.Type type) { return BASE_DURABILITY[type.ordinal()] * multiplier; }
        @Override public int getProtection(ArmorItem.Type type) { return protection[type.ordinal()]; }
        @Override public int getEnchantability() { return enchantability; }
        @Override public SoundEvent getEquipSound() { return sound; }
        @Override public Ingredient getRepairIngredient() { return repair.get(); }
        @Override public String getName() { return name; }
        @Override public float getToughness() { return toughness; }
        @Override public float getKnockbackResistance() { return knockback; }
    }
}
