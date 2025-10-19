package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueProcessor;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentModifierDataStack;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.*;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentEntityEffectHelper {

    @Nonnull
    public static DisplayedEnchantmentValues findEntityComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack componentHolder, @Nullable Holder<Enchantment> filter, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        DisplayedEnchantmentValues interpretation = new DisplayedEnchantmentValues(new ArrayList<>());
        try {
            EnchantmentDataHelper.runIterationOnItem(componentHolder, filter, (enchantment, enchantmentLevel) -> {
                var processor = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
                if (processor != null) {
                    var componentMap = enchantment.value().effects();
                    var values = getEntityEffectLevelBasedValues(processor, componentMap, componentHolder, effectType);
                    if (!values.isEmpty()) {
                        var optional = processor.getModifiers(dataStack, enchantment, values, enchantmentLevel);
                        if (optional.isPresent()) {
                            DisplayedEnchantmentValues result = optional.get();
                            interpretation.fuse(result);
                        }
                    }
                }
            });
        } catch (Exception ignored) {
        }
        return interpretation;
    }

    public static List<LevelBasedValue> getEntityEffectLevelBasedValues(EnchantmentEffectComponentValueProcessor processor, DataComponentMap map, ItemStack stack, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        List<EnchantmentEntityEffect> effects = getEntityEffects(map, effectType);
        if (effects.isEmpty()) {
            return Collections.emptyList();
        }
        List<Optional<TagKey<Item>>> filters = processor.filters();
        if (!filters.isEmpty()) {
            if (filters.size() != effects.size()) {
                EnchMod.LOGGER.warn("The amount of effects defined on an enchantment does not match the defined item filter. This is a datapack issue.");
            } else {
                List<EnchantmentEntityEffect> toRemove = new ArrayList<>();
                for (int i = 0; i < filters.size(); i++) {
                    var optional = filters.get(i);
                    if (optional.isPresent() && !stack.is(optional.get())) {
                        toRemove.add(effects.get(i));
                    }
                }
                effects.removeAll(toRemove);
            }
        }
        if (effects.size() > 1) {
            EnchMod.LOGGER.warn("Cannot isolate an enchantment effect instance.");
            return Collections.emptyList();
        }
        var effect = effects.getFirst();
        return findEntityEffectValues(effect);
    }

    public static List<EnchantmentEntityEffect> getEntityEffects(DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> codec) {
        return EnchantmentDataHelper.getMatchingEffects(null, map, EnchantmentEntityEffect.class, Either.right(e -> e.codec().equals(codec)));
    }

    /**
     * Finds all {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} through the use of reflection
     * @param effect The effect to sieve through
     * @return All {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} in order of definition
     */
    public static List<LevelBasedValue> findEntityEffectValues(EnchantmentEntityEffect effect) {
        var values = new ArrayList<LevelBasedValue>();
        var clazz = effect.getClass();

        if (clazz.isRecord()) {
            for (RecordComponent component : clazz.getRecordComponents()) {
                if (Optional.class.isAssignableFrom(component.getType())) {
                    try {
                        var accessor = component.getAccessor();
                        var optional = (Optional<?>) accessor.invoke(effect);
                        if (optional.isPresent()) {
                            if (optional.get() instanceof LevelBasedValue value) {
                                values.add(value);
                            }
                        }
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to access record effectType: " + component.getName(), e);
                    }
                }

                if (LevelBasedValue.class.isAssignableFrom(component.getType())) {
                    try {
                        var accessor = component.getAccessor();
                        var value = (LevelBasedValue) accessor.invoke(effect);
                        if (value != null) {
                            values.add(value);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to access record effectType: " + component.getName(), e);
                    }
                }
            }
        } else {
            // Enchantment Components generally don't use classes but let's just be safe
            for (Field field : clazz.getDeclaredFields()) {
                if (LevelBasedValue.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        var value = (LevelBasedValue) field.get(effect);
                        if (value != null) {
                            values.add(value);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to access field: " + field.getName(), e);
                    }
                }
            }
        }
        return values;
    }

}