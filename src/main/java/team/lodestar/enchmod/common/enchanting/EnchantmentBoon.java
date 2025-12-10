package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.core.listeners.EnchantmentBoonDataReloadListener;

import java.util.ArrayList;
import java.util.List;

public record EnchantmentBoon(Holder<Enchantment> enchantment, Ingredient suitableItems, List<Integer> levelRequirements) {

    public static final Codec<EnchantmentBoon> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Enchantment.CODEC.fieldOf("enchantment").forGetter(EnchantmentBoon::enchantment),
            Ingredient.CODEC_NONEMPTY.fieldOf("suitableItems").forGetter(EnchantmentBoon::suitableItems),
            ExtraCodecs.POSITIVE_INT.listOf().fieldOf("levelRequirements").forGetter(EnchantmentBoon::levelRequirements)
    ).apply(instance, EnchantmentBoon::new));

    public static final StreamCodec<ByteBuf, EnchantmentBoon> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public static final StreamCodec<ByteBuf, List<EnchantmentBoon>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public static ArrayList<EnchantmentBoon> findValidBoons(ItemStack stack, int magicLevel) {
        ArrayList<EnchantmentBoon> boons = new ArrayList<>();
        for (EnchantmentBoon enchantmentBoon : EnchantmentBoonDataReloadListener.ENCHANTMENT_BOONS) {
            if (enchantmentBoon.suitableItems().test(stack)) {
                if (enchantmentBoon.levelRequirements().contains(magicLevel)) {
                    boons.add(enchantmentBoon);
                }
            }
        }
        return boons;
    }
}