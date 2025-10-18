package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.client.particle.effects.SoftAndWetBubbleParticles;
import team.lodestar.enchmod.common.data.attachment.AspectProjectileData;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.easing.Easing;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class SoftAndWetBubble extends Entity implements InfinityHandler.IInfinityState {

    private static final EntityDataAccessor<Integer> DATA_SPAWN_DELAY = SynchedEntityData.defineId(
            SoftAndWetBubble.class, EntityDataSerializers.INT
    );
    private static final EntityDataAccessor<Boolean> DATA_IS_INFINITY = SynchedEntityData.defineId(
            SoftAndWetBubble.class, EntityDataSerializers.BOOLEAN
    );
    private static final EntityDataAccessor<Boolean> DATA_IS_EXPLOSIVE = SynchedEntityData.defineId(
            SoftAndWetBubble.class, EntityDataSerializers.BOOLEAN
    );
    private static final EntityDataAccessor<Boolean> DATA_IS_ACIDIC = SynchedEntityData.defineId(
            SoftAndWetBubble.class, EntityDataSerializers.BOOLEAN
    );

    public static final Color BUBBLE_COLOR = new Color(33, 181, 255);
    public static final Color EXPLOSION_COLOR = new Color(255, 119, 137);

    private UUID ownerUUID;
    private Entity cachedOwner;

    private float speed;
    private float damage;
    private int lifetime;
    private int age;

    private LivingEntity cachedTarget;

    public SoftAndWetBubble(EntityType<? extends SoftAndWetBubble> entityType, Level level) {
        super(entityType, level);
    }

    public SoftAndWetBubble(Level level, Vec3 pos, Vec3 velocity, @Nullable Entity owner, float speed, float damage, int lifetime, int spawnDelay, boolean isInfinity, boolean isExplosive) {
        this(ModEntityTypes.SOFT_AND_WET_BUBBLE.get(), level);
        this.setPos(pos);
        this.setDeltaMovement(velocity);
        this.ownerUUID = owner != null ? owner.getUUID() : null;
        this.speed = speed;
        this.damage = damage;
        this.lifetime = lifetime;

        setSpawnDelay(spawnDelay);
        setInfinity(isInfinity);
        setExplosive(isExplosive);
    }

    @Override
    public boolean isInfinitySourced() {
        return isInfinity();
    }

    public int getSpawnDelay() {
        return getEntityData().get(DATA_SPAWN_DELAY);
    }

    public void setSpawnDelay(int delay) {
        getEntityData().set(DATA_SPAWN_DELAY, delay);
    }

    public boolean isInfinity() {
        return getEntityData().get(DATA_IS_INFINITY);
    }

    public void setInfinity(boolean infinity) {
        getEntityData().set(DATA_IS_INFINITY, infinity);
    }

    public boolean isExplosive() {
        return getEntityData().get(DATA_IS_EXPLOSIVE);
    }

    public void setExplosive(boolean explosive) {
        getEntityData().set(DATA_IS_EXPLOSIVE, explosive);
    }

    public boolean isAcidic() {
        return getEntityData().get(DATA_IS_ACIDIC);
    }

    public void setAcidic(boolean acidic) {
        getEntityData().set(DATA_IS_ACIDIC, acidic);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SPAWN_DELAY, 0);
        builder.define(DATA_IS_INFINITY, false);
        builder.define(DATA_IS_EXPLOSIVE, false);
        builder.define(DATA_IS_ACIDIC, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        setSpawnDelay(compound.getInt("spawnDelay"));
        setInfinity(compound.getBoolean("isInfinity"));
        setExplosive(compound.getBoolean("isExplosive"));
        setAcidic(compound.getBoolean("isAcidic"));

        ownerUUID = compound.getUUID("owner");
        speed = compound.getFloat("speed");
        damage = compound.getFloat("duration");
        lifetime = compound.getInt("lifetime");
        age = compound.getInt("age");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        compound.putInt("spawnDelay", getSpawnDelay());
        compound.putBoolean("isInfinity", isInfinity());
        compound.putBoolean("isExplosive", isExplosive());
        compound.putBoolean("isAcidic", isAcidic());
        if (ownerUUID != null) {
            compound.putUUID("owner", ownerUUID);
        }
        compound.putFloat("speed", speed);
        compound.putFloat("duration", damage);
        compound.putInt("lifetime", lifetime);
        compound.putInt("age", age);
    }

    @Override
    public void tick() {
        int delay = getSpawnDelay();
        if (delay > 0) {
            if (!level().isClientSide) {
                setSpawnDelay(delay - 1);
            }
            return;
        }
        super.tick();
        age++;
        if (level() instanceof ServerLevel level) {
            if (age > lifetime) {
                pop(level);
                return;
            }
        }
        else {
            SoftAndWetBubbleParticles.spawnBubbleTrail(this);
        }

        //The same as bubble preservation
        var movement = getDeltaMovement();
        double x = movement.x * 0.92f;
        double y = (movement.y - 0.0004f) * 0.86f;
        double z = movement.z * 0.92f;
        setDeltaMovement(new Vec3(x, y, z));
        setPos(position().add(getDeltaMovement()));
        if (level() instanceof ServerLevel level) {
            LivingEntity target = getTarget(level);
            if (target != null) {
                var bubblePos = position().add(0, getBbHeight() / 2f, 0);
                var targetPos = target.position().add(0, target.getBbHeight() / 2f, 0);
                var direction = targetPos.subtract(bubblePos).normalize();
                var velocity = getDeltaMovement();
                double rate = Mth.clamp(velocity.length(), 0.25f, 3f) * speed;
                setDeltaMovement(velocity.add(direction.scale(rate * 0.04f)));

                if (target.getBoundingBox().inflate(0.5f, 0.3f, 0.5f).contains(position())) {
                    pop(level);
                }
            }
        }
    }

    public void pop(ServerLevel level) {
        var bubblePos = position().add(0, getBbHeight() / 2f, 0);
        var sound = isExplosive() ? ModSoundEvents.SOFT_AND_WET_EXPLODE : ModSoundEvents.SOFT_AND_WET_POP;
        hurtNearbyEntities(level);
        SoundHelper.playSound(this, sound.get(), 0.8f, RandomHelper.randomBetween(random, 0.8f, 1.2f));
        ModParticleEffectTypes.SOFT_AND_WET_POP.createEffect(bubblePos)
                .color(getBubbleColor())
                .spawn(level);
        discard();
    }

    public Color getBubbleColor() {
        var color = isInfinity() ? InfinityHandler.INFINITY_COLOR : BUBBLE_COLOR;
        if (isInfinity()) {
            color = InfinityHandler.INFINITY_COLOR;
        }
        if (isExplosive()) {
            color = ColorHelper.colorLerp(Easing.LINEAR, 0.5f, color, EXPLOSION_COLOR);
        }
        if (isAcidic()) {
            //TODO: Acid Color!!
//            color = ColorHelper.colorLerp(Easing.LINEAR, 0.5f, color, AcidRainHandler.ACID_COLOR);
        }
        return AspectProjectileData.getAspectColor(this, color);
    }

    public void hurtNearbyEntities(ServerLevel level) {
        var aabb = getBoundingBox().inflate(0.5f);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, aabb,
                target -> isValidTarget(level, target));
        var owner = getOwner();
        var damageType = isExplosive() ? ModDamageTypeKeys.SOFT_AND_WET_EXPLOSION : ModDamageTypeKeys.SOFT_AND_WET_POP;
        var source = DamageTypeHelper.create(level, damageType, this, owner);
        for (LivingEntity target : targets) {
            target.invulnerableTime = 0;
            var cached = target.getDeltaMovement();
            target.hurt(source, damage);
            target.setDeltaMovement(cached);
        }
    }

    public LivingEntity getTarget(ServerLevel level) {
        Entity owner = getOwner();
        if (owner == null) {
            return cachedTarget = null;
        }
        if (cachedTarget != null) {
            if (isValidTarget(level, cachedTarget, owner)) {
                return cachedTarget;
            }
            else {
                cachedTarget = null;
                return null;
            }
        }
        if ((level.getGameTime() + hashCode() % 400) % 24L == 0) {
            var aabb = getBoundingBox().inflate(20);
            List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, aabb,
                    target -> isValidTarget(level, target, owner));
            LivingEntity nearest = null;
            float distance = Float.MAX_VALUE;
            for (LivingEntity target : targets) {
                float toTarget = distanceTo(target);
                if (toTarget < distance) {
                    nearest = target;
                    distance = toTarget;
                }
            }
            if (nearest != null) {
                cachedTarget = nearest;
            }
            return nearest;
        }
        return null;
    }

    public boolean isValidTarget(ServerLevel level, LivingEntity target) {
        return isValidTarget(level, target, null);
    }

    public boolean isValidTarget(ServerLevel level, LivingEntity target, @Nullable Entity owner) {
        if (target.isDeadOrDying()) {
            return false;
        }
        if (owner != null) {
            if (target == owner) {
                return false;
            }
            if (target.isAlliedTo(owner)) {
                return false;
            }
        }
        if (target instanceof TamableAnimal tamableAnimal) {
            if (tamableAnimal.isTame()) {
                return false;
            }
        }
        if (target.distanceTo(this) > 6f) {
            return false;
        }
        return hasLineOfSight(level, target);
    }

    public boolean hasLineOfSight(ServerLevel level, Entity target) {
        Vec3 wrathPosition = new Vec3(getX(), getEyeY(), getZ());
        Vec3 targetPosition = new Vec3(target.getX(), target.getEyeY(), target.getZ());
        var clipResult = level.clip(new ClipContext(wrathPosition, targetPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return clipResult.getType().equals(HitResult.Type.MISS);
    }

    @Nullable
    public Entity getOwner() {
        if (cachedOwner != null && !cachedOwner.isRemoved() && cachedOwner.level() == level()) {
            return cachedOwner;
        } else {
            if (ownerUUID != null) {
                if (level() instanceof ServerLevel level) {
                    return cachedOwner = level.getEntity(this.ownerUUID);
                }
            }
            return null;
        }
    }

    /**
     * Updates the entity motion clientside, called by packets from the server
     */
    @Override
    public void lerpMotion(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            double d0 = Math.sqrt(x * x + z * z);
            this.setXRot((float)(Mth.atan2(y, d0) * 180.0F / (float)Math.PI));
            this.setYRot((float)(Mth.atan2(x, z) * 180.0F / (float)Math.PI));
            this.xRotO = this.getXRot();
            this.yRotO = this.getYRot();
            this.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
        }
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(4.0);
    }
}