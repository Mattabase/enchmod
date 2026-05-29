package team.lodestar.enchmod.core.listeners.value_display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedEntityEffect;
import team.lodestar.enchmod.core.listeners.FancyCodecBasedReloadListener;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.*;

public class EnchantmentEntityEffectDisplayDataReloadListener extends FancyCodecBasedReloadListener<MapCodec<? extends EnchantmentEntityEffect>, DisplayedEntityEffect> {

    public static final String DIRECTORY = "enchmod_data/value_display/entity_effect";
    public static final EnchantmentValueComponentDisplayDataReloadListener DATA = new EnchantmentValueComponentDisplayDataReloadListener();

    public EnchantmentEntityEffectDisplayDataReloadListener() {
        super(DIRECTORY);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<DisplayedEntityEffect>, Map<MapCodec<? extends EnchantmentEntityEffect>, DisplayedEntityEffect>> collection() {
        return Either.right(ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS);
    }

    @Override
    public Codec<MapCodec<? extends EnchantmentEntityEffect>> getKeyCodec() {
        return DisplayedEntityEffect.EFFECT_CODEC;
    }

    @Override
    public Codec<DisplayedEntityEffect> getCodec() {
        return DisplayedEntityEffect.DIRECT_CODEC;
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> getID(DisplayedEntityEffect instance) {
        return instance.entityEffect();
    }
}