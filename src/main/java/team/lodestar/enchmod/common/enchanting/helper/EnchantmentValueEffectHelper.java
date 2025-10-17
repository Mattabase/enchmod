package team.lodestar.enchmod.common.enchanting.helper;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.RemoveBinomial;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EnchantmentValueEffectHelper {
    private static final RandomSource FAKE_ASS_RANDOM_SOURCE = RandomSource.create();

    public static float findComponentValue(HolderGetter.Provider lookup, ItemStack item, @Nullable Holder<Enchantment> filter, DataComponentType<?> componentType, MutableFloat mutable) {
        try {
            EnchantmentDataHelper.runIterationOnItem(item, filter, (enchantment, enchantmentLevel) -> {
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

    public static float getItemBaseValue(ItemStack stack, DataComponentType<?> component) {
        float baseValue = 0;
        Set<DataComponentType<?>> baseOne = new HashSet<>(List.of( //TODO: unhardcode this
                EnchantmentEffectComponents.DAMAGE, EnchantmentEffectComponents.KNOCKBACK, EnchantmentEffectComponents.PROJECTILE_COUNT, EnchantmentEffectComponents.PROJECTILE_SPREAD, EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME
        ));
        if (baseOne.contains(component)) {
            baseValue = 1;
            if (component.equals(EnchantmentEffectComponents.DAMAGE)) {
                //TODO: Unhardcode this
                return EnchantmentAttributeHelper.compute(stack.getAttributeModifiers(), e -> e.attribute().equals(Attributes.ATTACK_DAMAGE), baseValue);
            }
        } else if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
            baseValue = stack.getMaxDamage();
        }
        return baseValue;
    }
}
