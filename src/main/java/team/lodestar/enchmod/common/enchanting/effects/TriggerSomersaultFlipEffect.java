package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.SomersaultHandler;

public record TriggerSomersaultFlipEffect(LevelBasedValue launch, LevelBasedValue recoil, LevelBasedValue spinSpeed) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerSomersaultFlipEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("launch").forGetter(TriggerSomersaultFlipEffect::launch),
            LevelBasedValue.CODEC.fieldOf("recoil").forGetter(TriggerSomersaultFlipEffect::recoil),
            LevelBasedValue.CODEC.fieldOf("spinSpeed").forGetter(TriggerSomersaultFlipEffect::spinSpeed)
    ).apply(obj, TriggerSomersaultFlipEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        float launch = launch().calculate(enchantmentLevel);
        float recoil = recoil().calculate(enchantmentLevel);
        float spinSpeed = spinSpeed().calculate(enchantmentLevel);
        SomersaultHandler.doSomersaultFlip(entity, launch, recoil, spinSpeed, item.itemStack());
    }

    @Override
    public MapCodec<TriggerSomersaultFlipEffect> codec() {
        return CODEC;
    }
}
