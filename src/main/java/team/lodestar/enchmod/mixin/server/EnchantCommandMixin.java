package team.lodestar.enchmod.mixin.server;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.server.commands.EnchantCommand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;

@Mixin(EnchantCommand.class)
public class EnchantCommandMixin {

    @Unique
    private static Holder<Enchantment> enchmod$converted;

    @WrapOperation(method = "enchant", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;supportsEnchantment(Lnet/minecraft/core/Holder;)Z"))
    private static boolean enchmod$checkForAppropriateConversion(ItemStack stack, Holder<Enchantment> holder, Operation<Boolean> original) {
        var success = original.call(stack, holder);
        if (!success) {
            var conversion = EnchantmentConversion.tryFindAppropriateEnchantment(stack, holder);
            if (conversion.isPresent()) {
                enchmod$converted = conversion.get();
                return true;
            }
        }
        return success;
    }

    @ModifyArg(method = "enchant", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;enchant(Lnet/minecraft/core/Holder;I)V"))
    private static Holder<Enchantment> enchmod$useConversionsForEnchanting(Holder<Enchantment> enchantment) {
        if (enchmod$converted != null) {
            Holder<Enchantment> cache = enchmod$converted;
            enchmod$converted = null;
            EnchMod.LOGGER.info("Substituting Enchantment: {} for: {}", enchantment.getKey().location(), cache.getKey().location());
            return cache;
        }
        return enchantment;
    }
}
