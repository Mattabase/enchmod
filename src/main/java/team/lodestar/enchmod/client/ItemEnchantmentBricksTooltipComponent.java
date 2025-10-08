package team.lodestar.enchmod.client;

import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.client.event.*;
import org.jetbrains.annotations.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.registry.ModTags;

import java.lang.Math;
import java.util.*;
import java.util.function.*;

public class ItemEnchantmentBricksTooltipComponent implements ClientTooltipComponent {

    private final EnchantmentBrickDataComponent enchantmentBrickDataComponent;

    private static ItemStack tooltipStackCache = ItemStack.EMPTY;
    private static GuiGraphics guiGraphicsCache;

    private static final ResourceLocation NOTCH_EMPTY = EnchMod.path("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.path("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.path("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.path("notch_cursed_filled");
    private static final int NOTCH_SIZE = 4;
    private static final int NOTCH_PADDING = 1;
    private static final int CATEGORY_SIZE = 8;
    private static final int CATEGORY_PADDING = 1;
    private static final int CATEGORY_OFFSET = 4;

    public ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent enchantmentBrickDataComponent) {
        this.enchantmentBrickDataComponent = enchantmentBrickDataComponent;
    }

    public static void renderTooltipEarly(RenderTooltipEvent.Pre event) {
        tooltipStackCache = event.getItemStack();
        guiGraphicsCache = event.getGraphics();
    }

    public static void addToTooltip(EnchantmentBrickDataComponent component, Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        HolderLookup.Provider holderlookup$provider = context.registries();
        HolderSet<Enchantment> holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();

        for (EnchantmentBrick brick : component.getEnchantmentBricks()) {
            enchantments.addTo(brick.enchantment(), 1);
        }

        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                tooltipAdder.accept(Enchantment.getFullname(holder, i));
                if (tooltipStackCache.is(ModTags.ItemTags.ENCHANTMENT_HOLDER)) {
                    tooltipAdder.accept(EnchantmentBrick.getEnchantmentDescription(holder));
                }
            }
        }

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            Holder<Enchantment> holder1 = entry.getKey();
            if (!holderset.contains(holder1)) {
                tooltipAdder.accept(Enchantment.getFullname(entry.getKey(), entry.getIntValue()));
                if (tooltipStackCache.is(ModTags.ItemTags.ENCHANTMENT_HOLDER)) {
                    tooltipAdder.accept(EnchantmentBrick.getEnchantmentDescription(entry.getKey()));
                }
            }
        }
    }

    @Override
    public int getWidth(Font pFont) {
        int notches = isHolder() ? 0 : (NOTCH_SIZE + NOTCH_PADDING) * enchantmentBrickDataComponent.getTotalCapacity();
        int categories = 0;
        if (isHolder()) {
            for (CategoryTooltipData tooltipData : getTooltipData()) {
                int size = pFont.width(tooltipData.text) + (CATEGORY_SIZE + CATEGORY_PADDING) * tooltipData.categories.size();
                if (categories < size) {
                    categories = size;
                }
            }
        }
        return Math.max(notches, categories + 2);
    }

    @Override
    public int getHeight() {
        return isHolder() ? 0 : NOTCH_SIZE + 5;
    }

    @Override
    public void renderImage(Font font, int pX, int pY, GuiGraphics pGuiGraphics) {
        if (isHolder()) {
            var data = getTooltipData();
            for (int i = 0; i < data.size(); i++) {
                CategoryTooltipData tooltipData = data.get(i);
                int start = pX + font.width(tooltipData.text) + CATEGORY_OFFSET;
                for (int j = 0; j < tooltipData.categories.size(); j++) {
                    EnchantmentCategory category = tooltipData.categories.get(j);
                    int x = start + j * (CATEGORY_SIZE + CATEGORY_PADDING);
                    int y = pY + i * (font.lineHeight + 1);
                    ResourceLocation texture = category.getTexture();
                    pGuiGraphics.blitSprite(texture, x, y, CATEGORY_SIZE, CATEGORY_SIZE);
                }
            }
            return;
        }

        int regularNotches = enchantmentBrickDataComponent.getEnchantmentCapacity();
        int totalNotches = enchantmentBrickDataComponent.getTotalCapacity();
        for (int i = 0; i < totalNotches; i++) {
            int x = pX + i * (NOTCH_SIZE + NOTCH_PADDING);
            ResourceLocation texture;
            if (i >= regularNotches) {
                texture = (i-regularNotches) < enchantmentBrickDataComponent.getOccupiedCursedSlotCount() ? NOTCH_CURSED_FILLED : NOTCH_CURSED_EMPTY;
            } else {
                texture = i < enchantmentBrickDataComponent.getOccupiedEnchantmentSlotCount() ? NOTCH_FILLED : NOTCH_EMPTY;
            }
            pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> HolderSet<T> getTagOrEmpty(@Nullable HolderLookup.@Nullable Provider provider, ResourceKey<Registry<T>> registryKey, TagKey<T> tag) {
        if (provider != null) {
            Optional<HolderSet.Named<T>> optional = provider.lookupOrThrow(registryKey).get(tag);
            if (optional.isPresent()) {
                return optional.get();
            }
        }

        return HolderSet.direct(new Holder[0]);
    }

    public List<CategoryTooltipData> getTooltipData() {
        List<CategoryTooltipData> infoList = new ArrayList<>();
        var entries = enchantmentBrickDataComponent.getEnchantmentBricks();

        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
        for (EnchantmentBrick brick : entries) {
            enchantments.addTo(brick.enchantment(), 1);
        }
        var holderlookup$provider = Minecraft.getInstance().level.registryAccess();
        var holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        //Adds enchantments in the order of the tooltip order tag
        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                infoList.add(new CategoryTooltipData(holder, i));
                enchantments.remove(holder, i);
            }
        }
        //Adds the remaining enchantments in brick order to the list
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            infoList.add(new CategoryTooltipData(holder, entry.getIntValue()));
        }
        return infoList;
    }

    public boolean isHolder() {
        return tooltipStackCache.is(ModTags.ItemTags.ENCHANTMENT_HOLDER);
    }

    public record CategoryTooltipData(Holder<Enchantment> enchantment, int level, Component text, List<EnchantmentCategory> categories) {

        public CategoryTooltipData(Holder<Enchantment> enchantment, int level) {
            this(enchantment, level, Enchantment.getFullname(enchantment, level), EnchantmentCategory.getCategories(enchantment.value()));
        }
    }
}