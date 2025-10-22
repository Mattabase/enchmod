package team.lodestar.enchmod.common.effect.stun;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.StunEffectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.ColorHelper;

public class DazedEffect extends MobEffect {
    public DazedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(67, 163 ,219));
        var id = EnchMod.path("dazed");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE, id, -0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}