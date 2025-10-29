package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.block.AcidPuddleBlockEntity;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidPuddleBlockEntity>> ACID_PUDDLE = BLOCK_ENTITY_TYPES.register("acid_puddle", () -> BlockEntityType.Builder.of(AcidPuddleBlockEntity::new, ModBlocks.ACID_PUDDLE.get()).build(null));

}
