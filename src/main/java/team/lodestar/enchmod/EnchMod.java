package team.lodestar.enchmod;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(EnchMod.MOD_ID)
public class EnchMod
{
    public static final String MOD_ID = "enchmod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public EnchMod(IEventBus modEventBus)
    {
        NeoForge.EVENT_BUS.register(this);
        ModContent.register(modEventBus);
        //ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static ResourceLocation in(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
    }
}
