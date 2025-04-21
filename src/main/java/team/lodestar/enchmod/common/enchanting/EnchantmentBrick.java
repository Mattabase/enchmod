package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;

public record EnchantmentBrick(Holder<Enchantment> enchantment, Type shapeType, ResourceLocation icon) {

    public static final int MAX_WIDTH = 3;
    public static Codec<EnchantmentBrick> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            RegistryFixedCodec.create(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(EnchantmentBrick::enchantment),
            StringRepresentable.fromEnum(Type::values).fieldOf("size").forGetter(EnchantmentBrick::shapeType),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(EnchantmentBrick::icon)
        ).apply(instance, EnchantmentBrick::new)
    );

    public static Type getType(String name) {
        for (Type value : Type.values()) {
            if (value.name.equals(name)) {
                return value;
            }
        }
        return null;
    }
    
    public ItemStack asEnchantmentBook(int level) {
        ItemStack stack = Items.ENCHANTED_BOOK.getDefaultInstance();
        stack.enchant(enchantment, level);
        return stack;
    }

    public enum Type implements StringRepresentable {
        SMALL("small", 1, 16, EnchMod.path("enchant/highlight_small")),
        MEDIUM("medium", 2, 34, EnchMod.path("enchant/highlight_medium")),
        LARGE("large", 3, 52, EnchMod.path("enchant/highlight_large"));

        private final String name;
        private final int widthInSlots;
        private final int widthInPixels;
        private final ResourceLocation highlightTexture;

        Type(String name, int widthInSlots, int widthInPixels, ResourceLocation highlightTexture) {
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