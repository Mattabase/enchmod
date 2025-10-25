package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import team.lodestar.enchmod.EnchMod;

public class SomersaultData {
    public static final Codec<SomersaultData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("spinSpeed").forGetter(c -> c.spinSpeed),
            Codec.BOOL.fieldOf("whirlwind").forGetter(c -> c.whirlwind),
            Codec.INT.fieldOf("groundTime").forGetter(c -> c.groundTime),
            Codec.INT.fieldOf("whirlwindTime").forGetter(c -> c.whirlwindTime)
    ).apply(obj, SomersaultData::new));

    public static final StreamCodec<ByteBuf, SomersaultData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float spinSpeed;
    private boolean whirlwind;
    private int groundTime;
    private int whirlwindTime;

    public float spinAngle;
    public float oldSpinAngle;

    public SomersaultData() {
    }

    public SomersaultData(float spinSpeed, boolean whirlwind) {
        this(spinSpeed, whirlwind, 0, 0);
    }

    public SomersaultData(float spinSpeed, boolean whirlwind, int groundTime, int whirlwindTime) {
        this.spinSpeed = spinSpeed;
        this.whirlwind = whirlwind;
        this.groundTime = groundTime;
        this.whirlwindTime = whirlwindTime;

        this.spinAngle = 0;
        this.oldSpinAngle = 0;
    }

    public void updateAngle(boolean grounded) {
        oldSpinAngle = spinAngle;
        if (!grounded && (groundTime == 0)) {
            spinAngle += Mth.PI * spinSpeed;
            if (spinAngle >= Mth.PI * 2f) {
                spinAngle -= Mth.PI * 2f;
                oldSpinAngle -= Mth.PI * 2f;
            }
        }
        else {
            if (spinAngle <= Mth.PI) {
                spinAngle = Mth.lerp(0.5f, spinAngle, 0);
            }
            else {
                spinAngle = Mth.lerp(0.5f, spinAngle, Mth.PI * 2f);
            }
        }

    }

    public Vec2 getSpinAngles(float partialTicks) {
        float angle = Mth.lerp(partialTicks, oldSpinAngle, spinAngle);
        return new Vec2(whirlwind ? 0 : angle, whirlwind ? -angle * 4f : 0);
    }

    public boolean incrementGroundTime() {
        groundTime++;
        return groundTime >= 10;
    }

    public boolean isGrounded() {
        return groundTime > 0;
    }

    public boolean whirlwindActive() {
        return whirlwind;
    }

    public boolean incrementWhirlwindTime() {
        boolean activate = whirlwindTime <= 0;
        if (activate) {
            whirlwindTime = 5;
        }
        whirlwindTime--;
        return activate;
    }
}
