package team.lodestar.enchmod.datagen;

import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.EnchantmentLevelProvider;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.effects.*;
import team.lodestar.enchmod.common.enchanting.values.ExponentialValue;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import static net.minecraft.world.item.enchantment.Enchantments.*;

public class EnchantmentDatagen {

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        newEnchantments(context);
        vanillaTweaks(context);
    }

    public static void newEnchantments(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);

        register(
                context,
                ModEnchantmentKeys.BUBBLE_PRESERVATION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.BUBBLE_PRESERVATION_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.ON_DROP_SPAWNED.get(),
                                new PutItemInBubbleEffect(LevelBasedValue.perLevel(20f), LevelBasedValue.perLevel(0.02f, 0.04f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.WIND_UP,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.WIND_UP_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.WIND_UP_DURATION.get(),
                                new AddValue(LevelBasedValue.perLevel(2.0f, 0.5f))
                        )
                        .withEffect(
                                ModEnchantmentComponents.WIND_UP_COOLDOWN.get(),
                                new AddValue(LevelBasedValue.constant(6.0f))
                        )
        );

        register(
                context,
                ModEnchantmentKeys.REACH,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.REACH_ENCHANTABLE),
                                2,
                                3,
                                Enchantment.dynamicCost(5, 9),
                                Enchantment.dynamicCost(20, 9),
                                4,
                                EquipmentSlotGroup.ARMOR
                        )
                ),
                b -> addSlotBoundAttributes(b,
                        new SlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.reach"),
                                Attributes.BLOCK_INTERACTION_RANGE,
                                LevelBasedValue.perLevel(0.5f),
                                AttributeModifier.Operation.ADD_VALUE
                        ))
        );
        register(
                context,
                ModEnchantmentKeys.IRON_STANCE,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.IRON_STANCE_ENCHANTABLE),
                                2,
                                1,
                                Enchantment.dynamicCost(5, 9),
                                Enchantment.dynamicCost(20, 9),
                                4,
                                EquipmentSlotGroup.ARMOR
                        )
                ),
                b -> addSlotBoundAttributes(b,
                        new SlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.iron_stance"),
                                Attributes.KNOCKBACK_RESISTANCE,
                                LevelBasedValue.perLevel(0.25F),
                                AttributeModifier.Operation.ADD_VALUE
                        ))
        );
        register(
                context,
                ModEnchantmentKeys.QUICK_EATER,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.QUICK_EATER_ENCHANTABLE),
                                5,
                                2,
                                Enchantment.dynamicCost(10, 8),
                                Enchantment.dynamicCost(18, 8),
                                2,
                                EquipmentSlotGroup.ARMOR
                        )
                ),
                b -> addSlotBoundAttributes(b,
                        new SlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.quick_eater"),
                                ModAttributeTypes.EATING_SPEED,
                                LevelBasedValue.perLevel(0.5F),
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                        )
                ));
        register(
                context,
                ModEnchantmentKeys.STEALTH,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.STEALTH_ENCHANTABLE),
                                        5,
                                        2,
                                        Enchantment.dynamicCost(10, 8),
                                        Enchantment.dynamicCost(18, 8),
                                        2,
                                        EquipmentSlotGroup.ARMOR
                                )
                        ),
                        b -> addSlotBoundAttributes(b, new SlotBasedEnchantmentAttributeEffect(
                                        EnchMod.path("enchantment.stealth"),
                                        ModAttributeTypes.STEALTH,
                                        LevelBasedValue.perLevel(0.2F),
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ));
        register(
                context,
                ModEnchantmentKeys.SHRINK,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.SHRINK_ENCHANTABLE),
                                2,
                                2,
                                Enchantment.dynamicCost(5, 10),
                                Enchantment.dynamicCost(20, 10),
                                4,
                                EquipmentSlotGroup.ARMOR
                        )
                ),
                b -> addSlotBoundAttributes(b,
                        new SlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.shrink.scale"),
                                Attributes.SCALE,
                                LevelBasedValue.perLevel(-0.05F),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );
        register(

                context,
                ModEnchantmentKeys.PETRIFYING_GAZE,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.PETRIFYING_GAZE_ENCHANTABLE),
                                5,
                                2,
                                Enchantment.dynamicCost(10, 8),
                                Enchantment.dynamicCost(18, 8),
                                2,
                                EquipmentSlotGroup.ARMOR
                        )
                ),
                b -> addSlotBoundAttributes(b,
                        new SlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.petrifying_gaze"),
                                ModAttributeTypes.PETRIFYING_GAZE,
                                LevelBasedValue.perLevel(0.5f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );

        register(
                context,
                ModEnchantmentKeys.FRENZY,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.FRENZY_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.ATTACKER,
                                new ApplyMobEffect(
                                        HolderSet.direct(ModMobEffectTypes.FRENZY),
                                        LevelBasedValue.constant(1F),
                                        LevelBasedValue.lookup(List.of(1f, 2f, 3f, 3.5f, 4f), LevelBasedValue.perLevel(1f)),
                                        LevelBasedValue.constant(0.0F),
                                        LevelBasedValue.constant(0.0F)
                                ))
        );
        register(
                context,
                ModEnchantmentKeys.SOUL_EATER,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.SOUL_EATER_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.ON_KILL.get(),
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.VICTIM,
                                AllOf.entityEffects(
                                        new SoulEaterEffect(LevelBasedValue.constant(4), LevelBasedValue.constant(2))
                                ),
                                AllOfCondition.allOf(
                                        LootItemRandomChanceCondition.randomChance(
                                                EnchantmentLevelProvider.forEnchantmentLevel(
                                                        LevelBasedValue.lookup(List.of(0.25f, 0.35f, 0.5f, 0.75f, 1f), LevelBasedValue.perLevel(0.4f, 0.15f))
                                                )
                                        ),
                                        LootItemEntityPropertyCondition.hasProperties(
                                                LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(ModTags.EntityTypeTags.TRIGGERS_SOUL_EATER))
                                        )
                                )
                        )

        );

        register(
                context,
                ModEnchantmentKeys.FORWARD_STRIKE,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.FORWARD_STRIKE_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.ATTRIBUTES,
                                new EnchantmentAttributeEffect(
                                        EnchMod.path("enchantment.forward_strike"),
                                        Attributes.SWEEPING_DAMAGE_RATIO,
                                        new LevelBasedValue.Fraction(LevelBasedValue.perLevel(1.0F), LevelBasedValue.perLevel(2.0F, 1.0F)),
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        )
        );
        register(
                context,
                ModEnchantmentKeys.SPIN_ATTACK,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.SPIN_ATTACK_ENCHANTABLE),
                                        2,
                                        2,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.ATTACKER,
                                new ChargeSpinAttackEffect(LevelBasedValue.perLevel(1.5f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.GRUDGE,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.GRUDGE_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.VICTIM,
                                new ApplyGrudgeEffect()
                        )
                        .withEffect(
                                ModEnchantmentComponents.GRUDGE_DAMAGE.get(),
                                new AddValue(LevelBasedValue.perLevel(3.0F, 0.5f))
                        )
                        .withEffect(
                                ModEnchantmentComponents.GRUDGE_THRESHOLD.get(),
                                new AddValue(LevelBasedValue.perLevel(5.0F, -1f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.SKULL_BREAKER,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.SKULL_BREAKER_ENCHANTABLE),
                                        2,
                                        1,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.VICTIM,
                                new ApplyMobEffect(
                                        HolderSet.direct(ModMobEffectTypes.STUNNED),
                                        LevelBasedValue.constant(1F),
                                        LevelBasedValue.constant(1F),
                                        LevelBasedValue.constant(0.0F),
                                        LevelBasedValue.constant(0.0F)
                                ))
                        .withEffect(
                                ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.VICTIM,
                                new SkullBreakerEffect(
                                        LevelBasedValue.constant(5F)
                                ))
        );
        register(
                context,
                ModEnchantmentKeys.SUPLEX,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.SUPLEX_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.VICTIM,
                                new ApplySuplexEffect()
                        )
                        .withEffect(
                                ModEnchantmentComponents.SUPLEX_STRENGTH.get(),
                                new AddValue(LevelBasedValue.perLevel(1.0F, 0.5F))
                        )
                        .withEffect(
                                ModEnchantmentComponents.SUPLEX_DURATION.get(),
                                new AddValue(LevelBasedValue.perLevel(5, 5))
                        )
        );


        register(
                context,
                ModEnchantmentKeys.ARROW_PRESERVATION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.ARROW_PRESERVATION_ENCHANTABLE),
                                        2,
                                        1,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.DAMAGING_ENTITY,
                                new DropArrowEffect(LevelBasedValue.constant(1f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.NAILING,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.BALLISTA_ENCHANTABLE),
                                        2,
                                        1,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                                new CreateNailingArrowEffect(LevelBasedValue.constant(1f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.EAGLES_EYE,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.EAGLES_EYE_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                                new ModifyArrowGravityEffect(new ExponentialValue(LevelBasedValue.constant(0.86f), LevelBasedValue.perLevel(1.0f)))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.RECOIL,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.RECOIL_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.RECOIL_FORCE.get(),
                                new AddValue(LevelBasedValue.perLevel(1F))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.TEMPEST,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.SHIELD_ENCHANTABLE),
                                        2,
                                        1,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.OFFHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.TEMPEST.get(),
                                new AddValue(LevelBasedValue.perLevel(1F))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.RICOCHET,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.RICOCHET_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                                new AddRicochetsToProjectileEffect(LevelBasedValue.perLevel(1.0f, 2.0f))
                        )
        );
        register(
                context,
                ModEnchantmentKeys.GROWTH,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.GROWTH_ENCHANTABLE),
                                        2,
                                        2,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                ModEnchantmentComponents.GROWTH_STRENGTH.get(),
                                new AddValue(LevelBasedValue.perLevel(1F))
                        )
        );
    }

    public static void vanillaTweaks(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);
        HolderGetter<DamageType> damageTypes = context.lookup(Registries.DAMAGE_TYPE);
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        //Max level halved, Effectiveness doubled, added Contact Damage Requirement
        register(
                context,
                PROTECTION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        10,
                                        2,
                                        Enchantment.dynamicCost(1, 11),
                                        Enchantment.dynamicCost(12, 11),
                                        1,
                                        EquipmentSlotGroup.ARMOR
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE_PROTECTION,
                                new AddValue(LevelBasedValue.perLevel(2.0F)),
                                DamageSourceCondition.hasDamageSource(
                                        DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE))
                                )
                        )
        );
        //Max level halved, Effectiveness doubled, Ignites Direct Attackers
        register(
                context,
                FIRE_PROTECTION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        5,
                                        2,
                                        Enchantment.dynamicCost(10, 8),
                                        Enchantment.dynamicCost(18, 8),
                                        2,
                                        EquipmentSlotGroup.ARMOR
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE_PROTECTION,
                                new AddValue(LevelBasedValue.perLevel(4.0F)),
                                AllOfCondition.allOf(
                                        DamageSourceCondition.hasDamageSource(
                                                DamageSourcePredicate.Builder.damageType()
                                                        .tag(TagPredicate.is(DamageTypeTags.IS_FIRE))
                                                        .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                                        )
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.VICTIM,
                                EnchantmentTarget.DAMAGING_ENTITY,
                                new Ignite(LevelBasedValue.perLevel(1.5f)),
                                AllOfCondition.allOf(
                                        DamageSourceCondition.hasDamageSource(
                                                DamageSourcePredicate.Builder.damageType()
                                                        .tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE))
                                        )
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.ATTRIBUTES,
                                new EnchantmentAttributeEffect(
                                        ResourceLocation.withDefaultNamespace("enchantment.fire_protection"),
                                        Attributes.BURNING_TIME,
                                        LevelBasedValue.perLevel(-0.2F),
                                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                                )
                        )
        );
        //Max level halved, Effectiveness doubled
        register(
                context,
                BLAST_PROTECTION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        2,
                                        2,
                                        Enchantment.dynamicCost(5, 8),
                                        Enchantment.dynamicCost(13, 8),
                                        4,
                                        EquipmentSlotGroup.ARMOR
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE_PROTECTION,
                                new AddValue(LevelBasedValue.perLevel(4.0F)),
                                DamageSourceCondition.hasDamageSource(
                                        DamageSourcePredicate.Builder.damageType()
                                                .tag(TagPredicate.is(DamageTypeTags.IS_EXPLOSION))
                                                .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.ATTRIBUTES,
                                new EnchantmentAttributeEffect(
                                        ResourceLocation.withDefaultNamespace("enchantment.blast_protection"),
                                        Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                                        LevelBasedValue.perLevel(0.3F),
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        )
        );
        //Max level halved, Effectiveness doubled
        register(
                context,
                PROJECTILE_PROTECTION,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        5,
                                        2,
                                        Enchantment.dynamicCost(3, 6),
                                        Enchantment.dynamicCost(9, 6),
                                        2,
                                        EquipmentSlotGroup.ARMOR
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE_PROTECTION,
                                new AddValue(LevelBasedValue.perLevel(4.0F)),
                                DamageSourceCondition.hasDamageSource(
                                        DamageSourcePredicate.Builder.damageType()
                                                .tag(TagPredicate.is(DamageTypeTags.IS_PROJECTILE))
                                                .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                                )
                        )
        );
        //Max level increased by one, Chance changed from 15% per level to a flat 40%
        //Damage originally 1-5, now 1-2 per level
        register(
                context,
                THORNS,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        items.getOrThrow(ItemTags.CHEST_ARMOR_ENCHANTABLE),
                                        1,
                                        4,
                                        Enchantment.dynamicCost(10, 20),
                                        Enchantment.dynamicCost(60, 20),
                                        8,
                                        EquipmentSlotGroup.ANY
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.VICTIM,
                                EnchantmentTarget.ATTACKER,
                                AllOf.entityEffects(
                                        new DamageEntity(LevelBasedValue.perLevel(1.0F), LevelBasedValue.perLevel(2.0F), damageTypes.getOrThrow(DamageTypes.THORNS))
                                ),
                                AllOfCondition.allOf(
                                        LootItemRandomChanceCondition.randomChance(EnchantmentLevelProvider.forEnchantmentLevel(LevelBasedValue.perLevel(0.4F, 0.1F))),
                                        DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE)))
                                )
                        )
        );

        //Max level reduced by 2, Stat bonus unchanged
        register(
                context,
                Enchantments.SHARPNESS,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.SHARP_WEAPON_ENCHANTABLE),
                                        items.getOrThrow(ItemTags.SWORD_ENCHANTABLE),
                                        10,
                                        3,
                                        Enchantment.dynamicCost(1, 11),
                                        Enchantment.dynamicCost(21, 11),
                                        1,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.DAMAGE, new AddValue(LevelBasedValue.perLevel(1.0F, 0.5F)))
        );
        //Can now go on tridents, axes and maces, 25% more effective
        register(
                context,
                KNOCKBACK,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.KNOCKBACK_ENCHANTABLE),
                                        5,
                                        2,
                                        Enchantment.dynamicCost(5, 20),
                                        Enchantment.dynamicCost(55, 20),
                                        2,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.KNOCKBACK, new AddValue(LevelBasedValue.perLevel(1.25F)))
        );
        //Max level is now 5, effect scaling adjusted accordingly
        register(
                context,
                SWEEPING_EDGE,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.SWORD_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.dynamicCost(5, 9),
                                        Enchantment.dynamicCost(20, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.ATTRIBUTES,
                                new EnchantmentAttributeEffect(
                                        ResourceLocation.withDefaultNamespace("enchantment.sweeping_edge"),
                                        Attributes.SWEEPING_DAMAGE_RATIO,
                                        new LevelBasedValue.Fraction(LevelBasedValue.perLevel(1.0F), LevelBasedValue.perLevel(1.0F, 0.75F)),
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        )
        );

        //Max level reduced by 2, can also go to crossbows
        register(
                context,
                Enchantments.POWER,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.RANGED_ENCHANTABLE),
                                        10,
                                        3,
                                        Enchantment.dynamicCost(1, 10),
                                        Enchantment.dynamicCost(16, 10),
                                        1,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE,
                                new AddValue(LevelBasedValue.perLevel(0.5F)),
                                LootItemEntityPropertyCondition.hasProperties(
                                        LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                                )
                        )
        );

        //Can also go to crossbows, no longer exclusive with mending
        register(
                context,
                INFINITY,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.ItemTags.RANGED_ENCHANTABLE),
                                1,
                                1,
                                Enchantment.constantCost(20),
                                Enchantment.constantCost(50),
                                8,
                                EquipmentSlotGroup.MAINHAND
                        )
                )
        );

        //Max level set to 5, spread reduced
        register(
                context,
                Enchantments.MULTISHOT,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.CROSSBOW_ENCHANTABLE),
                                        2,
                                        5,
                                        Enchantment.constantCost(20),
                                        Enchantment.constantCost(50),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.PROJECTILE_COUNT, new AddValue(LevelBasedValue.perLevel(2.0F)))
                        .withEffect(EnchantmentEffectComponents.PROJECTILE_SPREAD, new AddValue(LevelBasedValue.perLevel(5.0F)))
        );
        //Max level set to 5, up from 4, can also go on bows.
        register(
                context,
                PIERCING,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ModTags.ItemTags.RANGED_ENCHANTABLE),
                                        10,
                                        5,
                                        Enchantment.dynamicCost(1, 10),
                                        Enchantment.constantCost(50),
                                        1,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.PROJECTILE_PIERCING, new AddValue(LevelBasedValue.perLevel(1.0F)))
        );

        //Max level set to 3 down from 5, originally each level gave 50% extra damage per block, not the first gives 100% while the latter two grant 75%
        register(
                context,
                Enchantments.DENSITY,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.MACE_ENCHANTABLE),
                                        5,
                                        3,
                                        Enchantment.dynamicCost(5, 8),
                                        Enchantment.dynamicCost(25, 8),
                                        2,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK, new AddValue(LevelBasedValue.perLevel(1.0F, 0.75F)))
        );
        //Max level set to 3 down from 4, 20% Armor Piercing per level instead of 15%
        register(
                context,
                Enchantments.BREACH,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.MACE_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(15, 9),
                                        Enchantment.dynamicCost(65, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(EnchantmentEffectComponents.ARMOR_EFFECTIVENESS, new AddValue(LevelBasedValue.perLevel(-0.2f)))
        );
        //Effectiveness slightly lowered, similar to how it was before mojang buffed the hell out of it.
        register(
                context,
                WIND_BURST,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.MACE_ENCHANTABLE),
                                        2,
                                        3,
                                        Enchantment.dynamicCost(15, 9),
                                        Enchantment.dynamicCost(65, 9),
                                        4,
                                        EquipmentSlotGroup.MAINHAND
                                )
                        )
                        .withEffect(
                                EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.ATTACKER,
                                EnchantmentTarget.ATTACKER,
                                new ExplodeEffect(
                                        false,
                                        Optional.empty(),
                                        Optional.of(LevelBasedValue.lookup(List.of(1.2F, 1.6F, 2F), LevelBasedValue.perLevel(1.2F, 0.4F))),
                                        blocks.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()),
                                        Vec3.ZERO,
                                        LevelBasedValue.constant(3.5F),
                                        false,
                                        Level.ExplosionInteraction.TRIGGER,
                                        ParticleTypes.GUST_EMITTER_SMALL,
                                        ParticleTypes.GUST_EMITTER_LARGE,
                                        SoundEvents.WIND_CHARGE_BURST
                                ),
                                LootItemEntityPropertyCondition.hasProperties(
                                        LootContext.EntityTarget.DIRECT_ATTACKER,
                                        EntityPredicate.Builder.entity()
                                                .flags(EntityFlagsPredicate.Builder.flags().setIsFlying(false))
                                                .moving(MovementPredicate.fallDistance(MinMaxBounds.Doubles.atLeast(1.5)))
                                )
                        )
        );
    }

    private static void addSlotBoundAttributes(Enchantment.Builder builder, SlotBasedEnchantmentAttributeEffect... effects) {
        for (SlotBasedEnchantmentAttributeEffect effect : effects) {
            withEffect(builder, ModEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get(), effect);
        }
    }
    private static void withEffect(Enchantment.Builder builder, DataComponentType<List<SlotBasedEnchantmentAttributeEffect>> componentType, SlotBasedEnchantmentAttributeEffect effect) {
        builder.getEffectsList(componentType).add(effect);
    }

    private static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> key, Enchantment.Builder builder, Consumer<Enchantment.Builder> builderConsumer) {
        builderConsumer.accept(builder);
        context.register(key, builder.build(key.location()));
    }

    private static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> key, Enchantment.Builder builder) {
        context.register(key, builder.build(key.location()));
    }
}