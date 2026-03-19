package team.lodestar.enchmod.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.block.AcidPuddleBlock;
import team.lodestar.enchmod.registry.ModBlocks;
import team.lodestar.lodestone.modules.datagen.ItemModelSmithTypes;
import team.lodestar.lodestone.modules.datagen.providers.block.LodestoneBlockStateSystem;
import team.lodestar.lodestone.modules.datagen.providers.item.LodestoneItemModelSystem;
import team.lodestar.lodestone.modules.datagen.smith.blockstate.BlockStateSmith;
import team.lodestar.lodestone.modules.datagen.smith.blockstate.BlockStateSystemData;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class EnchmodBlockStateDatagen extends LodestoneBlockStateSystem {

    public EnchmodBlockStateDatagen(PackOutput output, ExistingFileHelper exFileHelper, LodestoneItemModelSystem itemModelProvider) {
        super(output, EnchMod.MODID, exFileHelper, itemModelProvider);
    }

    @Nonnull
    @Override
    public String getName() {
        return "Enchmod BlockStates";
    }

    @Override
    protected void registerStatesAndModels() {
        Set<Supplier<? extends Block>> blocks = new HashSet<>(ModBlocks.BLOCKS.getEntries());

        BlockStateSystemData data = new BlockStateSystemData(this, blocks::remove);

        ACID_PUDDLE.act(data, ModBlocks.ACID_PUDDLE);
    }

    public static BlockStateSmith<AcidPuddleBlock> ACID_PUDDLE = new BlockStateSmith<>(AcidPuddleBlock.class, ItemModelSmithTypes.NO_DATAGEN, (block, provider) -> {
        String name = provider.getBlockName(block);
        BlockModelBuilder model = provider.models().carpet(name, provider.getBlockTexture(name));
        provider.getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder().modelFile(model).build());
    });
}
