package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.TargetedConditionalEffect;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.RemoveBinomial;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.enchanting.modifier.ArbitraryEnchantmentValues;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;

import javax.annotation.Nonnull;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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
    public static ArbitraryEnchantmentValues findEntityComponentInterpretation(Player player, ItemStack item, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        AtomicReference<ArbitraryEnchantmentValues> interpretation = new AtomicReference<>(new ArbitraryEnchantmentValues(new ArrayList<>()));
        try {
            runIterationOnItem(item, (enchantment, enchantmentLevel) -> {
                EnchantmentEntityEffect effect = findMatchingEffect(enchantment, effectType);
                if (effect != null) {
                    var interpreter = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
                    if (interpreter != null) {
                        var values = findValues(effect);
                        var optional = interpreter.getModifiers(player, item, enchantment, values, enchantmentLevel);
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

    public static EnchantmentEntityEffect findMatchingEffect(Holder<Enchantment> enchantment, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        var effects = enchantment.value().effects();
        for (TypedDataComponent<?> component : effects) {
            var entityEffects = getEntityEffects(component);
            for (EnchantmentEntityEffect entityEffect : entityEffects) {
                if (entityEffect.codec().equals(effectType)) {
                    return entityEffect;
                }
            }
        }
        return null;
    }

    public static List<EnchantmentEntityEffect> getEntityEffects(Object object) {
        ArrayList<EnchantmentEntityEffect> entityEffects = new ArrayList<>();
        if (object instanceof TypedDataComponent<?> typedDataComponent) {
            if (typedDataComponent.value() instanceof Collection<?> effectList) {
                for (Object effect : effectList) {
                    entityEffects.addAll(getEntityEffects(effect));
                }
            }
        }
        if (object instanceof AllOf.EntityEffects effects) {
            entityEffects.addAll(effects.effects());
        }
        if (object instanceof TargetedConditionalEffect<?> conditionalEffect) {
            entityEffects.addAll(getEntityEffects(conditionalEffect.effect()));
        }
        if (object instanceof ConditionalEffect<?> conditionalEffect) {
            entityEffects.addAll(getEntityEffects(conditionalEffect.effect()));
        }
        if (object instanceof EnchantmentEntityEffect entityEffect) {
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