package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;
import team.lodestar.lodestone.modules.core.easing.*;

import java.util.List;
import java.util.function.*;

public record ApplyStunEffect(LevelBasedValue stunDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyStunEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("stunDuration").forGetter(ApplyStunEffect::stunDuration)
    ).apply(obj, ApplyStunEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker == null) {
            return;
        }
        boolean canSmash = item.itemStack().is(ItemTags.MACE_ENCHANTABLE) && MaceItem.canSmashAttack(attacker);

        SoundHelper.playSound(entity, ModSoundEvents.SKULL_BREAKER.get(), attacker.getSoundSource(), 1.0f, Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.9f, 1.1f));
        int duration = Mth.floor(stunDuration.calculate(enchantmentLevel)*20);
        if (canSmash) {
            var area = entity.getBoundingBox().inflate(3.5f);
            List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, stunPredicate(attacker, entity));
            for (LivingEntity target : targets) {
                StunnedEffect.applyStun(target, duration * 3);
            }
        }
        if (entity instanceof LivingEntity target) {
            StunnedEffect.applyStun(target, duration);
        }
    }

    @Override
    public MapCodec<ApplyStunEffect> codec() {
        return CODEC;
    }

    //TODO: move this to a helper class
    private static Predicate<LivingEntity> stunPredicate(LivingEntity attacker, Entity target) {
        return entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            if (entity == attacker || entity == target) {
                return false;
            }
            if (attacker.isAlliedTo(entity)) {
                return false;
            }
            if (entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && attacker.getUUID().equals(tamableanimal.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof ArmorStand armorstand && armorstand.isMarker()) {
                return false;
            }
            return target.distanceTo(entity) <= 3.5;
        };
    }
}

