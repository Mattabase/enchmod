package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.helpers.*;

public class PirouetteHandler {

    public static void triggerPirouette(LivingEvent.LivingJumpEvent event) {
        var entity = event.getEntity();
        if (!entity.getUseItem().isEmpty()) {
            return;
        }
        var movement = entity instanceof ServerPlayer ? entity.getKnownMovement() : entity.getDeltaMovement();
        if (Math.sqrt(movement.x * movement.x + movement.z * movement.z) < 0.02f) {
            return;
        }
        var level = entity.level();
        var item = PullHopHandler.getEnchantedItem(entity, ModEnchantmentKeys.PIROUETTE);
        int enchantmentLevel = item.getSecond();
        if (enchantmentLevel <= 0) {
            return;
        }
        var data = entity.getData(ModAttachmentTypes.PIROUETTE_DATA);
        if (!data.trySidestep(level)) {
            return;
        }
        var velocity = data.getSidestepVelocity();
        if (entity instanceof Player player) {
            if (level.isClientSide) {
                PullHopHandler.ClientOnly.handlePullHopPlayerMovement(player, velocity, true);
            }
        } else {
            float direction = entity.getRandom().nextBoolean() ? 1 : -1;
            velocity *= direction;
            movement = movement.add(entity.getLookAngle().cross(PullHopHandler.UP).multiply(velocity, 0, velocity));
            entity.setDeltaMovement(movement);
            entity.hasImpulse = true;
        }

        float pitch = 1.0f - (((float) (enchantmentLevel - (data.getAvailableSidesteps() + 1)) / enchantmentLevel) * 0.3f);
        SoundHelper.playSound(entity, ModSoundEvents.PULL_HOP_DASH.get(), 1.0f, pitch);

        entity.syncData(ModAttachmentTypes.PULL_HOP_DATA);
    }
}