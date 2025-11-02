package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.network.payloads.crit.FrenzyCritParticleDataPayload;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

public record DealEffectBasedDamageEffect(Holder<MobEffect> effect, ResourceKey<DamageType> damageType, LevelBasedValue power) implements EnchantmentEntityEffect {

    public static final MapCodec<DealEffectBasedDamageEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            MobEffect.CODEC.fieldOf("effect").forGetter(DealEffectBasedDamageEffect::effect),
            ResourceKey.codec(Registries.DAMAGE_TYPE).fieldOf("damageType").forGetter(DealEffectBasedDamageEffect::damageType),
            LevelBasedValue.CODEC.fieldOf("power").forGetter(DealEffectBasedDamageEffect::power)
    ).apply(obj, DealEffectBasedDamageEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            if (target.isDeadOrDying()) {
                return;
            }
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                var instance = attacker.getEffect(effect());
                float power = power().calculate(enchantmentLevel);
                if (instance != null) {
                    float damage = (instance.getAmplifier() + 1) * power;
                    target.invulnerableTime = 0;
                    target.hurt(DamageTypeHelper.create(level, damageType(), attacker), damage);
                    PacketDistributor.sendToPlayersTrackingEntity(target, new FrenzyCritParticleDataPayload(target));
                }
            }
        }
    }

    @Override
    public MapCodec<DealEffectBasedDamageEffect> codec() {
        return CODEC;
    }
}
