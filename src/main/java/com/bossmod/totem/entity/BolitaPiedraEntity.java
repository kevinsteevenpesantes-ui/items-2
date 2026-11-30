package com.bossmod.totem.entity;

import com.bossmod.totem.TotemOscuroMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class BolitaPiedraEntity extends ThrownItemEntity {
    private float impactDamage = 6.0F;

    public BolitaPiedraEntity(EntityType<? extends BolitaPiedraEntity> entityType, World world) {
        super(entityType, world);
    }

    public BolitaPiedraEntity(World world, LivingEntity owner, ItemStack stack) {
        super(TotemOscuroMod.BOLITA_PIEDRA_ENTITY, owner, world, stack);
    }

    public void setImpactDamage(float damage) {
        this.impactDamage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return TotemOscuroMod.BOLITAS_PIEDRA;
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 3) {
            ItemStack itemStack = this.getStack();
            for (int i = 0; i < 8; i++) {
                this.getWorld().addParticle(
                        new ItemStackParticleEffect(ParticleTypes.ITEM, itemStack),
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        (this.random.nextDouble() - 0.5) * 0.15,
                        this.random.nextDouble() * 0.15,
                        (this.random.nextDouble() - 0.5) * 0.15
                );
            }
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            target.damage(serverWorld, this.getDamageSources().thrown(this, this.getOwner()), this.impactDamage);
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            this.getWorld().sendEntityStatus(this, (byte) 3);
            this.playSound(SoundEvents.BLOCK_STONE_BREAK, 0.8F, 1.2F);
            this.discard();
        }
    }
}
