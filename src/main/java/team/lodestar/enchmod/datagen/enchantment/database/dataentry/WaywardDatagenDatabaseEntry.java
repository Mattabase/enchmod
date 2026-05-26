package team.lodestar.enchmod.datagen.enchantment.database.dataentry;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper.DisplayType;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.lodestone.helpers.DataHelper;

public class WaywardDatagenDatabaseEntry {
    protected final ResourceLocation id;

    protected WaywardDatagenDatabaseEntry(ResourceLocation id) {
        this.id = id;
    }

    public JsonObject build(EnchantmentEverythingDatagen datagen) {
        return null;
    }

    public String getDataLocation() {
        return null;
    }

    public void addLang(EnchmodLangDatagen langDatagen) {

    }

    public void addTranslation(EnchmodLangDatagen langDatagen, DisplayType type, String translation) {
        if (translation != null) {
            var key = getId().toString();
            langDatagen.addModifierKey(key, type, translation);
        }
    }

    public ResourceLocation getId() {
        return id;
    }
}
