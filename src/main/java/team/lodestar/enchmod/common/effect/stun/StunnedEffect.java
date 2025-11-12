package team.lodestar.enchmod.common.effect.stun;

import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.*;
import net.neoforged.neoforge.event.tick.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;

import java.util.function.Consumer;

public class StunnedEffect extends MobEffect {
    public StunnedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(255, 234, 0));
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
                    if (data.tickStun(entity)) {
                        entity.removeData(ModAttachmentTypes.STUN_EFFECT_DATA);
                    }
                }
            }
        }
    }

    public static StunEffectData applyStun(LivingEntity entity, int duration) {
        var effectType = ModMobEffectTypes.STUNNED;
        if (entity instanceof Player) {
            effectType = ModMobEffectTypes.DAZED;
            duration *= 2;
        }
        if (entity instanceof Creeper creeper) {
            creeper.setSwellDir(0);
        }
        entity.addEffect(new MobEffectInstance(effectType, duration));
        var data = entity.getData(ModAttachmentTypes.STUN_EFFECT_DATA);
        data.applyStun(entity, duration);
        return data;
    }

    public static boolean isStunned(LivingEntity entity) {
        if (entity instanceof Player) {
            return false;
        }
        var data = entity.getExistingData(ModAttachmentTypes.STUN_EFFECT_DATA);
        return entity.hasEffect(ModMobEffectTypes.STUNNED) || data.map(StunEffectData::isStunned).orElse(false);
    }

    public static boolean isSmallCreature(LivingEntity entity) {
        return entity instanceof Mob mob && mob.isBaby();
    }
}