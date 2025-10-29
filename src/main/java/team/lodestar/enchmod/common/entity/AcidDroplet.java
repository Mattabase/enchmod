package team.lodestar.enchmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import team.lodestar.enchmod.client.particle.effects.AcidDropletParticles;
import team.lodestar.enchmod.common.block.AcidPuddleBlock;
import team.lodestar.enchmod.common.block.AcidPuddleBlockEntity;
import team.lodestar.enchmod.registry.ModBlocks;
import team.lodestar.enchmod.registry.ModEntityTypes;

public class AcidDroplet extends Projectile {

    public AcidDroplet(EntityType<? extends AcidDroplet> entityType, Level level) {
        super(entityType, level);
    }

    public AcidDroplet(Level level, Vec3 pos, int acidLifetime, int acidX, int acidZ) {
        this(ModEntityTypes.ACID_DROPLET.get(), level);
        this.setPos(Mth.lerp(0.5f, pos.x, acidX), pos.y, Mth.lerp(0.5f, pos.z, acidZ));
        this.acidLifetime = acidLifetime;
        this.acidX = acidX;
        this.acidZ = acidZ;
    }

    public int age;
    public int acidLifetime;
    public int acidX, acidZ;

    protected double getDefaultGravity() {
        return 0.12;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    public void tick() {
        super.tick();

        age++;
        Vec3 pos = position();
        Vec3 vel = getDeltaMovement();

        if (level() instanceof ServerLevel level) {
            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitresult.getType() != HitResult.Type.MISS && !EventHooks.onProjectileImpact(this, hitresult)) {
                this.hitTargetOrDeflectSelf(hitresult);
                if (hitresult instanceof BlockHitResult blockHitResult) {
                    var puddlePos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
                    if (level.getBlockState(puddlePos.below()).getBlock() instanceof AcidPuddleBlock) {
                        discard();
                        return;
                    }
                    var existingState = level.getBlockState(puddlePos);
                    if (existingState.isEmpty() || existingState.canBeReplaced()) {
                        var state = ModBlocks.ACID_PUDDLE.get().defaultBlockState();
                        if (state.canSurvive(level, puddlePos)) {
                            level().setBlockAndUpdate(puddlePos, state);
                            level.levelEvent(2001, puddlePos, Block.getId(state));
                            if (level.getBlockEntity(puddlePos) instanceof AcidPuddleBlockEntity blockEntity) {
                                blockEntity.setLifetime(acidLifetime);
                            }
                        }
                        discard();
                        return;
                    }
                }
            }
        }

        pos = pos.add(vel);
        this.applyGravity();
        this.setPos(pos);

        if (level().isClientSide) {
            if (!isInvisible()) {
                AcidDropletParticles.spawnAcidDrip(this);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("age", age);
        compound.putInt("acidLifetime", acidLifetime);
        compound.putInt("acidX", acidX);
        compound.putInt("acidZ", acidZ);
        super.addAdditionalSaveData(compound);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        age = compound.getInt("age");
        acidLifetime = compound.getInt("acidLifetime");
        acidX = compound.getInt("acidX");
        acidZ = compound.getInt("acidZ");
        super.readAdditionalSaveData(compound);
    }
}
