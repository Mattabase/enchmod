package team.lodestar.enchmod;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.slf4j.Logger;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.*;

@Mod(EnchMod.MODID)
public class EnchMod
{
    public static final String MODID = "enchmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnchMod(IEventBus modEventBus) {
        NeoForgeMod.enableMergedAttributeTooltips();

        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModSoundEvents.SOUNDS.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModParticleTypes.PARTICLES.register(modEventBus);
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        ModAttributeTypes.ATTRIBUTES.register(modEventBus);
        ModMobEffectTypes.EFFECT_TYPES.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        ModAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
        ModEnchantmentEffects.ENTITY_EFFECTS.register(modEventBus);
        ModEnchantmentEffects.LOCATION_EFFECTS.register(modEventBus);
        ModLevelBasedValues.LEVEL_BASED_VALUES.register(modEventBus);
        ModEnchantmentComponents.ENCHANTMENT_COMPONENTS.register(modEventBus);
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModParticleEffectTypes.init();
        }
    }

    public static ResourceLocation path(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
