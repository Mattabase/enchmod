package team.lodestar.enchmod.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.client.tooltip.EnchantmentTooltipRenderer;

import java.util.List;

@Mixin(ClientHooks.class)
public class ClientHooksMixin {

    @Inject(method = "gatherTooltipComponentsFromElements", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
    private static void enchmod$cacheRenderedComponentWithWrap(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements, int mouseX, int screenWidth, int screenHeight, Font fallbackFont, CallbackInfoReturnable<List<ClientTooltipComponent>> cir, @Local(name = "font") Font font, @Local(name = "tooltipTextWidthF") int tooltipTextWidth) {
        cir.setReturnValue(EnchantmentTooltipRenderer.addToTooltip(stack, elements, cir.getReturnValue(), true, font, tooltipTextWidth));
    }
    @Inject(method = "gatherTooltipComponentsFromElements", at = @At(value = "RETURN", ordinal = 2), cancellable = true)
    private static void enchmod$cacheRenderedComponent(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements, int mouseX, int screenWidth, int screenHeight, Font fallbackFont, CallbackInfoReturnable<List<ClientTooltipComponent>> cir, @Local(name = "font") Font font, @Local(name = "tooltipTextWidthF") int tooltipTextWidth) {
        cir.setReturnValue(EnchantmentTooltipRenderer.addToTooltip(stack, elements, cir.getReturnValue(), false, font, tooltipTextWidth));
    }
}
