package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, EnchMod.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<NewEnchantingTableMenu>> NEW_ENCHANTING_TABLE_MENU_TYPE = MENU_TYPES.register(
            "new_enchanting_menu",
            () -> IMenuTypeExtension.create(NewEnchantingTableMenu::create)
    );

    @EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientScreenSetup {

        @SubscribeEvent
        private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), NewEnchantingTableScreen::new);
        }
    }
}