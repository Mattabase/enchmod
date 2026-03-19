package team.lodestar.enchmod.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.modules.datagen.ItemModelSmithTypes;
import team.lodestar.lodestone.modules.datagen.providers.item.LodestoneItemModelSystem;
import team.lodestar.lodestone.modules.datagen.smith.itemmodel.ItemModelSystemData;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static team.lodestar.enchmod.registry.ModItems.*;

public class EnchmodItemModelDatagen extends LodestoneItemModelSystem {

    public EnchmodItemModelDatagen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EnchMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        Set<Supplier<? extends Item>> items = new HashSet<>(ITEMS.getEntries());
        items.removeIf(i -> i.get() instanceof BlockItem);

        ItemModelSystemData data = new ItemModelSystemData(this, items::remove);

        ItemModelSmithTypes.GENERATED_ITEM.act(data, items);
    }

    @Override
    public String getName() {
        return "Enchmod Item Models";
    }
}
