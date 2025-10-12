package team.lodestar.enchmod.mixin;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.core.handlers.WindUpHandler;
import team.lodestar.enchmod.registry.ModDataComponents;

import javax.annotation.*;
import java.util.function.*;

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

    /**
     * @author SammySemicolon
     * @reason Instead of the game using the regular enchantments effectType, we redirect it to our own
     */
    @ModifyArg(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V", ordinal = 3))
    public DataComponentType<?> enchMod$replaceEnchantmentsTooltip(DataComponentType<?> component) {
        return ModDataComponents.ENCHANTMENT_BRICKS.get();
    }

    /**
     * @author SammySemicolon
     * @reason Stored Enchantments as a concept is no longer relevant, just to prevent edge cases we'll be removing them from tooltip rendering
     */
    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private void enchMod$replaceEnchantmentsTooltip(DataComponentType<?> component, Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag, CallbackInfo ci)  {
        if (component.equals(DataComponents.STORED_ENCHANTMENTS)) {
            ci.cancel();
        }
    }

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void enchMod$inventoryTick(Level level, Entity entity, int inventorySlot, boolean isCurrentItem, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            ItemStack stack = (ItemStack) (Object) this;
            WindUpHandler.handleTick(serverLevel, entity, stack);
        }
    }
}
