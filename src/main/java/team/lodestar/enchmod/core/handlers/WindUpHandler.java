package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import team.lodestar.enchmod.common.data.component.WindUpStatusDataComponent;
import team.lodestar.enchmod.core.event.NewPlayerEnchantItemEvent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class WindUpHandler {

    /**
     * Every 5th tick of an item we check if the item has an existing wind up data component.
     * This component is added/removed when the item's enchantments change.
     * If it does and enough time has passed, we check against the component and set it to a charged state, indicating the yellow glint present on the charged item
     * If the data component is somehow leftover after the item has lost the enchantment, the {@link WindUpHandler#isWindUpReady} function will remove it
     */
    public static void handleTick(ServerLevel level, Entity entity, ItemStack stack) {
        if (level.getGameTime() % 5L == 0) {
            var component = ModDataComponents.WIND_UP_STATUS;
            var data = stack.get(component);
            if (data == null) {
                return;
            }
            if (data.isCharged()) {
                return;
            }
            if (isWindUpReady(level, entity, stack, data)) {
                entity.playSound(SoundEvents.BLAZE_SHOOT);
                stack.set(component, data.setCharged());
            }
        }
    }

    //TODO: This event still needs to be ran somewhere where we apply runes
    public static void enchantItem(NewPlayerEnchantItemEvent event) {
        Player player = event.getEntity();
        if (player.level() instanceof ServerLevel level) {
            tryAddMissingWindUpComponent(level, player, event.getEnchantedItem());
        }
    }

    public static void handleBreakBlock(BlockEvent.BreakEvent event) {
        Player breaker = event.getPlayer();
        if (breaker.level() instanceof ServerLevel level) {
            ItemStack stack = breaker.getMainHandItem();
            var component = ModDataComponents.WIND_UP_STATUS;
            WindUpStatusDataComponent data = stack.get(component);
            if (data == null) {
                if (hasWindUpData(level, breaker, stack)) {
                    data = stack.set(component, WindUpStatusDataComponent.defaultState(level));
                }
                else {
                    return;
                }
            }
            if (isWindUpReady(level, breaker, stack, data)) {
                applyWindUp(level, breaker, stack);
            }
        }
    }

    public static void handleDirectHit(Player attacker, Entity target, ItemStack weapon, DamageSource damageSource) {
        if (attacker.level() instanceof ServerLevel level) {
            ItemStack stack = attacker.getMainHandItem();
            var component = ModDataComponents.WIND_UP_STATUS;
            WindUpStatusDataComponent data = stack.get(component);
            if (data == null) {
                if (hasWindUpData(level, attacker, weapon)) {
                    data = stack.set(component, WindUpStatusDataComponent.defaultState(level));
                }
                else {
                    return;
                }
            }
            if (isWindUpReady(level, attacker, stack, data)) {
                applyWindUp(level, attacker, stack);
            }
        }
    }

    public static void tryAddMissingWindUpComponent(ServerLevel level, Entity entity, ItemStack stack) {
        var component = ModDataComponents.WIND_UP_STATUS;
        if (hasWindUpData(level, entity, stack)) {
            stack.set(component, WindUpStatusDataComponent.defaultState(level));
            return;
        }

        stack.remove(component);
    }

    public static boolean hasWindUpData(ServerLevel level, Entity entity, ItemStack stack) {
        float boostCooldown = createEffectActivator(ModEnchantmentComponents.WIND_UP_BOOST_COOLDOWN.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        float boostDuration = createEffectActivator(ModEnchantmentComponents.WIND_UP_BOOST_DURATION.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        return boostCooldown > 0 && boostDuration > 0;
    }

    public static boolean isWindUpReady(ServerLevel level, Entity entity, ItemStack stack, WindUpStatusDataComponent data) {
        float boostCooldown = createEffectActivator(ModEnchantmentComponents.WIND_UP_BOOST_COOLDOWN.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        if (boostCooldown > 0) {
            float cooldownTime = boostCooldown * 20;
            long timeSinceItemUsage = level.getGameTime() - data.mostRecentItemUsage();
            return timeSinceItemUsage >= cooldownTime;
        }
        stack.remove(ModDataComponents.WIND_UP_STATUS);
        return false;
    }

    public static void applyWindUp(ServerLevel level, Entity entity, ItemStack stack) {
        float boostDuration = createEffectActivator(ModEnchantmentComponents.WIND_UP_BOOST_DURATION.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        int boostTime = Mth.ceil(boostDuration * 20);
        stack.set(ModDataComponents.WIND_UP_STATUS, WindUpStatusDataComponent.activatedState(level));
        if (entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, boostTime, 1));
        }
    }
}