package team.lodestar.enchmod.client.tooltip.enchantment;

import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.lodestone.registry.common.tag.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentTooltipRenderer {

    private static final Component EMPTY = Component.translatable("enchmod.container.empty_tome").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);

    public static void renderTooltip(GuiGraphics guiGraphics, ItemStack stack, int x, int y, EnchantmentTooltipType type) {
        renderTooltip(guiGraphics, stack, x, y, type, null);
    }

    public static void renderTooltip(GuiGraphics guiGraphics, ItemStack stack, int x, int y, EnchantmentTooltipType type, @Nullable Consumer<EnchantmentTooltipConfig> modifier) {
        Font font = Minecraft.getInstance().font;
        EnchantmentTooltipConfig config = type.createConfig(modifier);
        EnchantmentTooltipConfig.cacheTooltipConfig(config);
        guiGraphics.renderTooltip(font, stack, x, y);
    }

    @ApiStatus.Internal
    public static List<ClientTooltipComponent> addToTooltip(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements, List<ClientTooltipComponent> components, int mouseX, int screenWidth, Font font, RenderTooltipEvent.GatherComponents event) {
        EnchantmentBrickDataComponent component = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
        if (component != null) {
            ArrayList<ClientTooltipComponent> toAdd = new ArrayList<>();
            var config = EnchantmentTooltipConfig.getCachedTooltipConfig();
            var tooltipComponent = new ItemEnchantmentBricksTooltipComponent(component, config);
            var tooltip = EnchantmentTooltipHelper.createTooltip(tooltipComponent, config, stack);
            toAdd.add(tooltipComponent);

            boolean needsWrap = false;
            int tooltipTextWidth = tooltip.stream()
                    .mapToInt(either -> either.map(font::width, c -> 0))
                    .max()
                    .orElse(0);

            int tooltipX = mouseX + 12;
            if (tooltipX + tooltipTextWidth + 4 > screenWidth) {
                tooltipX = mouseX - 16 - tooltipTextWidth;
                if (tooltipX < 4) // if the tooltip doesn't fit on the screen
                {
                    if (mouseX > screenWidth / 2)
                        tooltipTextWidth = mouseX - 12 - 8;
                    else
                        tooltipTextWidth = screenWidth - 16 - mouseX;
                    needsWrap = true;
                }
            }

            if (event.getMaxWidth() > 0 && tooltipTextWidth > event.getMaxWidth()) {
                tooltipTextWidth = event.getMaxWidth();
                needsWrap = true;
            }

            int tooltipTextWidthF = tooltipTextWidth;

            if (needsWrap) {
                toAdd.addAll(tooltip.stream()
                        .flatMap(either -> either.map(
                                text -> splitLine(text, font, tooltipTextWidthF),
                                Stream::of))
                        .toList());
            }
            else {
                for (Either<Component, ClientTooltipComponent> either : tooltip) {
                    either.ifLeft(e -> toAdd.add(new ClientTextTooltip(e.getVisualOrderText())));
                    either.ifRight(toAdd::add);
                }
            }
            boolean isHolder = stack.is(LodestoneItemTags.ENCHANTMENT_HOLDER);
            if (isHolder) {
                EnchantmentTooltipConfig.cacheTooltipConfig(EnchantmentTooltipType.ENCHANTMENT_HOLDER.createConfig(c -> c.withFallback(EMPTY)));
            }
            else {
                EnchantmentTooltipConfig.cacheTooltipConfig(EnchantmentTooltipType.ENCHANTED_ITEM.createConfig());
            }
            var mutable = new ArrayList<>(components);
            if (config.shouldReplaceTooltip()) {
                mutable = toAdd;
            }
            else {
                int index = figureOutOffset(elements);
                mutable.addAll(index, toAdd);
            }
            return Collections.unmodifiableList(mutable);
        }
        return Collections.unmodifiableList(components);
    }

    /**
     * Figures out where the "real" tooltip starts, any item can sometimes show any number of creative groups.
     * @param elements the tooltip as it's being compiled.
     * @return The index where we will start adding our custom text components.
     */
    private static int figureOutOffset(List<Either<FormattedText, TooltipComponent>> elements) {
        AtomicInteger index = new AtomicInteger(1);
        for (Either<FormattedText, TooltipComponent> tooltipElement : elements) {
            tooltipElement.left().ifPresent(text -> {
                if (text instanceof MutableComponent maybeGroupComponent) {
                    if (maybeGroupComponent.getContents() instanceof TranslatableContents translatableContents) {
                        if (translatableContents.getKey().contains("itemGroup")) {
                            index.getAndIncrement();
                        }
                    }
                }
            });
        }
        return index.get();
    }

    private static Stream<ClientTooltipComponent> splitLine(FormattedText text, Font font, int maxWidth) {
        if (text instanceof Component component && component.getString().isEmpty()) {
            return Stream.of(component.getVisualOrderText()).map(ClientTooltipComponent::create);
        }
        return font.split(text, maxWidth).stream().map(ClientTooltipComponent::create);
    }
}
