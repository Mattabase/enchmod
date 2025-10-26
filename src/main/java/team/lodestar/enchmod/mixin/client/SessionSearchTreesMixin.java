package team.lodestar.enchmod.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;

import java.util.List;

@Mixin(SessionSearchTrees.class)
public class SessionSearchTreesMixin {

    @WrapOperation(method = "lambda$getTooltipLines$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;"))
    private static List<Component> enchmod$addEnchantmentsToSearchTrees(ItemStack stack, Item.TooltipContext context, Player player, TooltipFlag tooltipFlag, Operation<List<Component>> original) {
        List<Component> result = original.call(stack, context, player, tooltipFlag);
        return EnchantmentTooltipHelper.createTooltip(result, stack);
    }
}
