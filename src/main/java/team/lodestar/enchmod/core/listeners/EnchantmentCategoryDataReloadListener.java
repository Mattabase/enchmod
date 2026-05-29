package team.lodestar.enchmod.core.listeners;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.modules.toolkit.reload_listener.CodecBasedReloadListener;

import java.util.Collection;
import java.util.Map;

public class EnchantmentCategoryDataReloadListener extends FancyCodecBasedReloadListener<ResourceLocation, EnchantmentCategory> {

    public static final EnchantmentCategoryDataReloadListener DATA = new EnchantmentCategoryDataReloadListener();

    public EnchantmentCategoryDataReloadListener() {
        super("enchmod_data/category");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<EnchantmentCategory>, Map<ResourceLocation, EnchantmentCategory>> collection() {
        return Either.right(ModEnchantmentData.ENCHANTMENT_CATEGORIES);
    }

    @Override
    public Codec<ResourceLocation> getKeyCodec() {
        return ResourceLocation.CODEC;
    }

    @Override
    public Codec<EnchantmentCategory> getCodec() {
        return EnchantmentCategory.DIRECT_CODEC;
    }

    @Override
    public ResourceLocation getID(EnchantmentCategory instance) {
        return instance.id();
    }
}