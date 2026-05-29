package team.lodestar.enchmod.core.listeners;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.modules.toolkit.reload_listener.CodecBasedReloadListener;

import java.util.Collection;
import java.util.Map;

public class EnchantmentBoonDataReloadListener extends FancyCodecBasedReloadListener<ResourceKey<Enchantment>, EnchantmentBoon> {

    public static final EnchantmentBoonDataReloadListener DATA = new EnchantmentBoonDataReloadListener();

    public EnchantmentBoonDataReloadListener() {
        super("enchmod_data/boon");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<EnchantmentBoon>, Map<ResourceKey<Enchantment>, EnchantmentBoon>> collection() {
        return Either.right(ModEnchantmentData.ENCHANTMENT_BOONS);
    }


    @Override
    public Codec<ResourceKey<Enchantment>> getKeyCodec() {
        return ResourceKey.codec(Registries.ENCHANTMENT);
    }

    @Override
    public Codec<EnchantmentBoon> getCodec() {
        return EnchantmentBoon.DIRECT_CODEC;
    }

    @Override
    public ResourceKey<Enchantment> getID(EnchantmentBoon instance) {
        return instance.enchantment().getKey();
    }
}