package team.lodestar.enchmod.datagen.enchantment;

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
import net.minecraft.tags.*;
import net.minecraft.util.Unit;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.effect.*;
import team.lodestar.enchmod.common.enchanting.effect.cloaked.EnterStealthEffect;
import team.lodestar.enchmod.common.enchanting.effect.cloaked.TickStealthEffect;
import team.lodestar.enchmod.common.enchanting.effect.counter_attack.ApplyCounterEffect;
import team.lodestar.enchmod.common.enchanting.effect.counter_attack.TriggerCounterDamageEffect;
import team.lodestar.enchmod.common.enchanting.effect.generic.ApplyStackingEffect;
import team.lodestar.enchmod.common.enchanting.effect.generic.RepairItemEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.AddBubbleTrailToProjectileEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.AddGrowthToProjectileEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.AddRicochetToProjectileEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.ModifyProjectileGravityEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.arrow.*;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.*;
import team.lodestar.enchmod.common.enchanting.effect.protection.BlastProtectionRetaliate;
import team.lodestar.enchmod.common.enchanting.effect.protection.FireProtectionIgnite;
import team.lodestar.enchmod.common.enchanting.effect.whirlwind.ChargeWhirlwindEffect;
import team.lodestar.enchmod.common.enchanting.effect.whirlwind.TriggerWhirlwindEffect;
import team.lodestar.enchmod.common.enchanting.value.ExponentialValue;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.registry.common.LodestoneEnchantmentComponents;
import team.lodestar.lodestone.registry.common.tag.LodestoneItemTags;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneSlotBasedEnchantmentAttributeEffect;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import static net.minecraft.world.item.enchantment.Enchantments.*;

