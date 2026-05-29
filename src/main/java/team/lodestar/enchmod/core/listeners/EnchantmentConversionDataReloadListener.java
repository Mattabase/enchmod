package team.lodestar.enchmod.core.listeners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.modules.toolkit.reload_listener.CodecBasedReloadListener;

import java.util.Collection;
import java.util.Map;

public class EnchantmentConversionDataReloadListener extends FancyCodecBasedReloadListener<ResourceLocation, EnchantmentConversion> {

    public static final EnchantmentConversionDataReloadListener DATA = new EnchantmentConversionDataReloadListener();

    public EnchantmentConversionDataReloadListener() {
        super("enchmod_data/conversion");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<EnchantmentConversion>, Map<ResourceLocation, EnchantmentConversion>> collection() {
        return Either.left(ModEnchantmentData.ENCHANTMENT_CONVERSIONS);
    }

    @Override
    public Codec<ResourceLocation> getKeyCodec() {
        return ResourceLocation.CODEC;
    }

    @Override
    public Codec<EnchantmentConversion> getCodec() {
        return EnchantmentConversion.DIRECT_CODEC;
    }

    @Override
    public ResourceLocation getID(EnchantmentConversion instance) {
        return instance.id();
    }
}