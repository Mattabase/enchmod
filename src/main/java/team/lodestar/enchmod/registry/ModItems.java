package team.lodestar.enchmod.registry;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneItemProperties;

import java.util.function.Function;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnchMod.MODID);

    public static LodestoneItemProperties DEFAULT_PROPERTIES() {
        return new LodestoneItemProperties();
    }

    public static <T extends Item> DeferredHolder<Item, T> register(String name, Supplier<LodestoneItemProperties> propertySupplier, Function<LodestoneItemProperties, T> function) {
        return ITEMS.register(name, () -> {
            var properties = propertySupplier.get();
            return function.apply(properties);
        });
    }

    public static final DeferredHolder<Item, Item> LAPIS_RUBORIS = register("lapis_ruboris", ModItems::DEFAULT_PROPERTIES, Item::new);
}
