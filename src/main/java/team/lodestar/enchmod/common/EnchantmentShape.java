package team.lodestar.enchmod.common;

import net.minecraft.resources.ResourceLocation;

public record EnchantmentShape(Type shapeType, ResourceLocation icon) {

    public static int MAX_WIDTH = 3;

    public static Type getType(String name) {
        for (Type value : Type.values()) {
            if (value.name.equals(name)) {
                return value;
            }
        }
        return null;
    }

    public enum Type {
        SMALL("small", 1), MEDIUM("medium", 2), LARGE("large", 3);

        private final String name;
        private final int width;

        Type(String name, int width) {
            this.name = name;
            this.width = width;

        }

        public String getName() {
            return name;
        }

        public int getWidth() {
            return width;
        }
    }
}