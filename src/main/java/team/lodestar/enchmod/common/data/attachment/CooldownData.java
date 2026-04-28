package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class CooldownData {
    public static Codec<CooldownData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.optionalFieldOf("barrierCooldown", 0).forGetter(c -> c.barrierCooldown),
            Codec.INT.optionalFieldOf("barrierCooldownDuration", 0).forGetter(c -> c.barrierCooldownDuration),
            Codec.FLOAT.optionalFieldOf("barrierDamageReduction", 0f).forGetter(c -> c.barrierDamageReduction),

            Codec.INT.optionalFieldOf("shellCooldown", 0).forGetter(c -> c.shellCooldown),
            Codec.INT.optionalFieldOf("shellCooldownLength", 0).forGetter(c -> c.shellCooldownLength)
            ).apply(obj, CooldownData::new));

    public static StreamCodec<ByteBuf, CooldownData> STREAM_CODEC = ByteBufCodecs.fromCodec(CooldownData.CODEC);

    public int barrierCooldown;
    public int barrierCooldownDuration;
    public float barrierDamageReduction;

    public int shellCooldown;
    public int shellCooldownLength;

    public CooldownData() {
    }

    public CooldownData(int barrierCooldown, int barrierCooldownDuration, float barrierDamageReduction, int shellCooldown, int shellCooldownLength) {
        this.barrierCooldown = barrierCooldown;
        this.barrierCooldownDuration = barrierCooldownDuration;
        this.barrierDamageReduction = barrierDamageReduction;

        this.shellCooldown = shellCooldown;
        this.shellCooldownLength = shellCooldownLength;
    }
}
