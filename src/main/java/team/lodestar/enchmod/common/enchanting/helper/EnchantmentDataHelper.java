package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.*;
import team.lodestar.enchmod.client.FakeLootContext;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class EnchantmentDataHelper {

    /**
     * A modified version of {@link EnchantmentHelper#runIterationOnItem(ItemStack, EquipmentSlot, LivingEntity, EnchantmentHelper.EnchantmentInSlotVisitor)}
     * @param stack The enchanted stack to run enchantment logic on
     * @param filter The enchantment to limit the search to
     * @param visitor The enchantment consumer to run
     */
    public static void runIterationOnItem(ItemStack stack, @Nullable Holder<Enchantment> filter, EnchantmentHelper.EnchantmentVisitor visitor) {
        runIterationOnItem(stack, filter, visitor, () -> false);
    }

    /**
     * A modified version of {@link EnchantmentHelper#runIterationOnItem(ItemStack, EquipmentSlot, LivingEntity, EnchantmentHelper.EnchantmentInSlotVisitor)}
     * @param stack The enchanted stack to run enchantment logic on
     * @param filter The enchantment to limit the search to
     * @param visitor The enchantment consumer to run
     * @param breakCondition A condition which determines if we should keep iterating
     */
    @SuppressWarnings("DataFlowIssue")
    public static void runIterationOnItem(ItemStack stack, @Nullable Holder<Enchantment> filter, EnchantmentHelper.EnchantmentVisitor visitor, BooleanSupplier breakCondition) {
        ItemEnchantments itemenchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        // We aren't NeoForge, but I want to keep this comment here
        // Neo: Respect gameplay-only enchantments when doing iterations
        var lookup = net.neoforged.neoforge.common.CommonHooks.resolveLookup(net.minecraft.core.registries.Registries.ENCHANTMENT);
        if (lookup != null) {
            itemenchantments = stack.getAllEnchantments(lookup);
        }

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemenchantments.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            if (filter == null || filter.is(enchantment.getKey())) {
                visitor.accept(enchantment, entry.getIntValue());
                if (breakCondition.getAsBoolean()) {
                    return;
                }
            }
        }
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
        for (Object object : effectObjects) {
            var effects = getEffects(context, object, type);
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
            Optional<LootItemCondition> requirements = conditionalEffect.requirements();
            if (requirements.isEmpty() || matches(context, requirements.get())) {
                effects.addAll(getEffects(context, conditionalEffect.effect(), type));
            }
        }
        for (TargetedConditionalEffect<?> conditionalEffect : targetedConditionalEffects) {
            Optional<LootItemCondition> requirements = conditionalEffect.requirements();
            if (requirements.isEmpty() || matches(context, requirements.get())) {
                effects.addAll(getEffects(context, conditionalEffect.effect(), type));
            }
        }
        return effects;
    }

    /**
     * Checks if the given {@link LootItemCondition} matches the given context.
     * Only considers {@link MatchTool} conditions
     * @param context The context to check against
     * @param condition The condition of the {@link ConditionalEffect} or {@link TargetedConditionalEffect} to check
     * @return If the effect's condition was passed
     */
    public static boolean matches(@Nullable FakeLootContext context, LootItemCondition condition) {
        if (context == null) {
            return true;
        }
        if (!context.hasParam(LootContextParams.TOOL)) {
            return true;
        }
        ItemStack tool = context.getParam(LootContextParams.TOOL);

        if (condition instanceof AllOfCondition all) {
            return all.terms.stream().allMatch(t -> matches(t, tool));
        }
        if (condition instanceof AnyOfCondition any) {
            return any.terms.stream().anyMatch(t -> matches(t, tool));
        }
        return matches(condition, tool);
    }

    /**
     * Checks if an enchantment's item condition matches the given item.
     * Only considers conditions that are directly related to the item itself, rather than damage type or target.
     * @param condition The condition to check.
     * @param tool The item to check against.
     * @return If the item passed any MatchTool conditions present
     */
    public static boolean matches(LootItemCondition condition, ItemStack tool) {
        if (condition instanceof InvertedLootItemCondition(LootItemCondition term)) {
            return !matches(term, tool);
        }
        if (condition instanceof MatchTool(Optional<ItemPredicate> predicate)) {
            return predicate.isPresent() && predicate.get().test(tool);
        }
        //Non MatchTool conditions should always pass.
        return true;
    }
}
