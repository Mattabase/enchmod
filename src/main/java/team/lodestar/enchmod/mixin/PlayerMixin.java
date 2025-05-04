package team.lodestar.enchmod.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.core.handlers.*;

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

    @ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private DamageSource enchMod$attack(DamageSource pSource) {
        Player player = (Player) (Object) this;
        return ForwardStrikeHandler.modifyDamageSource(player, pSource);
    }

    @ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private AABB enchMod$modifySweepingRadius(AABB aabb) {
        Player player = (Player)((Object)this);
        Optional<AABB> forwardStrike = ForwardStrikeHandler.modifySweepingArea(player, enchMod$target, aabb);
        if (forwardStrike.isPresent()) {
            enchMod$cancelParticle = true;
            return forwardStrike.get();
        }
        float scaleBonus = (float)player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO)*4f;
        return aabb.inflate(scaleBonus, scaleBonus*0.3f, scaleBonus);
    }

    @Inject(method = "sweepAttack", at = @At("HEAD"), cancellable = true)
    private void enchMod$cancelSweepParticle(CallbackInfo ci) {
        if (enchMod$cancelParticle) {
            enchMod$cancelParticle = false;
            ci.cancel();
        }
    }
}
