package team.lodestar.enchmod.common.entity;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PowerSpike extends Entity {

    private UUID targetUUID;
    private boolean isPlayerSource;
    private final List<Integer> notes = List.of(-5, 4, 6, 9, 11);

    public float rotation = 0f;
    public int blinkTick = 0;
    public int blinkTimer = 0;

    public PowerSpike(EntityType<? extends PowerSpike> entityType, Level level) {
        super(entityType, level);
    }

    public PowerSpike(Level level, Vec3 pos, UUID targetUUID, boolean isPlayerSource) {
        this(ModEntityTypes.POWER_SPIKE.get(), level);
        this.setPos(pos);
        this.targetUUID = targetUUID;
        this.isPlayerSource = isPlayerSource;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("target"))
            targetUUID = compound.getUUID("target");
        if (compound.contains("isPlayerSource"))
            isPlayerSource = compound.getBoolean("isPlayerSource");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
        compound.putUUID("target", targetUUID);
        compound.putBoolean("isPlayerSource", isPlayerSource);
    }

    public LivingEntity getTarget() {
        if (level() instanceof ServerLevel level) {
            if (level.getEntity(targetUUID) instanceof LivingEntity living) {
                return living;
            }
        }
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
            ClientOnly.updateRotation(this);
            ClientOnly.updateBlink(this);
        }

        float bouncePotential = -(float)this.getDeltaMovement().y();
        boolean wasOnGround = onGround();
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!wasOnGround && onGround()) {
            SoundEvent bounceSound;
            if (bouncePotential > 0.1f) {
                Vec3 delta = this.getDeltaMovement();
                this.setDeltaMovement(new Vec3(delta.x() * 0.6, bouncePotential * 0.6f, delta.z() * 0.6));
                if (bouncePotential > 0.35f) {
                    bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_HEAVY.get();
                }
                else {
                    bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_MEDIUM.get();
                }
            }
            else {
                this.setDeltaMovement(new Vec3(0, 0, 0));
                bounceSound = ModSoundEvents.POWER_SPIKE_BOUNCE_LIGHT.get();
            }
            float pitch = 0.5f * ((float)Math.pow(2f, (notes.get(random.nextInt(notes.toArray().length)) + 12f) / 12f));
            //float pitch = 0.75f + Math.clamp (bouncePotential * 1f, 0, 1f) * 1.0f;
            SoundHelper.playSound(this, bounceSound, 0.5f, pitch);
        }

        Entity target = getTarget();
        if (level() instanceof ServerLevel level) {
            List<Entity> entities = level.getEntities(this, this.getBoundingBox().inflate(0.2));
            for (Entity entity : entities) {
                if (entity instanceof LivingEntity living) {
                    if (entity == target) continue;
                    if (isPlayerSource && !(entity instanceof Player)) continue;

                    int amplifier = 0;
                    MobEffectInstance lastEffect = living.getEffect(ModMobEffectTypes.BLOODLUST);
                    if (lastEffect != null) {
                        amplifier += lastEffect.amplifier + 1;
                    }
                    amplifier = Math.min(amplifier, 4);
                    living.addEffect(new MobEffectInstance(
                            ModMobEffectTypes.BLOODLUST, Mth.floor(4 * 20), amplifier
                    ));

                    float pitch = 0.5f * ((float)Math.pow(2f, (notes.get(random.nextInt(notes.toArray().length)) + 12f) / 12f));
                    SoundHelper.playSound(this, ModSoundEvents.POWER_SPIKE_PICKUP.get(), 1.0f, pitch);
                    SoundHelper.playSound(this, SoundEvents.ITEM_PICKUP, 0.2f, 2.0f);
                    this.discard();
                    return;
                }
            }
            if (tickCount >= 120) {
                this.discard();
            }
        }
    }

    private void setUnderwaterMovement() {
        Vec3 velocity = this.getDeltaMovement();
        this.setDeltaMovement(velocity.x * (double)0.99F, Math.min(velocity.y + (double)5.0E-4F, (double)0.06F), velocity.z * (double)0.99F);
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(4.0);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    public static class ClientOnly {

        public static void updateRotation(PowerSpike spike) {
            Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            float yaw = -(float)Math.toRadians(cam.getYRot());
            Vec3 right = new Vec3(Math.cos(yaw), 0, -Math.sin(yaw));
            float spin = (float) spike.getDeltaMovement().dot(right) * 2f;

            spike.rotation -= spin;
            if (spike.rotation >= 1f) {
                spike.rotation -= 1f;
            }
            else if (spike.rotation < 0) {
                spike.rotation += 1f;
            }
        }

        public static void updateBlink(PowerSpike spike) {
            if (spike.blinkTimer > 0) spike.blinkTimer--;
            int period = (int) (Math.max(120f - spike.tickCount, 0f) / 5f + 2f);
            if (spike.tickCount > spike.blinkTick + period) {
                spike.blinkTick = spike.tickCount;
                spike.blinkTimer = 2;
            }
        }

    }
}