package team.lodestar.enchmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.enchmod.client.particle.effects.AcidDropletParticles;
import team.lodestar.enchmod.registry.ModBlockEntities;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;

public class AcidPuddleBlockEntity extends LodestoneBlockEntity {

    protected int age;
    protected int lifetime;

    public AcidPuddleBlockEntity(BlockEntityType<? extends AcidPuddleBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public AcidPuddleBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.ACID_PUDDLE.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("age", age);
        tag.putInt("lifetime", lifetime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        age = tag.getInt("age");
        lifetime = tag.getInt("lifetime");
    }

    @Override
    public void clientTick(Level level) {
        AcidDropletParticles.spawnAcidOoze(this);
    }

    @Override
    public void serverTick(ServerLevel level) {
        if (age++ >= lifetime) {
            level.destroyBlock(getBlockPos(), false);
        }
    }

    public void setLifetime(int lifetime) {
        this.lifetime = lifetime;
    }
}