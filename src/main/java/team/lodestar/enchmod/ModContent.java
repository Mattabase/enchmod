package team.lodestar.enchmod;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.common.item.component.NotchInfo;

public class ModContent {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EnchMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnchMod.MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(EnchMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
        Registries.CREATIVE_MODE_TAB,
        EnchMod.MOD_ID
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<NotchInfo>> NOTCHES_COMPONENT = DATA_COMPONENTS.registerComponentType(
        "notches",
        builder -> builder.persistent(NotchInfo.CODEC)
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
