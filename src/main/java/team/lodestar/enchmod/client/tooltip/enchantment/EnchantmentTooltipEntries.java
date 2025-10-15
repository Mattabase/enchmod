package team.lodestar.enchmod.client.tooltip.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;

import java.util.*;

public class EnchantmentTooltipEntries {
    private final List<EnchantmentTooltipEntry> tooltipEntries;

    public EnchantmentTooltipEntries(EnchantmentBrickDataComponent component, EnchantmentTooltipConfig config) {
        List<EnchantmentTooltipEntry> tooltipEntries = new ArrayList<>();
        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = component.getAllEnchantments();
        var holderlookup$provider = Minecraft.getInstance().level.registryAccess();
        var holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        //Adds enchantments in the order of the tooltip order tag
        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                tooltipEntries.add(new EnchantmentTooltipEntry(config, holder, i));
                enchantments.remove(holder, i);
            }
        }
        //Adds the remaining enchantments in brick order to the list
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            tooltipEntries.add(new EnchantmentTooltipEntry(config, holder, entry.getIntValue()));
        }

        this.tooltipEntries = Collections.unmodifiableList(tooltipEntries);
    }

    public List<EnchantmentTooltipEntry> getTooltipEntries() {
        return tooltipEntries;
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
     * Splits each effectType where necessary into several components spanning across several lines.
     * Designed to mimic the behavior of {@link net.neoforged.neoforge.client.ClientHooks#gatherTooltipComponentsFromElements} with Components instead
     *
     * @param tooltip The tooltip to split
     * @return The split tooltip
     */
    public static List<Component> splitComponent(List<Component> tooltip) {
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        int screenWidth = minecraft.screen.width;
        int mouseX = (int) (minecraft.mouseHandler.xpos() * (double) window.getGuiScaledWidth() / (double) window.getScreenWidth());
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
     * Trims a effectType to a specified text width
     *
     * @param component The effectType to trim
     * @param width     The limiting width
     * @return A list of components containing either the original effectType or a list of it in split form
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
            line.deleteCharAt(line.length() - 1); //Removes the last added space
            commitComponent(components, line, style);
        }
        return components;
    }

    private static void commitComponent(List<Component> components, StringBuilder line, Style style) {
        components.add(Component.literal(line.toString()).withStyle(style));
    }
}