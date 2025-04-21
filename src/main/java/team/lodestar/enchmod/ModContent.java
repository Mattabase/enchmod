package team.lodestar.enchmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModMenuTypes;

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
        ModMenuTypes.MENU_TYPES.register(modEventBus);
    }
}
