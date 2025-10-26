package team.lodestar.enchmod.common.enchanting.effects.projectile;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record ModifyProjectileGravityEffect(LevelBasedValue multiplier) implements EnchantmentEntityEffect {

    public static final MapCodec<ModifyProjectileGravityEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("multiplier").forGetter(ModifyProjectileGravityEffect::multiplier)
    ).apply(obj, ModifyProjectileGravityEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            data.gravity.multiplyValue(multiplier.calculate(enchantmentLevel));
            projectile.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<ModifyProjectileGravityEffect> codec() {
        return CODEC;
    }
}
