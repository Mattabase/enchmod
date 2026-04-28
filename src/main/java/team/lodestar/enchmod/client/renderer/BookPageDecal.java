package team.lodestar.enchmod.client.renderer;

import net.minecraft.resources.ResourceLocation;

public class BookPageDecal {
    private final ResourceLocation texture;
    private final int slot;
    private final int width;
    private final int height;
    private final int spriteWidth;
    private final int spriteHeight;
    private final int uOffset;
    private final int vOffset;
    private final int localXOffset;
    private final int localYOffset;

    public BookPageDecal(ResourceLocation texture, int slot, int width, int height, int spriteWidth, int spriteHeight, int uOffset, int vOffset) {
        this(texture, slot, width, height, spriteWidth, spriteHeight, uOffset, vOffset, 0, 0);
    }

    public BookPageDecal(ResourceLocation texture, int slot, int width, int height, int spriteWidth, int spriteHeight, int uOffset, int vOffset, int localXOffset, int localYOffset) {
        this.texture = texture;
        this.slot = slot;
        this.width = width;
        this.height = height;
        this.spriteWidth = spriteWidth;
        this.spriteHeight = spriteHeight;
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.localXOffset = localXOffset;
        this.localYOffset = localYOffset;
    }

    public static BookPageDecal full(ResourceLocation texture, int slot, int width, int height) {
        return new BookPageDecal(texture, slot, width, height, width, height, 0, 0);
    }

    public ResourceLocation texture() {
        return texture;
    }

    public int slot() {
        return slot;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int spriteWidth() {
        return spriteWidth;
    }

    public int spriteHeight() {
        return spriteHeight;
    }

    public int uOffset() {
        return uOffset;
    }

    public int vOffset() {
        return vOffset;
    }

    public int localXOffset() {
        return localXOffset;
    }

    public int localYOffset() {
        return localYOffset;
    }
}