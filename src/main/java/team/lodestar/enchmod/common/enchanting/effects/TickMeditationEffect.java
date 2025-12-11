package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record TickMeditationEffect(LevelBasedValue healingAmount, LevelBasedValue healingInterval, LevelBasedValue healingDelay) implements EnchantmentEntityEffect {

    public static final MapCodec<TickMeditationEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("healingAmount").forGetter(TickMeditationEffect::healingAmount),
            LevelBasedValue.CODEC.fieldOf("healingInterval").forGetter(TickMeditationEffect::healingInterval),
            LevelBasedValue.CODEC.fieldOf("healingDelay").forGetter(TickMeditationEffect::healingDelay)
    ).apply(obj, TickMeditationEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var healer = item.owner();

        if (healer == null) {
            return;
        }
        var data = healer.getData(ModAttachmentTypes.MEDITATION_DATA);
        boolean isStationary = healer.getDeltaMovement().length() < 0.1f;
        boolean isNotUsingItem = !healer.isUsingItem();
        boolean isNotSwingingWeapon = !(healer instanceof Player player) || player.getAttackStrengthScale(0.5f) > 0.8f;
        if (isStationary && isNotUsingItem && isNotSwingingWeapon) {
            int delay = Mth.floor(healingDelay.calculate(enchantmentLevel) * 20);
            data.increment();
            int stillTime = data.getStillTime();
            if (stillTime >= delay) {
                var timer = stillTime - delay;
                int interval = Mth.floor(healingInterval.calculate(enchantmentLevel) * 20);
                if (timer % interval != 0) {
                    return;
                }
                float healedAmount = healingAmount.calculate(enchantmentLevel);
                healer.heal(healedAmount);
            }
        }
        else {
            data.reset();
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}