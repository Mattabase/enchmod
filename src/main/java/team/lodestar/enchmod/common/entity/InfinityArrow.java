package team.lodestar.enchmod.common.entity;

import net.minecraft.core.particles.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.registry.*;

import javax.annotation.*;

public class InfinityArrow extends AbstractArrow implements InfinityHandler.IInfinityState {

    public InfinityArrow(EntityType<? extends InfinityArrow> entityType, Level level) {
        super(entityType, level);
    }

    public InfinityArrow(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntityTypes.INFINITY_ARROW.get(), owner, level, pickupItemStack, firedFromWeapon);
    }

    public InfinityArrow(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntityTypes.INFINITY_ARROW.get(), x, y, z, level, pickupItemStack, firedFromWeapon);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        var movement = getDeltaMovement();
        setDeltaMovement(movement.scale(0.9f));
        super.onHitEntity(result);
    }

    public ParticleOptions getCritParticle() {
        return ModParticleTypes.INFINITY_CRIT.get();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isInfinitySourced() {
        return true;
    }
}