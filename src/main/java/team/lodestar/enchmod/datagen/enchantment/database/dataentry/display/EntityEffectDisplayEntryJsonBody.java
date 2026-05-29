package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedEntityEffect;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentEntityEffectDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;

public class EntityEffectDisplayEntryJsonBody extends EnchantmentDefinitionReaderJsonBody<DisplayedEntityEffect> {

    public EntityEffectDisplayEntryJsonBody(ResourceLocation component) {
        super(component);
    }

    @Override
    public String getDataLocation() {
        return EnchantmentEntityEffectDisplayDataReloadListener.DIRECTORY;
    }

    @Override
    public EnchantmentTooltipHelper.DisplayType getDisplayType() {
        return EnchantmentTooltipHelper.DisplayType.ENTITY_COMPONENT;
    }

    @Override
    public Codec<DisplayedEntityEffect> getCodec() {
        return DisplayedEntityEffect.DIRECT_CODEC;
    }

    @Override
    public DisplayedEntityEffect build(EnchantmentEverythingDatagen datagen, HolderLookup.Provider provider) {
        var codec = DisplayedEntityEffect.getComponent(id);
        var reader = definitionBuilder.build();
        return new DisplayedEntityEffect(codec, reader);
    }
}