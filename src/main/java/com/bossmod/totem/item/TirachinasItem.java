package com.bossmod.totem.item;

import com.bossmod.totem.TotemOscuroMod;
import com.bossmod.totem.entity.BolitaPiedraEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class TirachinasItem extends RangedWeaponItem {
    public static final Predicate<ItemStack> STONE_PELLETS = stack -> stack.isOf(TotemOscuroMod.BOLITAS_PIEDRA);

    public TirachinasItem(Settings settings) {
        super(settings);
    }

    @Override
    public Predicate<ItemStack> getProjectiles() {
        return STONE_PELLETS;
    }

    @Override
    public int getRange() {
        return 15;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        boolean hasAmmo = !user.getProjectileType(stack).isEmpty();
        if (!user.isInCreativeMode() && !hasAmmo) {
            return ActionResult.FAIL;
        }
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    @Override
    public boolean onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)) {
            return false;
        }

        ItemStack ammoStack = player.getProjectileType(stack);
        if (ammoStack.isEmpty()) {
            return false;
        }

        int usedTicks = this.getMaxUseTime(stack, user) - remainingUseTicks;
        float pull = BowItem.getPullProgress(usedTicks);
        if (pull < 0.1F) {
            return false;
        }

        List<ItemStack> loadedAmmo = load(stack, ammoStack, player);
        if (world instanceof ServerWorld serverWorld && !loadedAmmo.isEmpty()) {
            this.shootAll(
                    serverWorld,
                    player,
                    player.getActiveHand(),
                    stack,
                    loadedAmmo,
                    pull * 3.0F,
                    1.0F,
                    pull == 1.0F,
                    null
            );
        }

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS,
                1.0F,
                1.0F / (world.getRandom().nextFloat() * 0.4F + 1.2F) + pull * 0.5F
        );
        player.incrementStat(Stats.USED.getOrCreateStat(this));
        return true;
    }

    @Override
    protected ProjectileEntity createArrowEntity(World world, LivingEntity shooter, ItemStack weaponStack, ItemStack projectileStack, boolean critical) {
        BolitaPiedraEntity pellet = new BolitaPiedraEntity(world, shooter, projectileStack.copyWithCount(1));

        // Mismo cálculo de daño que un arco vanilla:
        // Velocidad máxima = 3.0, daño base = 2.0 -> 6.0 HP (3 corazones) + bonus crítico de 0 a 3 HP (hasta 9-10 HP)
        double speed = critical ? 3.0 : 2.2;
        float damage = (float) Math.ceil(speed * 2.0);
        if (critical) {
            damage += world.getRandom().nextInt((int) (damage / 2.0F + 2.0F));
        }
        pellet.setImpactDamage(damage);
        return pellet;
    }

    @Override
    protected void shoot(LivingEntity shooter, ProjectileEntity projectile, int index, float speed, float divergence, float yaw, @Nullable LivingEntity target) {
        projectile.setVelocity(shooter, shooter.getPitch(), shooter.getYaw() + yaw, 0.0F, speed, divergence);
        if (projectile instanceof BolitaPiedraEntity pellet) {
            // Ajusta exactamente el daño según la fuerza de tensado real (pull * 3.0)
            float damage = (float) Math.ceil(speed * 2.0);
            if (speed >= 2.95F) {
                damage += shooter.getWorld().getRandom().nextInt(4); // Crítico idéntico al arco cargado al máximo (6 a 9 HP)
            }
            pellet.setImpactDamage(damage);
        }
    }
}
