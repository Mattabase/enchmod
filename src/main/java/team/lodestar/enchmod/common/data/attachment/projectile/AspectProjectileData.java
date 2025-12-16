package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FluxAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;
import team.lodestar.enchmod.core.handlers.aspect.AspectUtils;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.awt.*;
import java.util.Optional;
import java.util.function.Supplier;

public class AspectProjectileData {

    public static final Codec<AspectProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            FireAspectData.CODEC.optionalFieldOf("fireAspectData").forGetter(c -> Optional.ofNullable(c.fireAspectData)),
            FrostAspectData.CODEC.optionalFieldOf("frostAspectData").forGetter(c -> Optional.ofNullable(c.frostAspectData)),
            FluxAspectData.CODEC.optionalFieldOf("fluxAspectData").forGetter(c -> Optional.ofNullable(c.fluxAspectData))
    ).apply(obj, AspectProjectileData::new));

    public static final StreamCodec<ByteBuf, AspectProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public FireAspectData fireAspectData;
    public FrostAspectData frostAspectData;
    public FluxAspectData fluxAspectData;

    public AspectProjectileData() {

    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public AspectProjectileData(Optional<FireAspectData> fireAspectData,
                                Optional<FrostAspectData> frostAspectData,
                                Optional<FluxAspectData> fluxAspectData) {
        this.fireAspectData = fireAspectData.orElse(null);
        this.frostAspectData = frostAspectData.orElse(null);
        this.fluxAspectData = fluxAspectData.orElse(null);
    }

    public static void copyOver(Entity from, Entity to, float factor) {
        Supplier<AttachmentType<AspectProjectileData>> type = ModAttachmentTypes.ASPECT_PROJECTILE_DATA;
        if (from.hasData(type)) {
            AspectProjectileData data = from.getData(type);
            to.setData(type, data.copy(factor));
        }
    }

    public AspectProjectileData copy(float factor) {
        AspectProjectileData newData = new AspectProjectileData();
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

    public void addFireAspect(FireAspectData data) {
        this.fireAspectData = data;
    }

    public void addFrostAspect(FrostAspectData data) {
        this.frostAspectData = data;
    }

    public void addFluxAspect(FluxAspectData data) {
        this.fluxAspectData = data;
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
