package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class SuplexData {
    public static final Codec<SuplexData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("strength").forGetter(c -> c.strength),
            Codec.INT.fieldOf("duration").forGetter(c -> c.duration),
            Vec3.CODEC.fieldOf("direction").forGetter(c -> c.direction),
            UUIDUtil.CODEC.fieldOf("attacker").forGetter(c -> c.attacker)
    ).apply(obj, SuplexData::new));

    public static final StreamCodec<ByteBuf, SuplexData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float strength = 0;
    private int duration = 0;
    private Vec3 direction = Vec3.ZERO;
    private UUID attacker;

    public SuplexData() {
    }

    public SuplexData(float strength, int duration, Vec3 direction, UUID attacker) {
        this.strength = strength;
        this.duration = duration;
        this.direction = direction;
        this.attacker = attacker;
    }

    public UUID getAttacker() {
        return attacker;
    }

    public boolean decrementDuration() {
        if (duration > 0) {
            duration--;
        }
        return duration <= 0;
    }

    public void interpolateDirection(Vec3 newDirection) {
        float factor = 1.0f;
        this.direction = this.direction.scale(1.0 - factor).add(newDirection.scale(factor)).normalize();
    }

    public Vec3 getVelocity() {
        return direction.normalize().scale(strength);
    }
}
