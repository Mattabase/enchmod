package team.lodestar.enchmod.common.entity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.registry.ModEntityTypes;

import javax.annotation.Nullable;
import java.util.Deque;
import java.util.Optional;
import java.util.UUID;

public class RippedSoul extends Entity {

    private static final EntityDataAccessor<Optional<UUID>> DATA_TARGETUUID_ID = SynchedEntityData.defineId(
            RippedSoul.class, EntityDataSerializers.OPTIONAL_UUID
    );
    private static final EntityDataAccessor<Float> DATA_SOULHEALTH_ID = SynchedEntityData.defineId(
            RippedSoul.class, EntityDataSerializers.FLOAT
    );
    private static final EntityDataAccessor<Integer> DATA_SOULHUNGER_ID = SynchedEntityData.defineId(
            RippedSoul.class, EntityDataSerializers.INT
    );

    private Entity cachedTarget = null;

    public final Deque<Vec3> trailPoints = new java.util.ArrayDeque<>();

    public RippedSoul(EntityType<? extends RippedSoul> entityType, Level level) {
        super(entityType, level);
    }

    public RippedSoul(Level level, Vec3 pos, UUID target, float soulHealth, int soulHunger) {
        this(ModEntityTypes.RIPPED_SOUL.get(), level);
        this.setPos(pos);
        this.setTargetUUID(target);
        this.setSoulHealth(soulHealth);
        this.setSoulHunger(soulHunger);
    }

    public void setTargetUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_TARGETUUID_ID, Optional.ofNullable(uuid));
        this.cachedTarget = null;
    }

    @Nullable
    public UUID getTargetUUID() {
        return this.entityData.get(DATA_TARGETUUID_ID).orElse(null);
    }

    public Entity getTarget() {
        if (cachedTarget != null && !cachedTarget.isRemoved()) {
            return cachedTarget;
        } else {
            UUID targetUUID = this.getTargetUUID();
            if (targetUUID != null) {
                Level level = this.level();
                if (level instanceof ServerLevel serverLevel) {
                    cachedTarget = serverLevel.getEntity(targetUUID);
                    return cachedTarget;
                }
                if (level instanceof ClientLevel clientLevel) {
                    cachedTarget = clientLevel.getEntities().get(targetUUID);
                    return cachedTarget;
                }
            }
            return null;
        }
    }

    public void setSoulHealth(float soulHealth) {
        this.entityData.set(DATA_SOULHEALTH_ID, soulHealth);
    }

    public float getSoulHealth() {
        return this.entityData.get(DATA_SOULHEALTH_ID);
    }

    public void setSoulHunger(int soulHunger) {
        this.entityData.set(DATA_SOULHUNGER_ID, soulHunger);
    }

    public int getSoulHunger() {
        return this.entityData.get(DATA_SOULHUNGER_ID);
    }

    @Override
    public void tick() {
        trailPoints.addFirst(this.position());
        super.tick();
        while (trailPoints.size() > 7) {
            trailPoints.removeLast();
        }

        Entity target = getTarget();
        if (target == null || target.isRemoved()) {
            this.discard();
            return;
        }

        Vec3 targetPos = target.position().add(new Vec3(0, target.getBbHeight() * 0.5, 0));
        Vec3 targetVec = targetPos.subtract(this.getEyePosition());
        Vec3 velocity = this.getDeltaMovement();
        velocity = velocity.add(targetVec.normalize().scale(0.1));
        velocity = velocity.scale(0.96);
        this.setDeltaMovement(velocity);
        this.setPos(this.position().add(this.getDeltaMovement()));

        if (!level().isClientSide) {
            if (target.getBoundingBox().inflate(0.1).contains(this.position())) {
                if (target instanceof LivingEntity living) {
                    living.heal(getSoulHealth());
                    if (living instanceof Player player) {
                        player.getFoodData().add(getSoulHunger(), 0.05f);
                    }
                }
                level().playSound(
                        null, target, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F, 0.9F + level().random.nextFloat() * 0.1F
                );
                this.discard();
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Target")) {
            this.setTargetUUID(compound.getUUID("Target"));
        }
        if (compound.contains("SoulHealth")) {
            this.setSoulHealth(compound.getFloat("SoulHealth"));
        }
        if (compound.contains("SoulHunger")) {
            this.setSoulHunger(compound.getInt("SoulHunger"));
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        if (this.getTargetUUID() != null) {
            compound.putUUID("Target", this.getTargetUUID());
        }
        compound.putFloat("SoulHealth", this.getSoulHealth());
        compound.putInt("SoulHunger", this.getSoulHunger());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        builder.define(DATA_TARGETUUID_ID, Optional.empty());
        builder.define(DATA_SOULHEALTH_ID, 0f);
        builder.define(DATA_SOULHUNGER_ID, 0);
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(4.0);
    }
}