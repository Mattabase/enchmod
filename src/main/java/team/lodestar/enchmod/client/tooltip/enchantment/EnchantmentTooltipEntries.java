package team.lodestar.enchmod.client.tooltip.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;

import java.util.*;

public class EnchantmentTooltipEntries {
    private final WaywardItemEnchantmentsDataComponent component;
    private final List<EnchantmentTooltipEntry> tooltipEntries;

    public EnchantmentTooltipEntries(WaywardItemEnchantmentsDataComponent component, EnchantmentTooltipConfig config) {
        this.component = component;
        var tooltipEntries = new ArrayList<EnchantmentTooltipEntry>();
        var enchantments = component.getAllEnchantments();
        var visibleEnchantments = component.getVisibleEnchantments();
        var holderlookup$provider = Minecraft.getInstance().level.registryAccess();
        var holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        //Adds enchantments in the order of the tooltip order tag
        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                boolean visible = visibleEnchantments.containsKey(holder);

                if (config.getDisplayLimit() != null) {
                    if (!holder.equals(config.getDisplayLimit())) {
                        visible = false;
                    }
                }
                tooltipEntries.add(new EnchantmentTooltipEntry(config, holder, i, visible));
                enchantments.remove(holder, i);
            }
        }
        //Adds the remaining enchantments in brick order to the list
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            var holder = entry.getKey();
            boolean visible = visibleEnchantments.containsKey(holder);
            if (config.getDisplayLimit() != null) {
                if (!holder.equals(config.getDisplayLimit())) {
                    visible = false;
                }
            }
            tooltipEntries.add(new EnchantmentTooltipEntry(config, holder, entry.getIntValue(), visible));
        }

        this.tooltipEntries = Collections.unmodifiableList(tooltipEntries);
    }

    public List<EnchantmentTooltipEntry> getTooltipEntries() {
        return tooltipEntries;
    }

    @SuppressWarnings("unchecked")
    public static <T> HolderSet<T> getTagOrEmpty(@Nullable HolderLookup.@Nullable Provider provider, ResourceKey<Registry<T>> registryKey, TagKey<T> tag) {
        if (provider != null) {
            var optional = provider.lookupOrThrow(registryKey).get(tag);
            if (optional.isPresent()) {
                return optional.get();
            }
        }

        return HolderSet.direct(new Holder[0]);
    }
}