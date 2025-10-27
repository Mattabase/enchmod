package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.RemoveBinomial;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentModifierDataStack;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class EnchantmentValueEffectHelper {
    private static final RandomSource FAKE_ASS_RANDOM_SOURCE = RandomSource.create();

    public static float getAccurateAttackDamage(LivingEntity entity, ItemStack stack) {
        return getAccurateValue(entity, stack, DataComponents.DAMAGE, Attributes.ATTACK_DAMAGE);
    }

    public static float getAccurateValue(LivingEntity entity, ItemStack stack, DataComponentType<?> component, Holder<Attribute> base) {
        var lookup = entity.level().registryAccess().asGetterLookup();
        float baseValue = (float) entity.getAttributeValue(base);
        return getAccurateValue(lookup, stack, component, baseValue);
    }

    public static float getAccurateValue(HolderGetter.Provider lookup, ItemStack stack, DataComponentType<?> component, float baseValue) {
        return getComponentValue(lookup, stack, null, component, baseValue);
    }

    public static float getComponentValue(HolderGetter.Provider lookup, ItemStack item, @Nullable Holder<Enchantment> filter, DataComponentType<?> componentType, float baseValue) {
        return getComponentValue(lookup, item, item, filter, componentType, baseValue);
    }

    public static float getComponentValue(EnchantmentModifierDataStack.Args dataStack, HolderGetter.Provider lookup, ItemStack item, DataComponentType<?> componentType) {
        Holder<Enchantment> filter = dataStack.getFilter();
        float baseValue = dataStack.getBaseValueOrDefault(componentType);
        return EnchantmentValueEffectHelper.getComponentValue(lookup, item, dataStack.getEnchantedStack(), filter, componentType, baseValue);
    }

    public static float getComponentValue(HolderGetter.Provider lookup, ItemStack enchantedItem, ItemStack contextBearer, @Nullable Holder<Enchantment> filter, DataComponentType<?> componentType, float baseValue) {
        var mutable = new MutableFloat(baseValue);
        try {
            EnchantmentDataHelper.runIterationOnItem(enchantedItem, filter, (enchantment, enchantmentLevel) -> {
                var context = FakeLootContext.cookUpFakeAsFuckLootContext(lookup, contextBearer, enchantmentLevel);
                context.ifPresent(fakeLootContext -> {
                    var componentMap = enchantment.value().effects();
                    List<EnchantmentValueEffect> effects = getValueEffects(fakeLootContext, componentMap, componentType);
                    for (EnchantmentValueEffect effect : effects) {
                        processValueEffect(mutable, effect, enchantmentLevel);
                    }
                });
            });
        } catch (Exception ignored) {
        }
        return mutable.getValue();
    }

    public static List<EnchantmentValueEffect> getValueEffects(FakeLootContext context, DataComponentMap map, DataComponentType<?> type) {
        return EnchantmentDataHelper.getMatchingEffects(context, map, EnchantmentValueEffect.class, Either.left(e -> e.type().equals(type)));
    }

    public static void processValueEffect(MutableFloat mutable, EnchantmentValueEffect effect, int enchantmentLevel) {
        if (effect instanceof RemoveBinomial removeBinomial) {
            //Compute the average when dealing with random components.
            float f = removeBinomial.chance().calculate(enchantmentLevel);
            if (f < 1) {
                mutable.setValue(mutable.getValue() / (1 - f));
                return;
            }
        }
        mutable.setValue(effect.process(enchantmentLevel, FAKE_ASS_RANDOM_SOURCE, mutable.getValue()));
    }

    public static float getItemBaseValue(EnchantmentModifierDataStack.Args dataStack, ItemStack stack, DataComponentType<?> component) {
        var displayed = EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS.get(component);
        var display = displayed.findMatching(stack);
        float baseValue = display.baseValue();

        var baseAttribute = display.baseAttribute();
        if (baseAttribute.isPresent()) {
            return dataStack.getBaseValueOrDefault(baseAttribute.get());
        }
        var baseComponent = display.baseComponent();
        if (baseComponent.isPresent()) {
            return dataStack.getBaseValueOrDefault(baseComponent.get());
        }

        if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
            baseValue = stack.getMaxDamage();
        }
        return baseValue;
    }
}
