package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import team.lodestar.enchmod.common.network.payloads.projectile.SyncAspectData;
import team.lodestar.enchmod.common.network.payloads.projectile.SyncProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class AspectProjectileData extends AbstractProjectileData{

    public static final Color FIRE_ASPECT = new Color(255, 163, 44);
    public static final Color FROST_ASPECT = new Color(98, 180, 255);
    public static final Color FLUX_ASPECT = new Color(135, 255, 167);

    public static final Codec<AspectProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            Codec.BOOL.fieldOf("hasFireAspect").forGetter(c -> c.hasFireAspect),
            Codec.BOOL.fieldOf("hasFrostAspect").forGetter(c -> c.hasFrostAspect),
            Codec.BOOL.fieldOf("hasFluxAspect").forGetter(c -> c.hasFluxAspect)
    ).apply(obj, AspectProjectileData::new));

    public static final StreamCodec<ByteBuf, AspectProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    protected boolean hasFireAspect, hasFrostAspect, hasFluxAspect;

    public ProjectileDataType igniteDuration = addDataType("igniteDuration", 0.0f);

//    public ProjectileDataType frostSlowDuration = addDataType("frostSlowDuration", 0.0f);
//    public ProjectileDataType frostStatueDuration = addDataType("frostStatueDuration", 0.0f);
//    public ProjectileDataType frostStatueDamage = addDataType("frostStatueDamage", 0.0f);

//    public ProjectileDataType fluxEffectDuration = addDataType("fluxEffectDuration", 0.0f);
//    public ProjectileDataType fluxEffectRadius = addDataType("fluxEffectRadius", 0.0f);
//    public ProjectileDataType fluxEffectDamage = addDataType("fluxEffectDamage", 0.0f);

    public AspectProjectileData() {

    }

    public AspectProjectileData(List<ProjectileDataType> dataTypes, boolean hasFireAspect, boolean hasFrostAspect, boolean hasFluxAspect) {
        super(dataTypes);
        this.hasFireAspect = hasFireAspect;
        this.hasFrostAspect = hasFrostAspect;
        this.hasFluxAspect = hasFluxAspect;
    }

    public static Optional<Color> getAspectColor(Entity entity) {
        return Optional.ofNullable(getAspectColor(entity, null));
    }
    public static Color getAspectColor(Entity entity, @Nullable Color fallback) {
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        boolean hasAspect = aspectData.hasAnyAspect();
        if (hasAspect) {
            return aspectData.getAspectColor();
        }
        return fallback;
    }

    public static void copyOver(Entity from, Entity to, float factor) {
        Supplier<AttachmentType<AspectProjectileData>> type = ModAttachmentTypes.ASPECT_PROJECTILE_DATA;
        if (from.hasData(type)) {
            AspectProjectileData data = from.getData(type);
            to.setData(type, data.copy(factor));
        }
    }

    public AspectProjectileData copy(float factor) {
        return new AspectProjectileData(
                dataTypes.stream().map(ProjectileDataType::new).peek(c -> c.multiplyValue(factor)).toList(),
                hasFireAspect, hasFrostAspect, hasFluxAspect);
    }

    public void addFireAspect(float duration) {
        this.hasFireAspect = true;
        igniteDuration.setValue(duration);
        markDirty();
    }

    public void addFrostAspect() {
        this.hasFrostAspect = true;
        markDirty();
    }

    public void addFluxAspect() {
        this.hasFluxAspect = true;
        markDirty();
    }

    public boolean hasAnyAspect() {
        return hasFireAspect() || hasFrostAspect() || hasFluxAspect();
    }

    //TODO: Implement proper color blending between aspects & rainbow color with all 3
    public Color getAspectColor() {
        if (hasFireAspect()) {
            return FIRE_ASPECT;
        }
        if (hasFrostAspect()) {
            return FROST_ASPECT;
        }
        if (hasFluxAspect()) {
            return FLUX_ASPECT;
        }
        throw new UnsupportedOperationException("Aspect Color requested when no aspect is present");
    }

    public boolean hasFireAspect() {
        return hasFireAspect;
    }

    public boolean hasFrostAspect() {
        return hasFrostAspect;
    }

    public boolean hasFluxAspect() {
        return hasFluxAspect;
    }



    public static void sync(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (!entity.hasData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA)) return;

        var data = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        if (data.dataTypes.stream().noneMatch(ProjectileDataType::isDirty) && !data.isDirty) return;

        acceptor.accept(new SyncAspectData(entity.getId(), data));
        data.isDirty = false;
    }
}
