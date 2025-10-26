package team.lodestar.enchmod.common.enchanting.effects.generic;

import com.google.common.collect.HashMultimap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

/**
 * @author SammySemicolon
 * This is a copy of {@link net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect} that adds the attributes to the item's slot group, as opposed to a generic one
 * The only difference is that the attribute gets added to the "When on X:" tooltip effectType as opposed to the "When Worn:" one
 */
public record SlotBasedEnchantmentAttributeEffect(ResourceLocation id, Holder<Attribute> attribute, LevelBasedValue amount, AttributeModifier.Operation operation)
    implements EnchantmentLocationBasedEffect {
    public static final MapCodec<SlotBasedEnchantmentAttributeEffect> CODEC = RecordCodecBuilder.mapCodec(
            obj -> obj.group(
                            ResourceLocation.CODEC.fieldOf("id").forGetter(SlotBasedEnchantmentAttributeEffect::id),
                            Attribute.CODEC.fieldOf("attribute").forGetter(SlotBasedEnchantmentAttributeEffect::attribute),
                            LevelBasedValue.CODEC.fieldOf("amount").forGetter(SlotBasedEnchantmentAttributeEffect::amount),
                            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(SlotBasedEnchantmentAttributeEffect::operation)
                    )
                    .apply(obj, SlotBasedEnchantmentAttributeEffect::new)
    );

    public static void modifyAttributes(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (stack.is(ModTags.ItemTags.ENCHANTMENT_HOLDER)) {
            return;
        }
        EnchantmentHelper.runIterationOnItem(stack, (holder, level) -> {
            var enchantment = holder.value();
            enchantment.getEffects(ModEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get()).forEach((effect) -> {
                EquipmentSlot equipmentSlot = stack.getEquipmentSlot();
                if (equipmentSlot == null) {
                    if (stack.getItem() instanceof ArmorItem armorItem) {
                        equipmentSlot = armorItem.getEquipmentSlot();
                    }
                }
                EquipmentSlotGroup group = null;
                if (equipmentSlot != null) {
                    EquipmentSlot finalEquipmentSlot = equipmentSlot;
                    if (enchantment.definition().slots().stream().anyMatch(g -> g.test(finalEquipmentSlot))) {
                        group = EquipmentSlotGroup.bySlot(equipmentSlot);
                    }
                }
                if (group == null) {
                    group = EquipmentSlotGroup.ANY;
                }
                AttributeModifier modifier = effect.getModifier(level, group);
                event.addModifier(effect.attribute(), modifier, group);
            });
        });
    }

    private ResourceLocation idForSlot(StringRepresentable slot) {
        return this.id.withSuffix("/" + slot.getSerializedName());
    }

    public AttributeModifier getModifier(int enchantmentLevel, StringRepresentable slot) {
        return new AttributeModifier(idForSlot(slot), amount().calculate(enchantmentLevel), operation());
    }

    @Override
    public void onChangedBlock(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 pos, boolean applyTransientEffects) {
        if (applyTransientEffects && entity instanceof LivingEntity livingentity) {
            livingentity.getAttributes().addTransientAttributeModifiers(makeAttributeMap(enchantmentLevel, item));
        }
    }

    @Override
    public void onDeactivated(EnchantedItemInUse item, Entity entity, Vec3 pos, int enchantmentLevel) {
        if (entity instanceof LivingEntity livingentity) {
            livingentity.getAttributes().removeAttributeModifiers(makeAttributeMap(enchantmentLevel, item));
        }
    }

    private HashMultimap<Holder<Attribute>, AttributeModifier> makeAttributeMap(int enchantmentLevel, EnchantedItemInUse item) {
        HashMultimap<Holder<Attribute>, AttributeModifier> hashmultimap = HashMultimap.create();
        hashmultimap.put(attribute, getModifier(enchantmentLevel, item.inSlot()));
        return hashmultimap;
    }

    @Override
    public MapCodec<SlotBasedEnchantmentAttributeEffect> codec() {
        return CODEC;
    }

}