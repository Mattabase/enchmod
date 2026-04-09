package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.common.network.payloads.ConsumeDeliciousSoulPayload;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public class DeliciousSoul extends Entity {

    private static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(
            DeliciousSoul.class, EntityDataSerializers.INT
    );

    private UUID targetUUID;
    private LivingEntity cachedTarget;

    private float recoveredHealth = 1;
    private int recoveredHunger = 1;

    public final Deque<Vec3> trailPoints = new ArrayDeque<>();
    public boolean consuming = false;
    public int consumeTimer;
    private Vec3 preConsumePos;

    public DeliciousSoul(EntityType<? extends DeliciousSoul> entityType, Level level) {
        super(entityType, level);
    }

    public DeliciousSoul(Level level, Vec3 pos, UUID targetUUID, float recoveredHealth, int recoveredHunger) {
        this(ModEntityTypes.DELICIOUS_SOUL.get(), level);
        this.setPos(pos);
        this.targetUUID = targetUUID;
        this.recoveredHealth = recoveredHealth;
        this.recoveredHunger = recoveredHunger;

        LivingEntity target = getTarget();
        if (target != null) {
            setTargetId(target.getId());
        }
    }

    public int getTargetId() {
        return getEntityData().get(DATA_TARGET_ID);
    }

    public void setTargetId(int id) {
        getEntityData().set(DATA_TARGET_ID, id);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TARGET_ID, -1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("targetId"))
            setTargetId(compound.getInt("targetId"));
        if (compound.contains("target"))
            targetUUID = compound.getUUID("target");
        if (compound.contains("recoveredHealth"))
            recoveredHealth = compound.getFloat("recoveredHealth");
        if (compound.contains("recoveredHunger"))
            recoveredHunger = compound.getInt("recoveredHunger");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        compound.putInt("targetId", getTargetId());
        if (targetUUID != null) {
            compound.putUUID("target", targetUUID);
        }
        compound.putFloat("recoveredHealth", recoveredHealth);
        compound.putFloat("recoveredHunger", recoveredHunger);
    }

    public LivingEntity getTarget() {
        if (cachedTarget != null && !cachedTarget.isRemoved() && cachedTarget.level() == level()) {
            return cachedTarget;
        }
        if (targetUUID == null) {
            return level().getNearestPlayer(this, 32F);
        }
        if (level() instanceof ServerLevel level) {
            if (level.getEntity(targetUUID) instanceof LivingEntity living) {
                setTargetId(living.getId());
                return cachedTarget = living;
            }
        } else {
            int id = getTargetId();
            if (id != -1) {
                if (level().getEntity(id) instanceof LivingEntity living) {
                    return cachedTarget = living;
                }
            }
        }
        setTargetId(-1);
        cachedTarget = null;
        return null;
    }

    @Override
    public void tick() {
        trailPoints.addFirst(this.position());
        super.tick();
        while (trailPoints.size() > 7) {
            trailPoints.removeLast();
        }

        Entity target = getTarget();
        if (target == null || target.isRemoved() || target.level() != level()) {
            if (!level().isClientSide)
                this.discard();
            return;
        }

        Vec3 targetPos = target.position().add(new Vec3(0, target.getBbHeight() * 0.5, 0));
        if (!consuming) {
            Vec3 direction = targetPos.subtract(getEyePosition());
            Vec3 velocity = getDeltaMovement();
            velocity = velocity.add(direction.normalize().scale(0.1));
            velocity = velocity.scale(0.96);
            setDeltaMovement(velocity);
            setPos(position().add(getDeltaMovement()));
        }
        else {
            setPos(targetPos.lerp(preConsumePos, Math.max(consumeTimer / 5f, 0f)));
        }

        if (target instanceof LivingEntity living) {
            if (consuming) {
                consumeTimer -= 1;
                if ((level() instanceof ServerLevel) && (consumeTimer <= -5)) {
                    living.heal(recoveredHealth);
                    if (living instanceof Player player) {
                        player.getFoodData().add(recoveredHunger, 0.05f);
                    }
                    SoundHelper.playSound(living, ModSoundEvents.SOUL_EATER_ABSORB.get(), 1.0f, RandomHelper.randomBetween(random, 1.1f, 1.3f));
                    this.discard();
                }
            }
            else if (target.getBoundingBox().inflate(0.4).contains(position())) {
                if (level() instanceof ServerLevel) {
                    consume();
                }
            }
        }
    }

    public void consume() {
        consuming = true;
        consumeTimer = 5;
        preConsumePos = this.position();
        if (level() instanceof ServerLevel) {
            var payload = new ConsumeDeliciousSoulPayload(this);
            PacketDistributor.sendToPlayersTrackingEntity(this, payload);
        }
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(4.0);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }
}