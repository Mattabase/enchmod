package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.core.handlers.*;

import java.util.*;

public class StunEffectData {
    public static final Codec<StunEffectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("wasNoAi").forGetter(c -> c.wasNoAi),
            Codec.INT.fieldOf("duration").forGetter(c -> c.duration)
    ).apply(obj, StunEffectData::new));

    public static final StreamCodec<ByteBuf, StunEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private boolean wasNoAi;
    private int duration;

    public StunEffectData() {

    }
    public StunEffectData(boolean wasNoAi, int duration) {
        this.wasNoAi = wasNoAi;
        this.duration = duration;
    }

    public void tick(LivingEntity entity) {
        if (duration > 0) {
            if (entity instanceof Mob mob && !wasNoAi) {
                mob.setNoAi(false);
                var velocity = entity.getDeltaMovement();
                entity.setDeltaMovement(velocity.multiply(0.1f, velocity.y > 0 ? 0.2f : 1, 0.1f));
                entity.travel(velocity);
                if (entity instanceof Creeper creeper) {
                    creeper.setSwellDir(0);
                }
                mob.setNoAi(true);
            }
            if (entity.isDeadOrDying()) {
                removeStun(entity);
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

    public void applyStun(LivingEntity entity, int duration) {
        boolean wasStunned = isStunned();
        this.duration = duration;
        if (entity instanceof Mob mob) {
            if (mob.isBaby()) {
                this.duration *= 3;
            }
            if (!wasStunned) {
                wasNoAi = mob.isNoAi();
                mob.setNoAi(true);
            }
            if (!entity.level().isClientSide) {
                sync(entity);
            }
            return;
        }
        removeStun(entity);
    }

    public void removeStun(LivingEntity entity) {
        entity.hasImpulse = true;
        if (entity instanceof ServerPlayer serverplayer) {
            serverplayer.connection.send(new ClientboundSetEntityMotionPacket(serverplayer));
        }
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
