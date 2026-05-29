package team.lodestar.enchmod.core.listeners;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.modules.toolkit.reload_listener.CodecBasedReloadListener;

import java.util.Collection;
import java.util.Map;

public abstract class FancyCodecBasedReloadListener<K, T> extends CodecBasedReloadListener<K, T> {


    public FancyCodecBasedReloadListener(String directory) {
        super(directory);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        super.apply(objects, resourceManager, profilerFiller);

        collection().ifLeft(c -> {
            c.clear();
            c.addAll(data.values());
        });
        collection().ifRight(c -> {
            c.clear();
            c.putAll(data);
        });
    }

    public abstract Either<Collection<T>, Map<K, T>> collection();

}