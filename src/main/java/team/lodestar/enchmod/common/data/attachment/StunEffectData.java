package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.core.handlers.*;

import java.util.*;

public class StunEffectData {
    public static final Codec<StunEffectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("wasNoAi").forGetter(c -> c.wasNoAi),
            Vec3.CODEC.fieldOf("velocity").forGetter(c -> c.velocity),
            Codec.INT.fieldOf("duration").forGetter(c -> c.duration)
    ).apply(obj, StunEffectData::new));

    public static final StreamCodec<ByteBuf, StunEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private boolean wasNoAi;
    private Vec3 velocity = Vec3.ZERO;
    private int duration;

    public StunEffectData() {

    }
    public StunEffectData(boolean wasNoAi, Vec3 velocity, int duration) {
        this.wasNoAi = wasNoAi;
        this.duration = duration;
        this.velocity = velocity;
    }

    public void tick(LivingEntity entity) {
        if (duration > 0) {
            if (entity.isDeadOrDying()) {
                Vec3 velocity = entity.getDeltaMovement();
                removeStun(entity);
                entity.setDeltaMovement(velocity);
                return;
            }
            duration--;
            if (duration == 0) {
                removeStun(entity);
            }
        }
    }

    public boolean isStunned() {
        return duration > 0;
    }

    public void applyStun(LivingEntity entity, Vec3 velocity, int duration) {
        this.velocity = velocity;
        this.duration = duration;
        if (entity instanceof Mob mob) {
            wasNoAi = mob.isNoAi();
            mob.setDeltaMovement(Vec3.ZERO);
            mob.setNoAi(true);
            if (!entity.level().isClientSide) {
                sync(entity);
            }
            return;
        }
        removeStun(entity);
    }

    public void removeStun(LivingEntity entity) {
        entity.push(velocity);
        if (entity instanceof ServerPlayer serverplayer) {
            serverplayer.connection.send(new ClientboundSetEntityMotionPacket(serverplayer));
        }
        velocity = Vec3.ZERO;
        if (entity instanceof Mob mob) {
            mob.setNoAi(wasNoAi);
        }
        if (!entity.level().isClientSide) {
            sync(entity);
        }
    }

    public void sync(LivingEntity entity) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, new SyncStunEffectDataPayload(entity.getId(), this));
    }
}
