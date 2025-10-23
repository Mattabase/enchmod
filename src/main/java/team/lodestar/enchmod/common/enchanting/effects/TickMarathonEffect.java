package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.MarathonData;

public record TickMarathonEffect(LevelBasedValue warmUpDuration, LevelBasedValue speed, LevelBasedValue puntDamage) implements EnchantmentEntityEffect {

    public static final MapCodec<TickMarathonEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("warmUpDuration").forGetter(TickMarathonEffect::warmUpDuration),
            LevelBasedValue.CODEC.fieldOf("speed").forGetter(TickMarathonEffect::speed),
            LevelBasedValue.CODEC.fieldOf("puntDamage").forGetter(TickMarathonEffect::puntDamage)
    ).apply(obj, TickMarathonEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity sprinter = item.owner();
        if (sprinter == null) {
            return;
        }
        if (sprinter.onGround() && sprinter.isSprinting()) {
            int warmUpDuration = Mth.floor(warmUpDuration().calculate(enchantmentLevel) * 20);
            float speed = speed().calculate(enchantmentLevel);
            MarathonData.tickMarathon(sprinter, warmUpDuration, speed);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}

