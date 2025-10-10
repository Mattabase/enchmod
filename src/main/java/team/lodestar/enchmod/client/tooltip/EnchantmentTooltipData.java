package team.lodestar.enchmod.client.tooltip;

import com.mojang.blaze3d.platform.Window;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentCategory;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class EnchantmentTooltipData {
    private final List<EnchantmentTooltipEntry> tooltipEntries;
    private final Object2IntArrayMap<EnchantmentTooltipEntry> tooltipIndices = new Object2IntArrayMap<>();

    public EnchantmentTooltipData(EnchantmentBrickDataComponent component) {
        List<EnchantmentTooltipData.EnchantmentTooltipEntry> tooltipEntries = new ArrayList<>();
        var bricks = component.getEnchantmentBricks();

        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
        for (EnchantmentBrick brick : bricks) {
            enchantments.addTo(brick.enchantment(), 1);
        }
        var holderlookup$provider = Minecraft.getInstance().level.registryAccess();
        var holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        //Adds enchantments in the order of the tooltip order tag
        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                tooltipEntries.add(new EnchantmentTooltipData.EnchantmentTooltipEntry(holder, i));
                enchantments.remove(holder, i);
            }
        }
        //Adds the remaining enchantments in brick order to the list
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            tooltipEntries.add(new EnchantmentTooltipData.EnchantmentTooltipEntry(holder, entry.getIntValue()));
        }
        this.tooltipEntries = Collections.unmodifiableList(tooltipEntries);
    }

    public List<EnchantmentTooltipEntry> getTooltipEntries() {
        return tooltipEntries;
    }

    /**
     * Finds the y index of each tooltip entry used by our enchantments.
     * These are needed to properly orient the
     * @param tooltip The components that make up an item's tooltip that's set out to be rendered
     */
    protected void figureOutTooltipIndices(List<Component> tooltip) {
        var splitTooltip = splitComponent(tooltip);
        for (EnchantmentTooltipEntry tooltipEntry : tooltipEntries) {
            for (int i = 0; i < splitTooltip.size(); i++) {
                //The components we are adding to the tooltip are entirely based on the sourced text from our tooltip entries
                //By all means they are the same object, allowing us to search through the tooltip and figure out where we need to draw our category info
                var sourcedText = tooltipEntry.text;
                String string = splitTooltip.get(i).getString();
                String string1 = sourcedText.getString();
                if (string.equals(string1)) {
                    addTooltipIndex(tooltipEntry, i-1);
                    break;
                }
            }
        }
    }

    private void addTooltipIndex(EnchantmentTooltipEntry entry, int index) {
        tooltipIndices.put(entry, index);
    }

    public int getTooltipIndex(EnchantmentTooltipEntry entry, int fallback) {
        return tooltipIndices.containsKey(entry) ? tooltipIndices.getInt(entry) : fallback;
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

    /**
     * Splits each component where necessary into several components spanning across several lines.
     * Designed to mimic the behavior of {@link net.neoforged.neoforge.client.ClientHooks#gatherTooltipComponentsFromElements} with Components instead
     * @param tooltip The tooltip to split
     * @return The split tooltip
     */
    public static List<Component> splitComponent(List<Component> tooltip) {
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        int screenWidth = minecraft.screen.width;
        int mouseX = (int)(minecraft.mouseHandler.xpos() * (double) window.getGuiScaledWidth() / (double) window.getScreenWidth());
        Font font = minecraft.font;

        boolean needsWrap = false;
        int width = tooltip.stream()
                .mapToInt(font::width)
                .max()
                .orElse(0);
        int tooltipX = mouseX + 12;
        if (tooltipX + width + 4 > screenWidth) {
            tooltipX = mouseX - 16 - width;
            if (tooltipX < 4) // if the tooltip doesn't fit on the screen
            {
                if (mouseX > screenWidth / 2)
                    width = mouseX - 12 - 8;
                else
                    width = screenWidth - 16 - mouseX;
                needsWrap = true;
            }
        }

        int fWidth = width;
        if (needsWrap) {
            return tooltip.stream().map(e -> splitComponent(e, fWidth)).flatMap(Collection::stream).toList();
        }
        return tooltip;
    }

    /**
     * Trims a component to a specified text width
     * @param component The component to trim
     * @param width The limiting width
     * @return A list of components containing either the original component or a list of it in split form
     */
    public static List<Component> splitComponent(Component component, int width) {
        Font font = Minecraft.getInstance().font;
        String text = component.getString() + "\n";
        Style style = component.getStyle();
        List<Component> components = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char chr = text.charAt(i);
            if (chr == ' ' || chr == '\n') {
                if (!word.isEmpty()) {
                    if (font.width(line.toString()) + font.width(word.toString()) > width) {
                        commitComponent(components, line, style);
                        line = new StringBuilder();
                    }
                    line.append(word).append(' ');
                    word = new StringBuilder();
                }
                continue;
            }
            word.append(chr);
        }
        if (!line.isEmpty()) {
            line.deleteCharAt(line.length()-1); //Removes the last added space
            commitComponent(components, line, style);
        }
        return components;
    }

    private static void commitComponent(List<Component> components, StringBuilder line, Style style) {
        components.add(Component.literal(line.toString()).withStyle(style));
    }

    public record EnchantmentTooltipEntry(Holder<Enchantment> enchantment, int level, Component text, Component description,
                                          List<EnchantmentCategory> categories) {

        public EnchantmentTooltipEntry(Holder<Enchantment> enchantment, int level) {
            this(enchantment, level,
                    Enchantment.getFullname(enchantment, level),
                    EnchantmentBrick.getEnchantmentDescription(enchantment),
                    EnchantmentCategory.getCategories(enchantment.value()));
        }

        public void addToTooltip(Consumer<Component> tooltipAdder, boolean isHolder) {
            tooltipAdder.accept(text());
            if (Screen.hasShiftDown()) {
                if (isHolder) {
                    tooltipAdder.accept(description());
                }
            }
        }

        public boolean shouldTrim() {
            if (Screen.hasShiftDown()) {
                return false;
            }
            return categories.size() >= 8;
        }
        public List<EnchantmentCategory> trimCategories() {
            var level = Minecraft.getInstance().level;
            int size = categories.size();
            List<EnchantmentCategory> trimmed = new ArrayList<>(4);
            int startingIndex = (int) ((level.getGameTime() / 30L) % size);
            for (int i = 0; i < 4; i++) {
                int wrapped = (startingIndex + i) % size;
                trimmed.add(categories().get(wrapped));
            }
            return trimmed;
        }
    }
}
