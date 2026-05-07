package team.lodestar.enchmod.core.handlers.enchantment;

import net.minecraft.core.component.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.*;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModRarities;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.toolkit.util.StringUtils;
import team.lodestar.lodestone.registry.common.tag.*;
import team.lodestar.wayward_attributes.AttributeDisplay;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.*;
import java.util.List;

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

    public static void handleRomanNumeralAddition(MutableComponent mutablecomponent, ItemStack stack) {
        if (stack.isEnchanted()) {
            var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY);
            int level = component.getTotalCapacity();

            String romanLevel = StringUtils.intToRoman(level);
            Style style = Style.EMPTY;
            var rarityStyle = stack.getRarity().getStyleModifier().apply(style);
            TextColor color = rarityStyle.getColor();
            int romanColor = 0;
            if (color != null) {
                Color darkerColor = ColorHelper.darker(ColorHelper.getColor(color.getValue()), 2);
                romanColor = ColorHelper.getColor(darkerColor);
            }

            MutableComponent romanLevelComponent = Component.literal(" " + romanLevel).withColor(romanColor);
            mutablecomponent.append(romanLevelComponent);
        }
    }

    //TODO this should be a config value later (enabled by default). Add once Lodestone config is implemented
    public static List<Component> modifyAttributeColorForRarity(List<Component> ogList, ItemStack stack, TooltipFlag tooltipFlag) {
        Rarity rarity = stack.getRarity();
        if (rarity == Rarity.COMMON) return ogList;

        var rarityStyle = stack.getRarity().getStyleModifier().apply(Style.EMPTY);
        TextColor color = rarityStyle.getColor();
        int finalColor = 0;
        if (color != null) {
            Color brighterColor = ColorHelper.brighter(ColorHelper.getColor(color.getValue()), 1, rarity == ModRarities.CURSED_RARITY_ENUM_PROXY.getValue() ? 0.3F : 0.5);
            finalColor = ColorHelper.getColor(brighterColor);
        }
        int size = ogList.size();
        for (int i = 0; i < size; i++) {
            var currentComponent = ogList.get(i);
            if (isAttributeComponent(currentComponent)) {
                var newComponent = currentComponent.copy().setStyle(Style.EMPTY.withColor(finalColor));
                ogList.set(i, newComponent);
            }

        }

        return ogList;
    }

    private static boolean isAttributeComponent(Component comp) {
        for (Component sibling : comp.getSiblings()) {
            if (sibling.getContents() instanceof TranslatableContents translatableContents) {
                if (translatableContents.getKey().contains("attribute")) {
                    return true;
                }
                for (Object arg : translatableContents.getArgs()) {
                    if (!(arg instanceof MutableComponent component)) {
                        continue;
                    }
                    if (!(component.getContents() instanceof TranslatableContents argContents)) {
                        continue;
                    }
                    if (argContents.getKey().contains("attribute.name.")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static ItemStack raiseCapacity(ItemStack stack) {
        var newStack = stack.copy();
        var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY);
        component = component.increaseEnchantmentCapacity(newStack, 1);
        EnchantmentComponentHandler.setEnchantmentComponentItemData(newStack, component);
        return newStack;
    }

    public static void setEnchantmentComponentItemData(ItemStack stack, WaywardItemEnchantmentsDataComponent component) {
        EnchantmentComponentHandler.modifyRarityForCapacity(stack, component);
        stack.set(ModDataComponents.ENCHANTMENT_BRICKS, component);
    }

    public static void modifyRarityForCapacity(ItemStack stack, WaywardItemEnchantmentsDataComponent component) {
        Rarity rarity = getRarityForCapacity(stack, component.getTotalCapacity(), component.getCursedBeltCapacity());
        stack.set(DataComponents.RARITY, rarity);
    }

    private static Rarity getRarityForCapacity(ItemStack stack, int capacity, int cursedCapacity) {
        Rarity originalRarity = stack.getRarity();
        Rarity finalRarity;
        if (capacity <= 4) {
            finalRarity = Rarity.UNCOMMON;
        } else if (capacity <= 8) {
            finalRarity = Rarity.RARE;
        } else if (capacity == 9) {
            finalRarity = Rarity.EPIC;
        } else {
            finalRarity = ModRarities.CURSED_RARITY_ENUM_PROXY.getValue();
        }
        if (cursedCapacity > 0) {
            finalRarity = ModRarities.CURSED_RARITY_ENUM_PROXY.getValue();
        }
        return originalRarity.compareTo(finalRarity) <= 0 ? finalRarity : originalRarity;
    }
}