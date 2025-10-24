package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueProcessor;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentModifierDataStack;

import javax.annotation.Nonnull;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.*;
import java.util.function.Supplier;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentEntityEffectHelper {

    @Nonnull
    public static DisplayedEnchantmentValues findEntityComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, HolderGetter.Provider lookup, ItemStack item, DisplayTypes.DisplayedEntityEffect effect) {
        DisplayedEnchantmentValues interpretation = new DisplayedEnchantmentValues(new ArrayList<>());
        try {
            var filter = dataStack.getFilter();
            EnchantmentDataHelper.runIterationOnItem(item, filter, (enchantment, enchantmentLevel) -> {
                var context = FakeLootContext.cookUpFakeAsFuckLootContext(lookup, item, enchantmentLevel);
                context.ifPresent(fakeLootContext -> {
                    var interpreter = effect.interpreter();
                    var componentMap = enchantment.value().effects();
                    var values = getEntityEffectLevelBasedValues(interpreter, fakeLootContext, componentMap, item, effect.entityEffect());
                    if (!values.isEmpty()) {
                        var optional = interpreter.getModifiers(dataStack, enchantment, values, enchantmentLevel);
                        if (optional.isPresent()) {
                            DisplayedEnchantmentValues result = optional.get();
                            interpretation.fuse(result);
                        }
                    }
                });
            });
        } catch (Exception ignored) {
        }
        return interpretation;
    }

    public static List<LevelBasedValue> getEntityEffectLevelBasedValues(EnchantmentEffectComponentValueProcessor processor, FakeLootContext context, DataComponentMap map, ItemStack stack, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        List<EnchantmentEntityEffect> effects = getEntityEffects(context, map, effectType);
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
            //TODO: This should cycle through the many effects found and display just one at a given time.
            // Example use case: Wind Up has a stronger duration when used on a tool. Axes are both a tool and a melee weapon and as such wind-up is multi purpose there
            // We arrive at a situation where we have 2 separate effects and so we will sort through them
            EnchMod.LOGGER.warn("Cannot isolate an enchantment effect instance.");
            return Collections.emptyList();
        }
        var effect = effects.getFirst();
        return findEntityEffectValues(effect);
    }

    public static List<EnchantmentEntityEffect> getEntityEffects(FakeLootContext context, DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> codec) {
        return EnchantmentDataHelper.getMatchingEffects(context, map, EnchantmentEntityEffect.class, Either.right(e -> e.codec().equals(codec)));
    }

    /**
     * Finds all {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} through the use of reflection
     * @param effect The effect to sieve through
     * @return All {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} in order of definition
     */
    public static List<LevelBasedValue> findEntityEffectValues(EnchantmentEntityEffect effect) {
        var values = new ArrayList<LevelBasedValue>();
        var clazz = effect.getClass();

        record Accessor(Class<?> type, Supplier<Object> getter) {}

        List<Accessor> accessors = new ArrayList<>();

        if (clazz.isRecord()) {
            for (RecordComponent component : clazz.getRecordComponents()) {
                var accessor = component.getAccessor();
                accessors.add(
                        new Accessor(component.getType(), () -> {
                            try {
                                return accessor.invoke(effect);
                            } catch (Exception e) {
                                throw new RuntimeException("Failed to access record: " + component.getName(), e);
                            }
                        })
                );
            }
        } else {
            // Enchantment Components generally don't use classes but let's just be safe
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                accessors.add(
                        new Accessor(field.getType(), () -> {
                            try {
                                return field.get(effect);
                            } catch (Exception e) {
                                throw new RuntimeException("Failed to access field: " + field.getName(), e);
                            }
                        })
                );
            }
        }

        for (Accessor accessor : accessors) {
            Object object = accessor.getter.get();
            if (object instanceof LevelBasedValue value) {
                values.add(value);
            }
            else if (object instanceof Optional<?> optional) {
                if (optional.isPresent() && optional.get() instanceof LevelBasedValue value) {
                    values.add(value);
                }
            }
        }
        return values;
    }

}