package team.lodestar.enchmod.common.enchanting.effect.projectile.arrow;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBombArrowEffect(LevelBasedValue detonationCountdown, LevelBasedValue detonationDamage, LevelBasedValue detonationRadius) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBombArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("detonationCountdown").forGetter(CreateBombArrowEffect::detonationCountdown),
            LevelBasedValue.CODEC.fieldOf("detonationDamage").forGetter(CreateBombArrowEffect::detonationDamage),
            LevelBasedValue.CODEC.fieldOf("detonationRadius").forGetter(CreateBombArrowEffect::detonationRadius)
    ).apply(obj, CreateBombArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            float detonationCountdown = detonationCountdown().calculate(enchantmentLevel);
            float detonationDamage = detonationDamage().calculate(enchantmentLevel);
            float detonationRadius = detonationRadius().calculate(enchantmentLevel);
            data.setBomb(arrow, detonationCountdown, detonationDamage, detonationRadius);
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateBombArrowEffect> codec() {
        return CODEC;
    }
}