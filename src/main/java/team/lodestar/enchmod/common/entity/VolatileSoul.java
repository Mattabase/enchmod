package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.client.particle.effects.VolatileSoulParticles;
import team.lodestar.enchmod.core.handlers.ExplosionHandler;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.List;
import java.util.UUID;

public class VolatileSoul extends Entity {
    private static final EntityDataAccessor<Float> EXPLOSION_TIMER = SynchedEntityData.defineId(VolatileSoul.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> EXPLOSION_RADIUS = SynchedEntityData.defineId(VolatileSoul.class, EntityDataSerializers.FLOAT);
    //The uuid of the player who originally triggered the enchantment
    private UUID ownerUUID;
    private ItemStack itemUsed;
    private float explosionDamage;
    private boolean particleSpawned = false;
    private List<MobEffectInstance> effectsToApply = List.of();
    private float baseExplosionTimer;

    public VolatileSoul(EntityType<? extends VolatileSoul> entityType, Level level) {
        super(entityType, level);
    }

    public VolatileSoul(Level level, Vec3 pos, UUID ownerUUID, ItemStack itemUsed, float explosionDamage, float explosionRadius, float explosionTimer, List<MobEffectInstance> effectsToApply) {
        this(ModEntityTypes.VOLATILE_SOUL.get(), level);
        this.setPos(pos);
        this.baseExplosionTimer = explosionTimer;
        this.setExplosionTimer(explosionTimer);
        this.setExplosionRadius(explosionRadius);
        this.ownerUUID = ownerUUID;
        this.explosionDamage = explosionDamage;
        this.itemUsed = itemUsed;
        this.effectsToApply = effectsToApply;
    }

    @Override
    public void tick() {
        super.tick();
        if (!particleSpawned && level().isClientSide()) {
            this.particleSpawned = true;
            VolatileSoulParticles.spawnIdle(this, this.position().add(0, 0.3, 0));
        }

        if (level() instanceof ServerLevel serverLevel) {
            if (getExplosionTimer() > 0) {
                setExplosionTimer(getExplosionTimer() - 1);

            }
            if (getExplosionTimer() == 0) {
                setExplosionTimer(-1);

                LivingEntity owner = getOwner();
                if (owner == null) {
                    this.remove(RemovalReason.DISCARDED);
                    return;
                }
                ExplosionHandler.createExplosion()
                        .setOwner(owner)
                        .setAspectData(this.itemUsed)
                        .distributeEffects(this.effectsToApply)
                        .disableParticles()
                        .sparePets()
                        .spawnExplosion(serverLevel,
                        DamageTypeHelper.create(serverLevel, ModDamageTypeKeys.SOUL_RAPTURE, owner, this),
                        this.position(),
                        explosionDamage,
                        this.getExplosionRadius()
                );
                SoundHelper.playSound(owner, ModSoundEvents.SOUL_RUPTURE.get(), owner.getSoundSource(), 1.0f, 1.0f);
                this.remove(RemovalReason.KILLED);
            }
        }

        float friction = 0.98F;
        this.moveRelative(this.getFrictionInfluencedSpeed(friction), this.getDeltaMovement());
        this.setDeltaMovement(getDeltaMovement().x * (double)(friction * 0.91F), getDeltaMovement().y, getDeltaMovement().z * (double)(friction * 0.91F));
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    //Copied from mc's friction logic, but with a fixed speed value
    private float getFrictionInfluencedSpeed(float friction) {
        float speed = 0.05F;
        return speed * (0.21600002F / (friction * friction * friction));
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity) {
        if (entity instanceof LivingEntity living) {
            Vec3 pos = living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0));
            Vec3 floatingDirection = living.getDeltaMovement();
            VolatileSoul soul = new VolatileSoul(level, pos,
                    this.ownerUUID,
                    this.itemUsed,
                    this.explosionDamage / 2F,
                    this.getExplosionRadius() / 2F,
                    this.baseExplosionTimer / 2F,
                    this.effectsToApply
            );
            soul.setDeltaMovement(floatingDirection.x, 0, floatingDirection.z);
            level.addFreshEntity(soul);
            soul.hurtMarked = true;
        }
        return false;
    }

    public LivingEntity getOwner() {
        if (ownerUUID == null) {
            return level().getNearestPlayer(this, 32F);
        }

        if (level() instanceof ServerLevel level && level.getEntity(ownerUUID) instanceof LivingEntity livingEntity) {
            return livingEntity;
        }
        return null;
    }

    public float getExplosionTimer() {
        return this.entityData.get(EXPLOSION_TIMER);
    }

    private void setExplosionTimer(float explosionTimer) {
        this.entityData.set(EXPLOSION_TIMER, explosionTimer);
    }

    public float getExplosionRadius() {
        return this.entityData.get(EXPLOSION_RADIUS);
    }

    private void setExplosionRadius(float explosionRadius) {
        this.entityData.set(EXPLOSION_RADIUS, explosionRadius);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
       builder.define(EXPLOSION_TIMER, -1F);
       builder.define(EXPLOSION_RADIUS, 0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        if (compoundTag.contains("ownerUUID")) {
            ownerUUID = compoundTag.getUUID("ownerUUID");
        }
        if (compoundTag.contains("explosionDamage")) {
            explosionDamage = compoundTag.getFloat("explosionDamage");
        }
        if (compoundTag.contains("explosionRadius")) {
            this.setExplosionRadius(compoundTag.getFloat("explosionRadius"));
        }
        if (compoundTag.contains("explosionTimer")) {
            this.setExplosionTimer(compoundTag.getFloat("explosionTimer"));
        }
        if (compoundTag.contains("baseExplosionTimer")) {
            baseExplosionTimer = compoundTag.getFloat("baseExplosionTimer");
        }
        if (compoundTag.contains("itemUsed")) {
            itemUsed = ItemStack.parseOptional(this.registryAccess(), compoundTag.getCompound("itemUsed"));
        }
        if (compoundTag.contains("effectsToApply", 9)) {
            ListTag listtag = compoundTag.getList("effectsToApply", 10);

            for(int i = 0; i < listtag.size(); ++i) {
                CompoundTag compoundtag = listtag.getCompound(i);
                MobEffectInstance mobeffectinstance = MobEffectInstance.load(compoundtag);
                if (mobeffectinstance != null) {
                    this.effectsToApply.add(mobeffectinstance);
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putUUID("ownerUUID", ownerUUID);
        compoundTag.put("itemUsed", itemUsed.save(this.registryAccess()));
        compoundTag.putFloat("explosionDamage", explosionDamage);
        compoundTag.putFloat("explosionRadius", this.getExplosionRadius());
        compoundTag.putFloat("explosionTimer", this.getExplosionTimer());
        compoundTag.putFloat("baseExplosionTimer", baseExplosionTimer);
        if (!this.effectsToApply.isEmpty()) {
            ListTag listtag = new ListTag();

            for(MobEffectInstance mobeffectinstance : this.effectsToApply) {
                listtag.add(mobeffectinstance.save());
            }

            compoundTag.put("effectsToApply", listtag);
        }
    }
}
