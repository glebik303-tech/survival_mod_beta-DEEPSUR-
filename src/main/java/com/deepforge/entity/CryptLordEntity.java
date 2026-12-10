package com.deepforge.entity;

import com.deepforge.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/** Босс склепа: призывает сталкеров, бьёт ударной волной, злее при низком здоровье. */
public class CryptLordEntity extends HostileEntity {
    private final ServerBossBar bossBar = new ServerBossBar(Text.translatable("entity.deepforge.crypt_lord"),
            BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10);

    public CryptLordEntity(EntityType<? extends CryptLordEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 150;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 220.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 11.0)
                .add(EntityAttributes.GENERIC_ARMOR, 8.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.7));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        goalSelector.add(4, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        bossBar.setPercent(getHealth() / getMaxHealth());
        if (getTarget() == null) return;

        if (age % 160 == 0) summonStalkers();
        if (age % 100 == 0) shockwave();
        if (getHealth() < getMaxHealth() / 2 && !hasStatusEffect(StatusEffects.SPEED)) {
            addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 72000, 1, false, false));
        }
    }

    private void summonStalkers() {
        int near = getWorld().getEntitiesByClass(CaveStalkerEntity.class, getBoundingBox().expand(20), e -> true).size();
        if (near >= 4) return;
        for (int i = 0; i < 2; i++) {
            CaveStalkerEntity s = ModEntities.CAVE_STALKER.create(getWorld());
            if (s == null) continue;
            s.refreshPositionAndAngles(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360f, 0f);
            getWorld().spawnEntity(s);
        }
    }

    private void shockwave() {
        boolean hit = false;
        for (PlayerEntity p : getWorld().getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(5), e -> !e.isSpectator())) {
            p.damage(getDamageSources().mobAttack(this), 6.0f);
            p.addVelocity(0, 0.6, 0);
            p.velocityModified = true;
            hit = true;
        }
        if (hit) playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 2.0f, 0.5f);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bossBar.removePlayer(player);
    }
}
