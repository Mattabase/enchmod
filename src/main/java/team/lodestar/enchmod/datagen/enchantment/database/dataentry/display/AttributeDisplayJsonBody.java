package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedAttribute;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentAttributeDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenJsonBody;

import java.util.Optional;

public class AttributeDisplayJsonBody extends WaywardDatagenJsonBody<DisplayedAttribute> {

    private Either<Holder<Attribute>, ResourceLocation> baseAttribute;
    private String translation;

    public AttributeDisplayJsonBody(ResourceLocation id) {
        super(id);
    }

    public AttributeDisplayJsonBody baseAttribute(Holder<Attribute> baseAttribute) {
        this.baseAttribute = Either.left(baseAttribute);
        return this;
    }

    public AttributeDisplayJsonBody baseAttribute(ResourceLocation baseAttribute) {
        this.baseAttribute = Either.right(baseAttribute);
        return this;
    }

    public AttributeDisplayJsonBody translation(String translation) {
        this.translation = translation;
        return this;
    }

    @Override
    public String getDataLocation() {
        return EnchantmentAttributeDisplayDataReloadListener.DIRECTORY;
    }

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        addTranslation(langDatagen, EnchantmentTooltipHelper.DisplayType.ATTRIBUTE, translation);
    }

    @Override
    public Codec<DisplayedAttribute> getCodec() {
        return DisplayedAttribute.DIRECT_CODEC;
    }

    @Override
    public DisplayedAttribute build(EnchantmentEverythingDatagen datagen, HolderLookup.Provider provider) {
        var holder = baseAttribute.map(h -> h, rl -> BuiltInRegistries.ATTRIBUTE.getHolder(rl).orElseThrow());
        return new DisplayedAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(id).orElseThrow(), Optional.of(holder));
    }
}
