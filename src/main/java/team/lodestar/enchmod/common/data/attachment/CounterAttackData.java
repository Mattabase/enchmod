package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class CounterAttackData {
    public static final Codec<CounterAttackData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("damageBonus").forGetter(c -> c.damageBonus)
    ).apply(obj, CounterAttackData::new));

    public static final StreamCodec<ByteBuf, CounterAttackData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float damageBonus;

    public CounterAttackData() {
    }

    public CounterAttackData(float damageBonus) {
        this.damageBonus = damageBonus;
    }

    public void setDamageBonus(float damageBonus) {
        this.damageBonus = damageBonus;
    }

    public float getDamageBonus() {
        return damageBonus;
    }
}
