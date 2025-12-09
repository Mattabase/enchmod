package team.lodestar.enchmod.common.enchanting.effects.cloaked;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.effect.CloakedEffect;

public record EnterStealthEffect(LevelBasedValue cloakDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<EnterStealthEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("cloakDuration").forGetter(EnterStealthEffect::cloakDuration)
    ).apply(obj, EnterStealthEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var owner = item.owner();

        if (owner == null) {
            return;
        }
        float cloakDuration = this.cloakDuration.calculate(enchantmentLevel);
        CloakedEffect.applyCloak(owner, cloakDuration);
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}