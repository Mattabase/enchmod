package team.lodestar.enchmod.datagen.enchantment.database.dataentry;

import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper.DisplayType;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;

public class WaywardDatagenBody {
    protected final ResourceLocation id;

    protected WaywardDatagenBody(ResourceLocation id) {
        this.id = id;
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
