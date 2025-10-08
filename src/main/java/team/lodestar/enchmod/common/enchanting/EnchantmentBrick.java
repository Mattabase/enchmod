package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;

import java.util.*;

public record EnchantmentBrick(Holder<Enchantment> enchantment, BrickShape shape, ResourceLocation icon) {

    public static final int MAX_WIDTH = 3;

    public static final Codec<Optional<EnchantmentBrick>> CODEC = ModUtils.optionalCodec(ResourceKey.codec(Registries.ENCHANTMENT)).xmap(
            d -> d.map(EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA::get),
            d -> d.map(EnchantmentBrick::getKey));

    public static final Codec<List<Optional<EnchantmentBrick>>> LIST_CODEC = CODEC.listOf();

    public static final StreamCodec<ByteBuf, Optional<EnchantmentBrick>> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    public static final StreamCodec<ByteBuf, List<Optional<EnchantmentBrick>>> STREAM_LIST_CODEC = ByteBufCodecs.fromCodec(LIST_CODEC);

    public static Codec<EnchantmentBrick> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Enchantment.CODEC.fieldOf("enchantment").forGetter(EnchantmentBrick::enchantment),
                    StringRepresentable.fromEnum(BrickShape::values).fieldOf("shape").forGetter(EnchantmentBrick::shape),
                    ResourceLocation.CODEC.fieldOf("texture").forGetter(EnchantmentBrick::icon)
            ).apply(instance, EnchantmentBrick::new)
    );

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied to the networked enchantment id.
     */
    public static EnchantmentBrick getEnchantmentNetworkedBrick(RegistryAccess access, int id) {
        return getEnchantmentNetworkedBrick(access.registryOrThrow(Registries.ENCHANTMENT), id);
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied to the networked enchantment id.
     */
    public static EnchantmentBrick getEnchantmentNetworkedBrick(Registry<Enchantment> registry, int id) {
        Enchantment enchantment = registry.byId(id);
        if (enchantment == null) {
            throw new NoSuchElementException("Enchantment with numeral id: \"" + id + "\" does not exist. This is most likely a networking error");
        }
        return getEnchantmentBrick(registry.getResourceKey(enchantment).orElseThrow());
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment Instance
     */
    public static EnchantmentBrick getEnchantmentBrick(EnchantmentInstance instance) {
        return getEnchantmentBrick(instance.enchantment);
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment Holder
     */
    public static EnchantmentBrick getEnchantmentBrick(Holder<Enchantment> holder) {
        return getEnchantmentBrick(holder.getKey());
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment Key
     */
    public static EnchantmentBrick getEnchantmentBrick(ResourceLocation key) {
        return getEnchantmentBrick(ResourceKey.create(Registries.ENCHANTMENT, key));
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment ID
     */
    public static EnchantmentBrick getEnchantmentBrick(ResourceKey<Enchantment> key) {
        return EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA.get(key);
    }

    public boolean isCurse() {
        return enchantment.is(EnchantmentTags.CURSE);
    }

    public ItemStack asEnchantmentBook(int level) {
        ItemStack stack = Items.ENCHANTED_BOOK.getDefaultInstance();
        stack.enchant(enchantment, level);
        return stack;
    }

    public List<Component> getEnchantmentBrickTooltip(int index) {
        var id = getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();

        List<Component> tooltip = new ArrayList<>();
        var level = CommonComponents.space().append(Component.translatable("enchantment.level." + index).withStyle(ChatFormatting.YELLOW));
        var separator = Component.literal("/").withStyle(ChatFormatting.DARK_GRAY);
        var maxLevel = Component.translatable("enchantment.level." + enchantment.value().getMaxLevel()).withStyle(ChatFormatting.DARK_GRAY);
        var header = Component.translatable(key).withStyle(ChatFormatting.YELLOW).append(level).append(separator).append(maxLevel);
        var subtext = Component.translatable(key + ".subtext").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
        var description = Component.translatable(key + ".desc").withStyle(ChatFormatting.DARK_GRAY);

        tooltip.add(header);
        tooltip.add(subtext);
        tooltip.add(description);
        return tooltip;
    }

    public static Component getEnchantmentDescription(Holder<Enchantment> enchantment) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key + ".desc").withStyle(ChatFormatting.DARK_GRAY);
    }

    public static Component getEnchantmentSubtext(Holder<Enchantment> enchantment) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key + ".subtext").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
    }

    public EnchantmentInstance asEnchantmentInstance(int level) {
        return new EnchantmentInstance(enchantment, level);
    }

    public ResourceKey<Enchantment> getKey() {
        return enchantment().unwrapKey().orElseThrow();
    }
    public ResourceLocation getId() {
        return getKey().location();
    }

    public static BrickShape getType(String name) {
        for (BrickShape value : BrickShape.values()) {
            if (value.name.equals(name)) {
                return value;
            }
        }
        return null;
    }

    public enum BrickShape implements StringRepresentable {
        SMALL("small", 1, 16, EnchMod.path("enchant/highlight_small")),
        MEDIUM("medium", 2, 34, EnchMod.path("enchant/highlight_medium")),
        LARGE("large", 3, 52, EnchMod.path("enchant/highlight_large"));

        private final String name;
        private final int widthInSlots;
        private final int widthInPixels;
        private final ResourceLocation highlightTexture;

        BrickShape(String name, int widthInSlots, int widthInPixels, ResourceLocation highlightTexture) {
            this.name = name;
            this.widthInSlots = widthInSlots;
            this.widthInPixels = widthInPixels;
            this.highlightTexture = highlightTexture;
        }

        public int getWidthInSlots() {
            return widthInSlots;
        }

        public int getWidthInPixels() {
            return widthInPixels;
        }

        public ResourceLocation getHighlightTexture() {
            return highlightTexture;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}