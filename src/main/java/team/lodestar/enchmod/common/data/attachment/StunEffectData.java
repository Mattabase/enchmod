package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

import java.util.*;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class StunEffectData {
    public static final Codec<StunEffectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("duration").forGetter(c -> c.duration),
            Codec.BOOL.fieldOf("wasNoAi").forGetter(c -> c.wasNoAi),
            Vec3.CODEC.optionalFieldOf("storedVelocity").forGetter(c -> c.storedVelocity),
            SoundEvent.CODEC.optionalFieldOf("launchSound").forGetter(c -> c.launchSound)
    ).apply(obj, StunEffectData::new));

    public static final StreamCodec<ByteBuf, StunEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int duration;

    private boolean wasNoAi;

    private Optional<Vec3> storedVelocity = Optional.empty();
    private Optional<Holder<SoundEvent>> launchSound = Optional.empty();

    public StunEffectData() {

    }

    private StunEffectData(int duration, boolean wasNoAi, Optional<Vec3> storedVelocity, Optional<Holder<SoundEvent>> launchSound) {
        this.wasNoAi = wasNoAi;
        this.storedVelocity = storedVelocity;
        this.duration = duration;
        this.launchSound = launchSound;
    }

    public int getRemainingDuration() {
        return duration;
    }

    public boolean isStunned() {
        return getRemainingDuration() > 0;
    }

    public void storeVelocity(LivingEntity target, Vec3 storedVelocity) {
        if (StunnedEffect.isSmallCreature(target)) {
            storedVelocity = storedVelocity.scale(2.5f);
        }
        this.storedVelocity = Optional.of(storedVelocity);
    }

    public void addLaunchSound(Holder<SoundEvent> launchSound) {
        this.launchSound = Optional.of(launchSound);
    }

    public void applyStun(LivingEntity target, int duration) {
        boolean wasStunned = isStunned();
        this.duration = duration;

        if (StunnedEffect.isSmallCreature(target)) {
            this.duration *= 3;
        }
        if (target instanceof Mob mob) {
            if (!wasStunned) {
                wasNoAi = mob.isNoAi();
                mob.setNoAi(true);
            }
        }
    }

    public boolean tickStun(LivingEntity entity) {
        if (entity.isDeadOrDying() || duration-- == 0) {
            restoreMovement(entity);
            return true;
        }
        if (entity instanceof Mob mob && !wasNoAi) {
            mob.setNoAi(false);
            var velocity = entity.getDeltaMovement();
            entity.setDeltaMovement(velocity = velocity.multiply(0.4f, velocity.y > 0 ? 0.2f : 1, 0.4f));
            entity.travel(velocity);
            if (entity instanceof Creeper creeper) {
                creeper.setSwellDir(0);
            }
            mob.setNoAi(true);
        }
        return false;
    }

    public void restoreMovement(LivingEntity entity) {
        entity.hasImpulse = true;
        if (storedVelocity.isPresent()) {
            var velocity = storedVelocity.get();
            if (velocity.length() > 0) {
                entity.setDeltaMovement(velocity);
                if (launchSound.isPresent()) {
                    float pitch = Easing.SINE_IN_OUT.asWeighedRandom(entity.level().random, 0.9f, 1.1f);
                    SoundHelper.playSound(entity, launchSound.get().value(), 1, pitch);
                }
            }
        }
        if (entity instanceof Mob mob) {
            mob.setNoAi(wasNoAi);
        }
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }
}