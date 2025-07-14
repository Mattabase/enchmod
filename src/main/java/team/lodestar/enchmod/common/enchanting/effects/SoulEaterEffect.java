package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record SoulEaterEffect(LevelBasedValue health, LevelBasedValue hunger) implements EnchantmentEntityEffect {

    public static final MapCodec<SoulEaterEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("health").forGetter(SoulEaterEffect::health),
            LevelBasedValue.CODEC.fieldOf("hunger").forGetter(SoulEaterEffect::hunger)
    ).apply(obj, SoulEaterEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity living) {
            living.heal(health.calculate(enchantmentLevel));
            level.playSound(
                    null, living, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F, 0.9F + level.random.nextFloat() * 0.1F
            );
            if (entity instanceof Player player) {
                player.getFoodData().add(1, 0.05f);
            }
        }
    }

    @Override
    public MapCodec<SoulEaterEffect> codec() {
        return CODEC;
    }
}
