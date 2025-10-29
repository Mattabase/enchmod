package team.lodestar.enchmod.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.datagen.providers.LodestoneItemModelProvider;

public class EnchmodItemModelDatagen extends LodestoneItemModelProvider {

    public EnchmodItemModelDatagen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EnchMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
    }

    @Override
    public String getName() {
        return "Enchmod Item Models";
    }
}
