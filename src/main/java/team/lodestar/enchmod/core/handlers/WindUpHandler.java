package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;
import team.lodestar.enchmod.common.data.component.WindUpStatusDataComponent;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.*;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class WindUpHandler {

    /**
     * Every 20th tick of an item we check if the item has an existing wind up data effectType.
     * If it does and enough time has passed, we check against the effectType and set it to a charged state, indicating the yellow glint present on the charged item
     * If the data effectType is somehow leftover after the item has lost the enchantment, the {@link WindUpHandler#isWindUpReady} function will remove it
     */
    public static void handleTick(ServerLevel level, Entity entity, ItemStack stack) {
        if (level.getGameTime() % 20L == 0) {
            var component = ModDataComponents.WIND_UP_STATUS;
            var data = stack.get(component);
            if (data == null) {
                if (stack.isEnchanted()) {
                    tryAddMissingWindUpComponent(level, entity, stack);
                }
                return;
            }
            if (data.isCharged()) {
                return;
            }
            if (isWindUpReady(level, entity, stack)) {
                SoundHelper.playSound(entity, SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
                stack.set(component, data.setCharged());
            }
        }
    }

    public static void tryApplyWindUp(ServerLevel level, Entity entity, ItemStack stack, Holder<MobEffect> effectType, int amplifier, int duration) {
        if (isWindUpReady(level, entity, stack)) {
            int boostTime = Mth.ceil(duration * 20);
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(effectType, boostTime, amplifier, true, true, true));
                SoundHelper.playSound(entity, SoundEvents.BLAZE_SHOOT, 1.0F, 1.5F);
            }
        }
        //Regardless if wind up is activated, update the effectType
        //This resets the timer needed for windup to activate
        if (stack.has(ModDataComponents.WIND_UP_STATUS)) {
            stack.set(ModDataComponents.WIND_UP_STATUS, new WindUpStatusDataComponent(level));
        }
    }

    public static boolean isWindUpReady(ServerLevel level, Entity entity, ItemStack stack) {
        var component = ModDataComponents.WIND_UP_STATUS;
        WindUpStatusDataComponent data = stack.get(component);
        if (data == null) {
            return false;
        }
        float boostCooldown = createEffectActivator(ModEnchantmentComponents.WIND_UP_COOLDOWN.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        if (boostCooldown > 0) {
            float cooldownTime = boostCooldown * 20;
            long timeSinceItemUsage = level.getGameTime() - data.mostRecentItemUsage();
            return timeSinceItemUsage >= cooldownTime;
        }
        //If the item is no longer enchanted and as such has no cooldown, remove the effectType
        if (stack.has(ModDataComponents.WIND_UP_STATUS)) {
            stack.remove(ModDataComponents.WIND_UP_STATUS);
        }
        return false;
    }

    public static void tryAddMissingWindUpComponent(ServerLevel level, Entity entity, ItemStack stack) {
        if (hasWindUpData(level, entity, stack)) {
            stack.set(ModDataComponents.WIND_UP_STATUS, new WindUpStatusDataComponent(level));
            return;
        }
        if (stack.has(ModDataComponents.WIND_UP_STATUS)) {
            stack.remove(ModDataComponents.WIND_UP_STATUS);
        }
    }

    public static boolean hasWindUpData(ServerLevel level, Entity entity, ItemStack stack) {
        float boostCooldown = createEffectActivator(ModEnchantmentComponents.WIND_UP_COOLDOWN.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        return boostCooldown > 0;
    }
}