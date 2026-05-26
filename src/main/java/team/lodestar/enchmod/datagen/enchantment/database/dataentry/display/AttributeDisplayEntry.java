package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentAttributeDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenDatabaseEntry;

@SuppressWarnings("DataFlowIssue")
public class AttributeDisplayEntry extends WaywardDatagenDatabaseEntry {
    private Either<Holder<Attribute>, ResourceLocation> baseAttribute;
    private String translation;

    public AttributeDisplayEntry(ResourceLocation location) {
        super(location);
    }

    public AttributeDisplayEntry baseAttribute(Holder<Attribute> baseAttribute) {
        this.baseAttribute = Either.left(baseAttribute);
        return this;
    }

    public AttributeDisplayEntry baseAttribute(ResourceLocation baseAttribute) {
        this.baseAttribute = Either.right(baseAttribute);
        return this;
    }

    public AttributeDisplayEntry translation(String translation) {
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
    public JsonObject build(EnchantmentEverythingDatagen datagen) {
        JsonObject json = new JsonObject();
        json.addProperty("attribute", id.toString());
        if (baseAttribute != null) {
            json.addProperty("base_attribute", baseAttribute.map(a -> a.getKey().location(), r -> r).toString());
        }
        return json;
    }
}
