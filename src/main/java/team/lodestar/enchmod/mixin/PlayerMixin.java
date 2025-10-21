package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.core.handlers.vanilla.SweepAttackHandler;
import team.lodestar.enchmod.registry.ModAttributeTypes;

import java.util.Optional;

@Mixin(Player.class)
public class PlayerMixin {

    @Unique
    private Entity enchMod$target;

    @Unique
    private boolean enchMod$cancelParticle;

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private void enchMod$aiStep(CallbackInfo ci) {
        BubblePreservationHandler.markNearbyBubbles((Player) (Object) this);
    }

    @Inject(method = "attack", at = @At(value = "HEAD"))
    private void enchMod$cacheTarget(Entity target, CallbackInfo ci) {
        enchMod$target = target;
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 1))
    private void enchMod$attackForwardStrike(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ForwardStrikeHandler.spawnParticle(player, target);
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getKnockback(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private void enchMod$triggerDirectHit(Entity target, CallbackInfo ci, @Local(name = "itemstack") ItemStack weapon, @Local DamageSource damageSource) {
        Player player = (Player) (Object) this;
        EnchantmentComponentHandler.handleDirectHit(player, target, damageSource, weapon);
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;crit(Lnet/minecraft/world/entity/Entity;)V"))
    private void enchMod$triggerCrit(Entity target, CallbackInfo ci, @Local(name = "itemstack") ItemStack weapon, @Local DamageSource damageSource) {
        Player player = (Player) (Object) this;
        EnchantmentComponentHandler.handleCriticalHit(player, target, damageSource, weapon);
    }

    @ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private AABB enchMod$modifySweepingRadius(AABB aabb) {
        Player player = (Player)((Object)this);
        Optional<AABB> forwardStrike = ForwardStrikeHandler.modifySweepingArea(player, enchMod$target, aabb);
        if (forwardStrike.isPresent()) {
            enchMod$cancelParticle = true;
            aabb = forwardStrike.get();
        }
        return SweepAttackHandler.modifySweepingArea(player, aabb);
    }

    @Inject(method = "sweepAttack", at = @At("HEAD"), cancellable = true)
    private void enchMod$cancelSweepParticle(CallbackInfo ci) {
        if (enchMod$cancelParticle) {
            enchMod$cancelParticle = false;
            ci.cancel();
        }
    }
}
