package team.lodestar.enchmod.common.enchanting.effects.projectile.arrow;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBombArrowEffect(LevelBasedValue bombCountdown, LevelBasedValue bombDamage) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBombArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bombCountdown").forGetter(CreateBombArrowEffect::bombCountdown),
            LevelBasedValue.CODEC.fieldOf("bombDamage").forGetter(CreateBombArrowEffect::bombDamage)
    ).apply(obj, CreateBombArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            float bombCountdown = bombCountdown().calculate(enchantmentLevel);
            float bombDamage = bombDamage().calculate(enchantmentLevel);
            data.setBomb(bombCountdown, bombDamage);
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateBombArrowEffect> codec() {
        return CODEC;
    }
}