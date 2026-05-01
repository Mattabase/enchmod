package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.block.AcidPuddleBlockEntity;
import team.lodestar.lodestone.modules.toolkit.blockentity.*;

import java.util.function.*;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, EnchMod.MODID);

    public static final Supplier<LodestoneBlockEntityType<AcidPuddleBlockEntity>> ACID_PUDDLE = BLOCK_ENTITY_TYPES.register("acid_puddle", () -> LodestoneBlockEntityTypeBuilder.create(AcidPuddleBlockEntity::new, ModBlocks.ACID_PUDDLE).setTickerType(LodestoneBlockEntityTicker.Type.BOTH).build());

}
