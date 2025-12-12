package team.lodestar.enchmod.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.common.data.component.WindUpStatusDataComponent;

public class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemExperienceDataComponent>> ITEM_EXPERIENCE = DATA_COMPONENTS.registerComponentType(
            "experience",
            builder -> builder.persistent(ItemExperienceDataComponent.CODEC)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WaywardItemEnchantmentsDataComponent>> ENCHANTMENT_BRICKS = DATA_COMPONENTS.registerComponentType(
            "enchantment_bricks",
            builder -> builder.persistent(WaywardItemEnchantmentsDataComponent.CODEC)
                    .networkSynchronized(WaywardItemEnchantmentsDataComponent.STREAM_CODEC)
                    .cacheEncoding()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WindUpStatusDataComponent>> WIND_UP_STATUS = DATA_COMPONENTS.registerComponentType(
            "wind_up_status",
            builder -> builder.persistent(WindUpStatusDataComponent.CODEC)
    );
}
