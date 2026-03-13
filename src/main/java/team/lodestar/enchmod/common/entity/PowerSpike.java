package team.lodestar.enchmod.common.entity;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.UUID;

public class PowerSpike extends Entity {

    private static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(
            PowerSpike.class, EntityDataSerializers.INT
    );

    private UUID targetUUID;
    private LivingEntity cachedTarget;

    public float rotation = 0f;

    public PowerSpike(EntityType<? extends PowerSpike> entityType, Level level) {
        super(entityType, level);
    }

    public PowerSpike(Level level, Vec3 pos, UUID targetUUID) {
        this(ModEntityTypes.POWER_SPIKE.get(), level);
        this.setPos(pos);
        this.targetUUID = targetUUID;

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
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        compound.putInt("targetId", getTargetId());
        if (targetUUID != null) {
            compound.putUUID("target", targetUUID);
        }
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
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isEyeInFluid(FluidTags.WATER)) {
            this.setUnderwaterMovement();
        } else {
            this.applyGravity();
        }

        if (level().isClientSide()) {
            updateRotation();
        }

        float bouncePotential = -(float)this.getDeltaMovement().y();
        boolean wasOnGround = onGround();
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!wasOnGround && onGround()) {
            SoundEvent bounceSound;
            if (bouncePotential > 0.1f) {
                Vec3 delta = this.getDeltaMovement();
                this.setDeltaMovement(new Vec3(delta.x() * 0.6, bouncePotential * 0.6f, delta.z() * 0.6));
                if (bouncePotential > 0.4f) {
                    bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_HEAVY.get();
                }
                else if (bouncePotential > 0.2f) {
                    bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_MEDIUM.get();
                }
                else {
                    bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_LIGHT.get();
                }
            }
            else {
                this.setDeltaMovement(new Vec3(0, 0, 0));
                bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_EXTRA_LIGHT.get();
            }
            float pitch = 0.5f * ((float)Math.pow(2f, (RandomHelper.randomBetween(random, -1, 1) * 2f + 12f) / 12f));
            EnchMod.LOGGER.info(Float.toString(pitch));
            SoundHelper.playSound(this, bounceSound, 0.75f, pitch);
        }

        Entity target = getTarget();
        if (target == null || target.isRemoved() || target.level() != level()) {
            if (!level().isClientSide)
                this.discard();
            return;
        }

        if (level() instanceof ServerLevel) {
            if (target instanceof LivingEntity living) {
                if (target.getBoundingBox().inflate(0.1).contains(position())) {
                    int amplifier = 0;
                    MobEffectInstance lastEffect = living.getEffect(ModMobEffectTypes.BLOODLUST);
                    if (lastEffect != null) {
                        amplifier += lastEffect.amplifier + 1;
                    }
                    amplifier = Math.min(amplifier, 4);
                    living.addEffect(new MobEffectInstance(
                            ModMobEffectTypes.BLOODLUST, Mth.floor(4 * 20), amplifier
                    ));
                    SoundHelper.playSound(this, ModSoundEvents.POWER_SPIKE_BOUNCE_HEAVY.get(), 1.0f, RandomHelper.randomBetween(random, 0.7f, 0.9f));
                    this.discard();
                }
            }
        }
    }

    private void updateRotation() {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        float yaw = -(float)Math.toRadians(cam.getYRot());
        Vec3 right = new Vec3(Math.cos(yaw), 0, -Math.sin(yaw));
        float spin = (float) this.getDeltaMovement().dot(right) * 2f;

        rotation -= spin;
        if (rotation >= 1f) {
            rotation -= 1f;
        }
        else if (rotation < 0) {
            rotation += 1f;
        }
    }

    private void setUnderwaterMovement() {
        Vec3 velocity = this.getDeltaMovement();
        this.setDeltaMovement(velocity.x * (double)0.99F, Math.min(velocity.y + (double)5.0E-4F, (double)0.06F), velocity.z * (double)0.99F);
    }

    private void setGroundMovement() {
        Vec3 velocity = this.getDeltaMovement();
        this.setDeltaMovement(velocity.x * (double)0.85F, velocity.y, velocity.z * (double)0.85F);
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