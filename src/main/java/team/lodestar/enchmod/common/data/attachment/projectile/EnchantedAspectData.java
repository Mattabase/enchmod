package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FluxAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;
import team.lodestar.enchmod.core.handlers.aspect.AspectUtils;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.awt.*;
import java.util.Optional;

public class EnchantedAspectData {

    public static final Codec<EnchantedAspectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            FireAspectData.CODEC.optionalFieldOf("fireAspectData").forGetter(c -> Optional.ofNullable(c.fireAspectData)),
            FrostAspectData.CODEC.optionalFieldOf("frostAspectData").forGetter(c -> Optional.ofNullable(c.frostAspectData)),
            FluxAspectData.CODEC.optionalFieldOf("fluxAspectData").forGetter(c -> Optional.ofNullable(c.fluxAspectData)),
            Codec.BOOL.optionalFieldOf("canNaturallyTrigger", true).forGetter(c -> c.canNaturallyTrigger)
    ).apply(obj, EnchantedAspectData::new));

    public static final StreamCodec<ByteBuf, EnchantedAspectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public FireAspectData fireAspectData;
    public FrostAspectData frostAspectData;
    public FluxAspectData fluxAspectData;
    public boolean canNaturallyTrigger = true;

    public EnchantedAspectData() {

    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public EnchantedAspectData(Optional<FireAspectData> fireAspectData,
                               Optional<FrostAspectData> frostAspectData,
                               Optional<FluxAspectData> fluxAspectData,
                               boolean canNaturallyTrigger) {
        this.fireAspectData = fireAspectData.orElse(null);
        this.frostAspectData = frostAspectData.orElse(null);
        this.fluxAspectData = fluxAspectData.orElse(null);
        this.canNaturallyTrigger = canNaturallyTrigger;
    }
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public EnchantedAspectData(Optional<FireAspectData> fireAspectData,
                               Optional<FrostAspectData> frostAspectData,
                               Optional<FluxAspectData> fluxAspectData) {
        this(fireAspectData, frostAspectData, fluxAspectData, true);
    }

    public EnchantedAspectData(ItemStack stack) {
        this(FireAspectData.find(stack), FrostAspectData.find(stack), FluxAspectData.find(stack));
    }

    public static EnchantedAspectData fromAspectBearer(Either<Entity, ItemStack> aspectBearer) {
        return aspectBearer.map(e -> e.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA), EnchantedAspectData::new);
    }

    public EnchantedAspectData copy(float factor) {
        EnchantedAspectData newData = new EnchantedAspectData();
        if (fireAspectData != null) {
            newData.fireAspectData = fireAspectData.copy(factor);
        }
        if (frostAspectData != null) {
            newData.frostAspectData = frostAspectData.copy(factor);
        }
        if (fluxAspectData != null) {
            newData.fluxAspectData = fluxAspectData.copy(factor);
        }
        return newData;
    }

    public void disableNaturalTrigger() {
        canNaturallyTrigger = false;
    }

    public void apply(Entity target) {
        if (fireAspectData != null) {
            fireAspectData.apply(target);
        }
        if (frostAspectData != null) {
            frostAspectData.apply(target);
        }
        if (fluxAspectData != null) {
            fluxAspectData.apply(target);
        }
    }

    public void addFireAspect(FireAspectData data) {
        this.fireAspectData = data;
    }

    public void addFrostAspect(FrostAspectData data) {
        this.frostAspectData = data;
    }

    public void addFluxAspect(FluxAspectData data) {
        this.fluxAspectData = data;
    }

    public Optional<Color> pickAspectedColor() {
        return Optional.ofNullable(pickAspectedColor(null));
    }

    public Color pickAspectedColor(Color fallback) {
        return pickAspectedThing(AspectUtils.FIRE_ASPECT, AspectUtils.FROST_ASPECT, AspectUtils.FLUX_ASPECT, fallback);
    }

    public <T> T pickAspectedThing(T fire, T frost, T flux, T fallback) {
        if (fireAspectData != null) {
            return fire;
        }
        if (frostAspectData != null) {
            return frost;
        }
        if (fluxAspectData != null) {
            return flux;
        }
        return fallback;
    }
}
