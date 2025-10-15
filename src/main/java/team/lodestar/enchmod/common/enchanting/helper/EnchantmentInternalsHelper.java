package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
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
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueProcessor;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.*;
import java.util.function.Predicate;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentInternalsHelper {

    private static final RandomSource FAKE_ASS_RANDOM_SOURCE = RandomSource.create();

    public static float findComponentValue(HolderGetter.Provider lookup, ItemStack item, MutableFloat mutable, DataComponentType<?> componentType) {
        try {
            runIterationOnItem(item, (enchantment, enchantmentLevel) -> {
                var context = FakeLootContext.cookUpFakeAsFuckLootContext(lookup, item, enchantmentLevel);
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

    @Nonnull
    public static DisplayedEnchantmentValues findEntityComponentInterpretation(Player player, ItemStack reference, ItemStack componentHolder, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        DisplayedEnchantmentValues interpretation = new DisplayedEnchantmentValues(new ArrayList<>());
        try {
            runIterationOnItem(componentHolder, (enchantment, enchantmentLevel) -> {
                var processor = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
                if (processor != null) {
                    var componentMap = enchantment.value().effects();
                    var values = getEntityEffectLevelBasedValues(processor, reference, componentMap, effectType);
                    if (!values.isEmpty()) {
                        var optional = processor.getModifiers(player, reference, enchantment, values, enchantmentLevel);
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

    public static List<LevelBasedValue> getEntityEffectLevelBasedValues(EnchantmentEffectComponentValueProcessor processor, ItemStack stack, DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> effectType) {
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

    public static List<EnchantmentValueEffect> getValueEffects(FakeLootContext context, DataComponentMap map, DataComponentType<?> type) {
        return getMatchingEffects(context, map, EnchantmentValueEffect.class, Either.left(e -> e.type().equals(type)));
    }

    public static List<EnchantmentEntityEffect> getEntityEffects(DataComponentMap map, MapCodec<? extends EnchantmentEntityEffect> codec) {
        return getMatchingEffects(null, map, EnchantmentEntityEffect.class, Either.right(e -> e.codec().equals(codec)));
    }

    /**
     * Sieves through a data map and finds all components, including nested ones, stored inside that match the given condition.
     * We're basically going through a whole tree map of {@link AllOf} effects, lists, and other conditional effects and returning a raw list of pure effects.
     * Order should be deterministic.
     * @param context The context to use for any conditional effects, set to null to bypass
     * @param map The enchantment data map to check.
     * @param type The class type of effect we are looking for
     * @param condition A condition for either the {@link TypedDataComponent} or the component object itself
     * @return All matching enchantment entity effects stored in the data map.
     */
    public static<T> List<T> getMatchingEffects(@Nullable FakeLootContext context, DataComponentMap map, Class<T> type, Either<Predicate<TypedDataComponent<?>>, Predicate<T>> condition) {
        ArrayList<Object> effectObjects = new ArrayList<>();
        ArrayList<T> result = new ArrayList<>();
        for (TypedDataComponent<?> component : map) {
            Object value = component.value();
            if (condition.left().map(e -> e.test(component)).orElse(true)) {
                if (value instanceof Collection<?> effectList) {
                    effectObjects.addAll(effectList);
                }
                else {
                    effectObjects.add(value);
                }
            }
        }
        //We don't bother with conditions if there's just one effect carried by the enchantment.
        boolean useContext = effectObjects.size() > 1;
        for (Object object : effectObjects) {
            var effects = getEffects(useContext ? context : null, object, type);
            for (T effect : effects) {
                if (condition.right().map(e -> e.test(effect)).orElse(true)) {
                    result.add(effect);
                }
            }
        }
        return result;
    }

    /**
     * Finds all enchantment effects, going through conditions and lists if any are defined.
     * @param context The context to use for any conditional effects, set to null to bypass
     * @param object Any entity effect or effect container, be it a conditional effect or an effect list
     * @param type The class type of effect we are looking for
     * @return All real effects found on an enchantment data component map.
     */
    public static<T> List<T> getEffects(@Nullable FakeLootContext context, Object object, Class<T> type) {
        ArrayList<T> effects = new ArrayList<>();
        ArrayList<ConditionalEffect<?>> conditionalEffects = new ArrayList<>();
        ArrayList<TargetedConditionalEffect<?>> targetedConditionalEffects = new ArrayList<>();
        if (object instanceof AllOf.EntityEffects all) {
            for (EnchantmentEntityEffect effect : all.effects()) {
                effects.addAll(getEffects(context, effect, type));
            }
        }
        else if (object instanceof AllOf.LocationBasedEffects all) {
            for (EnchantmentLocationBasedEffect effect : all.effects()) {
                effects.addAll(getEffects(context, effect, type));
            }
        }
        else if (object instanceof AllOf.ValueEffects all) {
            for (EnchantmentValueEffect effect : all.effects()) {
                effects.addAll(getEffects(context, effect, type));
            }
        }
        if (type.isInstance(object)) {
            effects.add(type.cast(object));
        }
        else if (object instanceof TargetedConditionalEffect<?> conditionalEffect) {
            targetedConditionalEffects.add(conditionalEffect);
        }
        else if (object instanceof ConditionalEffect<?> conditionalEffect) {
            conditionalEffects.add(conditionalEffect);
        }
        for (ConditionalEffect<?> conditionalEffect : conditionalEffects) {
            if (context == null || conditionalEffect.matches(context)) {
                effects.addAll(getEffects(context, conditionalEffect.effect(), type));
            }
        }
        for (TargetedConditionalEffect<?> conditionalEffect : targetedConditionalEffects) {
            if (context == null || conditionalEffect.matches(context)) {
                effects.addAll(getEffects(context, conditionalEffect.effect(), type));
            }
        }
        return effects;
    }

    /**
     * Finds all {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} through the use of reflection
     * @param effect The effect to sieve through
     * @return All {@link LevelBasedValue} instances stored on an {@link EnchantmentEntityEffect} in order of definition
     */
    public static List<LevelBasedValue> findEntityEffectValues(EnchantmentEntityEffect effect) {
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
}