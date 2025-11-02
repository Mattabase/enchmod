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
                    .setEntityContext(level, breaker, tool)
                    .triggerEntityEffects(tool, breaker);
        }
    }

    public static void handleArrowLoose(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var bow = event.getBow();
            var entity = event.getEntity();
            createEffectActivator(ModEnchantmentComponents.ON_SHOOT.get(), level)
                    .setEntityContext(level, entity, bow)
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
                    .setDamageContext(level, target, damageSource, weapon)
                    .triggerEntityEffects(weapon, attacker, target);
        }
    }

    public static void handleArrowDamage(LivingDamageEvent.Post event) {
        var target = event.getEntity();
        if (target.level() instanceof ServerLevel level) {
            if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
                if (arrow.getOwner() instanceof LivingEntity attacker) {
                    ItemStack weapon = arrow.firedFromWeapon;
                    if (weapon != null) {
                        if (attacker instanceof Player player) {
                            List<ItemStack> items = player.getInventory().compartments.stream().flatMap(Collection::stream).toList();
                            for (ItemStack otherItem : items) {
                                if (ItemStack.isSameItemSameComponents(weapon, otherItem)) {
                                    weapon = otherItem; //We want to use the actual ItemStack object that the player is holding, rather than a 1:1 representation of it
                                    break;
                                }
                            }
                        }
                        DamageSource source = event.getSource();
                        if (arrow.isCritArrow()) {
                            onCrit(level, attacker, target, source, weapon);
                        }
                        createTargetedEffectActivator(ModEnchantmentComponents.ON_RANGED_HIT.get(), level)
                                .setDamageContext(level, target, source, weapon)
                                .triggerEntityEffects(weapon, attacker, target);
                    }
                }
            }
        }
    }

    public static void handleDirectHit(Player attacker, Entity target, DamageSource damageSource, ItemStack weapon) {
        if (attacker.level() instanceof ServerLevel level) {
            createTargetedEffectActivator(ModEnchantmentComponents.ON_DIRECT_HIT.get(), level)
                    .setDamageContext(level, target, damageSource, weapon)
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
                .setDamageContext(level, target, source, shield)
                .triggerEntityEffects(shield, target, target);

        if (!otherItem.is(LodestoneItemTags.SHIELD_ENCHANTABLE)) {
            createTargetedEffectActivator(ModEnchantmentComponents.ON_SHIELD_BLOCK.get(), level)
                    .setDamageContext(level, target, source, otherItem)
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
                .setEntityContext(level, itemEntity, tool)
                .triggerEntityEffects(tool, owner, itemEntity);
    }

    public static void onShieldAttack(ServerLevel level, Player player) {
        var shield = player.getUseItem();
        createEffectActivator(ModEnchantmentComponents.ON_SHIELD_ATTACK.get(), level)
                .setEntityContext(level, player, shield)
                .triggerEntityEffects(shield, player);
    }

    public static void onCrit(ServerLevel level, LivingEntity attacker, Entity target, DamageSource source, ItemStack weapon) {
        createTargetedEffectActivator(ModEnchantmentComponents.ON_CRITICAL_HIT.get(), level)
                .setDamageContext(level, target, source, weapon)
                .triggerEntityEffects(weapon, attacker, target);
    }

    public static void onBlockImpact(ServerLevel level, Projectile projectile, ItemStack rangedWeapon) {
        if (projectile.getOwner() instanceof LivingEntity owner) {
            createEffectActivator(ModEnchantmentComponents.ON_BLOCK_IMPACT.get(), level)
                    .setEntityContext(level, projectile, rangedWeapon)
                    .triggerEntityEffects(rangedWeapon, owner, projectile);
        }
    }

    public static void onProjectileSpawned(ServerLevel level, EnchantedItemInUse item, Entity entity) {
        var rangedWeapon = entity instanceof ThrownTrident trident ? trident.getWeaponItem() : item.itemStack();
        createEffectActivator(ModEnchantmentComponents.ITEM_CONTEXT_PROJECTILE_SPAWNED.get(), level)
                .setEntityContext(level, entity, rangedWeapon)
                .triggerEntityEffects(rangedWeapon, item.owner(), entity);
    }


    public static <T> EnchantmentActivator<T> createEffectActivator(DataComponentType<List<ConditionalEffect<T>>> componentType, ServerLevel level) {
        return new EnchantmentActivator<>(Either.left(componentType), level);
    }

    public static <T> EnchantmentActivator<T> createTargetedEffectActivator(DataComponentType<List<TargetedConditionalEffect<T>>> componentType, ServerLevel level) {
        return new EnchantmentActivator<>(Either.right(componentType), level);
    }

    //TODO: move this to lodestone
    public static class EnchantmentActivator<T> {

        private final Either<DataComponentType<List<ConditionalEffect<T>>>, DataComponentType<List<TargetedConditionalEffect<T>>>> componentType;
        private final ServerLevel level;

        private ContextSupplier contextSupplier;

        private EnchantmentActivator(Either<DataComponentType<List<ConditionalEffect<T>>>, DataComponentType<List<TargetedConditionalEffect<T>>>> componentType, ServerLevel level) {
            this.componentType = componentType;
            this.level = level;
        }

        public EnchantmentActivator<T> setItemContext(ItemStack enchantedItem) {
            return setContext((enchantmentLevel -> Enchantment.itemContext(level, enchantmentLevel, enchantedItem)));
        }

        public EnchantmentActivator<T> setDamageContext(ServerLevel level, Entity attackedEntity, DamageSource damageSource, @Nullable ItemStack enchantedItem) {
            return setContext((enchantmentLevel -> damageContext(level, enchantmentLevel, attackedEntity, damageSource, enchantedItem)));
        }

        public EnchantmentActivator<T> setEntityContext(ServerLevel level, Entity entity, @Nullable ItemStack enchantedItem) {
            return setEntityContext(level, entity, entity.position(), enchantedItem);
        }

        public EnchantmentActivator<T> setEntityContext(ServerLevel level, Entity entity, Vec3 origin, @Nullable ItemStack enchantedItem) {
            return setContext((enchantmentLevel -> entityContext(level, enchantmentLevel, entity, origin, enchantedItem)));
        }

        public EnchantmentActivator<T> setContext(ContextSupplier contextSupplier) {
            this.contextSupplier = contextSupplier;
            return this;
        }

        public void triggerEntityEffects(ItemStack enchantedItem, LivingEntity target) {
            triggerEntityEffects(enchantedItem, target, target);
        }

        public void triggerEntityEffects(ItemStack enchantedItem, LivingEntity enchanted, Entity target) {
            triggerEntityEffects(new EnchantedItemInUse(enchantedItem, null, enchanted, (item) -> {
            }), target);
        }

        public void triggerEntityEffects(EnchantedItemInUse enchantedItem, Entity target) {
            applyEffects((effect, entity, enchantmentLevel) -> {
                if (effect instanceof EnchantmentEntityEffect entityEffect) {
                    entityEffect.apply(level, enchantmentLevel, enchantedItem, entity, entity.position());
                }
            }, enchantedItem.itemStack(), target);
        }

        public float countValue(ItemStack enchantedItem, Entity target) {
            MutableFloat value = new MutableFloat(0);
            applyEffects((effect, entity, enchantmentLevel) -> {
                if (effect instanceof EnchantmentValueEffect valueEffect) {
                    value.setValue(valueEffect.process(enchantmentLevel, level.getRandom(), value.getValue()));
                }
            }, enchantedItem, target);
            return value.getValue();
        }

        public float countValue(LivingEntity target) {
            MutableFloat value = new MutableFloat(0);
            applyEffects((effect, entity, enchantmentLevel) -> {
                if (effect instanceof EnchantmentValueEffect valueEffect) {
                    value.setValue(valueEffect.process(enchantmentLevel, level.getRandom(), value.getValue()));
                }
            }, target);
            return value.getValue();
        }

        public void applyEffects(EnchantmentApplier<T> applier, ItemStack enchantedItem, Entity target) {
            if (contextSupplier == null) {
                throw new IllegalStateException("Context is not set");
            }

            EnchantmentHelper.runIterationOnItem(enchantedItem, ((enchantment, enchantmentLevel) -> {
                LootContext context = contextSupplier.getContext(enchantmentLevel);
                componentType.ifLeft(componentType -> {
                    for (ConditionalEffect<T> effect : enchantment.value().getEffects(componentType)) {
                        if (effect.matches(context)) {
                            applier.apply(effect.effect(), target, enchantmentLevel);
                        }
                    }
                });
                componentType.ifRight(componentType -> {
                    for (TargetedConditionalEffect<T> effect : enchantment.value().getEffects(componentType)) {
                        if (effect.matches(context)) {
                            DamageSource source = context.getParam(LootContextParams.DAMAGE_SOURCE);
                            Entity entity = switch (effect.affected()) {
                                case ATTACKER -> source.getEntity();
                                case DAMAGING_ENTITY -> source.getDirectEntity();
                                case VICTIM -> target;
                            };
                            if (entity != null) {
                                applier.apply(effect.effect(), entity, enchantmentLevel);
                            }
                        }
                    }
                });
            }));
        }

        public void applyEffects(EnchantmentApplier<T> applier, LivingEntity target) {
            if (contextSupplier == null) {
                throw new IllegalStateException("Context is not set");
            }

            EnchantmentHelper.runIterationOnEquipment(target, ((enchantment, enchantmentLevel, enchantedItem) -> {
                LootContext context = contextSupplier.getContext(enchantmentLevel);
                componentType.ifLeft(componentType -> {
                    for (ConditionalEffect<T> effect : enchantment.value().getEffects(componentType)) {
                        if (effect.matches(context)) {
                            applier.apply(effect.effect(), target, enchantmentLevel);
                        }
                    }
                });
                componentType.ifRight(componentType -> {
                    for (TargetedConditionalEffect<T> effect : enchantment.value().getEffects(componentType)) {
                        if (effect.matches(context)) {
                            DamageSource source = context.getParam(LootContextParams.DAMAGE_SOURCE);
                            Entity entity = switch (effect.affected()) {
                                case ATTACKER -> source.getEntity();
                                case DAMAGING_ENTITY -> source.getDirectEntity();
                                case VICTIM -> target;
                            };
                            if (entity != null) {
                                applier.apply(effect.effect(), entity, enchantmentLevel);
                            }
                        }
                    }
                });
            }));
        }

        public static LootContext entityContext(ServerLevel level, int enchantmentLevel, Entity entity, Vec3 origin, @Nullable ItemStack tool) {
            LootParams lootparams = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, entity)
                    .withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel)
                    .withParameter(LootContextParams.ORIGIN, origin)
                    .withOptionalParameter(LootContextParams.TOOL, tool)
                    .create(LootContextParamSets.ENCHANTED_ENTITY);
            return new LootContext.Builder(lootparams).create(Optional.empty());
        }

        public static LootContext damageContext(ServerLevel level, int enchantmentLevel, Entity entity, DamageSource damageSource, @Nullable ItemStack tool) {
            LootParams lootparams = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, entity)
                    .withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel)
                    .withParameter(LootContextParams.ORIGIN, entity.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity())
                    .withOptionalParameter(LootContextParams.TOOL, tool)
                    .create(LootContextParamSets.ENCHANTED_DAMAGE);
            return new LootContext.Builder(lootparams).create(Optional.empty());
        }

        public interface ContextSupplier {
            LootContext getContext(int enchantmentLevel);
        }

        public interface EnchantmentApplier<T> {
            default void apply(T effect, int enchantmentLevel) {
                apply(effect, null, enchantmentLevel);
            }

            void apply(T effect, Entity target, int enchantmentLevel);
        }
    }
}