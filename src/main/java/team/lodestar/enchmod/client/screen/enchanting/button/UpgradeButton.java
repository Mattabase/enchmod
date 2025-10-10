package team.lodestar.enchmod.client.screen.enchanting.button;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class UpgradeButton extends ImageButton {
    private final NewEnchantingTableScreen screen;

    private static final DecimalFormat FORMAT = new DecimalFormat("0.#");

    public static final String UPGRADE = "enchmod.container.enchant.upgrade";
    public static final String MAGIC_CAPACITY = "enchmod.container.enchant.upgrade.magic_capacity";
    public static final String DURABILITY = "enchmod.container.enchant.upgrade.durability";
    public static final String DAMAGE = "enchmod.container.enchant.upgrade.damage";
    public static final String EFFICIENCY = "enchmod.container.enchant.upgrade.efficiency";

    private static final Component HEADER = Component.translatable(UPGRADE).withStyle(ChatFormatting.YELLOW);

    public UpgradeButton(NewEnchantingTableScreen screen, int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress) {
        super(x, y, width, height, sprites, onPress);
        this.screen = screen;
    }
    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        if (isHovered()) {
            var menu = screen.getMenu();
            var oldStack = menu.getEnchantItemSlot().getItem();
            var component = oldStack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
            var newStack = oldStack.copy();
            newStack.set(ModDataComponents.ENCHANTMENT_BRICKS, component.increaseCapacity(false, 1).applyBoons(oldStack));
            int capacity = component.getEnchantmentCapacity();
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(HEADER);
            addChangeComponent(tooltip, MAGIC_CAPACITY, capacity, capacity +1);
            addComponentValueChangeTooltip(tooltip, DURABILITY, oldStack, newStack, EnchantmentEffectComponents.ITEM_DAMAGE);
            addAttributeChangeTooltip(tooltip, DAMAGE, oldStack, newStack, Attributes.ATTACK_DAMAGE);
            addAttributeChangeTooltip(tooltip, EFFICIENCY, oldStack, newStack, Attributes.MINING_EFFICIENCY);

            screen.renderTooltip(guiGraphics, tooltip, mouseX, mouseY);
        }
    }

    public void addComponentValueChangeTooltip(Collection<Component> tooltip, String type, ItemStack oldStack, ItemStack newStack, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> targetComponent) {
        float oldValue = FakeLootContext.getFakeAsFuckComponentValue(oldStack, targetComponent);
        float newValue = FakeLootContext.getFakeAsFuckComponentValue(newStack, targetComponent);
        if (oldValue != newValue) {
            addChangeComponent(tooltip, type, oldValue, newValue);
        }
    }

    public void addAttributeChangeTooltip(Collection<Component> tooltip, String type, ItemStack oldStack, ItemStack newStack, Holder<Attribute> targetAttribute) {
        float oldValue = getAttributeValue(oldStack, targetAttribute);
        float newValue = getAttributeValue(newStack, targetAttribute);
        if (oldValue != newValue) {
            addChangeComponent(tooltip, type, oldValue, newValue);
        }
    }

    public float getAttributeValue(ItemStack stack, Holder<Attribute> targetAttribute) {
        MutableFloat mutable = new MutableFloat();
        forEachModifier(stack, (attribute, value) -> {
            if (targetAttribute.equals(attribute)) {
                mutable.add(value);
            }
        });
        return mutable.getValue();
    }

    public void addChangeComponent(Collection<Component> tooltip, String type, float oldValue, float newValue) {
        var left = Component.literal(FORMAT.format(oldValue)).withStyle(ChatFormatting.GRAY);
        var right = Component.literal(FORMAT.format(newValue)).withStyle(ChatFormatting.GRAY);
        var component = Component.translatable(type, left, right).withStyle(ChatFormatting.DARK_GRAY);
        tooltip.add(component);
    }

    public static void forEachModifier(ItemStack stack, BiConsumer<Holder<Attribute>, Float> action) {
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(effect -> {
            action.accept(effect.attribute(), effect.amount().calculate(level));
        }));
    }
}
