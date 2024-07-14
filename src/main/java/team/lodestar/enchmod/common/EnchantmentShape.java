package team.lodestar.enchmod.common;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantmentShape(ResourceKey<Enchantment> enchantment, Type shapeType) {

    public enum Type {
        SMALL(1), MEDIUM(2), LARGE(3);

        private final int width;

        Type(int width) {
            this.width = width;
        }

        public int getWidth() {
            return width;
        }
    }
}