public class EnchmodEnchantmentDatagen {

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        newEnchantments(context);
        vanillaTweaks(context);
    }

    public static void newEnchantments(BootstrapContext<Enchantment> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        //Frost Aspect
        register(context, ModEnchantmentKeys.FROST_ASPECT, EquipmentSlotGroup.MAINHAND, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.DEFINE_FROST_ASPECT.get(), new DefineFrostAspectEffect(
                    LevelBasedValue.perLevel(6f, 4f),
                    LevelBasedValue.perLevel(4f, 2f),
                    LevelBasedValue.perLevel(8f, 4f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddFrostAspectToProjectileEffect()
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_POST_ATTACK.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerFrostAspectEffect(),
                    AllOfCondition.allOf(
                            InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE))),
                            DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.TRIGGERS_ASPECTS)))
                    )
            );
        });
        //Flux Aspect
        register(context, ModEnchantmentKeys.FLUX_ASPECT, EquipmentSlotGroup.MAINHAND, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.DEFINE_FLUX_ASPECT.get(), new DefineFluxAspectEffect(
                    LevelBasedValue.perLevel(6f),
                    LevelBasedValue.perLevel(2f, 1f),
                    LevelBasedValue.perLevel(4f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddFluxAspectToProjectileEffect()
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_POST_ATTACK.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerFluxAspectEffect(),
                    AllOfCondition.allOf(
                            InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE))),
                            DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.TRIGGERS_ASPECTS)))
                    )
            );
        });

        //Insight
        register(context, ModEnchantmentKeys.INSIGHT, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.BLOCK_EXPERIENCE,
                    new MultiplyValue(LevelBasedValue.perLevel(1.4f, 0.2f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.MINING_ENCHANTABLE))
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_MOB_EXPERIENCE.get(),
                    new MultiplyValue(LevelBasedValue.perLevel(1.4f, 0.2f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.WEAPON_ENCHANTABLE))
            );
        });
        //Wind Up
        register(context, ModEnchantmentKeys.WIND_UP, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.WIND_UP_COOLDOWN.get(),
                    new AddValue(LevelBasedValue.constant(20.0f))
            );
            //Melee Weapons
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new TriggerWindUpEffect(ModMobEffectTypes.WEAPON_WIND_UP, LevelBasedValue.perLevel(3f, 0.5f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.MELEE_ENCHANTABLE))
            );
            //Tools
            b.withEffect(
                    ModEnchantmentComponents.ON_BLOCK_BROKEN.get(),
                    new TriggerWindUpEffect(ModMobEffectTypes.TOOL_WIND_UP, LevelBasedValue.perLevel(2f, 1.5f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.MINING_ENCHANTABLE))
            );
            //Ranged Weapons
            b.withEffect(
                    ModEnchantmentComponents.ON_SHOOT.get(),
                    new TriggerWindUpEffect(ModMobEffectTypes.RANGED_WIND_UP, LevelBasedValue.perLevel(3f, 0.5f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE))
            );
        });
        //Bubble Preservation
        register(context, ModEnchantmentKeys.BUBBLE_PRESERVATION, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_DROP_SPAWNED.get(),
                        new PutItemInBubbleEffect(
                                LevelBasedValue.perLevel(20f, 10f),
                                LevelBasedValue.perLevel(0.05f)
                        )
                )
        );
        //Curse of Voiding
        register(context, ModEnchantmentKeys.VOIDING_CURSE, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_DROP_SPAWNED.get(),
                        new VoidItemEffect()
                )
        );
        //Pull Hook
        register(context, ModEnchantmentKeys.PULL_HOOK, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.PULL_HOOK_VELOCITY.get(),
                        new AddValue(LevelBasedValue.perLevel(0.75f, 0.5f))
                )
        );
        //Ink Snare
        register(context, ModEnchantmentKeys.INK_SNARE, EquipmentSlotGroup.MAINHAND, b ->
                {

                }
        );
        //Twin Catch
        register(context, ModEnchantmentKeys.TWIN_CATCH, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.TWIN_CATCH_CHANCE.get(),
                        new AddValue(LevelBasedValue.perLevel(0.15f))
                )
        );
        //Hook Efficiency
        register(context, ModEnchantmentKeys.HOOK_EFFICIENCY, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.BOBBER_VELOCITY.get(),
                        new AddValue(LevelBasedValue.perLevel(0.2f))
                )
        );

        //Shrink
        register(context, ModEnchantmentKeys.SHRINK, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.shrink.scale"),
                                Attributes.SCALE,
                                LevelBasedValue.perLevel(-0.12f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );
        //Iron Stance
        register(context, ModEnchantmentKeys.IRON_STANCE, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.iron_stance"),
                                Attributes.KNOCKBACK_RESISTANCE,
                                LevelBasedValue.perLevel(0.2f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );

        //Counter Pulse
        register(context, ModEnchantmentKeys.COUNTER_PULSE, EquipmentSlotGroup.ARMOR, b ->
                b.withEffect(EnchantmentEffectComponents.POST_ATTACK,
                        EnchantmentTarget.VICTIM,
                        EnchantmentTarget.ATTACKER,
                        new TriggerCounterPulseEffect(LevelBasedValue.perLevel(2.5F, 1F), LevelBasedValue.perLevel(1F, 1F))
                )
        );

        //Curse of Glass
        register(context, ModEnchantmentKeys.GLASS_CURSE, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.glass_curse"),
                                Attributes.ARMOR,
                                LevelBasedValue.perLevel(-0.1f),
                                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )
                )
        );

        //Quick Eater
        register(context, ModEnchantmentKeys.QUICK_EATER, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.quick_eater"),
                                WaywardAttributeTypes.EATING_SPEED,
                                LevelBasedValue.perLevel(0.5f),
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                        )
                )
        );
        //Petrifying Gaze
        register(context, ModEnchantmentKeys.PETRIFYING_GAZE, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.petrifying_gaze"),
                                ModAttributeTypes.PETRIFICATION_SLOWDOWN,
                                LevelBasedValue.perLevel(0.25f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );

        //Reach
        register(context, ModEnchantmentKeys.REACH, EquipmentSlotGroup.ARMOR, b ->
                addSlotBoundAttributes(b,
                        new LodestoneSlotBasedEnchantmentAttributeEffect(
                                EnchMod.path("enchantment.reach"),
                                Attributes.BLOCK_INTERACTION_RANGE,
                                LevelBasedValue.perLevel(0.5f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );
        //Healing Aura
        register(context, ModEnchantmentKeys.HEALING_AURA, EquipmentSlotGroup.ARMOR, b ->
                b.withEffect(
                        EnchantmentEffectComponents.TICK,
                        new TickHealingAuraEffect(
                                LevelBasedValue.constant(2),
                                LevelBasedValue.lookup(List.of(4f, 2f), LevelBasedValue.constant(1f)))
                )
        );

        register(context, ModEnchantmentKeys.MAGIC_BARRIER, EquipmentSlotGroup.ARMOR, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.HAS_MAGIC_BARRIER.get(), Unit.INSTANCE);
            b.withEffect(ModEnchantmentComponents.ON_EQUIP_ARMOR.get(),
                    new TriggerMagicBarrierEffect(
                            LevelBasedValue.lookup(List.of(6f, 4f), LevelBasedValue.constant(1f)),
                            LevelBasedValue.constant(0.75f)
                    )
            );
        });

        register(context, ModEnchantmentKeys.SAFETY_SHELL, EquipmentSlotGroup.ARMOR, b ->{
            b.withSpecialEffect(ModEnchantmentComponents.HAS_SAFETY_SHELL.get(), Unit.INSTANCE);
            b.withEffect(ModEnchantmentComponents.ON_EQUIP_ARMOR.get(),
                    new TriggerSafetyShellEffect(
                            LevelBasedValue.constant(30f)
                    )
            );
        });

        //Stealth
        register(context, ModEnchantmentKeys.STEALTH, EquipmentSlotGroup.ARMOR, b -> {
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.stealth"),
                            WaywardAttributeTypes.DETECTION_RADIUS,
                            LevelBasedValue.perLevel(-0.2f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.TICK,
                    new TickStealthEffect(
                            LevelBasedValue.constant(4),
                            LevelBasedValue.perLevel(4f, 2f)
                    ));
        });
        //Meditation
        register(context, ModEnchantmentKeys.MEDITATION, EquipmentSlotGroup.ARMOR, b ->
                b.withEffect(
                        EnchantmentEffectComponents.TICK,
                        new TickMeditationEffect(
                                LevelBasedValue.constant(1),
                                LevelBasedValue.constant(0.2f),
                                LevelBasedValue.lookup(List.of(5f, 4f), LevelBasedValue.constant(3f))
                        )
                )
        );

        //Marathon
        register(context, ModEnchantmentKeys.MARATHON, EquipmentSlotGroup.FEET, b -> b.withEffect(
                EnchantmentEffectComponents.TICK,
                new TickMarathonEffect(
                        LevelBasedValue.perLevel(8, 4),
                        LevelBasedValue.perLevel(1.4f, 0.3f),
                        LevelBasedValue.perLevel(6f, 2f),
                        LevelBasedValue.perLevel(2f)
                )
        ));
        //Hitchhiker
        register(context, ModEnchantmentKeys.HITCHHIKER, EquipmentSlotGroup.FEET, b -> {
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.hitchhiker"),
                            WaywardAttributeTypes.JUMPING_EXHAUSTION,
                            LevelBasedValue.perLevel(-0.1f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.hitchhiker"),
                            WaywardAttributeTypes.SPRINTING_EXHAUSTION,
                            LevelBasedValue.perLevel(-0.15f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        });
        //Head Stomper
        register(context, ModEnchantmentKeys.HEAD_STOMPER, EquipmentSlotGroup.FEET, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.TICK,
                    new TickHeadStomperEffect(
                            LevelBasedValue.perLevel(4.0f, 3f),
                            LevelBasedValue.perLevel(1.0f, 0.5f),
                            LevelBasedValue.perLevel(0.75f, 0.25f)
                    )
            );
        });
        //Curse of Frailty
        register(context, ModEnchantmentKeys.FRAILTY_CURSE, EquipmentSlotGroup.FEET, b -> {
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.frailty_curse"),
                            Attributes.FALL_DAMAGE_MULTIPLIER,
                            LevelBasedValue.perLevel(0.3f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        });

        //Taunt
        register(context, ModEnchantmentKeys.TAUNT, EquipmentSlotGroup.OFFHAND, b -> {

        });
        //Tempest
        register(context, ModEnchantmentKeys.TEMPEST, EquipmentSlotGroup.OFFHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_SHIELD_BLOCK.get(),
                    EnchantmentTarget.VICTIM,
                    EnchantmentTarget.VICTIM,
                    new ExplodeEffect(
                            true,
                            Optional.empty(),
                            Optional.of(LevelBasedValue.perLevel(1.5f, 0.75f)),
                            blocks.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()),
                            new Vec3(0, 0.45f, 0),
                            LevelBasedValue.constant(1.75f),
                            false,
                            Level.ExplosionInteraction.TRIGGER,
                            ParticleTypes.GUST_EMITTER_SMALL,
                            ParticleTypes.GUST_EMITTER_LARGE,
                            SoundEvents.WIND_CHARGE_BURST
                    ));
        });
        //Shield Bash
        register(context, ModEnchantmentKeys.SHIELD_BASH, EquipmentSlotGroup.OFFHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_SHIELD_ATTACK.get(),
                    new TriggerShieldBashEffect(LevelBasedValue.perLevel(6f, 4f),
                            LevelBasedValue.perLevel(1f, 0.5f),
                            LevelBasedValue.perLevel(4f, -0.5f)
                    )
            );
        });


        //Weighed
        register(context, ModEnchantmentKeys.WEIGHTED, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.weighed"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(-0.25f, -0.1f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new AddValue(LevelBasedValue.perLevel(1.0f))
            );
        });
        //Ripper
        register(context, ModEnchantmentKeys.RIPPER, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.VICTIM,
                        new TriggerRipperEffect(LevelBasedValue.perLevel(1, 1))
                )
        );
        //Curse of Weight
        register(context, ModEnchantmentKeys.WEIGHT_CURSE, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.ATTRIBUTES,
                        new EnchantmentAttributeEffect(
                                EnchMod.path("enchantment.weight_curse"),
                                Attributes.ATTACK_SPEED,
                                LevelBasedValue.perLevel(-0.15f),
                                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )
                )
        );

        //Suplex
        register(context, ModEnchantmentKeys.SUPLEX, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new ApplySuplexEffect(LevelBasedValue.perLevel(2f, 0.5f), LevelBasedValue.perLevel(0.3f, 0.1f))
            );
        });
        //Shockwave
        register(context, ModEnchantmentKeys.SHOCKWAVE, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerShockwaveEffect(LevelBasedValue.perLevel(0.5f, 0.25f), LevelBasedValue.perLevel(0.6f, 0.4f))
            );
        });
        //Skull Breaker
        register(context, ModEnchantmentKeys.SKULL_BREAKER, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new ApplyStunEffect(LevelBasedValue.perLevel(0.4f, 0.6f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.skull_breaker"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(-0.1f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });

        //Soul Rupture
        register(context, ModEnchantmentKeys.SOUL_RUPTURE, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(ModEnchantmentComponents.ON_KILL.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerSoulRuptureEffect(LevelBasedValue.perLevel(5F, 2F), LevelBasedValue.perLevel(1.5F, 0.5F), LevelBasedValue.perLevel(3F, 1.5F))
            );
        });

        //Meteor
        register(context, ModEnchantmentKeys.METEOR, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.VICTIM,
                        new TriggerMeteorSlamEffect(LevelBasedValue.perLevel(2f, 1f), LevelBasedValue.perLevel(4f, 2f), LevelBasedValue.constant(8f)),
                        LootItemEntityPropertyCondition.hasProperties(
                                LootContext.EntityTarget.DIRECT_ATTACKER,
                                EntityPredicate.Builder.entity()
                                        .flags(EntityFlagsPredicate.Builder.flags().setIsFlying(false))
                                        .moving(MovementPredicate.fallDistance(MinMaxBounds.Doubles.atLeast(1.5)))
                        )
                )
        );
        //Light Alloy
        register(context, ModEnchantmentKeys.LIGHT_ALLOY, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.light_alloy"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(0.15f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        });
        //Curse of Dullness
        register(context, ModEnchantmentKeys.DULLNESS_CURSE, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new MultiplyValue(LevelBasedValue.perLevel(0.85f, -0.15f))
            );
        });

        //Cutthroat
        register(context, ModEnchantmentKeys.CUTTHROAT, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.cutthroat"),
                            Attributes.ENTITY_INTERACTION_RANGE,
                            LevelBasedValue.perLevel(-0.12f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );

            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.cutthroat"),
                            WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS,
                            LevelBasedValue.perLevel(-0.12f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.cutthroat"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(0.2f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        });
        //Long Sword
        register(context, ModEnchantmentKeys.LONGSWORD, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.longsword"),
                            Attributes.ENTITY_INTERACTION_RANGE,
                            LevelBasedValue.perLevel(0.2f, 0.15f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.longsword"),
                            WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS,
                            LevelBasedValue.perLevel(0.2f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.longsword"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(-0.2f, -0.1f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );

        });
        //Whirlwind
        register(context, ModEnchantmentKeys.WHIRLWIND, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new ChargeWhirlwindEffect(LevelBasedValue.constant(3f))
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_POST_ATTACK.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new TriggerWhirlwindEffect(LevelBasedValue.perLevel(2f), LevelBasedValue.perLevel(0.75f, 0.5f)),
                    InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.KNIFE_ENCHANTABLE)))
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_POST_ATTACK.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new TriggerWhirlwindEffect(LevelBasedValue.perLevel(1.5f), LevelBasedValue.perLevel(0.75f, 0.5f)),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.KNIFE_ENCHANTABLE))
            );
        });
        //Smoke Bomb
        register(context, ModEnchantmentKeys.SMOKE_BOMB, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_KILL.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new EnterStealthEffect(LevelBasedValue.perLevel(8f, 4f))
            );
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new DealEffectBasedDamageEffect(ModMobEffectTypes.CLOAKED, ModDamageTypeKeys.SMOKE_BOMB, LevelBasedValue.constant(4f))
            );
        });
        //Somersault
        register(context, ModEnchantmentKeys.SOMERSAULT, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_CRITICAL_HIT.get(),
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.ATTACKER,
                        new TriggerSomersaultFlipEffect(LevelBasedValue.perLevel(0.7f, 0.3f), LevelBasedValue.perLevel(0.1f), LevelBasedValue.perLevel(0.1f, 0.05f))
                )
        );
        //Counter Attack
        register(context, ModEnchantmentKeys.COUNTER_ATTACK, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerCounterDamageEffect(LevelBasedValue.perLevel(0.5f, 0.3f))
            );
            b.withEffect(
                    ModEnchantmentComponents.ON_SHIELD_BLOCK.get(),
                    EnchantmentTarget.VICTIM,
                    EnchantmentTarget.VICTIM,
                    new ApplyCounterEffect(LevelBasedValue.constant(0.75f))
            );
        });

        //Pirouette
        register(context, ModEnchantmentKeys.PIROUETTE, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new RechargePirouetteEffect(LevelBasedValue.lookup(List.of(1f, 1f, 2f), LevelBasedValue.constant(3f)), LevelBasedValue.constant(0.6f), LevelBasedValue.constant(1f))
            );
        });
        //Forward Strike
        register(context, ModEnchantmentKeys.FORWARD_STRIKE, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.ATTRIBUTES,
                        new EnchantmentAttributeEffect(
                                EnchMod.path("enchantment.forward_strike"),
                                Attributes.SWEEPING_DAMAGE_RATIO,
                                new LevelBasedValue.Fraction(LevelBasedValue.perLevel(1.0f), LevelBasedValue.perLevel(2.0f, 1.0f)),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );

        //Pop Pop
        register(context, ModEnchantmentKeys.POP_POP, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_KILL.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new SpawnBubblesEffect(LevelBasedValue.perLevel(4f, 2f),
                            LevelBasedValue.constant(2f),
                            LevelBasedValue.perLevel(3f)
                    )
            );
        });
        //Bubble Trail
        register(context, ModEnchantmentKeys.BUBBLE_TRAIL, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddBubbleTrailToProjectileEffect(LevelBasedValue.perLevel(3f, -1f),
                            LevelBasedValue.constant(4f),
                            LevelBasedValue.perLevel(2f),
                            LevelBasedValue.constant(30f))
            );
        });

        //Rage
        register(context, ModEnchantmentKeys.RAGE, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new DealEffectBasedDamageEffect(ModMobEffectTypes.RAGE, ModDamageTypeKeys.RAGE, LevelBasedValue.constant(1f))
            );
            b.withEffect(
                    ModEnchantmentComponents.ON_KILL.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new ApplyStackingEffect(ModMobEffectTypes.RAGE,
                            LevelBasedValue.perLevel(5f, 2.5f), LevelBasedValue.perLevel(4f, 2f)
                    )
            );
        });

        //Peril
        register(context, ModEnchantmentKeys.PERIL, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerPerilEffect(LevelBasedValue.perLevel(1.0f, 1.0f))
            );
        });

        //Growth
        register(context, ModEnchantmentKeys.GROWTH, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddGrowthToProjectileEffect(
                            LevelBasedValue.perLevel(2f, 1f),
                            LevelBasedValue.perLevel(5f),
                            LevelBasedValue.lookup(List.of(15f, 12f), LevelBasedValue.constant(10f)))
            );
        });

        //Ricochet
        register(context, ModEnchantmentKeys.RICOCHET, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_PROJECTILE_SPAWNED.get(),
                    new AddRicochetToProjectileEffect(LevelBasedValue.perLevel(1f, 2f), LevelBasedValue.perLevel(2f, 0.5f)),

                    AllOfCondition.allOf(
                            MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE)),
                            InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.TRIDENT_ENCHANTABLE)))
                    )
            );
            b.withEffect(
                    ModEnchantmentComponents.ITEM_CONTEXT_PROJECTILE_SPAWNED.get(),
                    new AddRicochetToProjectileEffect(LevelBasedValue.perLevel(1f, 2f), LevelBasedValue.perLevel(4f, 2f)),
                    AllOfCondition.allOf(
                            MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.TRIDENT_ENCHANTABLE)),
                            InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE)))
                    )
            );

        });
        //Pull-Hop
        register(context, ModEnchantmentKeys.PULL_HOP, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_RANGED_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new RechargePullHopEffect(LevelBasedValue.perLevel(1f), LevelBasedValue.constant(1f))
            );
        });

        //Hipster
        register(context, ModEnchantmentKeys.HIPSTER, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.hipster"),
                            WaywardAttributeTypes.DRAW_SPEED,
                            LevelBasedValue.perLevel(0.5f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.hipster"),
                            WaywardAttributeTypes.ARROW_DAMAGE,
                            LevelBasedValue.perLevel(-0.15f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
            b.withEffect(
                    ModEnchantmentComponents.BOW_AUTOFIRE_DELAY.get(),
                    new AddValue(LevelBasedValue.perLevel(0.2f, -0.05f))
            );
            b.withEffect(
                    ModEnchantmentComponents.BOW_INACCURACY.get(),
                    new MultiplyValue(LevelBasedValue.perLevel(1.5f, 0.75f))
            );
        });

        //Bullseye
        register(context, ModEnchantmentKeys.BULLSEYE, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_RANGED_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new ApplyStackingEffect(ModMobEffectTypes.BULLSEYE,
                            LevelBasedValue.constant(10f), LevelBasedValue.perLevel(4f, 2f))
            );
            b.withEffect(
                    ModEnchantmentComponents.ON_RANGED_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new DealEffectBasedDamageEffect(ModMobEffectTypes.BULLSEYE, ModDamageTypeKeys.BULLSEYE, LevelBasedValue.constant(1f))
            );
        });


        //Nailing
        register(context, ModEnchantmentKeys.NAILING, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new CreateNailingArrowEffect(LevelBasedValue.perLevel(0.8f, 0.4f), LevelBasedValue.perLevel(0.4f, 0.2f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_PIERCING,
                    new AddValue(LevelBasedValue.constant(1.0f))
            );
        });

        //Recoil
        register(context, ModEnchantmentKeys.RECOIL, EquipmentSlotGroup.HAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.RECOIL_FORCE.get(),
                        new AddValue(LevelBasedValue.perLevel(1f))
                )
        );
        //Heavy Shot
        register(context, ModEnchantmentKeys.HEAVY_SHOT, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new CreateHeavyArrowEffect()
            );
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new ModifyProjectileGravityEffect(LevelBasedValue.perLevel(4f, 2f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.KNOCKBACK,
                    new AddValue(LevelBasedValue.perLevel(1f)),
                    LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new AddValue(LevelBasedValue.perLevel(1f)),
                    LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.heavy_shot"),
                            WaywardAttributeTypes.DRAW_SPEED,
                            new LevelBasedValue.Fraction(LevelBasedValue.perLevel(-1.0f), LevelBasedValue.perLevel(4.0f, 1.0f)),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });
        //Eagle’s Eye
        register(context, ModEnchantmentKeys.EAGLES_EYE, EquipmentSlotGroup.HAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                        new ModifyProjectileGravityEffect(new ExponentialValue(LevelBasedValue.constant(0.86f), LevelBasedValue.perLevel(1.0f)))
                )
        );
        //Bubble Arrows
        register(context, ModEnchantmentKeys.BUBBLE_ARROWS, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new CreateBubbleArrowEffect(LevelBasedValue.perLevel(2f),
                            LevelBasedValue.constant(2f),
                            LevelBasedValue.perLevel(4f, 2f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new AddValue(LevelBasedValue.perLevel(-1f, -0.5f)),
                    LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                    )
            );
        });
        //Bomb Arrows
        register(context, ModEnchantmentKeys.BOMB_ARROWS, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new CreateBombArrowEffect(LevelBasedValue.constant(3),
                            LevelBasedValue.perLevel(6f, 2f),
                            LevelBasedValue.perLevel(0.75f))
            );
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new AddValue(LevelBasedValue.constant(-2f)),
                    LootItemEntityPropertyCondition.hasProperties(
                            LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                    )
            );
        });

        //Arrow Preservation
        register(context, ModEnchantmentKeys.ARROW_PRESERVATION, EquipmentSlotGroup.HAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.POST_ATTACK,
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.DAMAGING_ENTITY,
                        new DropArrowEffect(LevelBasedValue.constant(1f))
                )
        );
        //Acid Rain
        register(context, ModEnchantmentKeys.ACID_RAIN, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new CreateAcidRainArrowEffect(
                            LevelBasedValue.perLevel(12f, 8f), LevelBasedValue.constant(4f)
                    )
            );
        });

        //Curse of Tremor
        register(context, ModEnchantmentKeys.TREMOR_CURSE, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.BOW_INACCURACY.get(),
                    new MultiplyValue(LevelBasedValue.perLevel(2.0f))
            );
        });
        //Curse of Stiffness
        register(context, ModEnchantmentKeys.STIFFNESS_CURSE, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.stiffness_curse"),
                            WaywardAttributeTypes.DRAW_SPEED,
                            LevelBasedValue.perLevel(-0.15f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });


        //Frenzy
        register(context, ModEnchantmentKeys.FRENZY, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    ModEnchantmentComponents.ON_DIRECT_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new ApplyMobEffect(
                            HolderSet.direct(ModMobEffectTypes.FRENZY),
                            LevelBasedValue.perLevel(1f, 0.75f),
                            LevelBasedValue.perLevel(1f, 0.75f),
                            LevelBasedValue.constant(0.0f),
                            LevelBasedValue.constant(0.0f)
                    ),
                    InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE)))
            );
            b.withEffect(
                    ModEnchantmentComponents.ON_RANGED_HIT.get(),
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.ATTACKER,
                    new ApplyMobEffect(
                            HolderSet.direct(ModMobEffectTypes.FRENZY),
                            LevelBasedValue.perLevel(1f, 0.75f),
                            LevelBasedValue.perLevel(1f, 0.75f),
                            LevelBasedValue.constant(0.0f),
                            LevelBasedValue.constant(0.0f)
                    ),
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(LodestoneItemTags.RANGED_ENCHANTABLE))
            );
        });
        //Soul Eater
        register(context, ModEnchantmentKeys.SOUL_EATER, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_KILL.get(),
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.VICTIM,
                        new TriggerSoulEaterEffect(LevelBasedValue.perLevel(4, 1), LevelBasedValue.perLevel(2, 1)),
                                LootItemEntityPropertyCondition.hasProperties(
                                        LootContext.EntityTarget.THIS,
                                        EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(ModTags.EntityTypeTags.SENSETIVE_TO_SOUL_EATER))
                                )
                )
        );
    }

    public static void vanillaTweaks(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);
        HolderGetter<DamageType> damageTypes = context.lookup(Registries.DAMAGE_TYPE);
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        //Condensed enchantments first, then regular tweaks


        //Can now go on tridents, axes and maces, 25% more effective
        register(context, KNOCKBACK, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.KNOCKBACK,
                        new AddValue(LevelBasedValue.perLevel(1.25f))
                )
        );
        register(context, PUNCH, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.KNOCKBACK,
                        new AddValue(LevelBasedValue.perLevel(1.25f))
                )
        );

        //Can now go on tridents and axes
        register(context, FIRE_ASPECT, EquipmentSlotGroup.MAINHAND, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.PREVENT_ZOMBIE_FIRE_SPREAD.get(), Unit.INSTANCE);
            b.withSpecialEffect(ModEnchantmentComponents.DEFINE_FIRE_ASPECT.get(), new DefineFireAspectEffect(
                    LevelBasedValue.perLevel(4f)
            ));
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddFireAspectToProjectileEffect()
            );
            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    new TriggerFireAspectEffect(),
                    DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.TRIGGERS_ASPECTS)))
            );
        });
        register(context, FLAME, EquipmentSlotGroup.MAINHAND, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.PREVENT_ZOMBIE_FIRE_SPREAD.get(), Unit.INSTANCE);
            b.withSpecialEffect(ModEnchantmentComponents.DEFINE_FIRE_ASPECT.get(), new DefineFireAspectEffect(
                    LevelBasedValue.perLevel(4f)
            ));
            b.withEffect(
                    EnchantmentEffectComponents.PROJECTILE_SPAWNED,
                    new AddFireAspectToProjectileEffect()
            );
        });

        //Max level set to 1, instantly provides all three levels of effectiveness
        register(context, LOOTING, EquipmentSlotGroup.HAND, b -> {
                }
        );
        //Max level set to 1, instantly provides all three levels of effectiveness
        register(context, FORTUNE, EquipmentSlotGroup.HAND, b -> {
                }
        );
        //Max level set to 1, instantly provides all three levels of effectiveness
        register(context, LUCK_OF_THE_SEA, EquipmentSlotGroup.HAND, b -> b
                .withEffect(EnchantmentEffectComponents.FISHING_LUCK_BONUS, new AddValue(LevelBasedValue.perLevel(1.0F)))
        );

        //Max level halved, Effectiveness doubled, added Contact Damage Requirement
        register(context, PROTECTION, EquipmentSlotGroup.ARMOR, b -> b
                .withEffect(
                        EnchantmentEffectComponents.DAMAGE_PROTECTION,
                        new AddValue(LevelBasedValue.perLevel(2.0f)),
                        DamageSourceCondition.hasDamageSource(
                                DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE))
                        )
                )
        );
        //Max level halved, Effectiveness doubled, Ignites Direct Attackers
        register(context, FIRE_PROTECTION, EquipmentSlotGroup.ARMOR, b -> {
            b.withSpecialEffect(ModEnchantmentComponents.PREVENT_ZOMBIE_FIRE_SPREAD.get(), Unit.INSTANCE);
            b.withEffect(ModEnchantmentComponents.FIRE_PROTECTION_IGNITE_DURATION.get(), new AddValue(LevelBasedValue.perLevel(1.5f, 1f)));
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE_PROTECTION,
                    new AddValue(LevelBasedValue.perLevel(4.0f)),
                    DamageSourceCondition.hasDamageSource(
                            DamageSourcePredicate.Builder.damageType()
                                    .tag(TagPredicate.is(DamageTypeTags.IS_FIRE))
                                    .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                    )
            );

            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.VICTIM,
                    EnchantmentTarget.DAMAGING_ENTITY,
                    new FireProtectionIgnite(),
                    DamageSourceCondition.hasDamageSource(
                            DamageSourcePredicate.Builder.damageType()
                                    .tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE))
                    )

            );
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.fire_protection"),
                            Attributes.BURNING_TIME,
                            LevelBasedValue.perLevel(-0.2f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    )
            );
        });

        //Max level halved, Effectiveness doubled, Triggers Retaliatory Explosions
        register(context, BLAST_PROTECTION, EquipmentSlotGroup.ARMOR, b -> {
            b.withEffect(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_RADIUS.get(), new AddValue(LevelBasedValue.perLevel(0.25f)));
            b.withEffect(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_DAMAGE.get(), new AddValue(LevelBasedValue.perLevel(2f, 1f)));
            b.withEffect(
                    EnchantmentEffectComponents.DAMAGE_PROTECTION,
                    new AddValue(LevelBasedValue.perLevel(4.0f)),
                    DamageSourceCondition.hasDamageSource(
                            DamageSourcePredicate.Builder.damageType()
                                    .tag(TagPredicate.is(DamageTypeTags.IS_EXPLOSION))
                                    .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.VICTIM,
                    EnchantmentTarget.DAMAGING_ENTITY,
                    new BlastProtectionRetaliate(),
                    DamageSourceCondition.hasDamageSource(
                            DamageSourcePredicate.Builder.damageType()
                                    .tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE))
                    )
            );
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.blast_protection"),
                            Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                            LevelBasedValue.perLevel(0.3f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });
        //Max level halved, Effectiveness increased
        register(context, PROJECTILE_PROTECTION, EquipmentSlotGroup.ARMOR, b ->
                b.withEffect(
                        EnchantmentEffectComponents.DAMAGE_PROTECTION,
                        new AddValue(LevelBasedValue.perLevel(4.0f)),
                        DamageSourceCondition.hasDamageSource(
                                DamageSourcePredicate.Builder.damageType()
                                        .tag(TagPredicate.is(DamageTypeTags.IS_PROJECTILE))
                                        .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY)
                                        )
                        )
                )
        );
        //Max level increased by one, removed chance condition
        //Damage originally 1-5, now 1-2 per level
        register(context, THORNS, EquipmentSlotGroup.CHEST, b ->
                b.withEffect(
                        EnchantmentEffectComponents.POST_ATTACK,
                        EnchantmentTarget.VICTIM,
                        EnchantmentTarget.ATTACKER,
                        AllOf.entityEffects(
                                new DamageEntity(LevelBasedValue.perLevel(1.0f), LevelBasedValue.perLevel(2.0f), damageTypes.getOrThrow(DamageTypes.THORNS))
                        ),
                        DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE)))

                )
        );

        //Scaling adjusted from 0.33 per level to 0.4 for the first level and 0.3 for the two after
        //Now also grants a reduction to swimming hunger drain
        register(context, DEPTH_STRIDER, EquipmentSlotGroup.FEET, b -> {
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.depth_strider"),
                            Attributes.WATER_MOVEMENT_EFFICIENCY,
                            LevelBasedValue.perLevel(0.4f, 0.3f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
            addSlotBoundAttributes(b,
                    new LodestoneSlotBasedEnchantmentAttributeEffect(
                            EnchMod.path("enchantment.depth_strider"),
                            WaywardAttributeTypes.SWIMMING_EXHAUSTION,
                            LevelBasedValue.perLevel(-0.25f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        });

        //Max level set to 3, Stat bonus unchanged
        register(context, SHARPNESS, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.DAMAGE,
                        new AddValue(LevelBasedValue.perLevel(1.0f, 0.5f))
                )
        );

        //Max level set to 2, has an entirely new effect
        register(context, SMITE, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        ModEnchantmentComponents.ON_KILL.get(),
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.ATTACKER,
                        new ApplyMobEffect(
                                HolderSet.direct(ModMobEffectTypes.SMITE),
                                LevelBasedValue.perLevel(3f, 2f),
                                LevelBasedValue.perLevel(3f, 2f),
                                LevelBasedValue.constant(0.0f),
                                LevelBasedValue.constant(0.0f)
                        )
                )
        );

        //Max level is now 5, effect scaling adjusted accordingly
        register(context, SWEEPING_EDGE, EquipmentSlotGroup.MAINHAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            ResourceLocation.withDefaultNamespace("enchantment.sweeping_edge"),
                            Attributes.SWEEPING_DAMAGE_RATIO,
                            new LevelBasedValue.Fraction(LevelBasedValue.perLevel(1.0f, 0.5f), LevelBasedValue.constant(4f)),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            ResourceLocation.withDefaultNamespace("enchantment.sweeping_edge"),
                            WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS,
                            new LevelBasedValue.Fraction(LevelBasedValue.perLevel(1.0f, 0.5f), LevelBasedValue.constant(4f)),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });

        register(context, EFFICIENCY, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.ATTRIBUTES,
                        new EnchantmentAttributeEffect(
                                ResourceLocation.withDefaultNamespace("enchantment.efficiency"),
                                Attributes.MINING_EFFICIENCY,
                                new LevelBasedValue.LevelsSquared(1.0f),
                                AttributeModifier.Operation.ADD_VALUE
                        )
                )
        );

        //Max level set to 3, can also go on crossbows
        register(context, POWER, EquipmentSlotGroup.HAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.DAMAGE,
                        new AddValue(LevelBasedValue.perLevel(0.1f)),
                        LootItemEntityPropertyCondition.hasProperties(
                                LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityTypeTags.ARROWS).build()
                        )
                )
        );

        //Can also go to crossbows, no longer exclusive with mending
        register(context, INFINITY, EquipmentSlotGroup.HAND, b -> {
        });

        //Max level increased, effect adjusted to compensate
        register(context, LURE, EquipmentSlotGroup.HAND, b ->
                b.withEffect(EnchantmentEffectComponents.FISHING_TIME_REDUCTION, new AddValue(LevelBasedValue.perLevel(3.0f)))
        );

        //Max level decreased, effect adjusted to compensate
        register(context, LOYALTY, EquipmentSlotGroup.HAND, b ->
                b.withEffect(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, new AddValue(LevelBasedValue.perLevel(2F)))
        );

        //Max level decreased, effect adjusted to compensate, exclusivity removed
        register(context, RIPTIDE, EquipmentSlotGroup.HAND, b -> {
            b.withSpecialEffect(EnchantmentEffectComponents.TRIDENT_SPIN_ATTACK_STRENGTH, new AddValue(LevelBasedValue.perLevel(2F, 1f)));
            b.withSpecialEffect(EnchantmentEffectComponents.TRIDENT_SOUND,
                    List.of(SoundEvents.TRIDENT_RIPTIDE_1, SoundEvents.TRIDENT_RIPTIDE_2, SoundEvents.TRIDENT_RIPTIDE_3)
            );
        });

        //Exclusivity removed
        register(context, CHANNELING, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(
                    EnchantmentEffectComponents.POST_ATTACK,
                    EnchantmentTarget.ATTACKER,
                    EnchantmentTarget.VICTIM,
                    AllOf.entityEffects(
                            new SummonEntityEffect(HolderSet.direct(EntityType.LIGHTNING_BOLT.builtInRegistryHolder()), false),
                            new PlaySoundEffect(SoundEvents.TRIDENT_THUNDER, ConstantFloat.of(5.0F), ConstantFloat.of(1.0F))
                    ),
                    AllOfCondition.allOf(
                            WeatherCheck.weather().setThundering(true),
                            LootItemEntityPropertyCondition.hasProperties(
                                    LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().located(LocationPredicate.Builder.location().setCanSeeSky(true))
                            ),
                            LootItemEntityPropertyCondition.hasProperties(
                                    LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().of(EntityType.TRIDENT)
                            )
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.HIT_BLOCK,
                    AllOf.entityEffects(
                            new SummonEntityEffect(HolderSet.direct(EntityType.LIGHTNING_BOLT.builtInRegistryHolder()), false),
                            new PlaySoundEffect(SoundEvents.TRIDENT_THUNDER, ConstantFloat.of(5.0F), ConstantFloat.of(1.0F))
                    ),
                    AllOfCondition.allOf(
                            WeatherCheck.weather().setThundering(true),
                            LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().of(EntityType.TRIDENT)),
                            LocationCheck.checkLocation(LocationPredicate.Builder.location().setCanSeeSky(true)),
                            LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.LIGHTNING_ROD)
                    )
            );
        });

        //Max level set to 3, spread modifier reduced, now reduces draw speed slightly
        register(context, MULTISHOT, EquipmentSlotGroup.HAND, b -> {
            b.withEffect(EnchantmentEffectComponents.PROJECTILE_COUNT, new AddValue(LevelBasedValue.perLevel(2.0f)));
            b.withEffect(EnchantmentEffectComponents.PROJECTILE_SPREAD, new AddValue(LevelBasedValue.perLevel(5.0f)));

            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.multishot"),
                            WaywardAttributeTypes.DRAW_SPEED,
                            new LevelBasedValue.Fraction(LevelBasedValue.perLevel(-1.0f), LevelBasedValue.constant(20.0f)),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });

        //Charge Time component replaced for attribute
        register(context, QUICK_CHARGE, EquipmentSlotGroup.HAND, b -> {
            b.withSpecialEffect(
                    EnchantmentEffectComponents.CROSSBOW_CHARGING_SOUNDS,
                    List.of(
                            new CrossbowItem.ChargingSounds(
                                    Optional.of(SoundEvents.CROSSBOW_QUICK_CHARGE_1), Optional.empty(), Optional.of(SoundEvents.CROSSBOW_LOADING_END)
                            ),
                            new CrossbowItem.ChargingSounds(
                                    Optional.of(SoundEvents.CROSSBOW_QUICK_CHARGE_2), Optional.empty(), Optional.of(SoundEvents.CROSSBOW_LOADING_END)
                            ),
                            new CrossbowItem.ChargingSounds(
                                    Optional.of(SoundEvents.CROSSBOW_QUICK_CHARGE_3), Optional.empty(), Optional.of(SoundEvents.CROSSBOW_LOADING_END)
                            )
                    )
            );
            b.withEffect(
                    EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(
                            EnchMod.path("enchantment.quick_charge"),
                            WaywardAttributeTypes.DRAW_SPEED,
                            LevelBasedValue.perLevel(0.25f),
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        });

        //Max level set to 5, up from 4, can also go on bows.
        register(context, PIERCING, EquipmentSlotGroup.HAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.PROJECTILE_PIERCING,
                        new AddValue(LevelBasedValue.perLevel(1.0f))
                )
        );

        //Max level set to 2 down from 5, originally each level gave 50% extra duration per block, now the first gives 150% while the latter grants 100%
        register(context, DENSITY, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK,
                        new AddValue(LevelBasedValue.perLevel(1.5f, 1f))
                )
        );

        //Max level set to 2 down from 4, 25% Armor Piercing per level instead of 15%
        register(context, BREACH, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.ARMOR_EFFECTIVENESS,
                        new AddValue(LevelBasedValue.perLevel(-0.25f))
                )
        );

        //Effectiveness slightly lowered, max level set down to 2, similar to how it was before mojang buffed the hell out of it.
        register(context, WIND_BURST, EquipmentSlotGroup.MAINHAND, b ->
                b.withEffect(
                        EnchantmentEffectComponents.POST_ATTACK,
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.ATTACKER,
                        new ExplodeEffect(
                                false,
                                Optional.empty(),
                                Optional.of(LevelBasedValue.lookup(List.of(1.2f, 2f), LevelBasedValue.perLevel(1.2f, 0.8f))),
                                blocks.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()),
                                Vec3.ZERO,
                                LevelBasedValue.constant(3.5f),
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

        //Durability gain is now a passive overtime effect
        register(context, MENDING, EquipmentSlotGroup.ANY, b ->
                b.withEffect(EnchantmentEffectComponents.TICK,
                        new RepairItemEffect(LevelBasedValue.perLevel(10f, -2f), LevelBasedValue.constant(2f)))
        );

        //Disenchants item instead of deleting it
        register(context, VANISHING_CURSE, EquipmentSlotGroup.ANY, b ->
                b.withEffect(ModEnchantmentComponents.DISENCHANT_ON_DROP.get())
        );
    }

    public static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> enchantment, EquipmentSlotGroup group, Consumer<Enchantment.Builder> effect) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        var data = EnchantmentDatagenDatabase.DATA.get(enchantment.location());
        register(context, enchantment, enchantable, data.getMaxLevel(), group, effect);
    }

    public static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> enchantment, TagKey<Item> enchantable, int maxLevel, EquipmentSlotGroup group, Consumer<Enchantment.Builder> effect) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        register(
                context,
                enchantment,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(enchantable),
                                1,
                                maxLevel,
                                Enchantment.dynamicCost(5, 10),
                                Enchantment.dynamicCost(20, 10),
                                1,
                                group
                        )
                ),
                effect
        );
    }

    private static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> key, Enchantment.Builder builder, Consumer<Enchantment.Builder> builderConsumer) {
        builderConsumer.accept(builder);
        context.register(key, builder.build(key.location()));
    }

    private static void addSlotBoundAttributes(Enchantment.Builder builder, LodestoneSlotBasedEnchantmentAttributeEffect... effects) {
        for (LodestoneSlotBasedEnchantmentAttributeEffect effect : effects) {
            withEffect(builder, LodestoneEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get(), effect);
        }
    }

    private static void withEffect(Enchantment.Builder builder, DataComponentType<List<LodestoneSlotBasedEnchantmentAttributeEffect>> componentType, LodestoneSlotBasedEnchantmentAttributeEffect effect) {
        builder.getEffectsList(componentType).add(effect);
    }
}