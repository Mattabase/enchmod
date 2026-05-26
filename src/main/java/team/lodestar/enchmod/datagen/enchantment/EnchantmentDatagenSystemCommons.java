package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.datagen.enchantment.database.CompatEnchantmentDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.EnchmodEnchantmentDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.VanillaEnchantmentDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.display.EnchantmentAttributeDisplayDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.display.EnchantmentEntityEffectDisplayDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.display.EnchantmentValueEffectDisplayDatagenData;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenDatabaseEntry;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.EnchantmentDefinitionEntry;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

public class EnchantmentDatagenSystemCommons {

    public static final HashMap<ResourceLocation, EnchantmentDefinitionEntry> ENCHANTMENT_DATA = new LinkedHashMap<>();
    public static final HashMap<ResourceLocation, WaywardDatagenDatabaseEntry> DISPLAY_DATA = new LinkedHashMap<>();

    static {
        VanillaEnchantmentDatagenData.init();
        EnchmodEnchantmentDatagenData.init();
        CompatEnchantmentDatagenData.init();

        EnchantmentAttributeDisplayDatagenData.init();
        EnchantmentValueEffectDisplayDatagenData.init();
        EnchantmentEntityEffectDisplayDatagenData.init();
    }

    public static <T extends WaywardDatagenDatabaseEntry> void forAllMatchingData(Class<T> type, Consumer<T> consumer) {
        for (WaywardDatagenDatabaseEntry value : ENCHANTMENT_DATA.values()) {
            if (type.isInstance(value)) {
                consumer.accept(type.cast(value));
            }
        }
    }

    public static  void forAllData(Consumer<WaywardDatagenDatabaseEntry> consumer) {
        for (WaywardDatagenDatabaseEntry value : ENCHANTMENT_DATA.values()) {
            consumer.accept(value);
        }
        for (WaywardDatagenDatabaseEntry value : DISPLAY_DATA.values()) {
            consumer.accept(value);
        }
    }

    public static EnchantmentDefinitionEntry addEnchantmentKeys(ResourceLocation key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        var entry = new EnchantmentDefinitionEntry(key, shape, maxLevel);
        return addFancyData(key, entry);
    }

    public static EnchantmentDefinitionEntry addEnchantmentKeys(ResourceKey<Enchantment> key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        var location = key.location();
        var entry = new EnchantmentDefinitionEntry(key, shape, maxLevel);
        return addFancyData(location, entry);
    }

    public static <T extends WaywardDatagenDatabaseEntry> T addData(ResourceLocation key, Function<ResourceLocation, T> entry) {
        return addFancyData(key, entry.apply(key));
    }

    public static <T extends WaywardDatagenDatabaseEntry> T addFancyData(ResourceLocation key, T entry) {
        if (entry instanceof EnchantmentDefinitionEntry cast) {
            ENCHANTMENT_DATA.put(key, cast);
        }
        else {
            DISPLAY_DATA.put(key, entry);
        }
        return entry;
    }
}