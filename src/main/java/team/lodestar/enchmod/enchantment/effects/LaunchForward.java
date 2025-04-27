package team.lodestar.enchmod.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLLoader;
import team.lodestar.enchmod.EnchMod;

public record LaunchForward(LevelBasedValue force) implements EnchantmentEntityEffect {
    public static final MapCodec<LaunchForward> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("force").forGetter(LaunchForward::force)).apply(instance, LaunchForward::new));

    public LaunchForward(LevelBasedValue force) {
        this.force = force;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        EnchMod.LOGGER.info(item.owner().toString());
        if (entity instanceof Projectile projectile) {
            entity = projectile.getOwner();
        }
        if (entity != null) {
            EnchMod.LOGGER.info(entity.toString());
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
    }

    public MapCodec<LaunchForward> codec() {
        return CODEC;
    }

    public LevelBasedValue force() {
        return this.force;
    }
}
