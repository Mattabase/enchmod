package team.lodestar.enchmod.core.listeners.value_display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedAttribute;
import team.lodestar.enchmod.core.listeners.FancyCodecBasedReloadListener;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Collection;
import java.util.Map;

public class EnchantmentAttributeDisplayDataReloadListener extends FancyCodecBasedReloadListener<Holder<Attribute>, DisplayedAttribute> {

    public static final String DIRECTORY = "enchmod_data/value_display/attribute";
    public static final EnchantmentAttributeDisplayDataReloadListener DATA = new EnchantmentAttributeDisplayDataReloadListener();

    public EnchantmentAttributeDisplayDataReloadListener() {
        super(DIRECTORY);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(DATA);
    }

    @Override
    public Either<Collection<DisplayedAttribute>, Map<Holder<Attribute>, DisplayedAttribute>> collection() {
        return Either.right(ModEnchantmentData.DISPLAYED_ATTRIBUTES);
    }

    @Override
    public Codec<Holder<Attribute>> getKeyCodec() {
        return Attribute.CODEC;
    }

    @Override
    public Codec<DisplayedAttribute> getCodec() {
        return DisplayedAttribute.DIRECT_CODEC;
    }

    @Override
    public Holder<Attribute> getID(DisplayedAttribute instance) {
        return instance.attribute();
    }
}