package team.lodestar.enchmod;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import org.slf4j.Logger;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.EnchantmentBrick;
import team.lodestar.enchmod.common.item.component.ItemEnchantmentBricks;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

@Mod(EnchMod.MOD_ID)
public class EnchMod
{
    public static final String MOD_ID = "enchmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnchMod(IEventBus modEventBus)
    {
        //NeoForge.EVENT_BUS.register(this);
        ModContent.register(modEventBus);
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static ResourceLocation in(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
    static class ModEvents {

        @SubscribeEvent
        private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(ModContent.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), NewEnchantingTableScreen::new);
        }
    }

    @EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME)
    static class ForgeEvents {

        @SubscribeEvent
        public static void registerListeners(AddReloadListenerEvent event) {
            NewEnchantmentDataReloadListener.register(event);
        }

        @SubscribeEvent
        public static void enchantmentInfoRequested(GetEnchantmentLevelEvent event) {
            ItemEnchantments.Mutable enchantments = event.getEnchantments();
            enchantments.removeIf(e -> true);

            ItemEnchantmentBricks bricks = event.getStack().getOrDefault(ModContent.ENCHANTMENT_BRICKS.get(), ItemEnchantmentBricks.EMPTY);
            if (bricks.isEmpty())
                return;

            for (EnchantmentBrick brick : bricks.getBricks()) {
                if (!enchantments.keySet().contains(brick.enchantment()))
                    enchantments.set(brick.enchantment(), 1);
                else
                    enchantments.set(brick.enchantment(), enchantments.getLevel(brick.enchantment()) + 1);
            }
        }
    }
}
