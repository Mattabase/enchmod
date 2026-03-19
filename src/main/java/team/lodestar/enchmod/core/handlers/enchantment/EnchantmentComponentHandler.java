package team.lodestar.enchmod.core.handlers.enchantment;

import com.mojang.datafixers.util.*;
import net.minecraft.core.component.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.*;
import org.apache.commons.lang3.mutable.*;
import team.lodestar.enchmod.common.network.payloads.serverbound.AttackWhileUsingItemPayload;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.registry.common.tag.*;

import javax.annotation.Nullable;
import java.util.*;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;
import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectActivator.createTargetedEffectActivator;

public class EnchantmentComponentHandler {

    public static void handleBlockDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof LivingEntity livingEntity) {
            var level = event.getLevel();
            var tool = event.getTool();
            for (var drop : event.getDrops()) {
                onDropSpawn(level, drop, livingEntity, tool);
            }
        }
    }

    public static void handleMobDrops(LivingDropsEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            var source = event.getSource();
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                var weapon = source.getWeaponItem();
                if (weapon != null) {
                    for (var drop : event.getDrops()) {
                        onDropSpawn(serverLevel, drop, livingEntity, weapon);
                    }
                }
            }
        }
    }

    public static void handleBreakBlock(BlockEvent.BreakEvent event) {
        Player breaker = event.getPlayer();
        if (breaker.level() instanceof ServerLevel level) {
            ItemStack tool = breaker.getMainHandItem();
            createEffectActivator(ModEnchantmentComponents.ON_BLOCK_BROKEN.get(), level)
                    .setEntityContext(level, breaker)
                    .triggerEntityEffects(tool, breaker);
        }
    }

    public static void handleArrowLoose(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var bow = event.getBow();
            var entity = event.getEntity();
            createEffectActivator(ModEnchantmentComponents.ON_SHOOT.get(), level)
                    .setEntityContext(level, entity)
                    .triggerEntityEffects(bow, entity);
        }
    }

    public static void handleKill(LivingDeathEvent event) {
        var target = event.getEntity();
        if (target.level() instanceof ServerLevel level) {
            DamageSource damageSource = event.getSource();
            ItemStack weapon = ItemStack.EMPTY;
            LivingEntity attacker = null;
            if (damageSource.getDirectEntity() instanceof AbstractArrow arrow) {
                if (arrow.getOwner() instanceof LivingEntity arrowOwner) {
                    attacker = arrowOwner;
                }
                if (arrow.firedFromWeapon != null) {
                    weapon = arrow.firedFromWeapon;
                }
            } else if (damageSource.getEntity() instanceof LivingEntity directAttacker) {
                attacker = directAttacker;
                weapon = attacker.getWeaponItem();
            }
            if (weapon.isEmpty() || attacker == null) {
                return;
            }
            createTargetedEffectActivator(ModEnchantmentComponents.ON_KILL.get(), level)
                    .setDamageContext(level, target, damageSource)
                    .triggerEntityEffects(weapon, attacker, target);
        }
    }

    public static void handleArrowDamage(LivingDamageEvent.Post event, ServerLevel level) {
        var target = event.getEntity();
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof LivingEntity attacker)) {
            return;
        }
        ItemStack weapon = arrow.firedFromWeapon;
        if (weapon == null) {
            return;
        }
        if (attacker instanceof Player player) {
            List<ItemStack> items = player.getInventory().compartments.stream().flatMap(Collection::stream).toList();
            for (ItemStack otherItem : items) {
                if (ItemStack.isSameItemSameComponents(weapon, otherItem)) {
                    weapon = otherItem; //We want to use the actual ItemStack object that the player is holding, rather than a 1:1 representation of it
                    break;
                }
            }
        }
        if (arrow.isCritArrow()) {
            onCrit(level, attacker, target, source, weapon);
        }
        createTargetedEffectActivator(ModEnchantmentComponents.ON_RANGED_HIT.get(), level)
                .setDamageContext(level, target, source).triggerEntityEffects(weapon, attacker, target);
    }

    public static void handleDirectHit(Player attacker, Entity target, DamageSource damageSource, ItemStack weapon) {
        if (attacker.level() instanceof ServerLevel level) {
            createTargetedEffectActivator(ModEnchantmentComponents.ON_DIRECT_HIT.get(), level)
                    .setDamageContext(level, target, damageSource)
                    .triggerEntityEffects(weapon, attacker, target);
        }
    }

    public static void handleCriticalHit(Player attacker, Entity target, DamageSource damageSource, ItemStack weapon) {
        if (attacker.level() instanceof ServerLevel level) {
            onCrit(level, attacker, target, damageSource, weapon);
        }
    }

    public static void handleShieldBlock(LivingShieldBlockEvent event) {
        var target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        if (!event.getBlocked()) {
            return;
        }
        var source = event.getDamageSource();
        var shield = target.getUseItem();
        var hand = target.getUsedItemHand();
        var otherHand = hand.equals(InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        var otherItem = target.getItemInHand(otherHand);
        createTargetedEffectActivator(ModEnchantmentComponents.ON_SHIELD_BLOCK.get(), level)
                .setDamageContext(level, target, source)
                .triggerEntityEffects(shield, target, target);

        if (!otherItem.is(LodestoneItemTags.SHIELD_ENCHANTABLE)) {
            createTargetedEffectActivator(ModEnchantmentComponents.ON_SHIELD_BLOCK.get(), level)
                    .setDamageContext(level, target, source)
                    .triggerEntityEffects(otherItem, target, target);

        }
    }

    public static void handleBlockImpact(Projectile projectile, @Nullable ItemStack rangedWeapon) {
        if (rangedWeapon != null && !rangedWeapon.isEmpty()) {
            if (projectile.level() instanceof ServerLevel level) {
                onBlockImpact(level, projectile, rangedWeapon);
            }
        }
    }

    public static void onDropSpawn(ServerLevel level, ItemEntity itemEntity, LivingEntity owner, ItemStack tool) {
        createEffectActivator(ModEnchantmentComponents.ON_DROP_SPAWNED.get(), level)
                .setEntityContext(level, itemEntity)
                .triggerEntityEffects(tool, owner, itemEntity);
    }

    public static void onShieldAttack(ServerLevel level, Player player) {
        var shield = player.getUseItem();
        createEffectActivator(ModEnchantmentComponents.ON_SHIELD_ATTACK.get(), level)
                .setEntityContext(level, player)
                .triggerEntityEffects(shield, player);
    }

    public static void onCrit(ServerLevel level, LivingEntity attacker, Entity target, DamageSource source, ItemStack weapon) {
        createTargetedEffectActivator(ModEnchantmentComponents.ON_CRITICAL_HIT.get(), level)
                .setDamageContext(level, target, source)
                .triggerEntityEffects(weapon, attacker, target);
    }

    public static void onBlockImpact(ServerLevel level, Projectile projectile, ItemStack rangedWeapon) {
        if (projectile.getOwner() instanceof LivingEntity owner) {
            createEffectActivator(ModEnchantmentComponents.ON_BLOCK_IMPACT.get(), level)
                    .setEntityContext(level, projectile)
                    .triggerEntityEffects(rangedWeapon, owner, projectile);
        }
    }

    public static void onEquipArmor(ItemStack item, ServerLevel level, LivingEntity living) {
        createEffectActivator(ModEnchantmentComponents.ON_EQUIP_ARMOR.get(), level)
                .setEntityContext(level, living)
                .triggerEntityEffects(item, living);
    }

    public static void onProjectileSpawned(ServerLevel level, EnchantedItemInUse item, Entity entity) {
        var rangedWeapon = entity instanceof ThrownTrident trident ? trident.getWeaponItem() : item.itemStack();
        createEffectActivator(ModEnchantmentComponents.ITEM_CONTEXT_PROJECTILE_SPAWNED.get(), level)
                .setEntityContext(level, entity)
                .triggerEntityEffects(rangedWeapon, item.owner(), entity);
    }

    public static void onPostAttack(ServerLevel level, EnchantedItemInUse item, EnchantmentTarget target, DamageSource source, Entity victim) {
        var weapon = item.itemStack();
        var enchanted = item.owner();
        createTargetedEffectActivator(ModEnchantmentComponents.ITEM_CONTEXT_POST_ATTACK.get(), level)
                .setTargetLimit(target)
                .setDamageContext(level, victim, source)
                .triggerEntityEffects(weapon, enchanted, victim);
    }

}