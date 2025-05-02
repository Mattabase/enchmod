package team.lodestar.enchmod.mixin;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.registry.ModDataComponents;

import javax.annotation.*;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Shadow public abstract DataComponentMap getComponents();

    @Shadow @Nullable public abstract <T> T set(DataComponentType<? super T> component, @org.jetbrains.annotations.Nullable T value);

    /**
     * @author Trivaxy
     * @reason This mod replaces the existing enchanting system, now enchantments depend solely on bricks
     */
    @Overwrite
    public boolean isEnchanted() {
        return getComponents().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY).hasEnchantments();
    }

    /**
     * @author SammySemicolon
     * @reason This mod replaces the existing enchanting system, as such we redirect any applied enchantment to our brick system
     */
    @Overwrite
    public void enchant(Holder<Enchantment> enchantment, int level) {
        var component = getComponents().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY);
        component = component.forceAddBrick(EnchantmentBrick.getEnchantmentBrick(enchantment), level);
        set(ModDataComponents.ENCHANTMENT_BRICKS.get(), component);
    }
}
