package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.block.AcidPuddleBlock;
import team.lodestar.lodestone.modules.toolkit.block.LodestoneBlockProperties;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, EnchMod.MODID);

    public static LodestoneBlockProperties ACID_PUDDLE() {
        return new LodestoneBlockProperties()
                .strength(1f, 0f)
                .emissiveRendering(Blocks::always)
                .hasPostProcess(Blocks::always)
                .sound(SoundType.SLIME_BLOCK)
                .mapColor(MapColor.GRASS)
                .lightLevel(s -> 4)
                .speedFactor(0.6F)
                .jumpFactor(0.5F)
                .friction(0.8F)
                .noOcclusion();
    }

    public static final DeferredHolder<Block, Block> ACID_PUDDLE = BLOCKS.register("acid_puddle", () -> new AcidPuddleBlock(ACID_PUDDLE()).setBlockEntity(ModBlockEntities.ACID_PUDDLE));

}
