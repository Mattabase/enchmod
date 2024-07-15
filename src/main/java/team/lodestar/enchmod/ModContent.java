package team.lodestar.enchmod;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.common.EnchantmentShape;
import team.lodestar.enchmod.common.item.component.ItemExperience;
import team.lodestar.enchmod.common.item.component.EnchantSlots;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;

import java.util.Map;

public class ModContent {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EnchMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnchMod.MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(EnchMod.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, EnchMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
        Registries.CREATIVE_MODE_TAB,
        EnchMod.MOD_ID
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<EnchantSlots>> ENCHANT_SLOTS = DATA_COMPONENTS.registerComponentType(
        "enchant_slots",
        builder -> builder.persistent(EnchantSlots.CODEC)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemExperience>> ITEM_EXPERIENCE = DATA_COMPONENTS.registerComponentType(
        "experience",
        builder -> builder.persistent(ItemExperience.CODEC)
    );

    public static final DeferredHolder<MenuType<?>, MenuType<NewEnchantingTableMenu>> NEW_ENCHANTING_TABLE_MENU_TYPE = MENU_TYPES.register(
        "new_enchanting_menu",
        () -> new MenuType<>(NewEnchantingTableMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public static final Map<ResourceKey<Enchantment>, EnchantmentShape> ENCHANTMENT_SHAPES = Map.ofEntries(
        Map.entry(Enchantments.FIRE_ASPECT, new EnchantmentShape(EnchantmentShape.Type.MEDIUM, EnchMod.in("enchant/fire_aspect"))),
        Map.entry(Enchantments.INFINITY, new EnchantmentShape(EnchantmentShape.Type.LARGE, EnchMod.in("enchant/infinity"))),
        Map.entry(Enchantments.POWER, new EnchantmentShape(EnchantmentShape.Type.SMALL, EnchMod.in("enchant/power"))),
        Map.entry(Enchantments.PROTECTION, new EnchantmentShape(EnchantmentShape.Type.SMALL, EnchMod.in("enchant/protection")))
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
