package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.SpinAttackHandler;
import team.lodestar.enchmod.core.handlers.WindUpHandler;
import team.lodestar.enchmod.registry.ModMobEffectTypes;

public record TriggerWindUpEffect(Holder<MobEffect> windUpType, LevelBasedValue amplifier, LevelBasedValue duration) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerWindUpEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            MobEffect.CODEC.fieldOf("wind_up_type").forGetter(TriggerWindUpEffect::windUpType),
            LevelBasedValue.CODEC.fieldOf("amplifier").forGetter(TriggerWindUpEffect::amplifier),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(TriggerWindUpEffect::duration)
    ).apply(obj, TriggerWindUpEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            int amplifier = Mth.ceil(this.amplifier.calculate(enchantmentLevel) - 1);
            int duration = Mth.ceil(this.duration.calculate(enchantmentLevel) * 20);
            WindUpHandler.tryApplyWindUp(level, entity, item.itemStack(), windUpType,
                    amplifier, duration);
        }
    }

    @Override
    public MapCodec<TriggerWindUpEffect> codec() {
        return CODEC;
    }
}
