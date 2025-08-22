package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModEntityTypes;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class RippedSoul extends Entity {

    private static final EntityDataAccessor<Optional<UUID>> DATA_TARGETUUID_ID = SynchedEntityData.defineId(
            RippedSoul.class, EntityDataSerializers.OPTIONAL_UUID
    );

    public RippedSoul(EntityType<? extends RippedSoul> entityType, Level level) {
        super(entityType, level);
    }

    public RippedSoul(Level level, Vec3 pos, LivingEntity target) {
        this(ModEntityTypes.RIPPED_SOUL.get(), level);
        this.setPos(pos);
        this.setTargetUUID(target.getUUID());
    }

    public void setTargetUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_TARGETUUID_ID, Optional.ofNullable(uuid));
    }

    @Nullable
    public UUID getTargetUUID() {
        return this.entityData.get(DATA_TARGETUUID_ID).orElse(null);
    }

    @Override
    public void tick() {
        super.tick();

        EnchMod.LOGGER.info("Side: {}, Target: {}, Pos: {}", this.level().isClientSide ? "Client" : "Server", this.getTargetUUID(), this.position());

        this.setPos(this.position().add(this.getDeltaMovement()));

        if (this.level().isClientSide) {
            return;
        }

        ServerLevel level = (ServerLevel) this.level();

        Entity target = null;
        UUID targetUUID = this.getTargetUUID();
        if (targetUUID != null) {
            target = level.getEntity(targetUUID);
        }
        if (target == null || target.isRemoved()) {
            this.discard();
            return;
        }

        Vec3 targetVec = target.position().subtract(this.position()).normalize().scale(0.05);
        Vec3 velocity = this.getDeltaMovement();
        velocity = velocity.add(targetVec);
        velocity = velocity.scale(0.98);
        this.setDeltaMovement(velocity);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Target")) {
            this.setTargetUUID(compound.getUUID("Target"));
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        if (this.getTargetUUID() != null) {
            compound.putUUID("Target", this.getTargetUUID());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        builder.define(DATA_TARGETUUID_ID, Optional.empty());
    }
}