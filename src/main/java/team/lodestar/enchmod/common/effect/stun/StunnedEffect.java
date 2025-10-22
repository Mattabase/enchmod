package team.lodestar.enchmod.common.effect.stun;

import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;

public class StunnedEffect extends MobEffect {
    public StunnedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(255, 234 ,0));
        var id = EnchMod.path("stunned");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static void tickStun(EntityTickEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel) {
            if (event.getEntity() instanceof LivingEntity entity) {
                if (entity.hasData(ModAttachmentTypes.STUN_EFFECT_DATA)) {
                    StunEffectData data = entity.getData(ModAttachmentTypes.STUN_EFFECT_DATA);
                    data.tick(entity);
                }
            }
        }
    }

    public static void applyStun(LivingEntity entity, int duration) {
        var data = entity.getData(ModAttachmentTypes.STUN_EFFECT_DATA);
        var effectType = ModMobEffectTypes.STUNNED;
        if (entity instanceof Player) {
            effectType = ModMobEffectTypes.DAZED;
            duration *= 2;
        }
        entity.addEffect(new MobEffectInstance(effectType, duration));
        data.applyStun(entity, duration);
    }

    public static boolean isStunned(LivingEntity entity) {
        if (entity instanceof Player) {
            return false;
        }
        var data = entity.getData(ModAttachmentTypes.STUN_EFFECT_DATA);
        return entity.hasEffect(ModMobEffectTypes.STUNNED) || data.isStunned();
    }
}