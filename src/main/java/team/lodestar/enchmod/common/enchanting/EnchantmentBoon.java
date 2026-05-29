package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.ArrayList;
import java.util.List;

public record EnchantmentBoon(Holder<Enchantment> enchantment, Ingredient suitableItems, List<Integer> levelRequirements) {

    public static final Codec<EnchantmentBoon> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Enchantment.CODEC.fieldOf("enchantment").forGetter(EnchantmentBoon::enchantment),
            Ingredient.CODEC_NONEMPTY.fieldOf("suitableItems").forGetter(EnchantmentBoon::suitableItems),
            ExtraCodecs.POSITIVE_INT.listOf().fieldOf("levelRequirements").forGetter(EnchantmentBoon::levelRequirements)
    ).apply(instance, EnchantmentBoon::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentBoon> STREAM_CODEC =
            StreamCodec.composite(
                    Enchantment.STREAM_CODEC, EnchantmentBoon::enchantment,
                    Ingredient.CONTENTS_STREAM_CODEC, EnchantmentBoon::suitableItems,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), EnchantmentBoon::levelRequirements,
                    EnchantmentBoon::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentBoon>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public static ArrayList<EnchantmentBoon> findValidBoons(ItemStack stack, int magicLevel) {
        ArrayList<EnchantmentBoon> boons = new ArrayList<>();
        for (EnchantmentBoon enchantmentBoon : ModEnchantmentData.ENCHANTMENT_BOONS.values()) {
            if (enchantmentBoon.suitableItems().test(stack)) {
                if (enchantmentBoon.levelRequirements().contains(magicLevel)) {
                    boons.add(enchantmentBoon);
                }
            }
        }
        return boons;
    }
}