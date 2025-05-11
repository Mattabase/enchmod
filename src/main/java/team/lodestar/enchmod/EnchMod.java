package team.lodestar.enchmod;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.slf4j.Logger;

@Mod(EnchMod.MOD_ID)
public class EnchMod
{
    public static final String MOD_ID = "enchmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnchMod(IEventBus modEventBus)
    {
        NeoForgeMod.enableMergedAttributeTooltips();

        ModContent.register(modEventBus);
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static ResourceLocation path(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
