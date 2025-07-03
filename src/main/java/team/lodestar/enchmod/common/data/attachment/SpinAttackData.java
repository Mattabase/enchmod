package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.network.payloads.SyncStunEffectDataPayload;

public class SpinAttackData {
    public static final Codec<SpinAttackData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("charges").forGetter(c -> c.charges)
    ).apply(obj, SpinAttackData::new));

    public static final StreamCodec<ByteBuf, SpinAttackData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int charges;

    public SpinAttackData() {
    }

    public SpinAttackData(int charges) {
        this.charges = charges;
    }

    public boolean incrementCharges() {
        this.charges++;
        if (this.charges >= 3) {
            this.charges = 0;
            return true;
        }
        return false;
    }
}
