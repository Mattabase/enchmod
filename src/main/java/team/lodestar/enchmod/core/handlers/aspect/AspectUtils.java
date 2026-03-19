package team.lodestar.enchmod.core.handlers.aspect;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.function.Supplier;

public class AspectUtils {

    public static final Color FIRE_ASPECT = new Color(255, 163, 44);
    public static final Color FROST_ASPECT = new Color(98, 180, 255);
    public static final Color FLUX_ASPECT = new Color(135, 255, 167);

    public static ColorParticleData getAspectColorData(Either<Entity, ItemStack> aspectBearer, Supplier<ColorParticleData> fallback) {
        return aspectBearer.map(e -> getAspectColorData(e, fallback), s -> getAspectColorData(s, fallback));
    }

    public static ColorParticleData getAspectColorData(@Nullable ItemStack stack, Supplier<ColorParticleData> fallback) {
        if (stack == null) {
            return fallback.get();
        }
        var aspectData = new EnchantedAspectData(stack);
        Color color = aspectData.pickAspectedColor(null);
        if (color == null) {
            return fallback.get();
        }
        return ColorParticleData.create(color, color.darker()).setEasing(Easing.SINE_IN_OUT).build();
    }

    public static ColorParticleData getAspectColorData(Entity entity, Supplier<ColorParticleData> fallback) {
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        Color color = aspectData.pickAspectedColor(null);
        if (color == null) {
            return fallback.get();
        }
        return ColorParticleData.create(color, color.darker()).setEasing(Easing.SINE_IN_OUT).build();
    }

    public static Color getAspectColor(Either<Entity, ItemStack> aspectBearer, Supplier<Color> fallback) {
        return aspectBearer.map(e -> getAspectColor(e, fallback), s -> getAspectColor(s, fallback));
    }

    public static Color getAspectColor(@Nullable ItemStack stack, Supplier<Color> fallback) {
        if (stack == null) {
            return fallback.get();
        }
        var aspectData = new EnchantedAspectData(stack);
        return aspectData.pickAspectedColor(fallback.get());
    }

    public static Color getAspectColor(Entity entity, Supplier<Color> fallback) {
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        return aspectData.pickAspectedColor(fallback.get());
    }
}