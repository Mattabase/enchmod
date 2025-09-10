package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.remove_these.ArrowRicochetData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddRicochetsToProjectileEffect(LevelBasedValue amount) implements EnchantmentEntityEffect {

    public static final MapCodec<AddRicochetsToProjectileEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(AddRicochetsToProjectileEffect::amount)
    ).apply(obj, AddRicochetsToProjectileEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile) {
            ArrowRicochetData ricochetData = entity.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
            ricochetData.addMaxRicochets((int) amount.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<AddRicochetsToProjectileEffect> codec() {
        return CODEC;
    }
}