package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentModifierDataStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class EnchantmentEntityEffectHelper {

    @Nonnull
    public static DisplayedEnchantmentValues getEntityComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, HolderGetter.Provider lookup, ItemStack item, DisplayTypes.DisplayedEntityEffect display) {
        DisplayedEnchantmentValues interpretation = new DisplayedEnchantmentValues(new ArrayList<>());
        var filter = dataStack.getFilter();
        Optional<FoundEnchantmentEffect> optional = findEnchantmentEffect(lookup, item, filter, display.entityEffect());
        if (optional.isPresent()) {
            var interpreter = display.reader();
            var instance = optional.get();
            var effect = instance.effect;
            var enchantment = instance.enchantment;
            var enchantmentLevel = instance.level;
            var values = findEntityEffectValues(effect);
            if (!values.isEmpty()) {
                interpreter.getModifiers(dataStack, enchantment, values, enchantmentLevel).ifPresent(interpretation::fuse);
            }
        }
        return interpretation;
    }

    public static float[] fetchEnchantmentEffectValues(HolderGetter.Provider lookup, ItemStack item, MapCodec<? extends EnchantmentEntityEffect> effect, float[] fallback) {
        var optional = findEnchantmentEffect(lookup, item, null, effect);
        if (optional.isPresent()) {
            FoundEnchantmentEffect instance = optional.get();
            var values = findEntityEffectValues(instance.effect);
            float[] result = new float[values.size()];
            for (int i = 0; i < values.size(); i++) {
                result[i] = values.get(i).calculate(instance.level);
            }
            return result;
        }
        return fallback;
    }

    public static boolean hasEnchantmentEffect(HolderGetter.Provider lookup, ItemStack item, MapCodec<? extends EnchantmentEntityEffect> effect) {
        return hasEnchantmentEffect(lookup, item, null, effect);
    }

    public static boolean hasEnchantmentEffect(HolderGetter.Provider lookup, ItemStack item, @Nullable Holder<Enchantment> filter, MapCodec<? extends EnchantmentEntityEffect> effect) {
        return findEnchantmentEffect(lookup, item, filter, effect).isPresent();
    }

    public static Optional<FoundEnchantmentEffect> findEnchantmentEffect(HolderGetter.Provider lookup, ItemStack item, MapCodec<? extends EnchantmentEntityEffect> effect) {
        return findEnchantmentEffect(lookup, item, null, effect);
    }

    public static Optional<FoundEnchantmentEffect> findEnchantmentEffect(HolderGetter.Provider lookup, ItemStack item, @Nullable Holder<Enchantment> filter,
                                                                         MapCodec<? extends EnchantmentEntityEffect> effect) {
        AtomicReference<FoundEnchantmentEffect> result = new AtomicReference<>(null);
        try {
            EnchantmentDataHelper.runIterationOnItem(item, filter, (enchantment, enchantmentLevel) -> {
                var context = FakeLootContext.cookUpFakeAsFuckLootContext(lookup, item, enchantmentLevel);
                if (context.isPresent()) {
                    FakeLootContext fakeLootContext = context.get();
                    var componentMap = enchantment.value().effects();
                    var matchingEffect = findEnchantmentEffect(fakeLootContext, componentMap, effect);
                    matchingEffect.ifPresent(entityEffect -> result.set(new FoundEnchantmentEffect(entityEffect, enchantment, enchantmentLevel)));
                }
            }, () -> result.get() != null);
        } catch (Exception ignored) {
            return Optional.empty();
        }
        return Optional.ofNullable(result.get());
    }

    public static Optional<EnchantmentEntityEffect> findEnchantmentEffect(FakeLootContext context, DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        List<EnchantmentEntityEffect> effects = getEntityEffects(context, map, effectType);
        if (effects.isEmpty()) {
            return Optional.empty();
        }
        if (effects.size() > 1) {
            //TODO: This should cycle through the many effects found and display just one at a given time.
            // Example use case: Wind Up has a stronger duration when used on a tool. Axes are both a tool and a melee weapon and as such wind-up is multi purpose there
            // We arrive at a situation where we have 2 separate effects and so we will sort through them
            EnchMod.LOGGER.warn("Cannot isolate an enchantment effect instance.");
            return Optional.empty();
        }
        return Optional.of(effects.getFirst());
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

        record Accessor(Class<?> type, Supplier<Object> getter) {
        }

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
            } else if (object instanceof Optional<?> optional) {
                if (optional.isPresent() && optional.get() instanceof LevelBasedValue value) {
                    values.add(value);
                }
            }
        }
        return values;
    }

    public record FoundEnchantmentEffect(EnchantmentEntityEffect effect, Holder<Enchantment> enchantment, int level) {

    }
}