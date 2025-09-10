package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record LaunchForwardEffect(LevelBasedValue force) implements EnchantmentEntityEffect {

    public static final MapCodec<LaunchForwardEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(LaunchForwardEffect::force)
    ).apply(obj, LaunchForwardEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        float f = this.force.calculate(enchantmentLevel);
        float yRot = entity.getYRot();
        float xRot = entity.getXRot();
        float xPush = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float yPush = -Mth.sin(xRot * ((float) Math.PI / 180F));
        float zPush = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float norm = Mth.sqrt(xPush * xPush + yPush * yPush + zPush * zPush);
        xPush *= f / norm;
        yPush *= f / norm;
        zPush *= f / norm;

        entity.push(xPush, yPush, zPush);
        entity.hurtMarked = true;
    }

    @Override
    public MapCodec<LaunchForwardEffect> codec() {
        return CODEC;
    }
}
