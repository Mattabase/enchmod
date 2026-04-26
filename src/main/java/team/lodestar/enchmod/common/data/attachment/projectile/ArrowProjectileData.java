package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.AbstractArrow;
import team.lodestar.enchmod.common.data.attachment.projectile.data.AcidArrowData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.BombArrowData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.BubbleArrowData;

import team.lodestar.lodestone.modules.core.easing.*;

import java.util.Optional;

public class ArrowProjectileData {
    public static final Codec<ArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            VisualArrowProjectileData.CODEC.optionalFieldOf("visualData", new VisualArrowProjectileData()).forGetter(c -> c.visualData),
            BombArrowData.CODEC.optionalFieldOf("bombData").forGetter(c -> Optional.ofNullable(c.bombData)),
            BubbleArrowData.CODEC.optionalFieldOf("bubbleData").forGetter(c -> Optional.ofNullable(c.bubbleData)),
            AcidArrowData.CODEC.optionalFieldOf("acidData").forGetter(c -> Optional.ofNullable(c.acidData))
    ).apply(obj, ArrowProjectileData::new));

    public static final StreamCodec<ByteBuf, ArrowProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public VisualArrowProjectileData visualData = new VisualArrowProjectileData();

    public BombArrowData bombData;
    public BubbleArrowData bubbleData;
    public AcidArrowData acidData;

    public ArrowProjectileData() {
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public ArrowProjectileData(VisualArrowProjectileData visualData,
                               Optional<BombArrowData> bombData,
                               Optional<BubbleArrowData> bubbleData,
                               Optional<AcidArrowData> acidData) {
        this.visualData = visualData;
        this.bombData = bombData.orElse(null);
        this.bubbleData = bubbleData.orElse(null);
    }

    public ArrowProjectileData copy() {
        return new ArrowProjectileData(
                visualData.copy(),
                Optional.ofNullable(bombData),
                Optional.ofNullable(bubbleData),
                Optional.ofNullable(acidData)
        );
    }


    public void setHeavy() {
        visualData.setHeavy();
    }

    public void setNailing() {
        visualData.setNailing();
    }

    public void setBubble(float bubbleCount, float bubbleDamage, float bubbleLifetime) {
        int count = Mth.floor(bubbleCount);
        int lifetime = Mth.floor(bubbleLifetime * 20);
        bubbleData = new BubbleArrowData(count, bubbleDamage, lifetime);
        visualData.setBubble();
    }

    public void removeBubble() {
        bubbleData = null;
        visualData.removeBubble();
    }

    public void setAcid(float acidLimit, float acidDuration) {
        int limit = Mth.floor(acidLimit);
        int duration = Mth.floor(acidDuration * 20);
        acidData = new AcidArrowData(limit, duration);
        visualData.setAcid();
    }

    public void setBomb(AbstractArrow arrow, float countdown, float damage, float radius) {
        RandomSource random = arrow.level().getRandom();
        int delay = Mth.floor(countdown * Easing.SINE_IN_OUT.asWeighedRandom(random, 18f, 22f));
        bombData = new BombArrowData(delay, damage, radius);
        visualData.setBomb(arrow.level().getGameTime() + delay);
    }

    public void removeBomb() {
        bombData = null;
        visualData.removeBomb();
    }
}