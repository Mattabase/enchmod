package team.lodestar.enchmod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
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
import team.lodestar.enchmod.client.tooltip.EnchantmentTooltipDataCache;

import java.util.List;

@Mixin(ClientHooks.class)
public class ClientHooksMixin {

    @Inject(method = "gatherTooltipComponentsFromElements", at = @At("HEAD"))
    private static void enchmod$cacheRenderedItem(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements, int mouseX, int screenWidth, int screenHeight, Font fallbackFont, CallbackInfoReturnable<List<ClientTooltipComponent>> cir) {
        EnchantmentTooltipDataCache.cacheStack(stack);
    }
    @Inject(method = "gatherTooltipComponentsFromElements", at = @At("RETURN"))
    private static void enchmod$cacheRenderedComponent(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements, int mouseX, int screenWidth, int screenHeight, Font fallbackFont, CallbackInfoReturnable<List<ClientTooltipComponent>> cir) {
        List<ClientTooltipComponent> returnValue = cir.getReturnValue();
        EnchantmentTooltipDataCache.cacheTooltipComponent(returnValue);
    }
}
