package team.lodestar.enchmod.mixin;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.core.handlers.WindUpHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModDataComponents;

import javax.annotation.*;
import java.awt.*;
import java.util.List;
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
        return getComponents().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY).hasEnchantments();
    }

    /**
     * @author SammySemicolon
     * @reason This mod replaces the existing enchanting system, as such we redirect any applied enchantment to our brick system
     */
    @Overwrite
    public void enchant(Holder<Enchantment> enchantment, int level) {
        ItemStack stack = (ItemStack) ((Object)this);
        WaywardItemEnchantmentsDataComponent.redirectEnchanting(stack, enchantment, level);
    }

    /**
     * @author SammySemicolon
     * @reason Instead of the game using the regular enchantments effectType, we redirect it to our own
     */
    @ModifyArg(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V", ordinal = 3))
    public DataComponentType<?> enchmod$replaceEnchantmentsTooltip(DataComponentType<?> component) {
        return ModDataComponents.ENCHANTMENT_BRICKS.get();
    }

    /**
     * @author SammySemicolon
     * @reason Stored Enchantments as a concept is no longer relevant, just to prevent edge cases we'll be removing them from tooltip rendering
     */
    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private void enchmod$replaceEnchantmentsTooltip(DataComponentType<?> component, Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag, CallbackInfo ci)  {
        if (component.equals(DataComponents.STORED_ENCHANTMENTS)) {
            ci.cancel();
        }
    }

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void enchmod$inventoryTick(Level level, Entity entity, int inventorySlot, boolean isCurrentItem, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            ItemStack stack = (ItemStack) (Object) this;
            WindUpHandler.handleTick(serverLevel, entity, stack);
        }
    }

    /**
     * @author Uraneptus
     * @reason We don't want enchanted items to have the UNCOMMON rarity by default and instead use the rarity we set in EnchantmentComponentHandler.
     */
    @Inject(method = "getRarity()Lnet/minecraft/world/item/Rarity;", at = @At("HEAD"), cancellable = true)
    public void enchmod$removeRarityForEnchanted(CallbackInfoReturnable<Rarity> cir) {
        if (this.isEnchanted()) {
            Rarity rarity = this.getComponents().getOrDefault(DataComponents.RARITY, Rarity.COMMON);
            cir.setReturnValue(rarity);
        }
    }

    /**
     * @author Uraneptus
     * @reason This simply adds the roman numerals to the item name in the tooltip.
     */
    @Inject(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0), locals = LocalCapture.CAPTURE_FAILSOFT)
    public void enchmod$addRomanNumeralToName(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir, List list, MutableComponent mutablecomponent) {
        EnchantmentComponentHandler.handleRomanNumeralAddition(mutablecomponent, (ItemStack)(Object)this);
        //TODO: apply enchanting glint to item name (as a test)
    }

    @Inject(method = "getTooltipLines", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
    public void waywardAttributes$removeVanillaDurabilityTooltip(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
        cir.setReturnValue(EnchantmentComponentHandler.modifyAttributeColorForRarity(cir.getReturnValue(), (ItemStack)(Object)this, tooltipFlag));
    }
}
