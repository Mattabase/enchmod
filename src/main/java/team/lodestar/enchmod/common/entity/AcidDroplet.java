package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.particle.effects.AcidDropletParticles;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.lodestone.helpers.RandomHelper;

public class AcidDroplet extends Projectile {

    public AcidDroplet(EntityType<? extends AcidDroplet> entityType, Level level) {
        super(entityType, level);
    }

    public AcidDroplet(Level level, Vec3 pos) {
        this(ModEntityTypes.ACID_DROPLET.get(), level);
        this.setPos(pos);
        puddleLifetime = 100;
    }

    public boolean isLanded = false;
    public int puddleLifetime;
    public int puddleAge = 0;

    protected double getDefaultGravity() {
        return 0.12;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        if (!isLanded) {
            Vec3 pos = this.getPosition(1.0f);
            Vec3 vel = this.getDeltaMovement();

            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitresult.getType() != HitResult.Type.MISS && !EventHooks.onProjectileImpact(this, hitresult)) {
                this.hitTargetOrDeflectSelf(hitresult);
                if (hitresult.getType() == HitResult.Type.BLOCK) {
                    this.setPos(hitresult.getLocation().add(new Vec3(0, 0.1, 0)));
                    return;
                }
            }

            pos = pos.add(vel);
            this.applyGravity();
            this.setPos(pos);

            if (level().isClientSide) {
                AcidDropletParticles.spawnAcidDrip(this);
            }
        }
        else {
            if (level().isClientSide) {
                if (puddleAge % 3 == 0) {
                    AcidDropletParticles.spawnAcidPuddle(this);
                }
            }
            else {
                puddleAge++;
                if (puddleAge >= puddleLifetime) {
                    discard();
                }
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        isLanded = true;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putBoolean("isLanded", isLanded);
        compound.putInt("puddleLifetime", puddleLifetime);
        compound.putInt("puddleAge", puddleAge);

        super.addAdditionalSaveData(compound);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        isLanded = compound.getBoolean("isLanded");
        puddleLifetime = compound.getInt("puddleLifetime");
        puddleAge = compound.getInt("puddleAge");

        super.readAdditionalSaveData(compound);
    }
}
