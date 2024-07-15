package team.lodestar.enchmod.common;

import net.minecraft.resources.ResourceLocation;

public record EnchantmentShape(Type shapeType, ResourceLocation icon) {

    public static int MAX_WIDTH = 3;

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
