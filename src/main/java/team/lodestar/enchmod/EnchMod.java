package team.lodestar.enchmod;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.slf4j.Logger;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.enchanting.EnchantRollProvider;
import team.lodestar.enchmod.common.item.component.ItemEnchantmentBricks;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.Optional;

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

    public static ResourceLocation path(String path) {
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
    static class GameEvents {

        @SubscribeEvent
        public static void registerListeners(AddReloadListenerEvent event) {
            NewEnchantmentDataReloadListener.register(event);
        }

        @SubscribeEvent
        public static void enchantmentInfoRequested(GetEnchantmentLevelEvent event) {
            ItemEnchantmentBricks bricks = event.getStack().getOrDefault(ModContent.ENCHANTMENT_BRICKS.get(), ItemEnchantmentBricks.EMPTY);
            bricks.fillIntoItemEnchantments(event.getEnchantments());
        }

        @SubscribeEvent
        public static void blockPlacedByEntity(BlockEvent.EntityPlaceEvent event) {
            if (!event.getPlacedBlock().is(Tags.Blocks.BOOKSHELVES) || !(event.getEntity() instanceof Player))
                return;

            Optional<BlockPos> enchantingTablePos = ModUtils.locateNearbyEnchantingTable(event.getLevel(), event.getPos(), EnchantRollProvider.CHECKED_RADIUS);
            if (enchantingTablePos.isEmpty())
                return;

            EnchantRollProvider.NearbyInfo nearby = EnchantRollProvider.getNearbyInfo(event.getLevel(), enchantingTablePos.get());
            int bookshelves = nearby.bookshelfCount();

            if (bookshelves % EnchantRollProvider.BOOKSHELVES_PER_ROLL == 0 && bookshelves <= EnchantRollProvider.MAXIMUM_EFFECTIVE_BOOKSHELVES)
                event.getLevel().playSound(null, enchantingTablePos.get(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 3f, 0.6f);
        }
    }
}
