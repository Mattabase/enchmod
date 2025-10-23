package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.SomersaultHandler;

public record SomersaultFlipEffect(LevelBasedValue force) implements EnchantmentEntityEffect {

    public static final MapCodec<SomersaultFlipEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(SomersaultFlipEffect::force)
    ).apply(obj, SomersaultFlipEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        SomersaultHandler.doSomersaultFlip(entity, force.calculate(enchantmentLevel));
    }

    @Override
    public MapCodec<SomersaultFlipEffect> codec() {
        return CODEC;
    }
}
