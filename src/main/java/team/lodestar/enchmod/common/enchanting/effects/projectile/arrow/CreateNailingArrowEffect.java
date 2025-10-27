package team.lodestar.enchmod.common.enchanting.effects.projectile.arrow;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.*;

public record CreateNailingArrowEffect(LevelBasedValue carryDuration, LevelBasedValue pinDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateNailingArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damageGain").forGetter(CreateNailingArrowEffect::carryDuration),
            LevelBasedValue.CODEC.fieldOf("gainLimit").forGetter(CreateNailingArrowEffect::pinDuration)
    ).apply(obj, CreateNailingArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            data.setNailing();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateNailingArrowEffect> codec() {
        return CODEC;
    }
}