package team.lodestar.enchmod.common.enchanting.value_display.data;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.value_display.helper.*;
import team.lodestar.enchmod.common.enchanting.value_display.reader.*;
import team.lodestar.lodestone.modules.toolkit.enchanting.*;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Optional;

public class EnchantmentModifierDataStack {

    protected final HashMap<Object, Float> baseValues;

    public EnchantmentModifierDataStack() {
        this.baseValues = new HashMap<>();
    }

    public Args createMethodArgs(ItemStack enchantedStack, ItemStack oldStack, ItemStack newStack) {
        return createMethodArgs(enchantedStack, oldStack, newStack, null);
    }

    public Args createMethodArgs(ItemStack enchantedStack, ItemStack oldStack, ItemStack newStack, @Nullable Holder<Enchantment> filter) {
        if (enchantedStack.isEmpty()) {
            enchantedStack = oldStack;
        }
        return new Args(this, enchantedStack, oldStack, newStack, filter);
    }

    public static class Args {

        protected final EnchantmentModifierDataStack dataStack;
        protected final ItemStack enchantedStack, oldStack, newStack;

        @Nullable
        protected final Holder<Enchantment> filter;

        public Args(EnchantmentModifierDataStack dataStack, ItemStack enchantedStack, ItemStack oldStack, ItemStack newStack, @Nullable Holder<Enchantment> filter) {
            this.dataStack = dataStack;
            this.enchantedStack = enchantedStack;
            this.oldStack = oldStack;
            this.newStack = newStack;
            this.filter = filter;
        }

        public Player getPlayer() {
            return Minecraft.getInstance().player;
        }

        public float getBaseValueOrDefault(LevelBasedValueReader reader) {
            float baseValue = reader.base();
            Optional<Holder<Attribute>> optional = reader.baseAttribute();
            if (optional.isPresent()) {
                baseValue = reader.type().apply(baseValue, getBaseValueOrDefault(optional.get()));
            }
            return getBaseValueOrDefault(reader.name(), baseValue);
        }

        public float getBaseValueOrDefault(DataComponentType<?> component) {
            float componentBase = EnchantmentValueDisplayHelper.getItemBaseValue(this, getEnchantedStack(), component);
            return getBaseValueOrDefault(component, componentBase);
        }

        public float getBaseValueOrDefault(Holder<Attribute> key) {
            float playerBase = (float) getPlayer().getAttributeBaseValue(key);
            float itemBase = LodestoneEnchantmentAttributeHelper.getBaseValue(getEnchantedStack().getAttributeModifiers(), playerBase, key);
            return getBaseValueOrDefault(key, itemBase);
        }

        public float getBaseValueOrDefault(Object key, float fallback) {
            return getBaseValues().getOrDefault(key, fallback);
        }

        public void setNewBaseValue(Object key, float value) {
            getBaseValues().put(key, value);
        }

        public HashMap<Object, Float> getBaseValues() {
            return dataStack.baseValues;
        }

        public ItemStack getEnchantedStack() {
            return enchantedStack;
        }

        public ItemStack getOldStack() {
            return oldStack;
        }

        public ItemStack getNewStack() {
            return newStack;
        }

        @Nullable
        public Holder<Enchantment> getFilter() {
            return filter;
        }
    }
}
