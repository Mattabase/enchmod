package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record DefineFireAspectEffect(LevelBasedValue igniteDuration) {

    public static final Codec<DefineFireAspectEffect> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            LevelBasedValue.CODEC.fieldOf("igniteDuration").forGetter(DefineFireAspectEffect::igniteDuration)
    ).apply(obj, DefineFireAspectEffect::new));

    public FireAspectData create(int enchantmentLevel) {
        return new FireAspectData(
                igniteDuration.calculate(enchantmentLevel)
        );
    }
}