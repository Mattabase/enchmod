package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.HeadStomperData;
import team.lodestar.enchmod.common.data.attachment.MarathonData;
import team.lodestar.enchmod.common.data.attachment.StunEffectData;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.util.List;

public record TickHeadStomperEffect(LevelBasedValue baseDamage, LevelBasedValue damagePerFallenBlock, LevelBasedValue knockbackForce) implements EnchantmentEntityEffect {

    public static final MapCodec<TickHeadStomperEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("baseDamage").forGetter(TickHeadStomperEffect::baseDamage),
            LevelBasedValue.CODEC.fieldOf("damagePerFallenBlock").forGetter(TickHeadStomperEffect::damagePerFallenBlock),
            LevelBasedValue.CODEC.fieldOf("knockbackForce").forGetter(TickHeadStomperEffect::knockbackForce)
    ).apply(obj, TickHeadStomperEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity jumper = item.owner();

        if (jumper == null) return;
        if (jumper.fallDistance < 2f) return;

        boolean jump = false;
        Vec3 delta = jumper.getDeltaMovement();

        AABB hitbox = jumper.getHitbox();
        List<LivingEntity> entitiesBefore = level.getEntitiesOfClass(LivingEntity.class, hitbox);
        entitiesBefore.remove(jumper);
        hitbox = hitbox.move(delta);
        hitbox = hitbox.expandTowards(0, -1, 0);
        hitbox = hitbox.inflate(0.25);
        List<LivingEntity> entitiesAfter = level.getEntitiesOfClass(LivingEntity.class, hitbox);
        entitiesAfter.remove(jumper);
        entitiesAfter.removeAll(entitiesBefore);

        for (LivingEntity living : entitiesAfter) {
            if (!living.isAlive()) continue;

            float damage = baseDamage.calculate(enchantmentLevel) + (damagePerFallenBlock.calculate(enchantmentLevel) * jumper.fallDistance);
            DamageSource source = DamageTypeHelper.create(level, ModDamageTypeKeys.HEAD_STOMP, jumper);
            living.hurt(source, damage);

            RandomSource rand = living.getRandom();
            Vec3 randomKnockback = new Vec3(
                    RandomHelper.randomBetween(rand, -0.4, 0.4),
                    0.05,
                    RandomHelper.randomBetween(rand, -0.4, 0.4)
            );
            living.setDeltaMovement(living.getDeltaMovement().add(randomKnockback));

            if (living.hasData(ModAttachmentTypes.HEADSTOMPER_DATA))
                living.removeData(ModAttachmentTypes.HEADSTOMPER_DATA);
            living.setData(ModAttachmentTypes.HEADSTOMPER_DATA, new HeadStomperData(0.5f));

            jump = true;
        }

        if (jump) {
            jumper.setDeltaMovement(new Vec3(delta.x, knockbackForce.calculate(enchantmentLevel), delta.z));
            jumper.hurtMarked = true;
            jumper.fallDistance = 0;
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}