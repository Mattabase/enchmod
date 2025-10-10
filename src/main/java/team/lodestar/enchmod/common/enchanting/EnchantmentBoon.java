package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantmentBoon(ResourceKey<Enchantment> enchantment, Ingredient suitableItems, int levelRequirement) {

    public static final Codec<EnchantmentBoon> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(EnchantmentBoon::enchantment),
            Ingredient.CODEC_NONEMPTY.fieldOf("suitableItems").forGetter(EnchantmentBoon::suitableItems),
            ExtraCodecs.POSITIVE_INT.fieldOf("levelRequirement").forGetter(EnchantmentBoon::levelRequirement)
    ).apply(instance, EnchantmentBoon::new));
}