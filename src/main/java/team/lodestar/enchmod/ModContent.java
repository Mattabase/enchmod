package team.lodestar.enchmod;

import net.neoforged.bus.api.IEventBus;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.client.ModParticleTypes;

public class ModContent {

//    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EnchMod.MOD_ID);
//    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnchMod.MOD_ID);
//    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
//        Registries.CREATIVE_MODE_TAB,
//        EnchMod.MOD_ID
//    );

    public static void register(IEventBus modEventBus) {
//        BLOCKS.register(modEventBus);
//        ITEMS.register(modEventBus);
//        CREATIVE_MODE_TABS.register(modEventBus);

        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModParticleTypes.PARTICLES.register(modEventBus);
        ModSoundEvents.SOUNDS.register(modEventBus);
        ModLevelBasedValues.LEVEL_BASED_VALUES.register(modEventBus);
        ModEnchantmentEffects.register(modEventBus);
    }
}
