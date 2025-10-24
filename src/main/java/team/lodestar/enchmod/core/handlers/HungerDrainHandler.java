package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;

import java.awt.*;

public class HungerDrainHandler {

    public static float modifyJumpingHungerDrain(Player player) {
        return modifyHungerDrain(player, ModAttributeTypes.JUMPING_EXHAUSTION);
    }

    public static float modifySwimmingHungerDrain(Player player) {
        return modifyHungerDrain(player, ModAttributeTypes.SWIMMING_EXHAUSTION);
    }

    public static float modifySprintingHungerDrain(Player player) {
        return modifyHungerDrain(player, ModAttributeTypes.SPRINTING_EXHAUSTION);
    }

    public static float modifyHungerDrain(Player player, Holder<Attribute> relevantAttribute) {
        return (float) player.getAttributeValue(relevantAttribute);
    }
}