package team.lodestar.enchmod.common.enchant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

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

    public enum Type implements StringRepresentable {
        SMALL("small", 1, 16), MEDIUM("medium", 2, 34), LARGE("large", 3, 52);

        private final String name;
        private final int widthInSlots;
        private final int widthInPixels;

        Type(String name, int widthInSlots, int widthInPixels) {
            this.name = name;
            this.widthInSlots = widthInSlots;
            this.widthInPixels = widthInPixels;
        }

        public int getWidthInSlots() {
            return widthInSlots;
        }

        public int getWidthInPixels() {
            return widthInPixels;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}