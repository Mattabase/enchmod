package team.lodestar.enchmod.mixin.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;

@Mixin(Gui.class)
public class GuiMixin {

    @Shadow
    private ItemStack lastToolHighlight;

    @Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHighlightTip(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;"), locals = LocalCapture.CAPTURE_FAILSOFT)
    public void enchmod$renderSelectedEnchantedItem(GuiGraphics guiGraphics, int yShift, CallbackInfo ci, MutableComponent mutablecomponent) {
        EnchantmentComponentHandler.handleRomanNumeralAddition(mutablecomponent, this.lastToolHighlight);
    }
}
