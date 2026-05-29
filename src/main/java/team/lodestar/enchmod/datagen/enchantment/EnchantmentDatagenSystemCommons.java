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
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenBody;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.EnchantmentDefinitionJsonBody;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

public class EnchantmentDatagenSystemCommons {

    public static final HashMap<ResourceLocation, EnchantmentDefinitionJsonBody> ENCHANTMENT_DATA = new LinkedHashMap<>();
    public static final HashMap<ResourceLocation, WaywardDatagenBody> DISPLAY_DATA = new LinkedHashMap<>();

    static {
        VanillaEnchantmentDatagenData.init();
        EnchmodEnchantmentDatagenData.init();
        CompatEnchantmentDatagenData.init();

        EnchantmentAttributeDisplayDatagenData.init();
        EnchantmentValueEffectDisplayDatagenData.init();
        EnchantmentEntityEffectDisplayDatagenData.init();
    }

    public static <T extends WaywardDatagenBody> void forAllMatchingData(Class<T> type, Consumer<T> consumer) {
        for (WaywardDatagenBody value : ENCHANTMENT_DATA.values()) {
            if (type.isInstance(value)) {
                consumer.accept(type.cast(value));
            }
        }
    }

    public static  void forAllData(Consumer<WaywardDatagenBody> consumer) {
        for (WaywardDatagenBody value : ENCHANTMENT_DATA.values()) {
            consumer.accept(value);
        }
        for (WaywardDatagenBody value : DISPLAY_DATA.values()) {
            consumer.accept(value);
        }
    }

    public static EnchantmentDefinitionJsonBody addEnchantmentKeys(ResourceLocation key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        var entry = new EnchantmentDefinitionJsonBody(key, shape, maxLevel);
        return addFancyData(key, entry);
    }

    public static EnchantmentDefinitionJsonBody addEnchantmentKeys(ResourceKey<Enchantment> key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        var location = key.location();
        var entry = new EnchantmentDefinitionJsonBody(key, shape, maxLevel);
        return addFancyData(location, entry);
    }

    public static <T extends WaywardDatagenBody> T addData(ResourceLocation key, Function<ResourceLocation, T> entry) {
        return addFancyData(key, entry.apply(key));
    }

    public static <T extends WaywardDatagenBody> T addFancyData(ResourceLocation key, T entry) {
        if (entry instanceof EnchantmentDefinitionJsonBody cast) {
            ENCHANTMENT_DATA.put(key, cast);
        }
        else {
            DISPLAY_DATA.put(key, entry);
        }
        return entry;
    }
}