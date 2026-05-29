package team.lodestar.enchmod.core.listeners.value_display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.core.listeners.FancyCodecBasedReloadListener;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Collection;
import java.util.Map;

public class EnchantmentValueComponentDisplayDataReloadListener extends FancyCodecBasedReloadListener<DataComponentType<?>, DisplayedValueComponent> {

    public static final String DIRECTORY = "enchmod_data/value_display/value_component";
    public static final EnchantmentValueComponentDisplayDataReloadListener DATA = new EnchantmentValueComponentDisplayDataReloadListener();

    public EnchantmentValueComponentDisplayDataReloadListener() {
        super(DIRECTORY);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<DisplayedValueComponent>, Map<DataComponentType<?>, DisplayedValueComponent>> collection() {
        return Either.right(ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS);
    }

    @Override
    public Codec<DataComponentType<?>> getKeyCodec() {
        return EnchantmentEffectComponents.COMPONENT_CODEC;
    }

    @Override
    public Codec<DisplayedValueComponent> getCodec() {
        return DisplayedValueComponent.DIRECT_CODEC;
    }

    @Override
    public DataComponentType<?> getID(DisplayedValueComponent instance) {
        return instance.valueComponent();
    }
}