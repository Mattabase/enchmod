package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.TargetedConditionalEffect;
import net.minecraft.world.item.enchantment.effects.*;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.enchanting.modifier.ArbitraryEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueProcessor;
import team.lodestar.enchmod.common.enchanting.modifier.LevelBasedValueReader;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;

import javax.annotation.Nonnull;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentInternalsHelper {

    private static final RandomSource FAKE_ASS_RANDOM_SOURCE = RandomSource.create();

    public static float findComponentValue(HolderGetter.Provider lookup, ItemStack item, MutableFloat mutable, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> componentType) {
        try {
            runIterationOnItem(item, (enchantment, enchantmentLevel) -> {
                var context = FakeLootContext.cookUpFakeAsFuckLootContext(lookup, item, enchantmentLevel);
                context.ifPresent(fakeLootContext -> applyEffects(
                        fakeLootContext,
                        enchantment.value().getEffects(componentType),
                        effect -> processComponent(mutable, effect, enchantmentLevel)
                ));
            });
        } catch (Exception ignored) {
        }
        return mutable.getValue();
    }

    @Nonnull
    public static ArbitraryEnchantmentValues findEntityComponentInterpretation(Player player, ItemStack reference, ItemStack componentHolder, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        AtomicReference<ArbitraryEnchantmentValues> interpretation = new AtomicReference<>(new ArbitraryEnchantmentValues(new ArrayList<>()));
        try {
            runIterationOnItem(componentHolder, (enchantment, enchantmentLevel) -> {
                var processor = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
                if (processor != null) {
                    var componentMap = enchantment.value().effects();
                    var values = findAppropriateEffectValues(processor, reference, componentMap, effectType);
                    if (!values.isEmpty()) {
                        var optional = processor.getModifiers(player, reference, enchantment, values, enchantmentLevel);
                        if (optional.isPresent()) {
                            ArbitraryEnchantmentValues result = optional.get();
                            interpretation.set(interpretation.get().fuse(result));
                        }
                    }
                }
            });
        } catch (Exception ignored) {
        }
        return interpretation.get();
    }

    public static List<LevelBasedValue> findAppropriateEffectValues(EnchantmentEffectComponentValueProcessor processor, ItemStack stack, DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        List<EnchantmentEntityEffect> effects = getAllEntityEffects(map, effectType);
        if (effects.isEmpty()) {
            return Collections.emptyList();
        }
        List<Optional<TagKey<Item>>> filters = processor.filters();
        if (!filters.isEmpty()) {
            if (filters.size() != effects.size()) {
                EnchMod.LOGGER.warn("The amount of effects defined on an enchantment does not match the defined item filter. This is a datapack issue.");
            }
            else {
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
        return findValues(effect);
    }

    /**
     * Sieves through a data map and finds all components, including nested ones, stored inside that match the given effect type.
     * Order should be deterministic.
     * @param map The enchantment data map to check.
     * @param effectType The effect type to search for
     * @return All enchantment effects stored in the data map.
     */
    public static List<EnchantmentEntityEffect> getAllEntityEffects(DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        ArrayList<EnchantmentEntityEffect> result = new ArrayList<>();
        for (TypedDataComponent<?> component : map) {
            if (component.value() instanceof Collection<?> effectList) {
                for (Object effect : effectList) {
                    var entityEffects = getEntityEffects(effect);
                    for (EnchantmentEntityEffect entityEffect : entityEffects) {
                        if (entityEffect.codec().equals(effectType)) {
                            result.add(entityEffect);
                        }
                    }
                }
            }

        }
        return result;
    }

    /**
     * Finds all enchantment effects, going through conditions and lists if any are defined.
     * @param object Any entity effect stored in the effect list
     * @return All real effects found on an enchantment data component map.
     */
    public static List<EnchantmentEntityEffect> getEntityEffects(Object object) {
        ArrayList<EnchantmentEntityEffect> entityEffects = new ArrayList<>();
        if (object instanceof AllOf.EntityEffects all) {
            for (EnchantmentEntityEffect effect : all.effects()) {
                entityEffects.addAll(getEntityEffects(effect));
            }
        }
        else if (object instanceof AllOf.LocationBasedEffects all) {
            for (EnchantmentLocationBasedEffect effect : all.effects()) {
                entityEffects.addAll(getEntityEffects(effect));
            }
        }
        else if (object instanceof AllOf.ValueEffects all) {
            for (EnchantmentValueEffect effect : all.effects()) {
                entityEffects.addAll(getEntityEffects(effect));
            }
        }
        else if (object instanceof TargetedConditionalEffect<?> conditionalEffect) {
            entityEffects.addAll(getEntityEffects(conditionalEffect.effect()));
        }
        else if (object instanceof ConditionalEffect<?> conditionalEffect) {
            entityEffects.addAll(getEntityEffects(conditionalEffect.effect()));
        }
        else if (object instanceof EnchantmentEntityEffect entityEffect) {
            entityEffects.add(entityEffect);
        }
        return entityEffects;
    }

    public static <T> void applyEffects(FakeLootContext context, List<ConditionalEffect<T>> effects, Consumer<T> applier) {
        for (ConditionalEffect<T> conditionaleffect : effects) {
            if (effects.size() == 1 || context == null || conditionaleffect.matches(context)) {
                applier.accept(conditionaleffect.effect());
            }
        }
    }

    /**
     * Finds all {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect}
     * @param effect The effect to sieve through
     * @return All {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} in order of definition
     */
    public static List<LevelBasedValue> findValues(EnchantmentEntityEffect effect) {
        List<LevelBasedValue> values = new ArrayList<>();
        var clazz = effect.getClass();

        if (clazz.isRecord()) {
            for (RecordComponent component : clazz.getRecordComponents()) {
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

    public static void processComponent(MutableFloat mutable, EnchantmentValueEffect effect, int enchantmentLevel) {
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
}