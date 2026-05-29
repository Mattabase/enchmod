package team.lodestar.enchmod.common.enchanting.conversion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public record EnchantmentConversion(ResourceLocation id, List<Holder<Enchantment>> matchingEnchantments, int forcedLevel) {

    public static Codec<EnchantmentConversion> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("id").forGetter(EnchantmentConversion::id),
                    Enchantment.CODEC.listOf().fieldOf("matching_enchantments").forGetter(EnchantmentConversion::matchingEnchantments),
                    Codec.INT.optionalFieldOf("forcedLevel", -1).forGetter(EnchantmentConversion::forcedLevel)
            ).apply(instance, EnchantmentConversion::new)
    );

    public static Optional<Holder<Enchantment>> tryFindAppropriateEnchantment(ItemStack stack, Holder<Enchantment> original) {
        WaywardItemEnchantmentsDataComponent component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        if (stack.supportsEnchantment(original)) {
            if (EnchantmentHelper.isEnchantmentCompatible(component.getAllEnchantments().keySet(), original)) {
                return Optional.of(original);
            }
        }

        var conversions = ModEnchantmentData.ENCHANTMENT_CONVERSIONS;
        for (EnchantmentConversion conversion : conversions) {
            List<Holder<Enchantment>> matchingEnchantments = conversion.matchingEnchantments;
            if (!matchingEnchantments.contains(original)) {
                continue;
            }
            for (Holder<Enchantment> matchingEnchantment : matchingEnchantments) {
                if (!stack.supportsEnchantment(matchingEnchantment)) {
                    continue;
                }
                if (matchingEnchantment.equals(original)) {
                    if (!EnchantmentHelper.isEnchantmentCompatible(component.getAllEnchantments().keySet(), matchingEnchantment)) {
                        continue;
                    }
                }
                return Optional.of(matchingEnchantment);
            }
        }
        return Optional.empty();
    }


    public static List<Holder<Enchantment>> findEquivalentEnchantments(Holder<Enchantment> original) {
        var conversions = ModEnchantmentData.ENCHANTMENT_CONVERSIONS;
        for (EnchantmentConversion conversion : conversions) {
            List<Holder<Enchantment>> matchingEnchantments = conversion.matchingEnchantments;
            if (matchingEnchantments.contains(original)) {
                return matchingEnchantments;
            }
        }
        return Collections.emptyList();
    }
}
