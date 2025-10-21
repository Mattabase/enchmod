package team.lodestar.enchmod.mixin;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentAttributeTweaks;

@Mixin(AttributeUtil.class)
public class AttributeUtilMixin {

    @WrapOperation(method = "applyModifierTooltips",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/util/AttributeUtil;getSortedModifiers(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlotGroup;)Lcom/google/common/collect/Multimap;"))
    private static Multimap<Holder<Attribute>, AttributeModifier> enchmod$addAttributeTooltips(ItemStack stack, EquipmentSlotGroup slot, Operation<Multimap<Holder<Attribute>, AttributeModifier>> original) {
        return EnchantmentAttributeTweaks.getModifiersForTooltip(original.call(stack, slot), stack, slot);
    }

    @WrapOperation(method = "applyTextFor",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/Attribute;getBaseId()Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation enchmod$markAttributeAsBase(Attribute instance, Operation<ResourceLocation> original) {
        var id = EnchantmentAttributeTweaks.getBaseId(instance);
        if (id != null) {
            return id;
        }
        return original.call(instance);
    }
}
