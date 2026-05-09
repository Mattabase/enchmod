package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.Optional;

@Mixin(Player.class)
public class PlayerMixin {

    @Unique
    private Entity enchmod$target;

    @Unique
    private boolean enchmod$cancelParticle;

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private void enchmod$aiStep(CallbackInfo ci) {
        BubblePreservationHandler.markNearbyBubbles((Player) (Object) this);
    }

    @Inject(method = "attack", at = @At(value = "HEAD"))
    private void enchmod$cacheTarget(Entity target, CallbackInfo ci) {
        enchmod$target = target;
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 1))
    private void enchmod$attackForwardStrike(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ForwardStrikeHandler.spawnParticle(player, target);
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getKnockback(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private void enchmod$triggerDirectHit(Entity target, CallbackInfo ci, @Local(name = "itemstack") ItemStack weapon, @Local DamageSource damageSource) {
        Player player = (Player) (Object) this;
        EnchantmentComponentHandler.handleDirectHit(player, target, damageSource, weapon);
    }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;crit(Lnet/minecraft/world/entity/Entity;)V"))
    private void enchmod$triggerCrit(Entity target, CallbackInfo ci, @Local(name = "itemstack") ItemStack weapon, @Local DamageSource damageSource) {
        Player player = (Player) (Object) this;
        EnchantmentComponentHandler.handleCriticalHit(player, target, damageSource, weapon);
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getSweepHitBox(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/AABB;"))
    private AABB enchmod$modifySweepingRadius(ItemStack instance, Player player, Entity entity, Operation<AABB> original) {
        var area = original.call(instance, player, entity);
        Optional<AABB> forwardStrike = ForwardStrikeHandler.modifySweepingArea(player, enchmod$target, area);
        if (forwardStrike.isPresent()) {
            enchmod$cancelParticle = true;
            area = forwardStrike.get();
        }
        return area;
    }

    @Inject(method = "sweepAttack", at = @At("HEAD"), cancellable = true)
    private void enchmod$cancelSweepParticle(CallbackInfo ci) {
        if (enchmod$cancelParticle) {
            enchmod$cancelParticle = false;
            ci.cancel();
        }
    }

    @Inject(method = "destroyVanishingCursedItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private void enchmod$destroyVanishingCursedItems(CallbackInfo ci, @Local LocalRef<ItemStack> itemStackRef) {
        ItemStack item = itemStackRef.get();
        if (!item.isEmpty() && EnchantmentHelper.has(item, ModEnchantmentComponents.DISENCHANT_ON_DROP.get())) {
            if (item.has(ModDataComponents.ENCHANTMENT_BRICKS.get())) {
                item.remove(ModDataComponents.ENCHANTMENT_BRICKS.get());
                itemStackRef.set(item);
            }
        }
    }
}
